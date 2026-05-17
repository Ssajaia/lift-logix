package com.liftlogix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.liftlogix.ui.calendar.CalendarScreen
import com.liftlogix.ui.calories.CalorieScreen
import com.liftlogix.ui.home.HomeScreen
import com.liftlogix.ui.navigation.Screen
import com.liftlogix.ui.navigation.bottomNavItems
import com.liftlogix.ui.pr.PRScreen
import com.liftlogix.ui.statistics.StatisticsScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            bottomNavItems.forEach { item ->
                                NavigationBarItem(
                                    selected = currentRoute == item.screen.route,
                                    onClick = {
                                        navController.navigate(item.screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Home.route) {
                            HomeScreen(
                                onNavigateToPR = { navController.navigate(Screen.PR.route) },
                                onNavigateToCalories = { navController.navigate(Screen.Calories.route) }
                            )
                        }
                        composable(Screen.PR.route) { PRScreen() }
                        composable(Screen.Calories.route) { CalorieScreen() }
                        composable(Screen.Calendar.route) { CalendarScreen() }
                        composable(Screen.Statistics.route) { StatisticsScreen() }
                    }
                }
            }
        }
    }
}