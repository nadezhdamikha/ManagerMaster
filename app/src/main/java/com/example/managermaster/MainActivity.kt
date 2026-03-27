package com.example.managermaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.managermaster.data.DatabaseViewModel
import com.example.managermaster.data.DatabaseViewModelFactory
import com.example.managermaster.data.repository.ManagerRepositoryImpl
import com.example.managermaster.ui.theme.ManagerMasterTheme
import kotlinx.coroutines.Dispatchers
import com.example.managermaster.ui.navigation.BottomNavigationBar
import com.example.managermaster.ui.navigation.NavigationGraph
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = ManagerRepositoryImpl(applicationContext, Dispatchers.IO)
        val factory = DatabaseViewModelFactory(repository)

        setContent {
            ManagerMasterTheme {
                val navController = rememberNavController()
                val dbViewModel: DatabaseViewModel = viewModel(factory = factory)

                Scaffold(
                    bottomBar = {
                        BottomNavigationBar(navController)
                    }
                ) { innerPadding ->
                    NavigationGraph(
                        navController = navController,
                        viewModel = dbViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
