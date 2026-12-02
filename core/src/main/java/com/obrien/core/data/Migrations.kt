package com.obrien.core.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Room database migrations.
 *
 * IMPORTANT: If you are starting fresh or don't have users on older versions,
 * you can set database version to 1 and remove these migrations.
 * Otherwise, implement the actual schema changes that occurred between versions.
 */

private fun ensureJournalEntriesSchema(db: SupportSQLiteDatabase) {
    db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS `journal_entries_new` (
            `date` TEXT NOT NULL,
            `morningCompleted` INTEGER NOT NULL DEFAULT 0,
            `schoolCompleted` INTEGER NOT NULL DEFAULT 0,
            `resetCompleted` INTEGER NOT NULL DEFAULT 0,
            `studyCompleted` INTEGER NOT NULL DEFAULT 0,
            `bodyCompleted` INTEGER NOT NULL DEFAULT 0,
            `eveningCompleted` INTEGER NOT NULL DEFAULT 0,
            `mindEffort` INTEGER NOT NULL DEFAULT 0,
            `bodyEffort` INTEGER NOT NULL DEFAULT 0,
            `characterEffort` INTEGER NOT NULL DEFAULT 0,
            `wentWell` TEXT NOT NULL DEFAULT '',
            `hardPart` TEXT NOT NULL DEFAULT '',
            `gratitude` TEXT NOT NULL DEFAULT '',
            `timestamp` INTEGER NOT NULL DEFAULT 0,
            PRIMARY KEY(`date`)
        )
        """.trimIndent()
    )

    try {
        val cursor = db.query("PRAGMA table_info(journal_entries)")
        val columns = mutableSetOf<String>()
        while (cursor.moveToNext()) {
            val nameIndex = cursor.getColumnIndex("name")
            if (nameIndex != -1) {
                columns.add(cursor.getString(nameIndex))
            }
        }
        cursor.close()

        if (columns.contains("date")) {
            if (columns.contains("timestamp")) {
                db.execSQL(
                    """
                    INSERT INTO `journal_entries_new` (`date`, `timestamp`)
                    SELECT `date`, `timestamp` FROM `journal_entries`
                    """.trimIndent()
                )
            } else {
                db.execSQL(
                    """
                    INSERT INTO `journal_entries_new` (`date`)
                    SELECT `date` FROM `journal_entries`
                    """.trimIndent()
                )
            }
        }
    } catch (_: Exception) {
        // Ignore if journal_entries did not exist yet
    }

    db.execSQL("DROP TABLE IF EXISTS `journal_entries` ")
    db.execSQL("ALTER TABLE `journal_entries_new` RENAME TO `journal_entries` ")
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        ensureJournalEntriesSchema(db)
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        ensureJournalEntriesSchema(db)
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `homework_entries` (
                `id` TEXT NOT NULL,
                `date` TEXT NOT NULL,
                `subject` TEXT NOT NULL,
                `description` TEXT NOT NULL DEFAULT '',
                `whatILearned` TEXT NOT NULL DEFAULT '',
                `isCompleted` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `cathedral_entries` (
                `id` TEXT NOT NULL,
                `title` TEXT,
                `body` TEXT NOT NULL DEFAULT '',
                `type` TEXT NOT NULL DEFAULT 'JOURNAL',
                `pillarId` TEXT NOT NULL DEFAULT '',
                `scheduledTime` TEXT,
                `durationMinutes` INTEGER,
                `checklistItems` TEXT NOT NULL DEFAULT '[]',
                `isPinned` INTEGER NOT NULL DEFAULT 0,
                `isArchived` INTEGER NOT NULL DEFAULT 0,
                `cardTint` TEXT NOT NULL DEFAULT 'OBSIDIAN',
                `createdAt` INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
    }
}
