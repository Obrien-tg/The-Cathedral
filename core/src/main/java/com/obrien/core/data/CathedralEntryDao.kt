package com.obrien.core.data

import androidx.room.*
import com.obrien.core.model.CathedralEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface CathedralEntryDao {

    @Query("SELECT * FROM cathedral_entries WHERE isArchived = 0 ORDER BY isPinned DESC, createdAt DESC")
    fun getActiveEntries(): Flow<List<CathedralEntry>>

    @Query("SELECT * FROM cathedral_entries WHERE isPinned = 1 AND isArchived = 0 ORDER BY createdAt DESC")
    fun getPinnedEntries(): Flow<List<CathedralEntry>>

    @Query("SELECT * FROM cathedral_entries WHERE pillarId = :pillarId AND isArchived = 0 ORDER BY createdAt DESC")
    fun getEntriesByPillar(pillarId: String): Flow<List<CathedralEntry>>

    @Query("SELECT * FROM cathedral_entries WHERE id = :id LIMIT 1")
    fun getEntryById(id: String): Flow<CathedralEntry?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: CathedralEntry)

    @Update
    suspend fun updateEntry(entry: CathedralEntry)

    @Delete
    suspend fun deleteEntry(entry: CathedralEntry)

    @Query("UPDATE cathedral_entries SET isArchived = 1 WHERE id = :id")
    suspend fun archiveEntry(id: String)

    @Query("UPDATE cathedral_entries SET isPinned = :isPinned WHERE id = :id")
    suspend fun setPinned(id: String, isPinned: Boolean)
}
