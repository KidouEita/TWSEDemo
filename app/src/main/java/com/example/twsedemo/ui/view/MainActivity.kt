package com.example.twsedemo.ui.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.twsedemo.ui.view.settings.SettingScreen
import com.example.twsedemo.ui.view.stocks.StocksScreen
import com.example.twsedemo.ui.theme.TWSEDemoTheme
import dagger.hilt.android.AndroidEntryPoint

private const val RouteStocks = "stocks"
private const val RouteSettings = "settings"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TWSEDemoTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = RouteStocks) {
                    composable(RouteStocks) {
                        StocksScreen(
                            modifier = Modifier.fillMaxSize(),
                            onNavigateToSettings = { navController.navigate(RouteSettings) },
                        )
                    }
                    composable(RouteSettings) {
                        SettingScreen(
                            modifier = Modifier.fillMaxSize(),
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}
