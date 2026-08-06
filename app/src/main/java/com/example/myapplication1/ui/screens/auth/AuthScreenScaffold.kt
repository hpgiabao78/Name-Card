package com.example.myapplication1.ui.screens.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.myapplication1.ui.theme.EmeraldPrimary
import com.example.myapplication1.ui.theme.EmeraldSecondary
import com.example.myapplication1.R
import kotlin.math.roundToInt

@Composable
fun AuthScreenScaffold(
    content: @Composable ColumnScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "auth_bg_animation")
    val density = LocalDensity.current

    val offsetX1 by infiniteTransition.animateFloat(
        initialValue = -20f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "circle1_x"
    )
    
    val offsetY1 by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "circle1_y"
    )

    val offsetX2 by infiniteTransition.animateFloat(
        initialValue = 15f,
        targetValue = -15f,
        animationSpec = infiniteRepeatable(
            animation = tween(11000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "circle2_x"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(EmeraldPrimary)
        ) {
            // Animated Circle 1 (Top Left)
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = with(density) { (-40.dp + offsetX1.dp).toPx().roundToInt() },
                            y = with(density) { (-30.dp + offsetY1.dp).toPx().roundToInt() }
                        )
                    }
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(EmeraldSecondary.copy(alpha = 0.28f))
            )

            // Animated Circle 2 (Bottom Right)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset {
                        IntOffset(
                            x = with(density) { (30.dp + offsetX2.dp).toPx().roundToInt() },
                            y = with(density) { (20.dp).toPx().roundToInt() }
                        )
                    }
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(EmeraldSecondary.copy(alpha = 0.18f))
            )

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .zIndex(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.mipmap.ic_launcher_fg_art),
                        contentDescription = "App Logo",
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Elix",
                        color = Color.White,
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Danh thiếp số của bạn",
                    color = Color(0xFFA7B5B8),
                    fontSize = 12.5.sp
                )
            }
        }

        // Form Card
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = (-20).dp),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                content = content
            )
        }
    }
}
