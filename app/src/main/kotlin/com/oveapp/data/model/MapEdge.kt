package com.oveapp.data.model

import java.util.UUID

data class MapEdge(
    val name: String,
    val id: String = UUID.randomUUID().toString(),
    val startNodeId: String,
    val endNodeId: String,
    val distance: Float = 0f // 新增字段，给个默认值方便兼容
)