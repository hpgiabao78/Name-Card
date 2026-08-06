package com.example.myapplication1.ui.screens.analytics

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.example.myapplication1.ui.components.AnimatedCounterText
import com.example.myapplication1.ui.theme.EmeraldPrimary
import com.example.myapplication1.ui.theme.EmeraldSecondary
import com.example.myapplication1.ui.viewmodel.CardViewModel
import kotlinx.coroutines.delay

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
private fun StatSmallCard(icon: ImageVector, targetValue: Int, label: String, modifier: Modifier = Modifier) {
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
private fun AnimatedGrowthBar(targetHeightFraction: Float, startDelayMillis: Int, modifier: Modifier = Modifier) {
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
