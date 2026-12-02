package com.obrien.core.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

enum class GraphNodeType {
    FORMATION_ANCHOR, // The 17 core progression nodes
    PILLAR_CORE,      // The 6 Sacred Pillars
    BOOK_SOURCE,      // A book or text being read/completed
    BOOK_LESSON,      // Highlighted takeaway or quote from a book
    PILLAR_MILESTONE  // Completed high-value task or sealed weekly vow
}

enum class EdgeType {
    PILLAR_BELONGING,
    BOOK_LESSON_OF,
    WIKI_LINK
}

@Serializable
@Entity(tableName = "mind_map_nodes")
@TypeConverters(MindMapNodeConverters::class)
data class MindMapNode(
    @PrimaryKey
    val id: String,
    val label: String,
    val detailText: String? = null,
    val type: GraphNodeType = GraphNodeType.FORMATION_ANCHOR,
    val pillarId: String = "",
    val masterScore: Float = 0f, // 0.0f -> 1.0f
    val wikiTags: List<String> = emptyList(),
    val posX: Float = 0f,
    val posY: Float = 0f,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "mind_map_edges", primaryKeys = ["sourceId", "targetId"])
data class MindMapEdge(
    val sourceId: String,
    val targetId: String,
    val edgeType: EdgeType = EdgeType.WIKI_LINK,
    val strength: Float = 1f
)

class MindMapNodeConverters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = Json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> = try {
        Json.decodeFromString(value)
    } catch (_: Exception) {
        emptyList()
    }

    @TypeConverter
    fun fromNodeType(value: GraphNodeType): String = value.name

    @TypeConverter
    fun toNodeType(value: String): GraphNodeType = try {
        GraphNodeType.valueOf(value)
    } catch (_: Exception) {
        GraphNodeType.FORMATION_ANCHOR
    }

    @TypeConverter
    fun fromEdgeType(value: EdgeType): String = value.name

    @TypeConverter
    fun toEdgeType(value: String): EdgeType = try {
        EdgeType.valueOf(value)
    } catch (_: Exception) {
        EdgeType.WIKI_LINK
    }
}
