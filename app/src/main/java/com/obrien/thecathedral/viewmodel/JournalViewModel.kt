package com.obrien.thecathedral.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.obrien.core.data.CathedralEntryRepository
import com.obrien.core.data.ScheduleRepository
import com.obrien.core.model.CathedralEntry
import com.obrien.core.model.JournalEntry
import com.obrien.core.model.WeeklyIntention
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class JournalUiState(
    val journalEntries: List<JournalEntry> = emptyList(),
    val cathedralEntries: List<CathedralEntry> = emptyList(),
    val pinnedEntries: List<CathedralEntry> = emptyList(),
    val weeklyIntention: WeeklyIntention? = null
)

@HiltViewModel
class JournalViewModel @Inject constructor(
    private val scheduleRepository: ScheduleRepository,
    private val cathedralEntryRepository: CathedralEntryRepository
) : ViewModel() {

    val uiState: StateFlow<JournalUiState> = combine(
        scheduleRepository.journalEntries,
        scheduleRepository.weeklyIntention,
        cathedralEntryRepository.activeEntries,
        cathedralEntryRepository.pinnedEntries
    ) { entries, intention, active, pinned ->
        JournalUiState(
            journalEntries = entries,
            cathedralEntries = active,
            pinnedEntries = pinned,
            weeklyIntention = intention
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = JournalUiState()
    )

    fun saveJournalEntry(entry: JournalEntry) {
        viewModelScope.launch {
            scheduleRepository.saveJournalEntry(entry)
        }
    }

    fun upsertCathedralEntry(entry: CathedralEntry) {
        viewModelScope.launch {
            cathedralEntryRepository.upsertEntry(entry)
        }
    }

    fun archiveEntry(id: String) {
        viewModelScope.launch {
            cathedralEntryRepository.archiveEntry(id)
        }
    }

    fun setPinned(id: String, isPinned: Boolean) {
        viewModelScope.launch {
            cathedralEntryRepository.setPinned(id, isPinned)
        }
    }
}
