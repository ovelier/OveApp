package com.oveapp.view.feature.settings

// 定义 UI 状态
data class SettingsUiState(
    val isDarkMode: Boolean = false,
    val currentLanguage: String = "简体中文",
    val appVersion: String = "1.0.0"
)

// 定义 UI 事件（单次触发的操作）
sealed interface SettingsUiEvent {
    data object None : SettingsUiEvent
    data object NavigateBack : SettingsUiEvent
    data class ShowToast(val message: String) : SettingsUiEvent
}
