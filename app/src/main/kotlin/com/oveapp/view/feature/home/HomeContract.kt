package com.oveapp.view.feature.home

data class HomeUiState(
    val isLoading: Boolean = false,
    val username: String = "",
    val items: List<String> = emptyList()
)

sealed interface HomeUiEvent {
    data class ShowToast(val message: String) : HomeUiEvent
    data object NavigateToDetail : HomeUiEvent
}