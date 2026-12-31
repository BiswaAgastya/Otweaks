package com.example.otweak.ui.main

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.otweak.R
import com.example.otweak.ui.glass.GlassTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun OTweakSplashScreen(onAnimationFinish: () -> Unit) {
    val view = LocalView.current
    
    // Animation States
    val logoScale = remember { Animatable(0.5f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(40f) }
    val containerAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // 1. Entrance animation
        launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(700, easing = EaseOutCubic)
            )
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        
        delay(200)
        
        launch {
            textAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(500, easing = EaseOutCubic)
            )
        }
        launch {
            textOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.6f,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        delay(1300) // Hold screen

        // 2. Gentle haptic bump
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)

        // 3. Exit animation
        launch {
            logoScale.animateTo(
                targetValue = 0.9f,
                animationSpec = tween(300, easing = EaseInCubic)
            )
        }
        containerAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(400, easing = EaseInCubic)
        )

        onAnimationFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GlassTheme.colors.background)
            .alpha(containerAlpha.value),
        contentAlignment = Alignment.Center
    ) {
        // Animated Background Elements
        val infiniteTransition = rememberInfiniteTransition(label = "bg_motion")
        val offsetX1 by infiniteTransition.animateFloat(
            initialValue = -300f,
            targetValue = 300f,
            animationSpec = infiniteRepeatable(
                animation = tween(6000, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "x1"
        )
        val offsetY1 by infiniteTransition.animateFloat(
            initialValue = -200f,
            targetValue = 200f,
            animationSpec = infiniteRepeatable(
                animation = tween(8000, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "y1"
        )
        
        val offsetX2 by infiniteTransition.animateFloat(
            initialValue = 300f,
            targetValue = -300f,
            animationSpec = infiniteRepeatable(
                animation = tween(7000, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "x2"
        )
        val offsetY2 by infiniteTransition.animateFloat(
            initialValue = 200f,
            targetValue = -200f,
            animationSpec = infiniteRepeatable(
                animation = tween(5500, easing = EaseInOutSine),
                repeatMode = RepeatMode.Reverse
            ),
            label = "y2"
        )

        val accent1 = GlassTheme.colors.accent
        val accent2 = androidx.compose.ui.graphics.Color(0xFF6C63FF) // Subtle purple
        
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize().alpha(0.15f)) {
            val center = this.center
            drawCircle(
                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                    colors = listOf(accent1, accent1.copy(alpha = 0f)),
                    radius = 500f,
                    center = androidx.compose.ui.geometry.Offset(center.x + offsetX1, center.y + offsetY1)
                ),
                radius = 500f,
                center = androidx.compose.ui.geometry.Offset(center.x + offsetX1, center.y + offsetY1)
            )
            drawCircle(
                brush = androidx.compose.ui.graphics.Brush.radialGradient(
                    colors = listOf(accent2, accent2.copy(alpha = 0f)),
                    radius = 600f,
                    center = androidx.compose.ui.geometry.Offset(center.x + offsetX2, center.y + offsetY2)
                ),
                radius = 600f,
                center = androidx.compose.ui.geometry.Offset(center.x + offsetX2, center.y + offsetY2)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_icon),
                contentDescription = "App Logo",
                modifier = Modifier
                    .size(120.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
                    .clip(RoundedCornerShape(32.dp))
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Origin Tweaks",
                color = GlassTheme.colors.textPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = textAlpha.value
                        translationY = textOffsetY.value
                    }
            )
        }
    }
}
