package com.obrien.thecathedral.viewmodel

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.obrien.core.data.CathedralEntryRepository
import com.obrien.core.data.ScheduleRepository
import com.obrien.core.focus.BaseFocusViewModel
import com.obrien.core.focus.FocusKind
import com.obrien.core.model.CathedralEntry
import com.obrien.core.model.Pillar
import com.obrien.thecathedral.domain.usecase.GetActivePillarUseCase
import com.obrien.thecathedral.model.PillarCodex
import com.obrien.thecathedral.util.parseTimeRange
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class FocusViewModel @Inject constructor(
    application: Application,
    repository: ScheduleRepository,
    cathedralEntryRepository: CathedralEntryRepository,
    private val getActivePillar: GetActivePillarUseCase
) : BaseFocusViewModel(application, repository, cathedralEntryRepository) {

    private val _currentTime = MutableStateFlow(LocalTime.now())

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

    init {
        // Resolve active pillar if not explicitly set by a seed
        viewModelScope.launch {
            activePillar.collect { active ->
                if (active != null && activeEntryId.value == null && targetPillarId.value == "forge") {
                    targetPillarId.value = active.id.lowercase()
                }
            }
        }
    }

    val dictatedIntention: StateFlow<String> = combine(
        targetPillarId,
        repository.weeklyIntention,
        activeEntries,
        activePillar
    ) { pid, intention, entries, _ ->
        val pillarId = pid.lowercase()
        // 1) Top uncompleted task for this pillar
        val taskForPillar = entries.firstOrNull { it.pillarId.equals(pillarId, ignoreCase = true) && !it.isArchived }?.body
        if (!taskForPillar.isNullOrBlank()) return@combine taskForPillar

        // 2) Weekly Rule Vow
        val vow = when (pillarId) {
            "forge" -> intention.techneFocus
            "archive" -> intention.historiaBook
            "arena" -> intention.gymnosFocus
            "sanctuary" -> intention.sophiaTheme
            "awakening", "afternoon_grind" -> intention.weeklyAim
            else -> ""
        }
        if (vow.isNotBlank()) return@combine vow

        // 3) Fallback to PillarCodex recordHint
        PillarCodex.getById(pillarId)?.recordHint ?: "Deep work block"
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "Deep work block"
    )

    val remainingPillarMinutes: StateFlow<Int> = combine(
        _currentTime,
        activePillar
    ) { time, active ->
        if (active == null) return@combine 60
        val timeRange = active.parseTimeRange() ?: return@combine 60
        java.time.Duration.between(time, timeRange.second).toMinutes().toInt().coerceAtLeast(0)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 60
    )

    fun startDeepWork(target: String, durationMins: Int) {
        val currentPillarId = targetPillarId.value.ifBlank { "forge" }
        val codexTitle = PillarCodex.getById(currentPillarId)?.title ?: "DEEP WORK"
        val resolvedTarget = target.ifBlank {
            "$codexTitle · ${durationMins}m Deep Work"
        }
        startFocus(FocusKind.DEEP_WORK, resolvedTarget, durationMins, "com.obrien.thecathedral.MainActivity")
    }

    fun startMindfulness(durationMins: Int) {
        startFocus(FocusKind.MINDFULNESS, "Sophia Sanctuary", durationMins, "com.obrien.thecathedral.MainActivity")
    }

    fun applyFocusSeed(seed: com.obrien.core.focus.FocusSessionSeed) {
        applySeed(seed, "com.obrien.thecathedral.MainActivity")
    }
}
