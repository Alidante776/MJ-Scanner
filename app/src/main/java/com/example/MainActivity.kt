package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.database.AppDatabase
import com.example.data.repository.ScannerRepository
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.MainScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ScannerViewModel
import com.example.viewmodel.ScannerViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Full Edge-to-Edge System bars support
        enableEdgeToEdge()

        // Initialize Room Local Storage Engine
        val database = AppDatabase.getDatabase(this)
        val repository = ScannerRepository(database.scannerDao())

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    
                    // Create ScannerViewModel injecting repository
                    val scannerViewModel: ScannerViewModel = viewModel(
                        factory = ScannerViewModelFactory(repository, applicationContext)
                    )

                    NavHost(
                        navController = navController,
                        startDestination = "main"
                    ) {
                        composable("main") {
                            MainScreen(
                                viewModel = scannerViewModel,
                                onNavigateToResults = {
                                    navController.navigate("result")
                                },
                                onNavigateToAdmin = {
                                    navController.navigate("admin")
                                }
                            )
                        }

                        composable("result") {
                            ResultScreen(
                                viewModel = scannerViewModel,
                                onNavigateBack = {
                                    // Reset scanning state and pop back to main screen
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("admin") {
                            AdminScreen(
                                viewModel = scannerViewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
