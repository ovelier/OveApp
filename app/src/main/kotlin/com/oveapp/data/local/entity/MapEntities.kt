package com.oveapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.oveapp.data.model.MapEdge
import com.oveapp.data.model.MapNode

@Entity(tableName = "nodes")
data class MapNodeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val x: Float,
    val y: Float
) {
    // 转换函数：Entity -> Domain Model
    fun toDomain() = MapNode(id, name, x, y)
}

@Entity(tableName = "edges")
data class MapEdgeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val startNodeId: String,
    val endNodeId: String,
    val distance: Float
) {
    // 转换函数：Entity -> Domain Model
    fun toDomain() = MapEdge(name,id, startNodeId, endNodeId, distance )
}

// 扩展函数：Domain -> Entity (用于预填充数据)
fun MapNode.toEntity() = MapNodeEntity(id, name, x, y)
fun MapEdge.toEntity() = MapEdgeEntity(name = name, id = id,startNodeId = startNodeId, endNodeId = endNodeId,distance = distance)
