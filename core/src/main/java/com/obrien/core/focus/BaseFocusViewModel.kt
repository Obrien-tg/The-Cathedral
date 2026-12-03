package com.obrien.core.focus

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.IBinder
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.obrien.core.data.CathedralEntryRepository
import com.obrien.core.data.ScheduleRepository
import com.obrien.core.model.CathedralEntry
import com.obrien.core.model.EntryType
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

open class BaseFocusViewModel @Inject constructor(
    private val application: Application,
    protected val repository: ScheduleRepository,
    protected val cathedralEntryRepository: CathedralEntryRepository
) : ViewModel() {

    private val _timeRemaining = MutableStateFlow(25 * 60)
    val timeRemaining: StateFlow<Int> = _timeRemaining.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _currentKind = MutableStateFlow(FocusKind.DEEP_WORK)
    val currentKind: StateFlow<FocusKind> = _currentKind

    private val _currentTarget = MutableStateFlow("")
    val currentTarget: StateFlow<String> = _currentTarget

    private val _sessionCount = MutableStateFlow(0)
    val sessionCount: StateFlow<Int> = _sessionCount.asStateFlow()

    val targetPillarId = MutableStateFlow("forge")
    val activeEntryId = MutableStateFlow<String?>(null)
    val initialDurationMinutes = MutableStateFlow(25)

    val isSessionCompleted = MutableStateFlow(false)
    val lastSealedEntry = MutableStateFlow<CathedralEntry?>(null)

    val weeklyIntention: StateFlow<com.obrien.core.model.WeeklyIntention> = repository.weeklyIntention.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = com.obrien.core.model.WeeklyIntention()
    )

    private var focusService: FocusService? = null
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as FocusService.FocusBinder
            focusService = binder.getService()

            viewModelScope.launch {
                focusService?.timeRemaining?.collect { remaining ->
                    _timeRemaining.value = remaining
                    if (remaining == 0 && _isRunning.value) {
                        onSessionFinished()
                    }
                }
            }
            viewModelScope.launch {
                focusService?.isRunning?.collect { _isRunning.value = it }
            }
            viewModelScope.launch {
                focusService?.currentKind?.collect { _currentKind.value = it }
            }
            viewModelScope.launch {
                focusService?.currentTarget?.collect { _currentTarget.value = it }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            focusService = null
        }
    }

    init {
        val intent = Intent(application, FocusService::class.java)
        application.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)

        viewModelScope.launch {
            repository.totalFocusSessions.collect { _sessionCount.value = it }
        }
    }

    fun applySeed(seed: FocusSessionSeed, mainActivityClass: String) {
        activeEntryId.value = seed.entryId
        if (seed.pillarId.isNotBlank()) {
            targetPillarId.value = seed.pillarId.lowercase()
        }
        initialDurationMinutes.value = seed.durationMinutes
        setDuration(seed.durationMinutes)
        _currentTarget.value = seed.taskTitle
        if (seed.autoStart) {
            startFocus(FocusKind.DEEP_WORK, seed.taskTitle, seed.durationMinutes, mainActivityClass)
        }
    }

    protected open fun onSessionFinished() {
        sealSessionRecord()
    }

    fun sealSessionRecord(customNote: String? = null) {
        val durationMins = initialDurationMinutes.value
        val rawTarget = customNote?.ifBlank { null } ?: _currentTarget.value
        val pillarId = targetPillarId.value.ifBlank { "forge" }

        val formattedBody = when {
            rawTarget.contains("${durationMins}m Deep Work") -> rawTarget
            rawTarget.isNotBlank() -> "$rawTarget · ${durationMins}m Deep Work"
            else -> "${pillarId.uppercase()} · ${durationMins}m Deep Work"
        }

        viewModelScope.launch {
            val entryId = activeEntryId.value ?: UUID.randomUUID().toString()
            val entry = CathedralEntry(
                id = entryId,
                title = null,
                body = formattedBody,
                type = EntryType.TASK,
                pillarId = pillarId.lowercase(),
                createdAt = System.currentTimeMillis()
            )
            cathedralEntryRepository.upsertEntry(entry)
            lastSealedEntry.value = entry
            isSessionCompleted.value = true
        }
    }

    fun sealPillarSpecificRecord(pillarId: String, summary: String, durationMins: Int, pagesRead: Int?, note: String?) {
        viewModelScope.launch {
            val intention = repository.weeklyIntention.first()
            val resolvedPillar = pillarId.lowercase()

            if (resolvedPillar.equals("archive", ignoreCase = true) && intention.hasActiveBook && pagesRead != null && pagesRead > 0) {
                val oldPage = intention.historiaCurrentPage
                val targetPage = if (intention.historiaTotalPages > 0) {
                    (oldPage + pagesRead).coerceAtMost(intention.historiaTotalPages)
                } else oldPage + pagesRead
                val diff = (targetPage - oldPage).coerceAtLeast(pagesRead)
                val newRead = intention.historiaPagesReadThisWeek + diff

                val updatedIntention = intention.copy(
                    historiaCurrentPage = targetPage,
                    historiaPagesReadThisWeek = newRead
                )
                repository.saveWeeklyIntention(updatedIntention)

                val notePart = note?.ifBlank { null }?.let { " · $it" } ?: ""
                val recordText = "${intention.historiaBook} · +$diff pages (p. $targetPage)$notePart · ${durationMins}m Deep Work"
                val entryId = activeEntryId.value ?: UUID.randomUUID().toString()
                val entry = CathedralEntry(
                    id = entryId,
                    title = null,
                    body = recordText,
                    type = EntryType.TASK,
                    pillarId = "archive",
                    createdAt = System.currentTimeMillis()
                )
                cathedralEntryRepository.upsertEntry(entry)
                lastSealedEntry.value = entry
                isSessionCompleted.value = true
                return@launch
            }

            val formattedBody = when {
                summary.contains("${durationMins}m Deep Work") -> summary
                summary.isNotBlank() -> "$summary · ${durationMins}m Deep Work"
                else -> "${resolvedPillar.uppercase()} · ${durationMins}m Deep Work"
            }

            val entryId = activeEntryId.value ?: UUID.randomUUID().toString()
            val entry = CathedralEntry(
                id = entryId,
                title = null,
                body = formattedBody,
                type = EntryType.TASK,
                pillarId = resolvedPillar,
                createdAt = System.currentTimeMillis()
            )
            cathedralEntryRepository.upsertEntry(entry)
            lastSealedEntry.value = entry
            isSessionCompleted.value = true
        }
    }

    fun amendSealedRecord(newBody: String) {
        val current = lastSealedEntry.value ?: return
        if (newBody.isBlank()) return
        viewModelScope.launch {
            val updated = current.copy(body = newBody.trim())
            cathedralEntryRepository.upsertEntry(updated)
            lastSealedEntry.value = updated
        }
    }

    fun resetCompletedState() {
        isSessionCompleted.value = false
        lastSealedEntry.value = null
    }

    fun setPillar(pillarId: String) {
        if (!_isRunning.value) {
            targetPillarId.value = pillarId.lowercase()
        }
    }

    fun startFocus(kind: FocusKind, target: String, durationMins: Int, mainActivityClass: String) {
        initialDurationMinutes.value = durationMins
        _currentTarget.value = target
        resetCompletedState()

        val intent = Intent(application, FocusService::class.java).apply {
            action = FocusService.ACTION_START
            putExtra(FocusService.EXTRA_KIND, kind.name)
            putExtra(FocusService.EXTRA_TARGET, target)
            putExtra(FocusService.EXTRA_MINUTES, durationMins)
            putExtra(FocusService.EXTRA_MAIN_ACTIVITY, mainActivityClass)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            application.startForegroundService(intent)
        } else {
            application.startService(intent)
        }
    }

    fun pauseFocus() {
        val intent = Intent(application, FocusService::class.java).apply {
            action = FocusService.ACTION_PAUSE
        }
        application.startService(intent)
    }

    fun resetFocus() {
        val intent = Intent(application, FocusService::class.java).apply {
            action = FocusService.ACTION_RESET
        }
        application.startService(intent)
    }

    fun setDuration(minutes: Int) {
        initialDurationMinutes.value = minutes
        val intent = Intent(application, FocusService::class.java).apply {
            action = FocusService.ACTION_SET_DURATION
            putExtra(FocusService.EXTRA_MINUTES, minutes)
        }
        application.startService(intent)
        _timeRemaining.value = minutes * 60
    }

    override fun onCleared() {
        super.onCleared()
        try {
            application.unbindService(serviceConnection)
        } catch (_: Exception) { }
    }
}
