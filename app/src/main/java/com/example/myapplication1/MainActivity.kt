package com.example.myapplication1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication1.ui.navigation.MainAppScreen
import com.example.myapplication1.ui.theme.EmeraldTheme
import com.example.myapplication1.ui.viewmodel.CardViewModel
import com.facebook.appevents.AppEventsLogger

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        
        AppEventsLogger.activateApp(application)

        setContent {
            val cardViewModel: CardViewModel = viewModel()
            val isDark by cardViewModel.isDarkMode.collectAsState()
            
            EmeraldTheme(darkTheme = isDark) {
                MainAppScreen(cardViewModel)
            }
        }
    }
}
