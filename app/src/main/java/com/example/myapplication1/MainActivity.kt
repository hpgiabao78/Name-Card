package com.example.myapplication1

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.facebook.CallbackManager
import com.facebook.appevents.AppEventsLogger

class MainActivity : ComponentActivity() {
    private lateinit var callbackManager: CallbackManager

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        
        AppEventsLogger.activateApp(application)
        callbackManager = CallbackManager.Factory.create()

        setContent {
            val cardViewModel: CardViewModel = viewModel()
            val isDark by cardViewModel.isDarkMode.collectAsState()
            
            MaterialTheme(colorScheme = if (isDark) darkColorScheme() else lightColorScheme()) {
                MainAppScreen(this, callbackManager, cardViewModel)
            }
        }
    }

    @Deprecated("Use Activity Result API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        callbackManager.onActivityResult(requestCode, resultCode, data)
        super.onActivityResult(requestCode, resultCode, data)
    }
}

sealed class MainScreen(val route: String, val title: String, val icon: ImageVector) {
    object Login : MainScreen("login", "Login", Icons.AutoMirrored.Filled.Login)
    object Register : MainScreen("register", "Register", Icons.Default.AppRegistration)
    object Card : MainScreen("card", "Thẻ", Icons.Default.ContactPage)
    object Scan : MainScreen("scan", "Quét", Icons.Default.QrCodeScanner)
    object Contacts : MainScreen("contacts", "Danh bạ", Icons.Default.Contacts)
    object Analytics : MainScreen("analytics", "Thống kê", Icons.Default.BarChart)
    object Settings : MainScreen("settings", "Cài đặt", Icons.Default.Settings)
}

@Composable
fun MainAppScreen(activity: Activity, callbackManager: CallbackManager, cardViewModel: CardViewModel) {
    val navController = rememberNavController()
    val currentUser by cardViewModel.userState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        MainScreen.Card,
        MainScreen.Scan,
        MainScreen.Contacts,
        MainScreen.Analytics,
        MainScreen.Settings
    )

    Scaffold(
        bottomBar = {
            if (currentRoute != MainScreen.Login.route && currentRoute != MainScreen.Register.route) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon, contentDescription = screen.title) },
                            label = { Text(screen.title, fontSize = 10.sp) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { 
                                        saveState = true 
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController, 
                startDestination = if (currentUser.id.isNotEmpty()) MainScreen.Card.route else MainScreen.Login.route
            ) {
                composable(MainScreen.Login.route) {
                    LoginScreen(
                        activity = activity as ComponentActivity,
                        callbackManager = callbackManager,
                        onLoginSuccess = { user ->
                            cardViewModel.updateProfile(user)
                            navController.navigate(MainScreen.Card.route) {
                                popUpTo(MainScreen.Login.route) { inclusive = true }
                            }
                        },
                        onRegisterClick = { navController.navigate(MainScreen.Register.route) }
                    )
                }
                composable(MainScreen.Register.route) { RegisterScreen(navController, cardViewModel) }
                composable(MainScreen.Card.route) { CardScreen(cardViewModel) }
                composable(MainScreen.Scan.route) { ScanScreen(cardViewModel) }
                composable(MainScreen.Contacts.route) { ContactsScreen(cardViewModel) }
                composable(MainScreen.Analytics.route) { AnalyticsScreen() }
                composable(MainScreen.Settings.route) { SettingsScreen(navController, cardViewModel) }
            }
        }
    }
}

@Composable
fun AnalyticsScreen() {
    Box(modifier = Modifier.fillMaxSize().statusBarsPadding(), contentAlignment = Alignment.Center) {
        Text("Thống kê hệ thống")
    }
}

@Composable
fun SettingsScreen(navController: androidx.navigation.NavController, cardViewModel: CardViewModel) {
    Box(modifier = Modifier.fillMaxSize().statusBarsPadding(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Cài đặt")
            Spacer(Modifier.height(16.dp))
            Button(onClick = { 
                cardViewModel.logout()
                navController.navigate(MainScreen.Login.route) { 
                    popUpTo(0) { inclusive = true } 
                } 
            }) {
                Text("Đăng xuất")
            }
        }
    }
}
