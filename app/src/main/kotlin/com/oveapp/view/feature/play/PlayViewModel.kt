package com.oveapp.view.feature.play

import androidx.lifecycle.viewModelScope
import com.oveapp.view.base.BaseViewModel
import kotlinx.coroutines.launch

class PlayViewModel : BaseViewModel<PlayUiState, PlayUiEvent>() {

    override fun initialState(): PlayUiState = PlayUiState()

    fun onPlayClick() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                currentSong = "正在播放示例歌曲"
            )
            _uiEvent.emit(PlayUiEvent.ShowToast("开始播放"))
        }
    }
}
