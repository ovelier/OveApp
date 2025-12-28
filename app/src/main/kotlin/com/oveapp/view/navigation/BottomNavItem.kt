package com.oveapp.view.navigation

import com.oveapp.R

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val iconRes: Int
) {
    object Play : BottomNavItem("play", "播放", R.drawable.ic_play_off )
    object Home : BottomNavItem("home", "首页", R.drawable.ic_home_off )
    object Profile : BottomNavItem("profile", "个人", R.drawable.ic_profile_off )
}
