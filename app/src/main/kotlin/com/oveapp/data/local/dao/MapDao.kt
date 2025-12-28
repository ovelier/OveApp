package com.oveapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.oveapp.data.local.entity.MapEdgeEntity
import com.oveapp.data.local.entity.MapNodeEntity

@Dao
interface MapDao {
    @Query("SELECT * FROM nodes")
    suspend fun getAllNodes(): List<MapNodeEntity>

    @Query("SELECT * FROM edges")
    suspend fun getAllEdges(): List<MapEdgeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNodes(nodes: List<MapNodeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEdges(edges: List<MapEdgeEntity>)

    // --- 新增：清空表的方法 ---
    @Query("DELETE FROM nodes")
    suspend fun deleteAllNodes()

    @Query("DELETE FROM edges")
    suspend fun deleteAllEdges()

    // 检查是否为空，用于判断是否需要初始化数据
    @Query("SELECT COUNT(*) FROM nodes")
    suspend fun getNodeCount(): Int
}