package com.oveapp.view.feature.map.algorithms

import com.oveapp.data.model.MapEdge
import com.oveapp.data.model.MapNode
import javax.inject.Inject

class MapDFS @Inject constructor() {
    /**
     * 执行深度优先遍历
     * 返回一条连续的路径（包含回溯过程），漫步者可以沿着这条路径走完所有可达节点
     */
    fun execute(nodes: List<MapNode>, edges: List<MapEdge>, startNodeId: String): List<MapNode> {
        val nodeMap = nodes.associateBy { it.id }
        // 构建无向图邻接表
        val adj = mutableMapOf<String, MutableList<String>>()
        edges.forEach { edge ->
            adj.getOrPut(edge.startNodeId) { mutableListOf() }.add(edge.endNodeId)
            adj.getOrPut(edge.endNodeId) { mutableListOf() }.add(edge.startNodeId)
        }

        val visited = mutableSetOf<String>()
        val path = mutableListOf<MapNode>()

        fun dfs(currentId: String) {
            visited.add(currentId)
            val currentNode = nodeMap[currentId] ?: return
            path.add(currentNode)

            val neighbors = adj[currentId] ?: emptyList()
            for (neighborId in neighbors) {
                if (!visited.contains(neighborId)) {
                    dfs(neighborId)
                    // 核心：回溯时再次添加当前节点，形成连续路径
                    // 例如 A -> B -> (B无路可走) -> A
                    path.add(currentNode)
                }
            }
        }

        if (nodeMap.containsKey(startNodeId)) {
            dfs(startNodeId)
        }

        return path
    }
}