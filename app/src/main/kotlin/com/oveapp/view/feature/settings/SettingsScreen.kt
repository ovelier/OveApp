package com.oveapp.view.feature.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oveapp.view.base.BaseScreen
import com.oveapp.view.components.AppScaffold
import com.oveapp.view.components.CommonTopBar

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    BaseScreen(
        stateFlow = viewModel.uiState,
        eventFlow = viewModel.uiEvent,
        onEvent = { event ->
            when (event) {
                is SettingsUiEvent.NavigateBack -> onBack()
                is SettingsUiEvent.ShowToast ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                SettingsUiEvent.None -> Unit
            }
        }
    ) { state ->
        SettingsScreen(
            state = state,
            onBackClick = { viewModel.onBackClick() },
            onDarkModeClick = { viewModel.onDarkModeClick() },
            onLanguageClick = { viewModel.onLanguageClick() },
            onAboutClick = { viewModel.onAboutClick() }
        )
    }
}

@Composable
private fun SettingsScreen(
    state: SettingsUiState,
    onBackClick: () -> Unit,
    onDarkModeClick: () -> Unit,
    onLanguageClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    AppScaffold(
        topBar = {
            CommonTopBar(
                title = "设置",
                showBack = true,
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        SettingsContent(
            padding = innerPadding,
            state = state,
            onDarkModeClick = onDarkModeClick,
            onLanguageClick = onLanguageClick,
            onAboutClick = onAboutClick
        )
    }
}

@Composable
private fun SettingsContent(
    padding: PaddingValues,
    state: SettingsUiState,
    onDarkModeClick: () -> Unit,
    onLanguageClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.surface) // 确保背景色
    ) {
        // 分组标题：常规
        SettingsGroupTitle("常规")

        // 1. 黑白模式 (使用 Switch 样式)
        SettingsItem(
            icon = Icons.Default.Settings, // 暂时用 Settings 图标，可换成 DarkMode 图标
            title = "深色模式",
            subtitle = "调整应用外观",
            onClick = onDarkModeClick,
            trailing = {
                Switch(
                    checked = state.isDarkMode,
                    onCheckedChange = { onDarkModeClick() }
                )
            }
        )

        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)

        // 2. 语言设置 (使用箭头样式)
        SettingsItem(
            icon = Icons.Default.Translate,
            title = "语言",
            subtitle = state.currentLanguage,
            onClick = onLanguageClick
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 分组标题：关于
        SettingsGroupTitle("关于")

        // 3. 版本信息
        SettingsItem(
            icon = Icons.Default.Info,
            title = "版本信息",
            subtitle = "当前版本 ${state.appVersion}",
            onClick = onAboutClick,
            showArrow = false // 版本号通常不需要箭头
        )
    }
}

/**
 * 通用设置列表项组件
 */
@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    showArrow: Boolean = true,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 左侧图标
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        // 中间文字
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 右侧内容 (优先显示传入的 trailing 组件，否则显示箭头)
        if (trailing != null) {
            trailing()
        } else if (showArrow) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}

@Composable
fun SettingsGroupTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
    )
}
