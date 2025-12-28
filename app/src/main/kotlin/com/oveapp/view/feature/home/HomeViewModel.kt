package com.oveapp.view.feature.home

import androidx.lifecycle.viewModelScope
import com.oveapp.view.base.BaseViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HomeViewModel : BaseViewModel<HomeUiState, HomeUiEvent>() {

    override fun initialState(): HomeUiState = HomeUiState()

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            delay(1000)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                username = "Ove",
                items = listOf("Item1", "Item2", "Item3")
            )
        }
    }

    fun onItemClick() {
        viewModelScope.launch {
            _uiEvent.emit(HomeUiEvent.NavigateToDetail)
        }
    }
}