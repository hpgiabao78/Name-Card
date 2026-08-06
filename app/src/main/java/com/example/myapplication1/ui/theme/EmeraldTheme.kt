package com.example.myapplication1.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Light mode colors
val EmeraldPrimary = Color(0xFF062329)      // Deep Emerald/Teal
val EmeraldSecondary = Color(0xFF10B981)    // Emerald Green
val EmeraldBackground = Color(0xFFF7F9FB)   // Off-white/Light Blue-gray
val EmeraldSurface = Color(0xFFFFFFFF)
val EmeraldTextPrimary = Color(0xFF062329)
val EmeraldTextSecondary = Color(0xFF64748B)
val EmeraldBorder = Color(0xFFE2E8F0)

// Dark mode colors
val EmeraldPrimaryDark = Color(0xFF10B981)
val EmeraldBackgroundDark = Color(0xFF020617)
val EmeraldSurfaceDark = Color(0xFF0F172A)
val EmeraldTextPrimaryDark = Color(0xFFF8FAFC)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    secondary = EmeraldSecondary,
    onSecondary = Color.White,
    surface = EmeraldSurface,
    onSurface = EmeraldTextPrimary,
    background = EmeraldBackground,
    onBackground = EmeraldTextPrimary,
    outline = EmeraldBorder,
    outlineVariant = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFFF1F5F9),
    error = Color(0xFFEF4444)
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = EmeraldPrimary,
    secondary = Color(0xFF34D399),
    surface = EmeraldSurfaceDark,
    onSurface = EmeraldTextPrimaryDark,
    background = EmeraldBackgroundDark,
    onBackground = EmeraldTextPrimaryDark,
    outline = Color(0xFF1E293B)
)

val EmeraldTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 32.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 24.sp, letterSpacing = (-0.5).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, color = EmeraldTextSecondary),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.5.sp)
)

val EmeraldShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(28.dp)
)

@Composable
fun EmeraldTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = EmeraldShapes,
        typography = EmeraldTypography,
        content = content
    )
}
