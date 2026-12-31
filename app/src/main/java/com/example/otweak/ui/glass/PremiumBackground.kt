package com.example.otweak.ui.glass

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.luminance

@Composable
fun PremiumBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val backgroundColor = GlassTheme.colors.background
    val isDark = backgroundColor.luminance() < 0.5f

    // Vibrant gradients inspired by liquid-glass aesthetics
    val blobColor1 = if (isDark) Color(0xFF4A148C).copy(alpha = 0.5f) else Color(0xFF5C6BC0).copy(alpha = 0.6f) // Deep Purple / Soft Indigo
    val blobColor2 = if (isDark) Color(0xFF880E4F).copy(alpha = 0.4f) else Color(0xFFF48FB1).copy(alpha = 0.6f) // Deep Pink / Soft Pink
    val blobColor3 = if (isDark) Color(0xFF0D47A1).copy(alpha = 0.4f) else Color(0xFFFFCC80).copy(alpha = 0.5f) // Deep Blue / Soft Orange

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        // Draw vibrant ambient blobs for depth
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Top left blob (Blue/Purple)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(blobColor1, Color.Transparent),
                    center = Offset(width * 0.1f, height * 0.1f),
                    radius = width * 0.8f,
                    tileMode = TileMode.Clamp
                ),
                radius = width * 0.8f,
                center = Offset(width * 0.1f, height * 0.1f)
            )

            // Middle right blob (Pink)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(blobColor2, Color.Transparent),
                    center = Offset(width * 0.9f, height * 0.4f),
                    radius = width * 0.9f,
                    tileMode = TileMode.Clamp
                ),
                radius = width * 0.9f,
                center = Offset(width * 0.9f, height * 0.4f)
            )

            // Bottom left blob (Orange/Blue)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(blobColor3, Color.Transparent),
                    center = Offset(width * 0.2f, height * 0.9f),
                    radius = width * 0.8f,
                    tileMode = TileMode.Clamp
                ),
                radius = width * 0.8f,
                center = Offset(width * 0.2f, height * 0.9f)
            )
        }
        
        // Content overlay
        content()
    }
}
