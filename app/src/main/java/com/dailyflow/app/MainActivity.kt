package com.dailyflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dailyflow.app.data.AppDatabase
import com.dailyflow.app.data.AppRepository
import com.dailyflow.app.ui.components.BottomNavBar
import com.dailyflow.app.ui.components.Screen
import com.dailyflow.app.ui.screens.DashboardScreen
import com.dailyflow.app.ui.screens.HabitsScreen
import com.dailyflow.app.ui.screens.TasksScreen
import com.dailyflow.app.ui.screens.JournalScreen
import com.dailyflow.app.ui.theme.DailyFlowTheme
import com.dailyflow.app.viewmodel.MainViewModel
import com.dailyflow.app.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Local Storage
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = AppRepository(database)
        val viewModelFactory = MainViewModelFactory(repository)

        setContent {
            DailyFlowTheme {
                val viewModel: MainViewModel = viewModel(factory = viewModelFactory)
                val navController = rememberNavController()

                Scaffold(
                    bottomBar = { BottomNavBar(navController = navController) }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Dashboard.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Dashboard.route) {
                            DashboardScreen(viewModel = viewModel)
                        }
                        composable(Screen.Habits.route) {
                            HabitsScreen(viewModel = viewModel)
                        }
                        composable(Screen.Tasks.route) {
                            TasksScreen(viewModel = viewModel)
                        }
                        composable(Screen.Journal.route) {
                            JournalScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}
