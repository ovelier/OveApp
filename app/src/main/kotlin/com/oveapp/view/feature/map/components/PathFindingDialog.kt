package com.oveapp.view.feature.map.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
internal fun PathFindingDialog(
    nodes: List<MapNode>,
    onDismiss: () -> Unit,
    onSearch: (MapNode, MapNode) -> Unit
) {
    // 默认选中前两个节点，防止为空
    var startNode by remember { mutableStateOf(nodes.firstOrNull()) }
    var endNode by remember { mutableStateOf(nodes.getOrNull(1) ?: nodes.firstOrNull()) }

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
                    text = "路径规划",
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge
                )

                // 起点选择器
                MapDropdown(
                    label = "起点",
                    items = nodes,               // 修正参数名
                    selectedItem = startNode,    // 修正参数名
                    itemLabel = { it.name },
                    onItemSelected = { startNode = it }
                )

                // 终点选择器
                MapDropdown(
                    label = "终点",
                    items = nodes,               // 修正参数名
                    selectedItem = endNode,    // 修正参数名
                    itemLabel = { it.name },
                    onItemSelected = { endNode = it }
                )

                // 搜索按钮
                Button(
                    onClick = {
                        if (startNode != null && endNode != null) {
                            onSearch(startNode!!, endNode!!)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("搜索")
                }
            }
        }
    }
}