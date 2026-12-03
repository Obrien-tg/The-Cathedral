package com.obrien.thecathedral.viewmodel

import android.app.Application
import androidx.lifecycle.viewModelScope
import com.obrien.core.data.ScheduleRepository
import com.obrien.core.focus.BaseFocusViewModel
import com.obrien.core.focus.FocusKind
import com.obrien.core.model.Pillar
import com.obrien.core.model.WeeklyIntention
import com.obrien.thecathedral.domain.usecase.GetActivePillarUseCase
import com.obrien.thecathedral.model.PillarCodex
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class FocusViewModel @Inject constructor(
    application: Application,
    repository: ScheduleRepository,
    cathedralEntryRepository: com.obrien.core.data.CathedralEntryRepository,
    private val getActivePillar: GetActivePillarUseCase
) : BaseFocusViewModel(application, repository, cathedralEntryRepository) {

    private val _currentTime = MutableStateFlow(LocalTime.now())

    val activePillar: StateFlow<Pillar?> = getActivePillar(_currentTime).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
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

    val dynamicPlaceholder: StateFlow<String> = targetPillarId.map { pid ->
        val codexPillar = PillarCodex.getById(pid)
        codexPillar?.recordHint ?: "What will you forge in this session?"
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "What will you forge in this session?"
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
