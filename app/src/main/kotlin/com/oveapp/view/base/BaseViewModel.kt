package com.oveapp.view.base

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

abstract class BaseViewModel<State, Event> : ViewModel() {

    protected val _uiState: MutableStateFlow<State> by lazy { MutableStateFlow(initialState()) }
    val uiState: StateFlow<State> get() = _uiState

    protected val _uiEvent: MutableSharedFlow<Event> = MutableSharedFlow()
    val uiEvent: SharedFlow<Event> get() = _uiEvent

    protected abstract fun initialState(): State
}