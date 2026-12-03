package com.obrien.thecathedral.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.obrien.core.data.CathedralEntryRepository
import com.obrien.core.data.ScheduleRepository
import com.obrien.core.model.Alarm
import com.obrien.core.model.CathedralEntry
import com.obrien.core.model.EntryType
import com.obrien.core.model.Pillar
import com.obrien.core.model.PillarStatus
import com.obrien.core.model.RuleOfLifeConfig
import com.obrien.core.model.WeeklyIntention
import com.obrien.thecathedral.domain.usecase.GetActivePillarUseCase
import com.obrien.thecathedral.domain.usecase.GetPersonalizedScheduleUseCase
import com.obrien.thecathedral.domain.usecase.ToggleRitualUseCase
import com.obrien.thecathedral.util.computeStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.util.UUID
import javax.inject.Inject

data class CodexUiState(
    val currentTime: LocalTime = LocalTime.now(),
    val pillars: List<Pillar> = emptyList(),
    val completedIds: Set<String> = emptySet(),
    val skippedIds: Set<String> = emptySet(),
    val weeklyIntention: WeeklyIntention = WeeklyIntention(),
    val ruleOfLife: RuleOfLifeConfig = RuleOfLifeConfig.default()
)

@HiltViewModel
class CodexViewModel @Inject constructor(
    private val repository: ScheduleRepository,
    private val getPersonalizedSchedule: GetPersonalizedScheduleUseCase,
    private val toggleRitualUseCase: ToggleRitualUseCase,
    private val getActivePillar: GetActivePillarUseCase,
    private val cathedralEntryRepository: CathedralEntryRepository
) : ViewModel() {

    private val _currentTime = MutableStateFlow(LocalTime.now())

    init {
        viewModelScope.launch {
            while (isActive) {
                _currentTime.value = LocalTime.now()
                delay(60_000L)
            }
        }
    }

    val activePillar: StateFlow<Pillar?> = getActivePillar(_currentTime).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val activeEntries: StateFlow<List<CathedralEntry>> = cathedralEntryRepository.activeEntries.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val uiState: StateFlow<CodexUiState> = combine(
        _currentTime,
        getPersonalizedSchedule(),
        repository.completedAlarms,
        repository.skippedAlarms,
        combine(repository.weeklyIntention, repository.ruleOfLife) { intention, ruleOfLife -> intention to ruleOfLife }
    ) { time: LocalTime, pillars: List<Pillar>, completed: Set<String>, skipped: Set<String>, pair ->
        CodexUiState(time, pillars, completed, skipped, pair.first, pair.second)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CodexUiState()
    )

    fun toggleAlarm(alarmId: String) {
        viewModelScope.launch {
            toggleRitualUseCase(alarmId)
        }
    }

    fun toggleSkip(alarmId: String) {
        viewModelScope.launch {
            val skipped = repository.skippedAlarms.first()
            if (alarmId in skipped) {
                repository.markUnskipped(alarmId)
            } else {
                repository.markSkipped(alarmId)
            }
        }
    }

    fun getAlarmStatus(alarm: Alarm): PillarStatus {
        val completed = alarm.id in uiState.value.completedIds
        val skipped = alarm.id in uiState.value.skippedIds
        return alarm.computeStatus(completed, skipped, _currentTime.value)
    }

    fun saveRuleOfLife(config: RuleOfLifeConfig) {
        viewModelScope.launch {
            repository.saveRuleOfLife(config)
        }
    }

    fun inscribeRecord(pillarId: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            cathedralEntryRepository.upsertEntry(
                CathedralEntry(
                    id = UUID.randomUUID().toString(),
                    title = null,
                    body = text.trim(),
                    type = EntryType.TASK,
                    pillarId = pillarId.lowercase(),
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun advanceBookmark(pagesAdded: Int) {
        val currentIntention = uiState.value.weeklyIntention
        if (!currentIntention.hasActiveBook) return
        val oldPage = currentIntention.historiaCurrentPage
        val targetPage = if (currentIntention.historiaTotalPages > 0) {
            (oldPage + pagesAdded).coerceAtMost(currentIntention.historiaTotalPages)
        } else oldPage + pagesAdded
        val diff = (targetPage - oldPage).coerceAtLeast(pagesAdded)
        val newRead = currentIntention.historiaPagesReadThisWeek + diff

        val updated = currentIntention.copy(
            historiaCurrentPage = targetPage,
            historiaPagesReadThisWeek = newRead
        )
        viewModelScope.launch {
            repository.saveWeeklyIntention(updated)
            if (diff > 0) {
                val recordText = "${currentIntention.historiaBook} · +$diff pages (${newRead}/${currentIntention.historiaWeeklyPageTarget} weekly) · p. $targetPage"
                cathedralEntryRepository.upsertEntry(
                    CathedralEntry(
                        id = UUID.randomUUID().toString(),
                        title = null,
                        body = recordText,
                        type = EntryType.TASK,
                        pillarId = "archive",
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun setBookmarkPage(newPage: Int) {
        val currentIntention = uiState.value.weeklyIntention
        if (!currentIntention.hasActiveBook) return
        val oldPage = currentIntention.historiaCurrentPage
        val targetPage = if (currentIntention.historiaTotalPages > 0) {
            newPage.coerceIn(0, currentIntention.historiaTotalPages)
        } else newPage.coerceAtLeast(0)
        val diff = (targetPage - oldPage).coerceAtLeast(0)
        val newRead = currentIntention.historiaPagesReadThisWeek + diff

        val updated = currentIntention.copy(
            historiaCurrentPage = targetPage,
            historiaPagesReadThisWeek = newRead
        )
        viewModelScope.launch {
            repository.saveWeeklyIntention(updated)
            if (diff > 0) {
                val recordText = "${currentIntention.historiaBook} · +$diff pages (${newRead}/${currentIntention.historiaWeeklyPageTarget} weekly) · p. $targetPage"
                cathedralEntryRepository.upsertEntry(
                    CathedralEntry(
                        id = UUID.randomUUID().toString(),
                        title = null,
                        body = recordText,
                        type = EntryType.TASK,
                        pillarId = "archive",
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun consecrateVolume() {
        val currentIntention = uiState.value.weeklyIntention
        if (!currentIntention.hasActiveBook) return
        val bookTitle = currentIntention.historiaBook
        val totalPages = currentIntention.historiaTotalPages

        viewModelScope.launch {
            cathedralEntryRepository.upsertEntry(
                CathedralEntry(
                    id = UUID.randomUUID().toString(),
                    title = "CONSECRATED VOLUME",
                    body = "Completed $bookTitle ($totalPages pages)",
                    type = EntryType.VOW,
                    pillarId = "archive",
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }
}
