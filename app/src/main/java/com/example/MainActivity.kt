package com.example

import android.os.Bundle
import android.os.StrictMode
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.BluDashboardScreen
import com.example.ui.theme.BluAgentTheme
import com.example.viewmodel.BluDashboardViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: BluDashboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build()
            )
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val theme by viewModel.themeState.collectAsStateWithLifecycle()
            BluAgentTheme(
                darkTheme = theme.isDarkTheme,
                fontChoice = theme.fontChoice
            ) {
                BluDashboardScreen(viewModel = viewModel)
            }
        }
    }
}
