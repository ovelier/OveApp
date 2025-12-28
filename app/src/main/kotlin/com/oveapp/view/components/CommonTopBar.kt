package com.oveapp.view.components

import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.oveapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CommonTopBar(
    title: String?=null,
    modifier: Modifier = Modifier,
    showBack: Boolean = true,
    onBackClick: () -> Unit = {},
    navigationIcon:@Composable (() -> Unit)? = null,
    actions: @Composable ()-> Unit = {}
) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        title = {
            if (title != null) {
            Text(text = title)
            }
                },
        navigationIcon = {
            when {
                navigationIcon != null -> navigationIcon()
                showBack -> {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = "back"
                        )
                    }
                }
            }
        },
        actions = {
            actions()
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors()
    )
}