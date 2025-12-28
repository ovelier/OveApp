package com.oveapp.view.feature.map.algorithms

import com.oveapp.data.model.MapEdge
import com.oveapp.data.model.MapNode
import java.util.ArrayDeque
import javax.inject.Inject

class MapBFS @Inject constructor() {
    /**
     * 执行广度优先遍历
     * 为了保持路径连续，漫步者需要在 BFS 生成的生成树上移动
     */
    fun execute(nodes: List<MapNode>, edges: List<MapEdge>, startNodeId: String): List<MapNode> {
        val nodeMap = nodes.associateBy { it.id }
        // 构建无向图邻接表
        val adj = mutableMapOf<String, MutableList<String>>()
        edges.forEach { edge ->
            // [Kotlin语法] getOrPut:
            // 如果 Map 中没有这个 key，就执行后面的 lambda { mutableListOf() } 放入 Map 并返回该 List。
            // 然后直接对返回的 List 调用 .add()
            adj.getOrPut(edge.startNodeId) { mutableListOf() }.add(edge.endNodeId)
            adj.getOrPut(edge.endNodeId) { mutableListOf() }.add(edge.startNodeId)
        }

        val visited = mutableSetOf<String>()
        val queue = ArrayDeque<String>()//双端队列
        val path = mutableListOf<MapNode>()//输出路径

        // [关键数据结构] 父节点映射表: Map<子ID, 父ID>
        // BFS 的过程本质上是生成了一棵生成树，我们需要记录谁发现了谁，以便后续 calculate LCA
        val parentMap = mutableMapOf<String, String>()

        // 安全检查：如果起点ID不存在，直接返回空列表
        // [Kotlin语法] ?: 是 Elvis 操作符，左边为 null 时执行右边
        val startNode = nodeMap[startNodeId] ?: return emptyList()

        queue.add(startNodeId)
        visited.add(startNodeId)

        // 漫步者当前所在位置
        var currentWalkerId = startNodeId
        path.add(startNode)

        while (!queue.isEmpty()) {
            val targetId = queue.poll() // 取出下一个要访问的节点

            // --- 核心逻辑：移动漫步者 ---
            // 目标点 targetId 可能在隔壁分支，无法直接跳过去。
            // 需要计算从 currentWalkerId -> targetId 的实际行走路径。
            if (targetId != currentWalkerId) {
                val transferPath = findPathInTree(currentWalkerId, targetId, parentMap, nodeMap)
                // 排除第一个点（因为已经在 currentWalkerId 了），避免重复
                path.addAll(transferPath.drop(1))
                currentWalkerId = targetId
            }

            // 2. 探索邻居
            val neighbors = adj[targetId] ?: emptyList()
            for (neighborId in neighbors) {
                if (!visited.contains(neighborId)) {
                    visited.add(neighborId)
                    parentMap[neighborId] = targetId // 记录父子关系
                    queue.add(neighborId)
                }
            }
        }

        return path
    }

    // 在树结构中寻找两个节点之间的路径 (LCA 算法简化版)
    private fun findPathInTree(
        fromId: String,
        toId: String,
        parents: Map<String, String>,
        nodeMap: Map<String, MapNode>
    ): List<MapNode> {
        // 获取从根到节点的路径链
        val pathFromRoot = getPathToRoot(fromId, parents).reversed() // [Root, ..., From]
        val pathToRoot = getPathToRoot(toId, parents).reversed()     // [Root, ..., To]

        // 找到最近公共祖先 (LCA)
        var i = 0
        while (i < pathFromRoot.size && i < pathToRoot.size && pathFromRoot[i] == pathToRoot[i]) {
            i++
        }
        // LCA 的索引是 i-1

        val resultIds = mutableListOf<String>()
        // 1. 从 From 走到 LCA (倒序)
        for (j in pathFromRoot.size - 1 downTo i - 1) {
            resultIds.add(pathFromRoot[j])
        }
        // 2. 从 LCA 的下一个节点走到 To
        for (j in i until pathToRoot.size) {
            resultIds.add(pathToRoot[j])
        }

        return resultIds.mapNotNull { nodeMap[it] }
    }

    private fun getPathToRoot(nodeId: String, parents: Map<String, String>): List<String> {
        val path = mutableListOf<String>()
        var curr: String? = nodeId
        while (curr != null) {
            path.add(curr)
            curr = parents[curr]
        }
        return path
    }
}
