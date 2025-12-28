package com.oveapp.view.feature.map.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.oveapp.R
import com.oveapp.data.model.MapEdge
import com.oveapp.data.model.MapNode
import kotlin.collections.forEach
import kotlin.math.hypot

@Composable
internal fun InteractiveMapCanvas(
    modifier: Modifier = Modifier,
    nodes: List<MapNode>,
    edges: List<MapEdge>,
    // 接收有序路径，如果为空则不显示动画
    currentPath: List<MapNode> = emptyList(),
    onElementClick: (Any) -> Unit = {}
) {
    val mapPainter = painterResource(id = R.drawable.map_model)

    //状态管理
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    // 用于存储点击的临时坐标点
    var tempPoint by remember { mutableStateOf<Offset?>(null) }

    // 动画状态：进度 0.0 -> 1.0
    val animationProgress = remember { Animatable(0f) }

    // 当路径改变时，重置并启动动画
    LaunchedEffect(currentPath) {
        if (currentPath.isNotEmpty()) {
            animationProgress.snapTo(0f)
            // 动画时长根据路径节点数量动态调整，节点越多时间越长，最少 2秒
            val duration = (currentPath.size * 500).coerceAtLeast(2000)
            animationProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = duration, easing = LinearEasing)
            )
        } else {
            animationProgress.snapTo(0f)
        }
    }

    Box(
        modifier = modifier
            //外部容器捕获手势
            //新增：处理双击复位手势
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        scale = 1f
                        offset = Offset.Zero
                    },
                    onTap = { tapOffset ->
                        // ✅ 修复后的坐标计算逻辑
                        val width = size.width
                        val height = size.height
                        val centerX = width / 2f
                        val centerY = height / 2f

                        // 核心公式：(点击点 - 偏移 - 中心) / 缩放 + 中心
                        val localX = (tapOffset.x - offset.x - centerX) / scale + centerX
                        val localY = (tapOffset.y - offset.y - centerY) / scale + centerY

                        // 只有在地图范围内点击才有效
                        if (localX in 0f..width.toFloat() && localY in 0f..height.toFloat()) {
                            tempPoint = Offset(localX, localY)

                            // 在控制台打印归一化坐标 (0.0 ~ 1.0)，方便复制到代码中创建新节点
                            println("Map Click: x=${localX / width}, y=${localY / height}")
                        }

                        //碰撞检测：检查是否点击到节点或边
                        // 设定点击容差（像素），随缩放反向调整，保证手感一致
                        val touchRadius = 30f / scale

                        var clickedElement: Any? = null

                        // A. 优先检测节点 (点与点的距离)
                        for (node in nodes) {
                            val nodeX = node.x * width
                            val nodeY = node.y * height
                            val dist = hypot(localX - nodeX, localY - nodeY)

                            // 节点的绘制半径约为 12f/scale，我们给大一点的点击范围
                            if (dist <= touchRadius) {
                                clickedElement = node
                                break // 找到一个就停止
                            }
                        }

                        // B. 如果没点到节点，检测边 (点到线段的距离)
                        if (clickedElement == null) {
                            val nodeMap = nodes.associateBy { it.id }
                            for (edge in edges) {
                                val n1 = nodeMap[edge.startNodeId]
                                val n2 = nodeMap[edge.endNodeId]
                                if (n1 != null && n2 != null) {
                                    val p1x = n1.x * width
                                    val p1y = n1.y * height
                                    val p2x = n2.x * width
                                    val p2y = n2.y * height

                                    val dist =
                                        pointToSegmentDist(localX, localY, p1x, p1y, p2x, p2y)

                                    // 边的绘制宽度是 6f/scale，给宽一点的点击范围
                                    if (dist <= touchRadius) {
                                        clickedElement = edge
                                        break
                                    }
                                }
                            }
                        }

                        // 触发回调
                        if (clickedElement != null) {
                            onElementClick(clickedElement)
                        }
                    }
                )
            }
            // 处理平移和缩放手势
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.5f, 3f)
                    offset += pan
                }
            }
    ) {
        // 3. 内部容器：应用统一的变换
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offset.x
                    translationY = offset.y
                }
        ) {
            // 底层图片
            Image(
                painter = mapPainter,
                contentDescription = "校园地图",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds, //Fit留白；FillBounds填满
                alpha = 0.5f
            )

            // 叠加标点 + 连线
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {

                val width = size.width
                val height = size.height

                // 将 nodes 以 id 为 key 方便查找
                val nodeMap = nodes.associateBy { it.id }

                //画边（如果两个端点都存在）
                edges.forEach { edge ->
                    val n1 = nodeMap[edge.startNodeId]
                    val n2 = nodeMap[edge.endNodeId]
                    if (n1 != null && n2 != null) {
                        val p1 = Offset(n1.x * width, n1.y * height)
                        val p2 = Offset(n2.x * width, n2.y * height)
                        drawLine(
                            color = Color.Blue,
                            start = p1,
                            end = p2,
                            strokeWidth = 6f / scale
                        )
                    }
                }
                // 画节点与名字
                nodes.forEach { node ->
                    val center = Offset(node.x * width, node.y * height)
                    drawCircle(
                        color = Color.Yellow,
                        radius = 12f / scale,
                        center = center
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 5f / scale,
                        center = center
                    )

                    // 绘制文字（使用 nativeCanvas）
                    drawIntoCanvas { canvas ->
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.BLACK
                            isAntiAlias = true
                            textSize = 14f / scale
                        }
                        // 名字放在点的右侧偏移
                        val x = center.x + (14f / scale)
                        val y = center.y - (6f / scale)
                        drawContext.canvas.nativeCanvas.drawText(node.name, x, y, paint)
                    }
                }

                //2. 绘制动画层 (如果路径存在)
                if (currentPath.isNotEmpty()) {
                    if(currentPath.size == 1){
                        val node = currentPath[0]
                        val center = Offset(node.x * width, node.y * height)
                        drawCircle(color = Color.Red, radius = 12f / scale, center = center)
                        drawCircle(color = Color.White, radius = 5f / scale, center = center)
                    }
                    if(currentPath.size >= 2){
                        val progress = animationProgress.value
                        // 计算总路径长度 (归一化坐标系下的欧几里得距离)
                        val segmentLengths = mutableListOf<Float>()
                        var totalLength = 0f
                        for (i in 0 until currentPath.size - 1) {
                            val p1 = currentPath[i]
                            val p2 = currentPath[i + 1]
                            // 注意：这里计算的是归一化距离，如果宽高比差异极大可能需要修正，但通常够用
                            val dist = hypot(p2.x - p1.x, p2.y - p1.y)
                            segmentLengths.add(dist)
                            totalLength += dist
                        }

                        // 当前应该走的距离
                        var currentDist = totalLength * progress
                        var walkerPos: Offset? = null

                        // 遍历路径段进行绘制
                        for (i in 0 until currentPath.size - 1) {
                            val nodeStart = currentPath[i]
                            val nodeEnd = currentPath[i + 1]
                            val segLen = segmentLengths[i]

                            val pStart = Offset(nodeStart.x * width, nodeStart.y * height)
                            val pEnd = Offset(nodeEnd.x * width, nodeEnd.y * height)

                            // 绘制已经完全经过的起点节点（变红）
                            drawCircle(color = Color.Red, radius = 12f / scale, center = pStart)
                            drawCircle(color = Color.White, radius = 5f / scale, center = pStart)

                            if (currentDist >= segLen) {
                                // 1. 这段路已经完全走完：画全红线
                                drawLine(
                                    color = Color.Red,
                                    start = pStart,
                                    end = pEnd,
                                    strokeWidth = 10f / scale
                                )
                                currentDist -= segLen

                                // 如果是最后一段且走完了，把终点也画红
                                if (i == currentPath.size - 2) {
                                    drawCircle(
                                        color = Color.Red,
                                        radius = 12f / scale,
                                        center = pEnd
                                    )
                                    drawCircle(
                                        color = Color.White,
                                        radius = 5f / scale,
                                        center = pEnd
                                    )
                                    walkerPos = pEnd // 漫步者停在终点
                                }
                            } else {
                                // 2. 正在走这段路：画部分红线 + 漫步者
                                val fraction = currentDist / segLen
                                val currentX = pStart.x + (pEnd.x - pStart.x) * fraction
                                val currentY = pStart.y + (pEnd.y - pStart.y) * fraction
                                val currentPos = Offset(currentX, currentY)

                                drawLine(
                                    color = Color.Red,
                                    start = pStart,
                                    end = currentPos,
                                    strokeWidth = 10f / scale
                                )

                                walkerPos = currentPos
                                break // 既然找到了当前位置，后面的路还没走，直接跳出
                            }
                        }

                        // 3. 绘制漫步者
                        walkerPos?.let { pos ->
                            drawCircle(color = Color.Red, radius = 12f / scale, center = pos)
                            drawCircle(color = Color.White, radius = 5f / scale, center = pos)
                        }
                    }
                }
                // 4. 绘制点击的临时坐标点 (红靶心 + 坐标文字)
                tempPoint?.let { point ->
                    // 绘制靶心红圈
                    drawCircle(
                        color = Color.Red,
                        radius = 15f / scale,
                        center = point,
                        style = Stroke(width = 4f / scale)
                    )
                    // 绘制中心实心点
                    drawCircle(
                        color = Color.Red,
                        radius = 4f / scale,
                        center = point
                    )

                    // 绘制坐标文字
                    drawIntoCanvas { canvas ->
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.RED
                            textSize = 30f / scale
                            isAntiAlias = true
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                        }
                        // 格式化为归一化坐标 (0.xxxx, 0.xxxx)
                        val normX = String.format("%.4f", point.x / width)
                        val normY = String.format("%.4f", point.y / height)
                        val text = "($normX, $normY)"

                        canvas.nativeCanvas.drawText(
                            text,
                            point.x + 20f / scale,
                            point.y - 20f / scale,
                            paint
                        )
                    }
                }
            }
        }
    }
}
// 辅助函数：计算点 (px, py) 到线段 (x1, y1)-(x2, y2) 的最短距离
private fun pointToSegmentDist(px: Float, py: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float {
    val dx = x2 - x1
    val dy = y2 - y1
    if (dx == 0f && dy == 0f) return hypot(px - x1, py - y1)

    // 投影参数 t
    val t = ((px - x1) * dx + (py - y1) * dy) / (dx * dx + dy * dy)

    // 限制 t 在 [0, 1] 之间，确保点在线段上，而不是直线的延长线上
    val tClamped = t.coerceIn(0f, 1f)

    val closestX = x1 + tClamped * dx
    val closestY = y1 + tClamped * dy

    return hypot(px - closestX, py - closestY)
}