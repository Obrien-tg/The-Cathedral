package com.obrien.core.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.obrien.core.model.JournalEntry
import com.obrien.core.model.WeeklyReview
import com.obrien.core.model.HomeworkEntry
import com.obrien.core.model.CathedralEntry

@Database(
    entities = [JournalEntry::class, WeeklyReview::class, HomeworkEntry::class, CathedralEntry::class],
    version = 4,
    exportSchema = true
)
abstract class JournalDatabase : RoomDatabase() {
    abstract fun journalDao(): JournalDao
    abstract fun homeworkDao(): HomeworkDao
    abstract fun cathedralEntryDao(): CathedralEntryDao
}
