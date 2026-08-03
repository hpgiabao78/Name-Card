package com.example.myapplication1

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import androidx.compose.ui.platform.LocalContext
import com.example.myapplication1.utils.AnimatedCounterText
import com.example.myapplication1.utils.VCardHelper
import com.example.myapplication1.ui.screens.LoginScreen
import com.example.myapplication1.ui.screens.RegisterScreen
import com.example.myapplication1.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        
        setContent {
            val cardViewModel: CardViewModel = viewModel()
            val isDark by cardViewModel.isDarkMode.collectAsState()
            
            EmeraldTheme(darkTheme = isDark) {
                MainAppScreen(cardViewModel)
            }
        }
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
fun MainAppScreen(cardViewModel: CardViewModel) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.uiState.collectAsState()
    val userProfile by cardViewModel.userState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Tự động điều hướng khi trạng thái đăng nhập thay đổi
    LaunchedEffect(authState.isLoggedIn, authState.user) {
        if (authState.isLoggedIn) {
            // Cập nhật profile vào CardViewModel nếu là đăng nhập qua Supabase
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

            // Khi đăng nhập thành công, nếu đang ở màn Login/Register thì chuyển sang Card
            if (currentRoute == MainScreen.Login.route || currentRoute == MainScreen.Register.route) {
                navController.navigate(MainScreen.Card.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else {
            // Khi đăng xuất, chuyển về Login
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
                composable(MainScreen.Card.route) { CardScreen(cardViewModel) }
                composable(MainScreen.Scan.route) { ScanScreen(cardViewModel) }
                composable(MainScreen.Contacts.route) { ContactsScreen(cardViewModel) }
                composable(MainScreen.Analytics.route) { AnalyticsScreen(cardViewModel) }
                composable(MainScreen.Settings.route) { SettingsScreen(navController, cardViewModel, authViewModel) }
            }
        }
    }
}

@Composable
fun AnalyticsScreen(cardViewModel: CardViewModel) {
    val stats by cardViewModel.cardStats.collectAsState()
    var entranceVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(100)
        entranceVisible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Thống kê", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                Text("Phân tích", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                Icon(Icons.Default.Notifications, null, modifier = Modifier.padding(10.dp), tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(Modifier.height(24.dp))

        // (a) Khối Card tổng
        AnimatedVisibility(
            visible = entranceVisible,
            enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { it / 3 }
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = EmeraldPrimary)
            ) {
                Column(Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(modifier = Modifier.size(24.dp), shape = CircleShape, color = EmeraldSecondary.copy(alpha = 0.2f)) {
                            Icon(Icons.Default.RemoveRedEye, null, modifier = Modifier.padding(4.dp), tint = EmeraldSecondary)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("LƯỢT XEM THẺ", color = EmeraldSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        AnimatedCounterText(
                            targetValue = stats.cardViews,
                            commaFormatted = true,
                            style = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        )
                        Spacer(Modifier.width(8.dp))
                        
                        var badgeVisible by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) {
                            delay(1000)
                            badgeVisible = true
                        }
                        AnimatedVisibility(
                            visible = badgeVisible,
                            enter = fadeIn(tween(400)) + scaleIn(tween(400), initialScale = 0.8f)
                        ) {
                            Text("+${stats.cardViewsTrendPercent}%", color = EmeraldSecondary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                        }
                    }
                    Text("Trong 30 ngày qua", color = Color.White.copy(alpha = 0.4f), fontSize = 12.sp)
                    Spacer(Modifier.height(16.dp))
                    Icon(Icons.AutoMirrored.Filled.TrendingUp, null, modifier = Modifier.fillMaxWidth().height(60.dp), tint = EmeraldSecondary.copy(alpha = 0.3f))
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // (b) Khối Stat nhỏ
        AnimatedVisibility(
            visible = entranceVisible,
            enter = fadeIn(tween(600, 150)) + slideInVertically(tween(600, 150)) { it / 3 }
        ) {
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatSmallCard(Icons.Default.Link, stats.linkClicks, "LINK CLICKS", Modifier.weight(1f))
                    StatSmallCard(Icons.Default.PersonAdd, stats.contactsSaved, "LƯU LIÊN HỆ", Modifier.weight(1f))
                    StatSmallCard(Icons.Default.AutoAwesome, stats.engagementPercent, "TƯƠNG TÁC (%)", Modifier.weight(1f))
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    "(*) Dữ liệu lượt xem và link clicks là placeholder (Sắp ra mắt)", 
                    fontSize = 10.sp, 
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // (c) Khối biểu đồ
        AnimatedVisibility(
            visible = entranceVisible,
            enter = fadeIn(tween(600, 300)) + slideInVertically(tween(600, 300)) { it / 3 }
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Tăng trưởng", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Hàng tuần", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(modifier = Modifier.fillMaxWidth().height(120.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                        stats.weeklyGrowth.forEachIndexed { index, h ->
                            AnimatedGrowthBar(
                                targetHeightFraction = h,
                                startDelayMillis = index * 80,
                                modifier = Modifier.width(24.dp)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEach { day ->
                            Text(day, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatSmallCard(icon: ImageVector, targetValue: Int, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Surface(modifier = Modifier.size(32.dp), shape = CircleShape, color = EmeraldSecondary.copy(alpha = 0.1f)) {
                Icon(icon, null, modifier = Modifier.padding(8.dp), tint = EmeraldSecondary)
            }
            Spacer(Modifier.height(12.dp))
            AnimatedCounterText(
                targetValue = targetValue,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    }
}

@Composable
fun AnimatedGrowthBar(targetHeightFraction: Float, startDelayMillis: Int, modifier: Modifier = Modifier) {
    val animatedHeight = remember { Animatable(0f) }
    LaunchedEffect(targetHeightFraction) {
        delay(startDelayMillis.toLong())
        animatedHeight.animateTo(
            targetHeightFraction,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing)
        )
    }
    Box(
        modifier = modifier
            .fillMaxHeight(animatedHeight.value)
            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
            .background(Brush.verticalGradient(listOf(EmeraldSecondary, EmeraldPrimary)))
    )
}

@Composable
fun SettingsScreen(navController: androidx.navigation.NavController, cardViewModel: CardViewModel, authViewModel: AuthViewModel) {
    val userData by cardViewModel.userState.collectAsState()
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 40.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Settings", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Text("Account", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                    Icon(Icons.Default.Notifications, null, modifier = Modifier.padding(10.dp), tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = EmeraldPrimary)
            ) {
                Column(Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.1f)) {
                            Icon(Icons.Default.Person, null, modifier = Modifier.padding(10.dp), tint = Color.White)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text("PRO MEMBER", color = EmeraldSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(userData.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    Text(userData.jobTitle, color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                    
                    Spacer(Modifier.height(20.dp))
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { 
                                cardViewModel.requestEditProfile()
                                navController.navigate(MainScreen.Card.route) {
                                    popUpTo(MainScreen.Card.route) { inclusive = true }
                                }
                            },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f))
                        ) {
                            Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Edit Profile", fontSize = 13.sp)
                        }
                        val context = LocalContext.current
                        Button(
                            onClick = { VCardHelper.shareVCard(context, userData) },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary)
                        ) {
                            Icon(Icons.Default.Share, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Share Card", fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        item {
            Text("PREFERENCES", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), modifier = Modifier.padding(top = 8.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    SettingsItem(Icons.Default.Palette, "Profile & Branding", "Logo, colors, and themes")
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsItem(Icons.Default.Visibility, "Privacy & Visibility", "Control who sees your info")
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsItem(Icons.Default.Shield, "Security", "2FA, password, and devices")
                }
            }
        }

        item {
            Text("CONNECTION", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), modifier = Modifier.padding(top = 8.dp))
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    SettingsItem(Icons.Default.Hub, "CRM Integrations", "HubSpot, Salesforce, Pipedrive")
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsItem(Icons.Default.Nfc, "Manage NFC Devices", "Pair and manage physical cards")
                }
            }
        }

        item {
            Button(
                onClick = { 
                    authViewModel.logout()
                    cardViewModel.logout()
                },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(56.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f), contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null)
                Spacer(Modifier.width(12.dp))
                Text("Logout", fontWeight = FontWeight.Bold)
            }
            Text("Tap Card Pro - Version 4.2.1", modifier = Modifier.fillMaxWidth().padding(top = 16.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
        }
    }
}

@Composable
fun SettingsItem(icon: ImageVector, title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(modifier = Modifier.size(36.dp), shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)) {
            Icon(icon, null, modifier = Modifier.padding(8.dp), tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
        Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f), modifier = Modifier.size(20.dp))
    }
}
