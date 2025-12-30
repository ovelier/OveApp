package com.oveapp.view.feature.settings

import androidx.lifecycle.viewModelScope
import com.oveapp.view.base.BaseViewModel
import kotlinx.coroutines.launch

class SettingsViewModel : BaseViewModel<SettingsUiState, SettingsUiEvent>() {

    override fun initialState(): SettingsUiState = SettingsUiState()

    fun onBackClick() {
        viewModelScope.launch {
            _uiEvent.emit(SettingsUiEvent.NavigateBack)
        }
    }

    fun onDarkModeClick() {
        // TODO: 后续在这里实现黑白模式切换逻辑
        viewModelScope.launch {
            _uiEvent.emit(SettingsUiEvent.ShowToast("切换黑白模式功能开发中..."))
        }
    }

    fun onLanguageClick() {
        // TODO: 后续在这里实现语言切换逻辑
        viewModelScope.launch {
            _uiEvent.emit(SettingsUiEvent.ShowToast("语言切换功能开发中..."))
        }
    }

    fun onAboutClick() {
        viewModelScope.launch {
            _uiEvent.emit(SettingsUiEvent.ShowToast("OveApp v1.0.0"))
        }
    }
}
