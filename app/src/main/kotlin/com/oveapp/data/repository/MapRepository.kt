package com.oveapp.data.repository

import com.oveapp.data.local.dao.MapDao
import com.oveapp.data.local.entity.toEntity
import com.oveapp.data.model.MapEdge
import com.oveapp.data.model.MapNode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.sqrt

class MapRepository @Inject constructor(private val mapDao: MapDao): IMapRepository {
    override suspend fun getMapData(): Pair<List<MapNode>, List<MapEdge>> = withContext(Dispatchers.IO) {
        // 1. 【关键步骤】先清空旧数据
        mapDao.deleteAllEdges()
        mapDao.deleteAllNodes()

        initData()
        // 2. 从数据库读取并转换为 Domain Model
        val nodes = mapDao.getAllNodes().map { it.toDomain() }
        val edges = mapDao.getAllEdges().map { it.toDomain() }

        return@withContext Pair(nodes, edges)
    }

    // 初始化种子数据
    private suspend fun initData() {
        val initialNodes = listOf(
            MapNode("n1", "南门", 0.584f, 0.85f),
            MapNode("n2", "教一", 0.584f, 0.794f),
            MapNode("n3", "教二", 0.584f, 0.756f),
            MapNode("n4", "教三", 0.584f, 0.719f),
            MapNode("n5", "教四", 0.584f, 0.678f),
            MapNode("n6", "南一食堂", 0.714f, 0.723f),
            MapNode("n7", "南二食堂", 0.680f, 0.570f),
            MapNode("n8", "南三食堂", 0.7519f, 0.3162f),
            MapNode("n9", "东门", 0.9f, 0.358f),
            MapNode("n10", "邮局", 0.867f, 0.365f),
            MapNode("n11", "新体育馆", 0.49f, 0.316f),
            MapNode("n12", "北门", 0.30f, 0.22f),
            MapNode("n14", "图书馆", 0.584f, 0.57f),
            MapNode("n15", "南操场", 0.731f, 0.458f),
            MapNode("n16", "青春剧场&老体育馆", 0.552f, 0.298f),
            MapNode("n17", "医务室&大学生事务中心", 0.671f, 0.346f),
            MapNode("n18", "大学生活动中心", 0.638f, 0.319f),



            MapNode("nc1", "鼎新大道十字路口", 0.584f, 0.594f),
            MapNode("nc2", "青剧转盘", 0.605f, 0.282f),
            MapNode("nc3", "战邮广场", 0.723f, 0.412f),
            MapNode("nc4", "南二&图书馆&兰苑十字路口", 0.682f, 0.594f),
            MapNode("nc5", "南二&图书馆&菊苑十字路口", 0.692f, 0.54f),
            MapNode("nc6", "青春广场", 0.584f, 0.53f),
            MapNode("nc7", "许愿树路口", 0.41f, 0.594f),
            MapNode("nc8", "西门路口", 0.39f, 0.565f),
            MapNode("nc9", "电光学科A楼西南路口", 0.352f, 0.521f),
            MapNode("nc10", "电光学科B楼&计算机学科楼西路口", 0.3f, 0.465f),
            MapNode("nc11", "中兴报告厅", 0.313f, 0.409f),
            MapNode("nc12", "计算机学科楼&材料学科楼北路口", 0.358f, 0.364f),
            MapNode("nc13", "鼎丰路转盘", 0.422f, 0.337f),
            MapNode("nc14", "青教3期东路口", 0.34f, 0.257f),


            MapNode("nd1", "梅苑", 0.685f, 0.678f),
            MapNode("nd2", "兰苑", 0.684f, 0.625f)
        )
        // 辅助函数：根据节点 ID 查找坐标并计算距离
        fun createEdge(name: String, id: String, startId: String, endId: String): MapEdge {
            val startNode = initialNodes.find { it.id == startId }
            val endNode = initialNodes.find { it.id == endId }

            val dist = if (startNode != null && endNode != null) {
                sqrt((startNode.x - endNode.x).let { it * it } + (startNode.y - endNode.y).let { it * it })
            } else {
                1.0f // 默认距离，防止崩溃
            }

            return MapEdge(name, id, startId, endId, dist)
        }

        val initialEdges = listOf(
            createEdge("鼎新大道", "ed1","n1", "n2"),
            createEdge("鼎新大道", "ed2","n2", "n3"),
            createEdge("鼎新大道", "ed3","n3", "n4"),
            createEdge("鼎新大道", "ed4","n4", "n5"),
            createEdge("鼎新大道", "ed5","n5", "nc1"),
            createEdge("鼎新大道", "ed6","nc1", "n14"),
            createEdge("鼎新大道", "ed7","n14", "nc6"),

            createEdge("主干道", "em1","n6", "nd1"),
            createEdge("主干道", "em2","nd1", "nd2"),
            createEdge("主干道", "em3","nd2", "nc4"),
            createEdge("主干道", "em4","nc4", "n7"),
            createEdge("主干道", "em5","n7", "nc5"),
            createEdge("主干道", "em6","nc5", "n15"),
            createEdge("主干道", "em7","n15", "nc3"),
            createEdge("主干道", "em10","nc3", "n17"),
            createEdge("主干道", "em11","n17", "n18"),
            createEdge("主干道", "em12","n18", "nc2"),

            createEdge("学鼎路", "ex1","nc3", "n10"),
            createEdge("学鼎路", "ex2","n10", "n9"),

            createEdge("鼎峰路", "ef1","nc13", "nc14"),
            createEdge("鼎峰路", "ef2","nc14", "n12"),

            createEdge("小路", "ep1","n3", "n6"),
            createEdge("小路", "ep2","nc6", "nc5"),
            createEdge("小路", "ep3","n17", "n8"),

            createEdge("鼎山西路", "ew1","nc7", "nc8"),
            createEdge("鼎山西路", "ew2","nc8", "nc9"),
            createEdge("鼎山西路", "ew3","nc9", "nc10"),
            createEdge("鼎山西路", "ew4","nc10", "nc11"),
            createEdge("鼎山西路", "ew5","nc11", "nc12"),
            createEdge("鼎山西路", "ew6","nc12", "nc13"),

            createEdge("鼎山南路", "es1","nc1", "nc4"),
            createEdge("鼎山南路", "es2","nc1", "nc7"),

            createEdge("鼎山北路", "en1","nc2", "n16"),
            createEdge("鼎山北路", "en2","n16", "n11"),
            createEdge("鼎山北路", "en3","n11", "nc13")
        )

        mapDao.insertNodes(initialNodes.map { it.toEntity() })
        mapDao.insertEdges(initialEdges.map { it.toEntity() })
    }
}