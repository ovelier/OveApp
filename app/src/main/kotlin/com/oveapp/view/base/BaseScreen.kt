package com.oveapp.view.base

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import kotlinx.coroutines.flow.SharedFlow

interface UiScreen<State, Event> {
    @Composable
    fun Render()
}

/**
 * 通用的 Screen 模板：
 * - 收集 State
 * - 收集一次性 Event
 * - 调用子 Composable 渲染 UI
 */
@Composable
fun <State, Event> BaseScreen(
    stateFlow: kotlinx.coroutines.flow.StateFlow<State>,
    eventFlow: SharedFlow<Event>,
    onEvent: (Event) -> Unit,
    content: @Composable (State) -> Unit
) {
    val state by stateFlow.collectAsState()

    LaunchedEffect(eventFlow) {
        eventFlow.collect { event ->
            onEvent(event)
        }
    }

    content(state)
}
