package com.example.managermaster.ui.navigation

import androidx.compose.ui.graphics.Color
import com.example.managermaster.R

sealed class Screen(
    val route: String,
    val title: String,
    val iconId: Int = 0,
    val selectedIconColor: Color = Color(0xFF560A5D),  // темно-фиолетовый при выборе
    val unselectedIconColor: Color = Color(0xFFECDFE0), // светлый когда не выбран
    val indicatorColor: Color = Color(0xFFFFA9FE) // розовый кружок
) {
    object Records : Screen("records", "Мои записи", R.drawable.ic_records)
    object Services : Screen("services", "Услуги", R.drawable.ic_services)
    object Profile : Screen("profile", "Профиль", R.drawable.ic_profile)
    object AddRecord : Screen("add_record", "Новая запись")

    object AddService : Screen("add_service", "Новая услуга")
}

