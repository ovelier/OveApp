package com.oveapp.data.model

data class MapUIState(
    val nodes: List<MapNode> = emptyList(),
    val edges: List<MapEdge> = emptyList(),
    val isLoading: Boolean = true,
    val currentPath: List<MapNode> = emptyList()
)