
package com.oveapp.view

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.oveapp.view.components.AppScaffold
import com.oveapp.view.feature.home.HomeRoute
import com.oveapp.view.feature.home.HomeViewModel
import com.oveapp.view.feature.map.MapRoute
import com.oveapp.view.feature.map.MapViewModel
import com.oveapp.view.feature.play.PlayRoute
import com.oveapp.view.feature.play.PlayViewModel
import com.oveapp.view.feature.profile.ProfileRoute
import com.oveapp.view.feature.profile.ProfileViewModel
import com.oveapp.view.navigation.BottomNavItem

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Play,
        BottomNavItem.Profile
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = items.any { it.route == currentRoute }

    AppScaffold(
        bottomBar = {
            if(showBottomBar) {
                NavigationBar {
                    items.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    painter = painterResource(id = item.iconRes),
                                    contentDescription = item.label,
                                    tint = if (selected) Color(0xFF2196F3) else Color.Black
                                )
                            },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF2196F3),
                                selectedTextColor = Color(0xFF2196F3),
                                unselectedIconColor = Color.Black,
                                unselectedTextColor = Color.Black
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route
        ) {
            //在 NavHost 里，composable(route) { ... } 用来注册一个可组合页面作为路由目的地。
            composable(BottomNavItem.Home.route) {
                val vm: HomeViewModel = viewModel ()
                HomeRoute(
                    viewModel = viewModel(),
                    onNavigateToDetail = { navController.navigate("detail") },
                    onNavigateToMap = { navController.navigate("map") }
                )
            }
        composable("map") {
            val mapViewModel: MapViewModel = hiltViewModel()
            MapRoute(
                viewModel = mapViewModel, // 需要修改 MapRoute 签名来接收它
                onBack = { navController.popBackStack() }
            )
        }
            composable(BottomNavItem.Play.route) {
                val vm: PlayViewModel = viewModel()
                PlayRoute(viewModel = vm)
            }
            composable(BottomNavItem.Profile.route) {
                val vm: ProfileViewModel = viewModel()
                ProfileRoute(viewModel = vm)
            }
        }
    }
}
