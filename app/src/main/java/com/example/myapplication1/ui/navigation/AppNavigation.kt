package com.example.myapplication1.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.myapplication1.ui.screens.auth.LoginScreen
import com.example.myapplication1.ui.screens.auth.RegisterScreen
import com.example.myapplication1.ui.screens.card.MainCardScreen
import com.example.myapplication1.ui.screens.scanner.ScanScreen
import com.example.myapplication1.ui.screens.contacts.ContactsScreen
import com.example.myapplication1.ui.screens.analytics.AnalyticsScreen
import com.example.myapplication1.ui.screens.settings.SettingsScreen
import com.example.myapplication1.ui.viewmodel.AuthViewModel
import com.example.myapplication1.ui.viewmodel.CardViewModel

@Composable
fun MainAppScreen(cardViewModel: CardViewModel) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.uiState.collectAsState()
    val userProfile by cardViewModel.userState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Auto-navigation based on auth state
    LaunchedEffect(authState.isLoggedIn, authState.user) {
        if (authState.isLoggedIn) {
            authState.user?.let { userInfo ->
                if (userProfile.id != userInfo.id) {
                    cardViewModel.updateProfile(
                        userProfile.copy(
                            id = userInfo.id,
                            email = userInfo.email ?: userProfile.email,
                            name = (userInfo.userMetadata?.get("name") ?: userProfile.name).toString().replace("\"", "")
                        )
                    )
                }
            }

            if (currentRoute == MainScreen.Login.route || currentRoute == MainScreen.Register.route) {
                navController.navigate(MainScreen.Card.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else {
            if (currentRoute != MainScreen.Login.route && currentRoute != MainScreen.Register.route) {
                navController.navigate(MainScreen.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    val bottomNavItems = listOf(
        MainScreen.Card,
        MainScreen.Scan,
        MainScreen.Contacts,
        MainScreen.Analytics,
        MainScreen.Settings
    )

    Scaffold(
        bottomBar = {
            if (currentRoute != MainScreen.Login.route && (currentRoute != MainScreen.Register.route)) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                ) {
                    bottomNavItems.forEach { screen ->
                        val selected = currentRoute == screen.route
                        
                        NavigationBarItem(
                            icon = { 
                                Icon(
                                    screen.icon, 
                                    contentDescription = screen.title,
                                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                ) 
                            },
                            label = { 
                                Text(
                                    screen.title, 
                                    fontSize = 10.sp, 
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                ) 
                            },
                            selected = selected,
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                            ),
                            onClick = {
                                navController.navigate(screen.route) {
                                    navController.graph.findStartDestination().id.let { id ->
                                        popUpTo(id) { 
                                            saveState = true 
                                        }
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
                startDestination = if (authState.isLoggedIn) MainScreen.Card.route else MainScreen.Login.route,
                enterTransition = { fadeIn(animationSpec = tween(400)) + slideInHorizontally(initialOffsetX = { it / 2 }) },
                exitTransition = { fadeOut(animationSpec = tween(400)) + slideOutHorizontally(targetOffsetX = { -it / 2 }) },
                popEnterTransition = { fadeIn(animationSpec = tween(400)) + slideInHorizontally(initialOffsetX = { -it / 2 }) },
                popExitTransition = { fadeOut(animationSpec = tween(400)) + slideOutHorizontally(targetOffsetX = { it / 2 }) }
            ) {
                composable(MainScreen.Login.route) {
                    LoginScreen(
                        authViewModel = authViewModel,
                        onRegisterClick = { navController.navigate(MainScreen.Register.route) }
                    )
                }
                composable(MainScreen.Register.route) { 
                    RegisterScreen(
                        authViewModel = authViewModel,
                        onBackClick = { navController.popBackStack() }
                    ) 
                }
                composable(MainScreen.Card.route) { MainCardScreen(cardViewModel) }
                composable(MainScreen.Scan.route) { ScanScreen(cardViewModel) }
                composable(MainScreen.Contacts.route) { ContactsScreen(cardViewModel) }
                composable(MainScreen.Analytics.route) { AnalyticsScreen(cardViewModel) }
                composable(MainScreen.Settings.route) { SettingsScreen(navController, cardViewModel, authViewModel) }
            }
        }
    }
}
