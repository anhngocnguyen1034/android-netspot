package com.anhnn.android_netspot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.anhnn.android_netspot.ui.navigation.Screen
import com.anhnn.android_netspot.ui.screens.DashboardScreen
import com.anhnn.android_netspot.ui.theme.AndroidnetspotTheme
import com.anhnn.android_netspot.ui.viewmodel.NetworkViewModel
import com.anhnn.android_netspot.ui.viewmodel.NetworkViewModelFactory

class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidnetspotTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NetworkMonitorApp()
                }
            }
        }
    }
}
@Composable
fun NetworkMonitorApp() {
    // 1. Khởi tạo NavController - Bộ não điều hướng của Compose
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {

        composable(route = Screen.Dashboard.route) {

            val context = LocalContext.current
            val viewModel: NetworkViewModel = viewModel(
                factory = NetworkViewModelFactory(context.applicationContext)
            )
            DashboardScreen(viewModel = viewModel)
        }

    }
}