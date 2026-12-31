package com.example.otweak.ui.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.otweak.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import com.example.otweak.BuildConfig
import com.example.otweak.MainViewModel
import com.example.otweak.ui.glass.GlassButton
import com.example.otweak.ui.glass.GlassCard
import com.example.otweak.ui.glass.GlassIconButton
import com.example.otweak.ui.glass.GlassSurface
import com.example.otweak.ui.glass.GlassSwitch
import com.example.otweak.ui.glass.GlassTheme
import com.example.otweak.ui.glass.PremiumBackground

@Composable
fun SettingsContent(
    viewModel: MainViewModel,
    onTelegramClick: (String) -> Unit
) {
    val themeMode by viewModel.themeMode.collectAsState()
    val appThemeColor by viewModel.appThemeColor.collectAsState()
    val updateAvailable by viewModel.updateAvailable.collectAsState()
    val updateCheckMessage by viewModel.updateCheckMessage.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Appearance",
            style = GlassTheme.typography.title,
            color = GlassTheme.colors.accent,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        GlassCard {
            SettingsItem(
                icon = Icons.Default.DarkMode,
                title = "Dark Theme",
                description = "Enable dark mode for the app interface",
                control = {
                    GlassSwitch(
                        checked = themeMode == 2,
                        onCheckedChange = { isDark ->
                            viewModel.setThemeMode(if (isDark) 2 else 1)
                        }
                    )
                }
            )
        }

        Text(
            text = "Theme Accent",
            style = GlassTheme.typography.title,
            color = GlassTheme.colors.accent,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp)
        )
        
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val themes = listOf("Blue", "Pink", "Green", "Purple", "Orange", "Red")
                val colors = listOf(
                    Color(0xFF4263EB), // Blue
                    Color(0xFFE64980), // Pink
                    Color(0xFF40C057), // Green
                    Color(0xFFBE4BDB), // Purple
                    Color(0xFFFD7E14), // Orange
                    Color(0xFFFA5252)  // Red
                )
                
                themes.forEachIndexed { index, themeName ->
                    val isSelected = appThemeColor == themeName
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colors[index])
                            .border(
                                3.dp,
                                if (isSelected) Color.White else Color.Transparent,
                                CircleShape
                            )
                            .clickable { viewModel.setAppThemeColor(themeName) }
                    )
                }
            }
        }

        Text(
            text = "About",
            style = GlassTheme.typography.title,
            color = GlassTheme.colors.accent,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp)
        )

        GlassCard {
            SettingsItem(
                imageRes = R.drawable.exquisite_pfp,
                title = "Mr.Exquisite",
                description = "Main Developer",
                onClick = { /* Add link if provided later */ }
            )
            
            SettingsItem(
                imageRes = R.drawable.fahim_pfp,
                title = "FAHIM \uD83D\uDDE3\uFE0F",
                description = "Credit",
                onClick = { /* Add link if provided later */ }
            )
            
            SettingsItem(
                imageRes = R.drawable.biswa_pfp,
                title = "Biswa Agastya",
                description = "Credit",
                onClick = { /* Add link if provided later */ }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.clearUpdateMessage()
                        viewModel.manualCheckForUpdates()
                    }
                    .padding(vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Update, contentDescription = null, tint = GlassTheme.colors.textPrimary)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Check for Updates", style = GlassTheme.typography.bodyPrimary.copy(fontWeight = FontWeight.SemiBold), color = GlassTheme.colors.textPrimary)
                        Text("Current version: ${BuildConfig.VERSION_NAME}", style = GlassTheme.typography.bodySecondary, color = GlassTheme.colors.textSecondary)
                    }
                }
                
                if (updateCheckMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 40.dp)) {
                        if (updateCheckMessage == "Checking for updates...") {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = GlassTheme.colors.accent, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = updateCheckMessage ?: "",
                            style = GlassTheme.typography.label,
                            color = if (updateAvailable) GlassTheme.colors.accent else GlassTheme.colors.textSecondary
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector? = null,
    imageRes: Int? = null,
    title: String,
    description: String,
    control: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (imageRes != null) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = imageRes),
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(16.dp))
            } else if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, tint = GlassTheme.colors.textPrimary)
                Spacer(modifier = Modifier.width(16.dp))
            }
            Column {
                Text(text = title, style = GlassTheme.typography.bodyPrimary.copy(fontWeight = FontWeight.SemiBold), color = GlassTheme.colors.textPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = description, style = GlassTheme.typography.bodySecondary, color = GlassTheme.colors.textSecondary)
            }
        }
        if (control != null) {
            Spacer(modifier = Modifier.width(16.dp))
            control()
        }
    }
}
