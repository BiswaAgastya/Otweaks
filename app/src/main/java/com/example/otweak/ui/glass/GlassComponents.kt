package com.example.otweak.ui.glass

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = GlassTheme.shapes.medium,
    elevation: Dp = 0.dp,
    borderAlpha: Float = 1f,
    surfaceColor: Color = GlassTheme.colors.surface,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "holographic_border")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "holographic_phase"
    )

    val holographicColors = listOf(
        Color(0x88FF61D2), // Pink
        Color(0x88FE9090), // Coral
        Color(0x88FF61D2), // Pink
        Color(0x8854D8FF), // Cyan
        Color(0x88FF61D2)  // Pink loop
    )
    
    val offset = phase * 2000f
    val holographicBrush = Brush.linearGradient(
        colors = holographicColors,
        start = Offset(offset, offset),
        end = Offset(offset + 1000f, offset + 1000f),
        tileMode = TileMode.Repeated
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                spotColor = Color.Black.copy(alpha = 0.1f),
                ambientColor = Color.Black.copy(alpha = 0.05f)
            )
            .clip(shape)
            .background(surfaceColor)
            .border(
                width = 1.dp,
                brush = holographicBrush,
                shape = shape
            ),
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.98f else 1f, label = "card_scale")

    val baseModifier = modifier
        .fillMaxWidth()
        .scale(scale)
    
    val clickModifier = if (onClick != null) {
        baseModifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    val up = waitForUpOrCancellation()
                    isPressed = false
                    if (up != null) {
                        onClick()
                    }
                }
            }
        }
    } else {
        baseModifier
    }

    GlassSurface(
        modifier = clickModifier,
        shape = GlassTheme.shapes.large,
        elevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            content = content
        )
    }
}

@Composable
fun AnimatedGlowingButton(
    text: String,
    onClick: () -> Unit,
    isGlowing: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isPressed && enabled) 0.95f else 1f, label = "btn_scale")

    val infiniteTransition = rememberInfiniteTransition(label = "glow_transition")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )
    
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

    val buttonSurfaceColor = if (!enabled) {
        GlassTheme.colors.surfaceVariant
    } else if (isGlowing) {
        GlassTheme.colors.accent.copy(alpha = 0.3f)
    } else {
        GlassTheme.colors.accent.copy(alpha = 0.1f)
    }
    
    val borderColor = if (isGlowing) GlassTheme.colors.accent.copy(alpha = glowAlpha) else GlassTheme.colors.border

    Box(
        modifier = modifier
            .scale(scale)
            .clip(GlassTheme.shapes.pill)
            .background(buttonSurfaceColor)
            .border(1.dp, borderColor, GlassTheme.shapes.pill)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        awaitFirstDown(requireUnconsumed = false)
                        isPressed = true
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        val up = waitForUpOrCancellation()
                        isPressed = false
                        if (up != null) {
                            onClick()
                        }
                    }
                }
            }
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = GlassTheme.typography.bodyPrimary.copy(fontWeight = FontWeight.SemiBold),
            color = if (enabled) GlassTheme.colors.accent else GlassTheme.colors.textSecondary
        )
    }
}

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = true
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isPressed && enabled) 0.95f else 1f, label = "btn_scale")

    val buttonSurfaceColor = if (!enabled) {
        GlassTheme.colors.surfaceVariant
    } else if (primary) {
        GlassTheme.colors.accent.copy(alpha = 0.2f)
    } else {
        GlassTheme.colors.surfaceHighlight
    }

    val textColor = if (!enabled) {
        GlassTheme.colors.textSecondary
    } else if (primary) {
        GlassTheme.colors.accent
    } else {
        GlassTheme.colors.textPrimary
    }

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(if (enabled) 4.dp else 0.dp, GlassTheme.shapes.pill)
            .clip(GlassTheme.shapes.pill)
            .background(buttonSurfaceColor)
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        GlassTheme.colors.borderHighlight.copy(alpha = if (enabled) 0.5f else 0.1f),
                        Color.Transparent
                    )
                ),
                GlassTheme.shapes.pill
            )
            .pointerInput(enabled) {
                if (enabled) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitFirstDown(requireUnconsumed = false)
                            isPressed = true
                            val up = waitForUpOrCancellation()
                            isPressed = false
                            if (up != null) {
                                onClick()
                            }
                        }
                    }
                }
            }
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = GlassTheme.typography.title.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
            color = textColor
        )
    }
}

@Composable
fun GlassTopBar(
    title: String,
    subtitle: String? = null,
    appIcon: Int? = null,
    onNavigationClick: (() -> Unit)? = null,
    navigationIcon: ImageVector? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .statusBarsPadding()
    ) {
        GlassSurface(
            shape = GlassTheme.shapes.pill,
            elevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (navigationIcon != null && onNavigationClick != null) {
                        GlassIconButton(
                            icon = navigationIcon,
                            onClick = onNavigationClick
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    } else {
                        Spacer(modifier = Modifier.width(16.dp))
                    }
                    if (appIcon != null) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(id = appIcon),
                            contentDescription = "App Icon",
                            modifier = Modifier.size(36.dp).clip(GlassTheme.shapes.medium)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column {
                        Text(
                            text = title,
                            style = GlassTheme.typography.h2,
                            color = GlassTheme.colors.textPrimary
                        )
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                style = GlassTheme.typography.label.copy(fontSize = 11.sp),
                                color = GlassTheme.colors.accent
                            )
                        }
                    }
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    actions()
                }
            }
        }
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.9f else 1f, label = "icon_btn_scale")

    Box(
        modifier = modifier
            .size(44.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(GlassTheme.colors.surfaceVariant)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitFirstDown(requireUnconsumed = false)
                        isPressed = true
                        val up = waitForUpOrCancellation()
                        isPressed = false
                        if (up != null) {
                            onClick()
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GlassTheme.colors.textPrimary,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun GlassImageButton(
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.9f else 1f, label = "icon_btn_scale")

    Box(
        modifier = modifier
            .size(44.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(GlassTheme.colors.surfaceVariant)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitFirstDown(requireUnconsumed = false)
                        isPressed = true
                        val up = waitForUpOrCancellation()
                        isPressed = false
                        if (up != null) {
                            onClick()
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(GlassTheme.colors.textPrimary)
        )
    }
}

@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbOffset by animateFloatAsState(targetValue = if (checked) 24f else 4f, label = "switch_offset")
    val trackColor = if (checked) GlassTheme.colors.accent.copy(alpha = 0.5f) else GlassTheme.colors.surfaceVariant
    val thumbColor = if (checked) GlassTheme.colors.textPrimary else GlassTheme.colors.textSecondary

    Box(
        modifier = modifier
            .width(52.dp)
            .height(28.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.dp, GlassTheme.colors.border, CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onCheckedChange(!checked)
            }
    ) {
        Box(
            modifier = Modifier
                .padding(start = thumbOffset.dp)
                .align(Alignment.CenterStart)
                .size(20.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}
