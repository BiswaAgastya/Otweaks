package com.example.otweak

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.otweak.ui.glass.GlassButton
import com.example.otweak.ui.glass.GlassIconButton
import com.example.otweak.ui.glass.GlassImageButton
import com.example.otweak.ui.glass.GlassTheme
import com.example.otweak.ui.glass.GlassTopBar
import com.example.otweak.ui.glass.PremiumBackground
import com.example.otweak.ui.main.OTweakMainScreen
import com.example.otweak.ui.main.ShizukuOnboardingScreen
import com.example.otweak.ui.main.TelegramOnboardingScreen

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Handle if needed
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        
        TweakRepository.init(this)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsState()
            
            val appThemeColor by viewModel.appThemeColor.collectAsState()
            
            // For glass theme, map themeMode to dark/light explicitly if needed
            // Currently GlassTheme automatically uses isSystemInDarkTheme(), 
            // but we can override it if the user forced Dark Mode.
            val isDark = when (themeMode) {
                1 -> false // Light
                2 -> true // Dark
                else -> androidx.compose.foundation.isSystemInDarkTheme() // Auto
            }

            GlassTheme(darkTheme = isDark, appThemeColor = appThemeColor) {
                var showSplash by remember { mutableStateOf(true) }

                androidx.compose.animation.AnimatedContent(
                    targetState = showSplash,
                    transitionSpec = {
                        if (targetState) {
                            androidx.compose.animation.fadeIn() togetherWith androidx.compose.animation.fadeOut()
                        } else {
                            (androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(500)) + 
                             androidx.compose.animation.scaleIn(initialScale = 0.8f, animationSpec = androidx.compose.animation.core.tween(500))) togetherWith 
                            androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(300))
                        }
                    },
                    label = "SplashTransition"
                ) { isSplash ->
                    if (isSplash) {
                        com.example.otweak.ui.main.OTweakSplashScreen(
                            onAnimationFinish = { showSplash = false }
                        )
                    } else {
                        PremiumBackground {
                            OTweakApp(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        ShizukuManager.checkAvailability()
        ShizukuManager.checkPermission()
    }
}

@Composable
fun OTweakApp(viewModel: MainViewModel = viewModel()) {
    val isShizukuAvailable by viewModel.isShizukuAvailable.collectAsState()
    val hasPermission by viewModel.hasPermission.collectAsState()
    val isGlowEffectEnabled by viewModel.isGlowEffectEnabled.collectAsState()
    val isWidgetTransparencyEnabled by viewModel.isWidgetTransparencyEnabled.collectAsState()
    val isForceRotateDisabled by viewModel.isForceRotateDisabled.collectAsState()
    val isClockSecondsEnabled by viewModel.isClockSecondsEnabled.collectAsState()
    val isFullScreenAodEnabled by viewModel.isFullScreenAodEnabled.collectAsState()
    val isLoadingFullScreenAod by viewModel.isLoadingFullScreenAod.collectAsState()
    val clockStyleIndex by viewModel.clockStyleIndex.collectAsState()
    val clockColorHex by viewModel.clockColorHex.collectAsState()
    val clockSubColorHex by viewModel.clockSubColorHex.collectAsState()
    val clockAlpha by viewModel.clockAlpha.collectAsState()
    val isTermsAccepted by viewModel.isTermsAccepted.collectAsState()
    val isTelegramJoined by viewModel.isTelegramJoined.collectAsState()
    val updateAvailable by viewModel.updateAvailable.collectAsState()
    val updateUrl by viewModel.updateUrl.collectAsState()
    val updateReleaseNotes by viewModel.updateReleaseNotes.collectAsState()
    var updateDialogDismissed by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            viewModel.refreshTweakStatuses()
        }
    }

    if (!isTermsAccepted) {
        AlertDialog(
            onDismissRequest = { /* Cannot dismiss */ },
            title = { Text("Terms & Conditions", fontWeight = FontWeight.Bold, color = GlassTheme.colors.textPrimary) },
            text = {
                Text(
                    "Origin Tweaks modifies deep system settings using Shizuku. " +
                    "Incorrect use may cause system instability or unexpected behavior. " +
                    "By proceeding, you agree that you use this application entirely at your own risk and the developer is not responsible for any damage to your device.",
                    color = GlassTheme.colors.textSecondary
                )
            },
            confirmButton = {
                GlassButton(text = "I Accept", onClick = { viewModel.acceptTerms() })
            },
            dismissButton = {
                GlassButton(text = "Decline & Exit", onClick = { (context as? ComponentActivity)?.finish() }, primary = false)
            },
            properties = androidx.compose.ui.window.DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
            containerColor = GlassTheme.colors.background,
            titleContentColor = GlassTheme.colors.textPrimary,
            textContentColor = GlassTheme.colors.textSecondary
        )
    }

    if (updateAvailable && !updateDialogDismissed && updateUrl != null) {
        AlertDialog(
            onDismissRequest = { updateDialogDismissed = true },
            title = { Text("Update Available!", fontWeight = FontWeight.Bold, color = GlassTheme.colors.textPrimary) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        "What's New:\n\n${updateReleaseNotes ?: "Bug fixes and performance improvements."}",
                        color = GlassTheme.colors.textSecondary
                    )
                }
            },
            confirmButton = {
                GlassButton(text = "Download", onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(updateUrl)))
                    updateDialogDismissed = true
                })
            },
            dismissButton = {
                GlassButton(text = "Later", onClick = { updateDialogDismissed = true }, primary = false)
            },
            containerColor = GlassTheme.colors.background,
            titleContentColor = GlassTheme.colors.textPrimary,
            textContentColor = GlassTheme.colors.textSecondary
        )
    }



    Column(modifier = Modifier.fillMaxSize()) {
        if (isTelegramJoined && hasPermission) {
            GlassTopBar(
                title = "Origin Tweaks",
                subtitle = "v1.2 BETA",
                appIcon = R.drawable.app_icon,
                actions = {
                    GlassImageButton(
                        iconRes = R.drawable.ic_youtube_logo,
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com/@origin_os07?si=I1eoHsTx9CAsMzbk")))
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    GlassImageButton(
                        iconRes = R.drawable.ic_telegram_logo,
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/OOSSupport")))
                        }
                    )
                }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            AnimatedContent(
                targetState = Triple(isTelegramJoined, isShizukuAvailable, hasPermission),
                transitionSpec = {
                    slideInHorizontally { width -> width } + fadeIn() togetherWith slideOutHorizontally { width -> -width } + fadeOut()
                },
                label = "MainScreenTransition"
            ) { (telegramJoined, shizukuAvail, permissionGranted) ->
                if (!telegramJoined) {
                    TelegramOnboardingScreen(viewModel)
                } else if (!shizukuAvail || !permissionGranted) {
                    ShizukuOnboardingScreen(
                        isShizukuAvailable = shizukuAvail,
                        hasPermission = permissionGranted,
                        onRequestPermission = { viewModel.requestShizukuPermission() }
                    )
                } else {
                    OTweakMainScreen(
                        viewModel = viewModel,
                        isGlowEffectEnabled = isGlowEffectEnabled,
                        isWidgetTransparencyEnabled = isWidgetTransparencyEnabled,
                        isForceRotateDisabled = isForceRotateDisabled,
                        isClockSecondsEnabled = isClockSecondsEnabled,
                        isFullScreenAodEnabled = isFullScreenAodEnabled,
                        isLoadingFullScreenAod = isLoadingFullScreenAod,
                        clockStyleIndex = clockStyleIndex,
                        clockColorHex = clockColorHex,
                        clockSubColorHex = clockSubColorHex,
                        clockAlpha = clockAlpha
                    )
                }
            }
        }
    }
}
