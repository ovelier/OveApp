package com.oveapp.view.feature.play

data class PlayUiState(
    val isLoading: Boolean = false,
    val currentSong: String = "未在播放"
)

sealed interface PlayUiEvent {
    data object None : PlayUiEvent
    data class ShowToast(val message: String) : PlayUiEvent
}
