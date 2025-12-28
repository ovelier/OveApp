package com.oveapp.view.feature.map.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.oveapp.data.model.MapEdge
import com.oveapp.data.model.MapNode

@Composable
fun MapElementInfoDialog(
    element: Any,
    onDismiss: () -> Unit
) {
    val (title, details) = when (element) {
        is MapNode -> {
            "节点详情" to """
                名称: ${element.name}
                坐标 X: ${element.x}
                坐标 Y: ${element.y}
            """.trimIndent()
        }
        is MapEdge -> {
            "路径详情" to """
                名称: ${element.name}
                距离: ${String.format("%.2f", element.distance)}
                起点ID: ${element.startNodeId}
                终点ID: ${element.endNodeId}
            """.trimIndent()
        }
        else -> "未知元素" to ""
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = { Text(text = details) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("关闭")
            }
        }
    )
}
