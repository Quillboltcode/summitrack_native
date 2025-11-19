package com.example.summittrack.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.summittrack.navigation.AppNavigation
import com.example.summittrack.ui.theme.SummitTrackTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SummitTrackTheme(darkTheme = true) { //Force dark theme
                AppNavigation()
            }
        }
    }
}
