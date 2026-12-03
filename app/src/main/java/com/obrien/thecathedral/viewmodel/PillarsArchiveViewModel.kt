package com.obrien.thecathedral.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.obrien.core.data.CathedralEntryRepository
import com.obrien.core.data.ScheduleRepository
import com.obrien.core.model.CathedralEntry
import com.obrien.core.model.EntryType
import com.obrien.core.model.WeeklyIntention
import com.obrien.thecathedral.model.PillarCodex
import com.obrien.thecathedral.model.PillarDefinition
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class PillarsArchiveUiState(
    val pillars: List<PillarDefinition> = PillarCodex.pillars,
    val weeklyIntention: WeeklyIntention = WeeklyIntention(),
    val entriesByPillar: Map<String, List<CathedralEntry>> = emptyMap(),
    val selectedPillarId: String? = null
) {
    val selectedPillar: PillarDefinition?
        get() = selectedPillarId?.let { PillarCodex.getById(it) }

    val selectedPillarVow: String?
        get() = selectedPillarId?.let { PillarCodex.getVowForPillar(it, weeklyIntention) }

    val selectedPillarEntries: List<CathedralEntry>
        get() {
            val pid = selectedPillarId?.lowercase() ?: return emptyList()
            val list = entriesByPillar[pid] ?: emptyList()
            return list.sortedWith(compareByDescending<CathedralEntry> { it.isPinned }.thenByDescending { it.createdAt })
        }
}

@HiltViewModel
class PillarsArchiveViewModel @Inject constructor(
    private val entryRepository: CathedralEntryRepository,
    private val scheduleRepository: ScheduleRepository
) : ViewModel() {

    private val _selectedPillarId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PillarsArchiveUiState> = combine(
        scheduleRepository.weeklyIntention,
        entryRepository.activeEntries,
        _selectedPillarId
    ) { intention, allEntries, selectedId ->
        val grouped = allEntries.groupBy { it.pillarId.lowercase() }
        PillarsArchiveUiState(
            weeklyIntention = intention,
            entriesByPillar = grouped,
            selectedPillarId = selectedId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PillarsArchiveUiState()
    )

    fun selectPillar(pillarId: String?) {
        _selectedPillarId.value = pillarId
    }

    fun clearSelection() {
        _selectedPillarId.value = null
    }

    fun addNote(pillarId: String, text: String, title: String? = null) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val entry = CathedralEntry(
                id = UUID.randomUUID().toString(),
                title = title?.ifBlank { null },
                body = text.trim(),
                type = EntryType.TASK,
                pillarId = pillarId.lowercase(),
                createdAt = System.currentTimeMillis()
            )
            entryRepository.upsertEntry(entry)
        }
    }

    fun updateNote(entry: CathedralEntry, newBody: String, newTitle: String?) {
        if (newBody.isBlank()) return
        viewModelScope.launch {
            val updated = entry.copy(
                body = newBody.trim(),
                title = newTitle?.ifBlank { null }
            )
            entryRepository.upsertEntry(updated)
        }
    }

    fun togglePin(entryId: String, currentPinned: Boolean) {
        viewModelScope.launch {
            entryRepository.setPinned(entryId, !currentPinned)
        }
    }

    fun archiveNote(entryId: String) {
        viewModelScope.launch {
            entryRepository.archiveEntry(entryId)
        }
    }

    fun deleteNote(entry: CathedralEntry) {
        viewModelScope.launch {
            entryRepository.deleteEntry(entry)
        }
    }
}
