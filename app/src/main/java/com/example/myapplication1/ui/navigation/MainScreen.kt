package com.example.myapplication1.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class MainScreen(val route: String, val title: String, val icon: ImageVector) {
    object Login : MainScreen("login", "Login", Icons.AutoMirrored.Filled.Login)
    object Register : MainScreen("register", "Register", Icons.Default.AppRegistration)
    object Card : MainScreen("card", "Thẻ", Icons.Default.ContactPage)
    object Scan : MainScreen("scan", "Quét", Icons.Default.QrCodeScanner)
    object Contacts : MainScreen("contacts", "Danh bạ", Icons.Default.Contacts)
    object Analytics : MainScreen("analytics", "Thống kê", Icons.Default.BarChart)
    object Settings : MainScreen("settings", "Cài đặt", Icons.Default.Settings)
}
