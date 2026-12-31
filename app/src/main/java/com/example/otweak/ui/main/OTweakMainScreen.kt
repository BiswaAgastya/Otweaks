package com.example.otweak.ui.main

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.unit.sp
import com.example.otweak.MainViewModel
import com.example.otweak.ui.glass.GlassButton
import com.example.otweak.ui.glass.GlassCard
import com.example.otweak.ui.glass.GlassSwitch
import com.example.otweak.ui.glass.GlassTheme
import com.example.otweak.ui.glass.AnimatedGlowingButton
import com.example.otweak.ui.glass.GlassSurface

@Composable
fun OTweakMainScreen(
    viewModel: MainViewModel,
    isGlowEffectEnabled: Boolean,
    isWidgetTransparencyEnabled: Boolean,
    isForceRotateDisabled: Boolean,
    isClockSecondsEnabled: Boolean,
    isFullScreenAodEnabled: Boolean,
    isLoadingFullScreenAod: Boolean,
    clockStyleIndex: Int,
    clockColorHex: String,
    clockSubColorHex: String,
    clockAlpha: Float
) {
    val context = LocalContext.current

    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("UI & Display", "Performance", "Experimental", "Settings")

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 100.dp), // Padding for the bottom nav bar
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

        if (selectedTab == 0) {
        // Display Tweaks Section
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Display & UI",
                style = GlassTheme.typography.title,
                color = GlassTheme.colors.accent,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            GlassCard {
                TweakItem(
                    title = "Glow Effect",
                    description = "Enable blur and glow effects on budget OriginOS devices.",
                    checked = isGlowEffectEnabled,
                    onCheckedChange = { viewModel.setGlowEffect(it) }
                )
                
                GlassDivider()
                
                TweakItem(
                    title = "Widget Transparency",
                    description = "Make launcher widgets fully transparent.",
                    checked = isWidgetTransparencyEnabled,
                    onCheckedChange = { viewModel.setWidgetTransparency(it) }
                )
                
                GlassDivider()
                
                TweakItem(
                    title = "Disable Force Rotate",
                    description = "Turn off the small rotation suggestion icon.",
                    checked = isForceRotateDisabled,
                    onCheckedChange = { viewModel.setForceRotateDisabled(it) }
                )
                
                GlassDivider()
                
                TweakItem(
                    title = "Status Bar Seconds",
                    description = "Show seconds on the status bar clock.",
                    checked = isClockSecondsEnabled,
                    onCheckedChange = { viewModel.setClockSecondsEnabled(it) }
                )
            }
        }


        // Lock Screen Tweaks Section
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Lock Screen",
                style = GlassTheme.typography.title,
                color = GlassTheme.colors.accent,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            GlassCard {
                ClockCustomizationContent(
                    currentStyleIndex = clockStyleIndex,
                    currentColorHex = clockColorHex,
                    currentSubColorHex = clockSubColorHex,
                    currentAlpha = clockAlpha,
                    onCustomizationChanged = { styleIndex, colorHex, subColorHex, alpha ->
                        viewModel.setClockCustomization(styleIndex, colorHex, subColorHex, alpha) { success ->
                            if (success) {
                                Toast.makeText(context, "Applied! Please lock screen to view.", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Failed to apply customization.", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                )
            }
            }
        }
        

        if (selectedTab == 2) {
        // Experimental Section
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Experimental",
                style = GlassTheme.typography.title,
                color = Color(0xFFEF5350), // Red color to indicate experimental/risky
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TweakItem(
                        title = "Full Screen AOD (Risky)",
                        description = "Keeps wallpaper visible on AOD. High battery drain. Turn off to revert.",
                        checked = isFullScreenAodEnabled,
                        isLoading = isLoadingFullScreenAod,
                        onCheckedChange = { viewModel.setFullScreenAodEnabled(it) }
                    )
                    
                    if (isLoadingFullScreenAod) {
                        // Display nothing or a disabled state, but button below handles it
                    }
                    
                    GlassButton(
                        text = "Emergency Fix AOD",
                        onClick = {
                            viewModel.resetAodToDefaults { success ->
                                if (success) {
                                    Toast.makeText(context, "AOD reset to safe defaults!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Failed to reset AOD.", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        }

        if (selectedTab == 1) {
        // Performance Tweaks Section
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Performance Tweaks",
                style = GlassTheme.typography.title,
                color = GlassTheme.colors.accent,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            GlassCard {


                var isCompiling by remember { mutableStateOf(false) }

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "Dex2oat Full Compile",
                        style = GlassTheme.typography.bodyPrimary.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                        color = GlassTheme.colors.textPrimary
                    )
                    Text(
                        text = "Force Android to completely compile all installed apps to native code for maximum performance. This takes 3-5 minutes.",
                        style = GlassTheme.typography.bodySecondary,
                        color = GlassTheme.colors.textSecondary
                    )
                    AnimatedGlowingButton(
                        text = if (isCompiling) "Compiling (Running in Background)..." else "Compile Now",
                        onClick = {
                            if (!isCompiling) {
                                isCompiling = true
                                Toast.makeText(context, "Compilation started in background...", Toast.LENGTH_SHORT).show()
                                viewModel.runDex2oatCompile(context)
                            }
                        },
                        isGlowing = isCompiling,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        }
        
        if (selectedTab == 3) {
            SettingsContent(
                viewModel = viewModel,
                onTelegramClick = { url -> 
                    context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))) 
                }
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
    } // closes Column

    // Bottom Navigation Bar
    Box(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(16.dp)
            .fillMaxWidth()
    ) {
        GlassSurface(
            shape = GlassTheme.shapes.pill,
            elevation = 16.dp,
            modifier = Modifier.fillMaxWidth(),
            surfaceColor = GlassTheme.colors.background.copy(alpha = 0.95f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val icons = listOf(Icons.Filled.GridView, Icons.Filled.Bolt, Icons.Filled.Science, Icons.Filled.Settings)
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedTab == index
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                selectedTab = index
                            }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icons[index],
                            contentDescription = title,
                            tint = if (isSelected) GlassTheme.colors.accent else GlassTheme.colors.textSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = title,
                            style = GlassTheme.typography.label.copy(fontSize = 10.sp),
                            color = if (isSelected) GlassTheme.colors.accent else GlassTheme.colors.textSecondary
                        )
                    }
                }
            }
        }
    } // closes Box(Bottom Navigation Bar)
    } // closes root Box
} // closes OTweakMainScreen

@Composable
private fun TweakItem(
    title: String,
    description: String,
    checked: Boolean,
    isLoading: Boolean = false,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(
                text = title,
                style = GlassTheme.typography.bodyPrimary.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                color = GlassTheme.colors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = GlassTheme.typography.bodySecondary,
                color = GlassTheme.colors.textSecondary
            )
        }
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = GlassTheme.colors.accent,
                strokeWidth = 2.dp
            )
        } else {
            GlassSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
        
    }
}

@Composable
private fun GlassDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(GlassTheme.colors.border)
    )
}

@Composable
fun ClockCustomizationContent(
    currentStyleIndex: Int,
    currentColorHex: String,
    currentSubColorHex: String,
    currentAlpha: Float,
    onCustomizationChanged: (Int, String, String, Float) -> Unit
) {
    var styleIndex by remember { mutableStateOf(currentStyleIndex) }
    var colorHex by remember { mutableStateOf(currentColorHex) }
    var subColorHex by remember { mutableStateOf(currentSubColorHex) }
    var transparency by remember { mutableStateOf(1.0f - currentAlpha) }

    val presetColors = listOf(
        "#FFFFFF", "#000000", "#FF5252", "#FF4081", "#E040FB",
        "#7C4DFF", "#536DFE", "#448AFF", "#40C4FF", "#18FFFF",
        "#64FFDA", "#69F0AE", "#B2FF59", "#EEFF41", "#FFFF00",
        "#FFD740", "#FFAB40", "#FF6E40"
    )

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        // Live Preview Model
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val imageRes = when (styleIndex) {
                0 -> com.example.otweak.R.drawable.clock_style_2 
                1 -> com.example.otweak.R.drawable.clock_style_1 
                else -> com.example.otweak.R.drawable.clock_style_3 
            }
            androidx.compose.foundation.Image(
                painter = painterResource(id = imageRes),
                contentDescription = "Clock Style Preview",
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit
            )
        }

        // Clock Style
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Clock Layout", style = GlassTheme.typography.bodyPrimary, color = GlassTheme.colors.textPrimary, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(3) { index ->
                    val isSelected = styleIndex == index
                    
                    Box(
                        modifier = Modifier
                            .height(42.dp)
                            .clip(RoundedCornerShape(50)) // Pill shape
                            .background(if (isSelected) GlassTheme.colors.accent.copy(alpha = 0.2f) else GlassTheme.colors.surfaceVariant)
                            .border(
                                1.dp,
                                if (isSelected) GlassTheme.colors.accent else GlassTheme.colors.border,
                                RoundedCornerShape(50)
                            )
                            .clickable { styleIndex = index }
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Style ${index + 1}",
                            color = if (isSelected) GlassTheme.colors.accent else GlassTheme.colors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Primary Color
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Primary Clock Color", style = GlassTheme.typography.bodyPrimary, color = GlassTheme.colors.textPrimary, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(presetColors.size) { index ->
                    val cHex = presetColors[index]
                    ColorPickerCircle(
                        colorHex = cHex,
                        isSelected = colorHex == cHex,
                        onClick = { colorHex = cHex }
                    )
                }
            }
        }

        // Secondary Color
        val hasTwoColors = styleIndex == 1 || styleIndex == 2
        if (hasTwoColors) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Secondary Color (Date/Weather)", style = GlassTheme.typography.bodyPrimary, color = GlassTheme.colors.textPrimary, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(presetColors.size) { index ->
                        val cHex = presetColors[index]
                        ColorPickerCircle(
                            colorHex = cHex,
                            isSelected = subColorHex == cHex,
                            onClick = { subColorHex = cHex }
                        )
                    }
                }
            }
        }

        // Transparency Slider
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Transparency", style = GlassTheme.typography.bodyPrimary, color = GlassTheme.colors.textPrimary, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                Text("${(transparency * 100).toInt()}%", style = GlassTheme.typography.bodySecondary, color = GlassTheme.colors.textSecondary)
            }
            Slider(
                value = transparency,
                onValueChange = { transparency = it },
                valueRange = 0.0f..0.9f,
                colors = SliderDefaults.colors(
                    thumbColor = GlassTheme.colors.accent,
                    activeTrackColor = GlassTheme.colors.accent.copy(alpha = 0.7f),
                    inactiveTrackColor = GlassTheme.colors.surfaceVariant
                )
            )
        }

        GlassButton(
            text = "Apply Changes",
            onClick = { onCustomizationChanged(styleIndex, colorHex, subColorHex, 1.0f - transparency) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ColorPickerCircle(colorHex: String, isSelected: Boolean, onClick: () -> Unit) {
    val color = try {
        Color(android.graphics.Color.parseColor(colorHex))
    } catch (e: Exception) {
        Color.White
    }

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                3.dp,
                if (isSelected) GlassTheme.colors.accent else GlassTheme.colors.border,
                CircleShape
            )
            .clickable(onClick = onClick)
    )
}
