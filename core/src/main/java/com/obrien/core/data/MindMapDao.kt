package com.obrien.core.data

import androidx.room.*
import com.obrien.core.model.MindMapEdge
import com.obrien.core.model.MindMapNode
import kotlinx.coroutines.flow.Flow

@Dao
interface MindMapDao {

    @Query("SELECT * FROM mind_map_nodes")
    fun getAllNodes(): Flow<List<MindMapNode>>

    @Query("SELECT * FROM mind_map_edges")
    fun getAllEdges(): Flow<List<MindMapEdge>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNode(node: MindMapNode)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEdge(edge: MindMapEdge)

    @Query("UPDATE mind_map_nodes SET masterScore = :score WHERE id = :nodeId")
    suspend fun updateMasterScore(nodeId: String, score: Float)

    @Delete
    suspend fun deleteNode(node: MindMapNode)
}
