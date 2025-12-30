package com.oveapp.view.feature.profile

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.oveapp.R
import com.oveapp.view.base.BaseScreen
import com.oveapp.view.components.AppScaffold
import com.oveapp.view.components.CommonTopBar

@Composable
fun ProfileRoute(
    viewModel: ProfileViewModel,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current

    BaseScreen(
        stateFlow = viewModel.uiState,
        eventFlow = viewModel.uiEvent,
        onEvent = { event ->
            when (event) {
                is ProfileUiEvent.ShowToast ->
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                ProfileUiEvent.None -> Unit
            }
        }
    ) { state ->
        ProfileScreen(
            state = state,
            onEditClick = { viewModel.onEditProfileClick() } ,
            onSettingsClick = onNavigateToSettings // 2. 传递回调给 UI
        )
    }
}

@Composable
private fun ProfileScreen(
    state: ProfileUiState,
    onEditClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    AppScaffold(
        topBar = { CommonTopBar(
            title = null,
            showBack = false,
            actions = {
                IconButton(onClick = onSettingsClick) {
                    Icon(painter = painterResource(id = R.drawable.ic_settings),
                        contentDescription = "settings"
                        )
                }
            }
            ) }
    ) { innerPadding ->
        ProfileContent(
            padding = innerPadding,
            state = state,
            onEditClick = onEditClick
        )
    }
}

@Composable
private fun ProfileContent(
    padding: PaddingValues,
    state: ProfileUiState,
    onEditClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        if (state.isLoading) {
            CircularProgressIndicator()
        }

        Text(text = "用户名: ${state.username}")
        Text(text = state.description)

        Button(onClick = onEditClick) {
            Text(text = "编辑资料")
        }
    }
}

