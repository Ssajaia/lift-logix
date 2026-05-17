package com.liftlogix.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Home       : Screen("home")
    object PR         : Screen("pr")
    object Calories   : Screen("calories")
    object Calendar   : Screen("calendar")
    object Statistics : Screen("statistics")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home,       "Home",   Icons.Filled.Home),
    BottomNavItem(Screen.PR,         "PR",     Icons.Filled.FitnessCenter),
    BottomNavItem(Screen.Calories,   "Calories", Icons.Filled.LocalFireDepartment),
    BottomNavItem(Screen.Calendar,   "Calendar", Icons.Filled.CalendarMonth),
    BottomNavItem(Screen.Statistics, "Stats",  Icons.Filled.BarChart)
)
