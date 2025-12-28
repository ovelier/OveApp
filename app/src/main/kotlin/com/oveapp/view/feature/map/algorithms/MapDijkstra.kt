package com.oveapp.view.feature.map.algorithms


import com.oveapp.data.model.MapEdge
import com.oveapp.data.model.MapNode
import javax.inject.Inject

class MapDijkstra @Inject constructor(){
internal fun dijkstra(
        nodes: List<MapNode>,
        edges: List<MapEdge>,
        startId: String,
        endId: String
    ): List<MapNode> {
        // [Kotlin语法] associateBy: 将 List 转换为 Map<ID, Node>。
        // 目的：为了通过 ID 能以 O(1) 的复杂度快速获取 Node 对象。
        // { it.id } 意思是：取列表元素的 id 属性作为 Map 的 Key。
        val nodeMap = nodes.associateBy { it.id }

        // 1. 构建邻接表 (Adjacency List)
        // 结构：Map<出发点ID, List<三元组(目标ID, 边ID, 距离)>>
        val adjacency = mutableMapOf<String, MutableList<Triple<String, String, Float>>>()
        edges.forEach { edge ->
            // 直接使用数据库中存储的 distance
            val dist = edge.distance
            // 无向图，双向添加
            // 存入 start -> end 的边。
            adjacency.computeIfAbsent(edge.startNodeId) { mutableListOf() }.add(Triple(edge.endNodeId, edge.id, dist))
            // 存入 start -> end 的边。
            adjacency.computeIfAbsent(edge.endNodeId) { mutableListOf() }.add(Triple(edge.startNodeId, edge.id, dist))
        }

        // 2. 初始化数据结构
        // dist: 记录起点到各点的最短距离。
        // [Kotlin语法] withDefault: 当使用 getValue 取不到值时，返回 Float.MAX_VALUE (无穷大)
        val dist = mutableMapOf<String, Float>().withDefault { Float.MAX_VALUE }
        // prev: 前驱节点表。Map<当前节点ID, Pair<前一个节点ID, 经过的边ID>>
        // 用于算法结束后反向推导路径。
        val prev = mutableMapOf<String, Pair<String, String>>()
        // pq: 优先队列 (Min-Heap)。
        // 元素类型是 Pair<节点ID, 当前距离>。
        // [Kotlin语法] compareBy { it.second }: 告诉队列根据 Pair 的第二个值(距离)进行从小到大排序。
        val pq = java.util.PriorityQueue<Pair<String, Float>>(compareBy { it.second })//一个基于堆（Heap）结构实现的队列，贪心找距离最小

        // 初始化起点
        dist[startId] = 0f
        // [Kotlin语法] "startId to 0f" 是创建 Pair(startId, 0f) 的语法糖（中缀表达式）。
        pq.add(startId to 0f)


        // 3. 搜索
        while (pq.isNotEmpty()) {
            // 取出距离最小的点
            // [Kotlin语法] 解构声明 (Destructuring): 将 Pair 里的两个值直接赋值给 u (节点ID) 和 d (距离)
            val (u, d) = pq.poll()
            // 剪枝 (Lazy Deletion):
            // 如果从队列取出的距离 d 大于我们已经记录的最短距离 dist[u]，说明这是一个过期的脏数据，直接跳过。
            if (d > dist.getValue(u) && dist.containsKey(u)) continue
            // 找到终点
            if (u == endId) break

            // 遍历当前节点 u 的所有邻居
            // [Kotlin语法] adjacency[u]? : 安全调用。如果 u 没有邻居(返回null)，则不执行 forEach，避免空指针崩溃。
            // v: 邻居ID, edgeId: 边ID, weight: 边长 (这是从 Triple 解构出来的)
            adjacency[u]?.forEach { (v, edgeId, weight) ->
                val newDist = d + weight
                // 获取 v 目前已知的最短距离，如果没有记录过则是无穷大
                val currentDistV = dist.getOrDefault(v, Float.MAX_VALUE)
                // 松弛操作 (Relaxation): 发现更短路径
                if (newDist < currentDistV) {
                    dist[v] = newDist
                    prev[v] = u to edgeId// 记录前驱
                    pq.add(v to newDist)// 将 v 加入队列
                }
            }
        }

        // 3. 回溯路径并构建有序列表
        val path = mutableListOf<MapNode>()
        // 边界情况处理：如果搜不到终点的前驱记录，且起点不是终点，说明路不通。
        if (!prev.containsKey(endId) && startId != endId) {
            return emptyList()
        }
        // 从终点倒着往回找
        var curr: String? = endId
        while (curr != null) {
            // [Kotlin语法] nodeMap[curr]?.let { ... }:
            // 1. 从 nodeMap 查找 ID 为 curr 的节点对象。
            // 2. 如果找到了(不为null)，则执行 let 块代码，把节点加入 path 列表。
            nodeMap[curr]?.let { path.add(it) }
            if (curr == startId) break
            curr = prev[curr]?.first//前移
        }

        return path.reversed()//反转
    }
}