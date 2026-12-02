package com.obrien.core.data

import com.obrien.core.model.CathedralEntry
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CathedralEntryRepository @Inject constructor(
    private val dao: CathedralEntryDao
) {
    val activeEntries: Flow<List<CathedralEntry>> = dao.getActiveEntries()
    val pinnedEntries: Flow<List<CathedralEntry>> = dao.getPinnedEntries()

    fun getEntriesByPillar(pillarId: String): Flow<List<CathedralEntry>> =
        dao.getEntriesByPillar(pillarId)

    suspend fun upsertEntry(entry: CathedralEntry) {
        dao.insertEntry(entry)
    }

    suspend fun archiveEntry(id: String) {
        dao.archiveEntry(id)
    }

    suspend fun setPinned(id: String, isPinned: Boolean) {
        dao.setPinned(id, isPinned)
    }

    suspend fun deleteEntry(entry: CathedralEntry) {
        dao.deleteEntry(entry)
    }
}
