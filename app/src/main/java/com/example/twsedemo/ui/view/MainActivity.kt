package com.example.twsedemo.ui.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.twsedemo.ui.view.stocks.StocksScreen
import com.example.twsedemo.ui.theme.TWSEDemoTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TWSEDemoTheme {
                StocksScreen(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
