package com.obrien.thecathedral.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.obrien.core.data.CathedralEntryRepository
import com.obrien.core.data.ScheduleRepository
import com.obrien.core.model.CathedralEntry
import com.obrien.core.model.EntryType
import com.obrien.core.model.WeeklyIntention
import com.obrien.core.model.WeeklyReview
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class PhilosophyUiState(
    val activeSourceIndex: Int = 0,
    val activeSourcePage: Int = 0,
    val weeklyIntention: WeeklyIntention = WeeklyIntention(),
    val sanctuaryEntries: List<CathedralEntry> = emptyList()
)

@HiltViewModel
class PhilosophyViewModel @Inject constructor(
    private val scheduleRepository: ScheduleRepository,
    private val entryRepository: CathedralEntryRepository
) : ViewModel() {

    val uiState: StateFlow<PhilosophyUiState> = combine(
        scheduleRepository.activeSourceIndex,
        scheduleRepository.activeSourcePage,
        scheduleRepository.weeklyIntention,
        entryRepository.activeEntries
    ) { index, page, intention, entries ->
        val sanctuaryFiltered = entries
            .filter { it.pillarId.equals("sanctuary", ignoreCase = true) || it.pillarId.equals("archive", ignoreCase = true) }
            .sortedWith(compareByDescending<CathedralEntry> { it.isPinned }.thenByDescending { it.createdAt })

        PhilosophyUiState(
            activeSourceIndex = index,
            activeSourcePage = page,
            weeklyIntention = intention,
            sanctuaryEntries = sanctuaryFiltered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PhilosophyUiState()
    )

    fun setActiveSource(index: Int) {
        viewModelScope.launch {
            scheduleRepository.setActiveSource(index)
        }
    }

    fun setActiveSourcePage(page: Int) {
        viewModelScope.launch {
            scheduleRepository.setActiveSourcePage(page)
        }
    }

    fun inscribePassage(text: String, pillarId: String = "sanctuary", title: String? = null) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val entry = CathedralEntry(
                id = UUID.randomUUID().toString(),
                title = title?.ifBlank { null },
                body = text.trim(),
                type = EntryType.JOURNAL,
                pillarId = pillarId.lowercase(),
                createdAt = System.currentTimeMillis()
            )
            entryRepository.upsertEntry(entry)
        }
    }

    fun updateEntry(entry: CathedralEntry, newBody: String, newTitle: String?) {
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

    fun archiveEntry(entryId: String) {
        viewModelScope.launch {
            entryRepository.archiveEntry(entryId)
        }
    }

    fun deleteEntry(entry: CathedralEntry) {
        viewModelScope.launch {
            entryRepository.deleteEntry(entry)
        }
    }

    fun saveWeeklyReview(review: WeeklyReview) {
        viewModelScope.launch {
            scheduleRepository.saveWeeklyReview(review)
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
            scheduleRepository.saveWeeklyIntention(updated)
            if (diff > 0) {
                val recordText = "${currentIntention.historiaBook} · +$diff pages (${newRead}/${currentIntention.historiaWeeklyPageTarget} weekly) · p. $targetPage"
                entryRepository.upsertEntry(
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
            scheduleRepository.saveWeeklyIntention(updated)
            if (diff > 0) {
                val recordText = "${currentIntention.historiaBook} · +$diff pages (${newRead}/${currentIntention.historiaWeeklyPageTarget} weekly) · p. $targetPage"
                entryRepository.upsertEntry(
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
            entryRepository.upsertEntry(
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
