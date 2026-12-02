package com.obrien.core.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.obrien.core.model.JournalEntry
import com.obrien.core.model.WeeklyReview
import com.obrien.core.model.HomeworkEntry
import com.obrien.core.model.CathedralEntry
import com.obrien.core.model.MindMapNode
import com.obrien.core.model.MindMapEdge

@Database(
    entities = [JournalEntry::class, WeeklyReview::class, HomeworkEntry::class, CathedralEntry::class, MindMapNode::class, MindMapEdge::class],
    version = 5,
    exportSchema = true
)
abstract class JournalDatabase : RoomDatabase() {
    abstract fun journalDao(): JournalDao
    abstract fun homeworkDao(): HomeworkDao
    abstract fun cathedralEntryDao(): CathedralEntryDao
    abstract fun mindMapDao(): MindMapDao
}
