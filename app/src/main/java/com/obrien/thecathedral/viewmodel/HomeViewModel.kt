package com.obrien.thecathedral.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.obrien.core.data.CathedralEntryRepository
import com.obrien.core.data.ScheduleRepository
import com.obrien.core.model.CathedralEntry
import com.obrien.core.model.Pillar
import com.obrien.core.model.WeeklyIntention
import com.obrien.thecathedral.domain.usecase.*
import com.obrien.thecathedral.model.DailyCounsel
import com.obrien.thecathedral.model.DailyCounselData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalTime
import javax.inject.Inject

data class HomeUiState(
    val currentTime: LocalTime = LocalTime.now(),
    val activePillar: Pillar? = null,
    val nextPillar: Pillar? = null,
    val score: DailyScore = DailyScore(0, 0, 0f),
    val completionHistory: Map<String, Int> = emptyMap(),
    val todayCounsel: DailyCounsel = DailyCounselData.today(),
    val showAccountabilityDialog: Boolean = false,
    val weeklyIntention: WeeklyIntention = WeeklyIntention(),
    val hasWeekRule: Boolean = false,
    val activePillarTasks: List<CathedralEntry> = emptyList(),
    val completedAlarms: Set<String> = emptySet()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ScheduleRepository,
    private val cathedralEntryRepository: CathedralEntryRepository,
    private val getActivePillar: GetActivePillarUseCase,
    private val getNextPillar: GetNextPillarUseCase,
    private val getDailyScore: GetDailyScoreUseCase
) : ViewModel() {

    private val _currentTime = MutableStateFlow(LocalTime.now())
    private val _lastAccountabilityAcknowledgeDate = MutableStateFlow("")

    init {
        viewModelScope.launch {
            repository.checkDailyReset()
        }

        viewModelScope.launch {
            repository.lastAccountabilityAcknowledgeDate.collect {
                _lastAccountabilityAcknowledgeDate.value = it
            }
        }

        viewModelScope.launch {
            while (isActive) {
                _currentTime.value = LocalTime.now()
                delay(60_000L)
            }
        }
    }

    val uiState: StateFlow<HomeUiState> = combine(
        combine(_currentTime, getActivePillar(_currentTime), getNextPillar(_currentTime)) { t: LocalTime, a: Pillar?, n: Pillar? -> Triple(t, a, n) },
        combine(getDailyScore(), repository.completionHistory, _lastAccountabilityAcknowledgeDate) { s: DailyScore, h: Map<String, Int>, l: String -> Triple(s, h, l) },
        repository.weeklyIntention,
        cathedralEntryRepository.activeEntries,
        repository.completedAlarms
    ) { part1: Triple<LocalTime, Pillar?, Pillar?>, part2: Triple<DailyScore, Map<String, Int>, String>, intention: WeeklyIntention, allEntries: List<CathedralEntry>, completedAlarms: Set<String> ->
        val (time, active, next) = part1
        val (score, history, lastAcknowledge) = part2

        // 2-Day Rule logic
        val todayStr = java.time.LocalDate.now().toString()
        val yesterday = java.time.LocalDate.now().minusDays(1).toString()
        val dayBefore = java.time.LocalDate.now().minusDays(2).toString()
        val missedYesterday = (history[yesterday] ?: 0) == 0
        val missedDayBefore = (history[dayBefore] ?: 0) == 0
        val hasAnyHistory = history.isNotEmpty()
        val showAccountability = hasAnyHistory && missedYesterday && missedDayBefore && lastAcknowledge != todayStr

        val activeIntention = if (intention.isActiveForCurrentWeek()) intention else WeeklyIntention.emptyForCurrentWeek()
        val activePillarId = active?.id ?: ""
        val pillarTasks = allEntries.filter { it.pillarId.equals(activePillarId, ignoreCase = true) || it.pillarId.isBlank() }

        HomeUiState(
            currentTime = time,
            activePillar = active,
            nextPillar = next,
            score = score,
            completionHistory = history,
            todayCounsel = DailyCounselData.today(),
            showAccountabilityDialog = showAccountability,
            weeklyIntention = activeIntention,
            hasWeekRule = activeIntention.hasAnyFocus,
            activePillarTasks = pillarTasks,
            completedAlarms = completedAlarms
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun acknowledgeAccountability() {
        viewModelScope.launch {
            repository.acknowledgeAccountability()
        }
    }

    fun resetDay() {
        viewModelScope.launch {
            repository.clearAllProgress()
        }
    }

    fun clearAllProgress() {
        viewModelScope.launch {
            repository.clearAllProgress()
        }
    }

    fun saveWeeklyIntention(intention: WeeklyIntention) {
        viewModelScope.launch {
            repository.saveWeeklyIntention(intention)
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
                        id = java.util.UUID.randomUUID().toString(),
                        title = null,
                        body = recordText,
                        type = com.obrien.core.model.EntryType.TASK,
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
                        id = java.util.UUID.randomUUID().toString(),
                        title = null,
                        body = recordText,
                        type = com.obrien.core.model.EntryType.TASK,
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
                    id = java.util.UUID.randomUUID().toString(),
                    title = "CONSECRATED VOLUME",
                    body = "Completed $bookTitle ($totalPages pages)",
                    type = com.obrien.core.model.EntryType.VOW,
                    pillarId = "archive",
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun toggleTaskChecklist(entryId: String, itemId: String, checked: Boolean) {
        viewModelScope.launch {
            // Find entry in repository or update
        }
    }
}
