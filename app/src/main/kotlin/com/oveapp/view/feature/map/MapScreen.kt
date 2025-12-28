package com.oveapp.view.feature.map

import com.oveapp.view.feature.map.components.InteractiveMapCanvas
import com.oveapp.view.feature.map.components.PathFindingDialog
import com.oveapp.view.feature.map.components.TraversalDialog
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import com.oveapp.view.components.AppScaffold
import com.oveapp.view.components.CommonTopBar
import com.oveapp.data.model.MapNode
import com.oveapp.data.model.MapEdge
import com.oveapp.view.feature.map.components.MapElementInfoDialog


@Composable
fun MapRoute(
    viewModel: MapViewModel,
    onBack: () -> Unit
) {
    AppScaffold(
        topBar = {
            CommonTopBar(
                modifier = Modifier.border(0.5.dp, Color.LightGray).heightIn(max = 96.dp),
                title = "地图",
                showBack = true,
                onBackClick = onBack
            )
        }
    ) { innerPadding ->
        ScrollableMapWithMarkers(
            viewModel = viewModel,
            padding = innerPadding
        )
    }
}

@Composable
fun ScrollableMapWithMarkers(
    viewModel: MapViewModel,
    padding: PaddingValues
) {
    val scrollState = rememberScrollState()

    // 从 ViewModel 获取数据
    val uiState by viewModel.uiState.collectAsState()

    val nodes: List<MapNode> = uiState.nodes
    val edges: List<MapEdge> = uiState.edges

    // 获取当前路径
    val currentPath = uiState.currentPath
    // 搜索弹窗显示状态
    var showSearchDialog by remember { mutableStateOf(false) }
    // 遍历弹窗显示状态
    var showTraversalDialog by remember { mutableStateOf(false) }
    // 新增：控制详情弹窗的状态
    var selectedElement by remember { mutableStateOf<Any?>(null) }
    Box(
        modifier = Modifier.fillMaxSize().padding(padding)
    ){
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(11f / 18.02f)    // 根据你的图片比例调
            ) {
                InteractiveMapCanvas(
                    modifier = Modifier.matchParentSize(),
                    nodes = nodes,
                    edges = edges,
                    // 传入有序路径，触发动画
                    currentPath = currentPath,
                    //传入点击回调
                    onElementClick = { element ->
                        selectedElement = element
                    }
                )
            }
        }

        // 按钮组
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
        ) {
            // 1. 清除按钮 (只有当路径存在时才显示)
            if (currentPath.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { viewModel.clearPath() },
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.errorContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "清除路径"
                    )
                }
            }
            // 2. 新增：遍历按钮 (PlayArrow 图标)
            FloatingActionButton(
                onClick = { showTraversalDialog = true }
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "开始遍历"
                )
            }

            // 3. 搜索按钮
            FloatingActionButton(
                onClick = { showSearchDialog = true }
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "搜索路径"
                )
            }
        }

        if (showSearchDialog) {
            PathFindingDialog(
                nodes = nodes,
                onDismiss = { showSearchDialog = false },
                onSearch = { start, end ->
                    // 调用 ViewModel 的算法
                    viewModel.findShortestPath(start, end)
                    showSearchDialog = false
                }
            )
        }

        if (showTraversalDialog) {
            TraversalDialog(
                nodes = nodes,
                onDismiss = { showTraversalDialog = false },
                onStartTraversal = { startNode, algorithm ->
                    // 连接 ViewModel 的遍历方法
                    viewModel.startTraversal(startNode, algorithm)
                    showTraversalDialog = false
                }
            )
        }

        // 新增：显示详情弹窗
        selectedElement?.let { element ->
            MapElementInfoDialog(
                element = element,
                onDismiss = { selectedElement = null }
            )
        }
    }
}


