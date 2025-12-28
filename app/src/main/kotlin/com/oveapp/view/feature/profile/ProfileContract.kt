package com.oveapp.view.feature.profile

data class ProfileUiState(
    val isLoading: Boolean = false,
    val username: String = "未登录",
    val description: String = "个人中心占位页"
)

sealed interface ProfileUiEvent {
    data object None : ProfileUiEvent
    data class ShowToast(val message: String) : ProfileUiEvent
}
