package com.obrien.core.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class EntryType {
    TASK,
    JOURNAL,
    VOW
}

enum class MonasticTint(val hexColor: String) {
    OBSIDIAN("121215"),
    DEEP_BRONZE("1A1610"),
    MIDNIGHT_SLATE("11141A"),
    WARM_UMBER("181311")
}

@Serializable
data class ChecklistItem(
    val id: String,
    val text: String,
    val isCompleted: Boolean = false
)

@Serializable
@Entity(tableName = "cathedral_entries")
@TypeConverters(CathedralEntryConverters::class)
data class CathedralEntry(
    @PrimaryKey
    val id: String,
    val title: String? = null,
    val body: String = "",
    val type: EntryType = EntryType.JOURNAL,
    val pillarId: String = "",
    val scheduledTime: String? = null, // HH:mm
    val durationMinutes: Int? = null,
    val checklistItems: List<ChecklistItem> = emptyList(),
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val cardTint: MonasticTint = MonasticTint.OBSIDIAN,
    val createdAt: Long = System.currentTimeMillis()
)

class CathedralEntryConverters {
    @TypeConverter
    fun fromChecklistList(value: List<ChecklistItem>): String = Json.encodeToString(value)

    @TypeConverter
    fun toChecklistList(value: String): List<ChecklistItem> = try {
        Json.decodeFromString(value)
    } catch (_: Exception) {
        emptyList()
    }

    @TypeConverter
    fun fromEntryType(value: EntryType): String = value.name

    @TypeConverter
    fun toEntryType(value: String): EntryType = try {
        EntryType.valueOf(value)
    } catch (_: Exception) {
        EntryType.JOURNAL
    }

    @TypeConverter
    fun fromMonasticTint(value: MonasticTint): String = value.name

    @TypeConverter
    fun toMonasticTint(value: String): MonasticTint = try {
        MonasticTint.valueOf(value)
    } catch (_: Exception) {
        MonasticTint.OBSIDIAN
    }
}
