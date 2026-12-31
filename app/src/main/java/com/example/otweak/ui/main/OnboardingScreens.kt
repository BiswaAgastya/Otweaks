package com.example.otweak.ui.main

import android.content.Intent
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import com.example.otweak.MainViewModel
import com.example.otweak.R
import com.example.otweak.ui.glass.GlassButton
import com.example.otweak.ui.glass.GlassCard
import com.example.otweak.ui.glass.GlassTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TelegramOnboardingScreen(viewModel: MainViewModel) {
    val clickedSupport by viewModel.clickedSupport.collectAsState()
    val clickedHub by viewModel.clickedHub.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var loadingSupport by remember { mutableStateOf(false) }
    var loadingHub by remember { mutableStateOf(false) }

    val allClicked = clickedSupport && clickedHub

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlassCard {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Overlapping Images
                Row(horizontalArrangement = Arrangement.spacedBy((-16).dp), modifier = Modifier.padding(bottom = 24.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.g1),
                        contentDescription = null,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .border(2.dp, GlassTheme.colors.surface, CircleShape)
                            .zIndex(1f)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.g2),
                        contentDescription = null,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .border(2.dp, GlassTheme.colors.surface, CircleShape)
                            .zIndex(2f)
                    )
                }
                
                Text(
                    text = "Welcome to\nOrigin Tweaks",
                    style = GlassTheme.typography.h1,
                    color = GlassTheme.colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "To proceed, please join our 2 Telegram communities for the latest updates and support.",
                    style = GlassTheme.typography.bodyPrimary,
                    color = GlassTheme.colors.textSecondary,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(32.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    if (loadingSupport) {
                        Row(modifier = Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = GlassTheme.colors.accent, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Verifying...", color = GlassTheme.colors.textSecondary)
                        }
                    } else {
                        GlassButton(
                            text = if (clickedSupport) "Joined Support Group ✓" else "Join Support Group",
                            onClick = {
                                if (!clickedSupport) {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/OOSSupport")))
                                    scope.launch {
                                        loadingSupport = true
                                        delay(5000)
                                        viewModel.markSupportClicked()
                                        loadingSupport = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !clickedSupport,
                            primary = !clickedSupport
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    if (loadingHub) {
                        Row(modifier = Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = GlassTheme.colors.accent, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Verifying...", color = GlassTheme.colors.textSecondary)
                        }
                    } else {
                        GlassButton(
                            text = if (clickedHub) "Joined Updates Channel ✓" else "Join Updates Channel",
                            onClick = {
                                if (!clickedHub) {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/OOSHub")))
                                    scope.launch {
                                        loadingHub = true
                                        delay(5000)
                                        viewModel.markHubClicked()
                                        loadingHub = false
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !clickedHub,
                            primary = !clickedHub
                        )
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))

                GlassButton(
                    text = "CONTINUE TO APP",
                    onClick = { viewModel.completeTelegramOnboarding() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = allClicked,
                    primary = true
                )
            }
        }
    }
}

@Composable
fun ShizukuOnboardingScreen(isShizukuAvailable: Boolean, hasPermission: Boolean, onRequestPermission: () -> Unit) {
    val context = LocalContext.current
    var askedInstalled by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlassCard {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!isShizukuAvailable && !askedInstalled) {
                    Text(
                        "Shizuku Required",
                        style = GlassTheme.typography.h2,
                        color = GlassTheme.colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Origin Tweaks uses Shizuku to modify deep system settings without needing root. Have you installed Shizuku?",
                        style = GlassTheme.typography.bodyPrimary,
                        color = GlassTheme.colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                        GlassButton(
                            text = "Yes, I have it",
                            onClick = { askedInstalled = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                        GlassButton(
                            text = "No, get from GitHub",
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/RikkaApps/Shizuku/releases"))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            primary = false
                        )
                    }
                } else {
                    Text(
                        "Start Shizuku",
                        style = GlassTheme.typography.h2,
                        color = GlassTheme.colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    var isVideoFullScreen by remember { mutableStateOf(false) }

                    if (isVideoFullScreen) {
                        androidx.compose.ui.window.Dialog(
                            onDismissRequest = { isVideoFullScreen = false },
                            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
                        ) {
                            Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                                AndroidView(
                                    factory = { ctx ->
                                        VideoView(ctx).apply {
                                            setVideoURI(Uri.parse("android.resource://${ctx.packageName}/raw/guide"))
                                            
                                            val mediaController = MediaController(ctx)
                                            mediaController.setAnchorView(this)
                                            setMediaController(mediaController)
                                            
                                            setOnPreparedListener { mp -> 
                                                mp.isLooping = true 
                                                mp.setVolume(0f, 0f)
                                                start()
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }

                    // Video Player
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f/9f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(Uri.parse("android.resource://${ctx.packageName}/raw/guide"))
                                    setOnPreparedListener { mp -> 
                                        mp.isLooping = true 
                                        mp.setVolume(0f, 0f)
                                        start()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(modifier = Modifier.fillMaxSize().clickable { isVideoFullScreen = true })
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                    
                    if (!isShizukuAvailable) {
                        Text(
                            "Please follow the video guide to start Shizuku on your device.",
                            style = GlassTheme.typography.bodySecondary,
                            color = GlassTheme.colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        GlassButton(
                            text = "Launch Shizuku App",
                            onClick = {
                                val intent = context.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
                                if (intent != null) {
                                    context.startActivity(intent)
                                } else {
                                    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/RikkaApps/Shizuku/releases"))
                                    context.startActivity(webIntent)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else if (!hasPermission) {
                        Text(
                            "Shizuku is running! Now grant permission to Origin Tweaks.",
                            style = GlassTheme.typography.bodySecondary,
                            color = GlassTheme.colors.accent,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        GlassButton(
                            text = "Grant Permission",
                            onClick = onRequestPermission,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
