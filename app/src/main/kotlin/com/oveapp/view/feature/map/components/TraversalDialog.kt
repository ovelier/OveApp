package com.oveapp.view.feature.map.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.oveapp.data.model.MapNode

@Composable
internal fun TraversalDialog(
    nodes: List<MapNode>,
    onDismiss: () -> Unit,
    // 回调：返回选中的起点和算法名称
    onStartTraversal: (MapNode, String) -> Unit
) {
    // 默认选中第一个节点
    var startNode by remember { mutableStateOf(nodes.firstOrNull()) }

    // 算法列表
    val algorithms = listOf("DFS (深度优先)", "BFS (广度优先)")
    var selectedAlgorithm by remember { mutableStateOf(algorithms.first()) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "全图遍历演示",
                    style = MaterialTheme.typography.titleLarge
                )

                // 1. 起点选择器
                MapDropdown (
                    label = "起点",
                    items = nodes,
                    selectedItem = startNode,
                    itemLabel = { it.name },
                    onItemSelected = { startNode = it }
                )

                // 2. 算法选择器
                MapDropdown (
                    label = "算法",
                    items = algorithms,
                    selectedItem = selectedAlgorithm,
                    itemLabel = { it },
                    onItemSelected = { selectedAlgorithm = it }
                )

                // 3. 开始按钮
                Button(
                    onClick = {
                        if (startNode != null) {
                            onStartTraversal(startNode!!, selectedAlgorithm)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("开始遍历")
                }
            }
        }
    }
}
