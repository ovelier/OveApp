package com.oveapp.view.feature.home

import com.oveapp.R
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.oveapp.view.base.BaseScreen
import com.oveapp.view.components.AppScaffold
import com.oveapp.view.components.CommonTopBar

@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    onNavigateToDetail: () -> Unit,
    onNavigateToMap: () -> Unit     // 新增
) {
    // ...原有 BaseScreen 逻辑

    BaseScreen(
        stateFlow = viewModel.uiState,
        eventFlow = viewModel.uiEvent,
        onEvent = { /* 省略 */ }
    ) { state ->
        HomeScreen(
            state = state,
            onItemClick = { viewModel.onItemClick() },
            onNavigateToMap = onNavigateToMap    // 传递
        )
    }
}

@Composable
private fun HomeScreen(
    state: HomeUiState,
    onItemClick: (String) -> Unit,
    onNavigateToMap: () -> Unit
) {
    AppScaffold(
        topBar = { CommonTopBar(title = "首页", showBack = false) }
    ) { innerPadding ->
        HomeContent(
            padding = innerPadding,
            state = state,
            onItemClick = onItemClick,
            onNavigateToMap = onNavigateToMap
        )
    }
}

@Composable
private fun HomeContent(
    padding: PaddingValues,
    state: HomeUiState,
    onItemClick: (String) -> Unit,
    onNavigateToMap: () -> Unit,   // 新增参数：跳转到地图页面
) {
    // 1. 添加滚动状态
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(scrollState) // 2. 启用垂直滚动
    ) {
        // 顶部留一点空隙
        Spacer(modifier = Modifier.height(16.dp))

        // 3. 使用新的横条按钮
        HomeMenuButton(
            text = "学校地图",
            icon = R.drawable.ic_map, // 使用系统自带地图图标
            onClick = onNavigateToMap
        )
        HomeMenuButton(
            text = "功能一",
            onClick = { onItemClick("功能一") }
        )
    }
}

@Composable
private fun HomeMenuButton(
    text: String? = null,
    icon: Int? = null,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp) // 按钮之间的外部间距
            .clickable { onClick() },
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant // 使用稍微区分的背景色
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp) // 卡片内部间距
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 左侧图标
            if(icon != null) {
                Icon(
                    painter = painterResource(id = icon),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            // 空一格 (16dp)
            if (icon != null && text != null) {
                Spacer(modifier = Modifier.width(16.dp))
            }

            // 文字内容
            if (text != null) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}