package com.example.managermaster.ui.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.managermaster.ui.theme.ColorPinkAccent

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        Screen.Records,
        Screen.Services,
        Screen.Profile
    )

    NavigationBar(
        containerColor = Color(0xFF1A1A1A)
    ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        items.forEach { screen ->
            val isSelected = currentRoute == screen.route

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(id = screen.iconId),
                        contentDescription = screen.title,
                        tint = if (isSelected) screen.selectedIconColor else screen.unselectedIconColor
                    )
                },
                label = {
                    Text(text = screen.title)
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = screen.indicatorColor,
                    selectedTextColor = screen.unselectedIconColor,
                    unselectedTextColor = screen.unselectedIconColor,
                    selectedIconColor = screen.selectedIconColor,
                    unselectedIconColor = screen.unselectedIconColor
                )
            )
        }
    }
}