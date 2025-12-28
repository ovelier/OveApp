package com.oveapp.view.feature.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oveapp.data.model.MapUIState
import com.oveapp.data.repository.IMapRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.oveapp.data.model.MapNode
import com.oveapp.view.feature.map.algorithms.MapBFS
import com.oveapp.view.feature.map.algorithms.MapDFS
import com.oveapp.view.feature.map.algorithms.MapDijkstra
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val repository: IMapRepository,
    private val mapDijkstra: MapDijkstra,
    private val mapDFS: MapDFS,
    private val mapBFS: MapBFS
) : ViewModel() {
    private val _uiState = MutableStateFlow(MapUIState())
    val uiState: StateFlow<MapUIState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            try {
                val (nodes, edges) = repository.getMapData()
                _uiState.update {
                    it.copy(
                        nodes = nodes,
                        edges = edges,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    // 核心功能：寻找最短路径
    fun findShortestPath(startNode: MapNode, endNode: MapNode) {
        val nodes = uiState.value.nodes
        val edges = uiState.value.edges

        clearPath()

        // 运行 Dijkstra 算法
        val result = mapDijkstra.dijkstra(nodes, edges, startNode.id, endNode.id)

        // 更新状态，通知 UI 变色
        _uiState.update { currentState ->
            currentState.copy(
                currentPath = result // 更新为有序列表
            )
        }
    }

    fun startTraversal(startNode: MapNode, algorithm: String) {
        val nodes = uiState.value.nodes
        val edges = uiState.value.edges

        // 1. 先清除旧路径
        clearPath()

        // 2. 根据选择的算法计算路径
        val resultPath = if (algorithm.contains("DFS")) {
            mapDFS.execute(nodes, edges, startNode.id)
        } else {
            mapBFS.execute(nodes, edges, startNode.id)
        }

        // 3. 更新 UI，触发漫步者动画
        _uiState.update { it.copy(currentPath = resultPath) }
    }

    // 新增：清除路径的方法
    fun clearPath() {
        _uiState.update { it.copy(currentPath = emptyList()) }
    }
}