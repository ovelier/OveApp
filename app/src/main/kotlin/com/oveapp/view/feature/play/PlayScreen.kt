package com.oveapp.view.feature.play

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.oveapp.view.base.BaseScreen
import com.oveapp.view.components.AppScaffold
import com.oveapp.view.components.CommonTopBar

@Composable
fun PlayRoute(
    viewModel: PlayViewModel
) {
    val context = LocalContext.current

    BaseScreen(
        stateFlow = viewModel.uiState,
        eventFlow = viewModel.uiEvent,
        onEvent = { event ->
            when (event) {
                is PlayUiEvent.ShowToast ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                PlayUiEvent.None -> Unit
            }
        }
    ) { state ->
        PlayScreen(
            state = state,
            onPlayClick = { viewModel.onPlayClick() }
        )
    }
}

@Composable
private fun PlayScreen(
    state: PlayUiState,
    onPlayClick: () -> Unit
) {
    AppScaffold(
        topBar = { CommonTopBar(title = "播放", showBack = false) }
    ) { innerPadding ->
        PlayContent(
            padding = innerPadding,
            state = state,
            onPlayClick = onPlayClick
        )
    }
}

@Composable
private fun PlayContent(
    padding: PaddingValues,
    state: PlayUiState,
    onPlayClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        if (state.isLoading) {
            CircularProgressIndicator()
        }

        Text(text = state.currentSong)

        Button(onClick = onPlayClick) {
            Text(text = "播放示例")
        }
    }
}