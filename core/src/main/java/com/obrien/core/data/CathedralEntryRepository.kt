package com.obrien.core.data

import com.obrien.core.model.CathedralEntry
import com.obrien.core.model.EdgeType
import com.obrien.core.model.GraphNodeType
import com.obrien.core.model.MindMapEdge
import com.obrien.core.model.MindMapNode
import com.obrien.core.util.SmartInputParser
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CathedralEntryRepository @Inject constructor(
    private val dao: CathedralEntryDao,
    private val mindMapDao: MindMapDao
) {
    val activeEntries: Flow<List<CathedralEntry>> = dao.getActiveEntries()
    val pinnedEntries: Flow<List<CathedralEntry>> = dao.getPinnedEntries()

    fun getEntriesByPillar(pillarId: String): Flow<List<CathedralEntry>> =
        dao.getEntriesByPillar(pillarId)

    suspend fun upsertEntry(entry: CathedralEntry) {
        dao.insertEntry(entry)

        val parseResult = SmartInputParser.parse(entry.body)
        val nodeType = when (entry.type) {
            com.obrien.core.model.EntryType.VOW -> GraphNodeType.PILLAR_MILESTONE
            com.obrien.core.model.EntryType.TASK -> GraphNodeType.PILLAR_MILESTONE
            else -> GraphNodeType.BOOK_LESSON
        }

        val mindMapNode = MindMapNode(
            id = entry.id,
            label = entry.title ?: entry.body.take(30),
            detailText = entry.body,
            type = nodeType,
            pillarId = entry.pillarId,
            masterScore = 1f,
            wikiTags = parseResult.wikiLinks
        )
        mindMapDao.upsertNode(mindMapNode)

        if (entry.pillarId.isNotBlank()) {
            val edge = MindMapEdge(
                sourceId = entry.pillarId,
                targetId = entry.id,
                edgeType = EdgeType.PILLAR_BELONGING,
                strength = 1f
            )
            mindMapDao.upsertEdge(edge)
        }

        parseResult.wikiLinks.forEach { wiki ->
            val wikiNodeId = "wiki_$wiki"
            mindMapDao.upsertNode(
                MindMapNode(
                    id = wikiNodeId,
                    label = wiki,
                    type = GraphNodeType.FORMATION_ANCHOR,
                    masterScore = 0.8f
                )
            )
            mindMapDao.upsertEdge(
                MindMapEdge(
                    sourceId = entry.id,
                    targetId = wikiNodeId,
                    edgeType = EdgeType.WIKI_LINK
                )
            )
        }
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
