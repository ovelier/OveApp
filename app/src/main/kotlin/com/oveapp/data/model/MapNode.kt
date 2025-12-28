package com.oveapp.data.model

data class MapNode(
    val id: String,
    val name: String,
    val x: Float, // 0.0f - 1.0f 的相对坐标
    val y: Float
)