package com.example.otweak

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import org.json.JSONObject

class MainViewModel : ViewModel() {
    val isShizukuAvailable = ShizukuManager.isShizukuAvailable
    val hasPermission = ShizukuManager.hasPermission

    private val _isTermsAccepted = MutableStateFlow(TweakRepository.isTermsAccepted())
    val isTermsAccepted: StateFlow<Boolean> = _isTermsAccepted.asStateFlow()

    private val _isTelegramJoined = MutableStateFlow(TweakRepository.isTelegramJoined())
    val isTelegramJoined: StateFlow<Boolean> = _isTelegramJoined.asStateFlow()

    private val _clickedSupport = MutableStateFlow(false)
    val clickedSupport: StateFlow<Boolean> = _clickedSupport.asStateFlow()

    private val _clickedHub = MutableStateFlow(false)
    val clickedHub: StateFlow<Boolean> = _clickedHub.asStateFlow()

    val isGlowEffectEnabled: StateFlow<Boolean> = TweakRepository.isGlowEffectEnabled
    val isWidgetTransparencyEnabled: StateFlow<Boolean> = TweakRepository.isWidgetTransparencyEnabled
    val isForceRotateDisabled: StateFlow<Boolean> = TweakRepository.isForceRotateDisabled
    val isClockSecondsEnabled: StateFlow<Boolean> = TweakRepository.isClockSecondsEnabled
    val isFullScreenAodEnabled: StateFlow<Boolean> = TweakRepository.isFullScreenAodEnabled
    
    private val _isLoadingFullScreenAod = MutableStateFlow(false)
    val isLoadingFullScreenAod: StateFlow<Boolean> = _isLoadingFullScreenAod.asStateFlow()
    
    val clockStyleIndex = TweakRepository.clockStyleIndex
    val clockColorHex = TweakRepository.clockColorHex
    val clockSubColorHex = TweakRepository.clockSubColorHex
    val clockAlpha = TweakRepository.clockAlpha

    private val _updateAvailable = MutableStateFlow(false)
    val updateAvailable: StateFlow<Boolean> = _updateAvailable.asStateFlow()
    
    private val _updateUrl = MutableStateFlow<String?>(null)
    val updateUrl: StateFlow<String?> = _updateUrl.asStateFlow()
    
    private val _updateReleaseNotes = MutableStateFlow<String?>(null)
    val updateReleaseNotes: StateFlow<String?> = _updateReleaseNotes.asStateFlow()

    private val _updateCheckMessage = MutableStateFlow<String?>(null)
    val updateCheckMessage: StateFlow<String?> = _updateCheckMessage.asStateFlow()

    val themeMode = TweakRepository.themeMode
    val appThemeColor = TweakRepository.appThemeColor
    val frameInterpolation = TweakRepository.frameInterpolation

    init {
        checkForUpdates()
    }

    private fun checkForUpdates(manual: Boolean = false) {
        if (manual) _updateCheckMessage.value = "Checking for updates..."
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val url = java.net.URL("https://api.github.com/repos/Astreas-Core/otweak/releases/latest")
                val connection = url.openConnection() as java.net.HttpURLConnection
                connection.requestMethod = "GET"
                connection.setRequestProperty("Accept", "application/vnd.github.v3+json")
                if (connection.responseCode == 200) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val jsonObject = JSONObject(response)
                    val tagName = jsonObject.getString("tag_name")
                    val currentVersion = BuildConfig.VERSION_NAME
                    
                    val cleanTagName = tagName.removePrefix("v")
                    val cleanCurrent = currentVersion.removePrefix("v")
                    
                    val rParts = cleanTagName.split(".").map { it.toIntOrNull() ?: 0 }
                    val lParts = cleanCurrent.split(".").map { it.toIntOrNull() ?: 0 }
                    
                    var isNewer = false
                    val length = maxOf(rParts.size, lParts.size)
                    for (i in 0 until length) {
                        val r = rParts.getOrNull(i) ?: 0
                        val l = lParts.getOrNull(i) ?: 0
                        if (r > l) {
                            isNewer = true
                            break
                        }
                        if (r < l) {
                            break
                        }
                    }
                    
                    if (isNewer) {
                        _updateAvailable.value = true
                        _updateUrl.value = jsonObject.getString("html_url")
                        _updateReleaseNotes.value = jsonObject.optString("body", "No release notes provided.")
                        if (manual) _updateCheckMessage.value = "Update available! v$cleanTagName"
                    } else {
                        if (manual) _updateCheckMessage.value = "You are on the latest version."
                    }
                } else {
                    if (manual) _updateCheckMessage.value = "Failed to check for updates."
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (manual) _updateCheckMessage.value = "Error checking for updates."
            }
        }
    }

    fun manualCheckForUpdates() {
        checkForUpdates(true)
    }

    fun clearUpdateMessage() {
        _updateCheckMessage.value = null
    }

    fun requestShizukuPermission() {
        ShizukuManager.requestPermission()
    }

    fun refreshTweakStatuses() {
        viewModelScope.launch {
            if (ShizukuManager.hasPermission.value) {
                TweakRepository.applySavedSettings()
                TweakRepository.checkGlowEffectStatus()
                TweakRepository.checkWidgetTransparencyStatus()
                TweakRepository.checkForceRotateStatus()
                TweakRepository.checkClockSecondsStatus()
                TweakRepository.checkFullScreenAodStatus()
                TweakRepository.checkClockCustomization()
            }
        }
    }

    fun acceptTerms() {
        TweakRepository.setTermsAccepted(true)
        _isTermsAccepted.value = true
    }

    fun markSupportClicked() { _clickedSupport.value = true }
    fun markHubClicked() { _clickedHub.value = true }

    fun completeTelegramOnboarding() {
        TweakRepository.setTelegramJoined(true)
        _isTelegramJoined.value = true
    }

    fun setGlowEffect(enabled: Boolean) {
        viewModelScope.launch {
            TweakRepository.setGlowEffect(enabled)
        }
    }

    fun setWidgetTransparency(enabled: Boolean) {
        viewModelScope.launch {
            TweakRepository.setWidgetTransparency(enabled)
        }
    }

    fun setForceRotateDisabled(disabled: Boolean) {
        viewModelScope.launch {
            TweakRepository.setForceRotateDisabled(disabled)
        }
    }

    fun setClockSecondsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            TweakRepository.setClockSecondsEnabled(enabled)
        }
    }

    fun setFullScreenAodEnabled(enabled: Boolean) {
        viewModelScope.launch {
            _isLoadingFullScreenAod.value = true
            TweakRepository.setFullScreenAodEnabled(enabled)
            _isLoadingFullScreenAod.value = false
        }
    }

    fun resetAodToDefaults(onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoadingFullScreenAod.value = true
            val result = TweakRepository.resetAodToDefaults()
            _isLoadingFullScreenAod.value = false
            onResult(result.isSuccess)
        }
    }

    fun setClockCustomization(styleIndex: Int, colorHex: String, subColorHex: String, alpha: Float, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = TweakRepository.setClockCustomization(styleIndex, colorHex, subColorHex, alpha)
            onResult(result.isSuccess)
        }
    }

    fun setThemeMode(mode: Int) {
        TweakRepository.setThemeMode(mode)
    }

    fun setAppThemeColor(colorName: String) {
        TweakRepository.setAppThemeColor(colorName)
    }

    fun setFrameInterpolation(value: String, commandValue: String) {
        viewModelScope.launch {
            TweakRepository.setFrameInterpolation(value, commandValue)
        }
    }

    fun runDex2oatCompile(context: android.content.Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val notificationManager = context.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                val channel = android.app.NotificationChannel(
                    "otweak_perf",
                    "Performance Notifications",
                    android.app.NotificationManager.IMPORTANCE_LOW
                )
                notificationManager.createNotificationChannel(channel)
            }

            val builder = androidx.core.app.NotificationCompat.Builder(context, "otweak_perf")
                .setSmallIcon(R.drawable.app_icon)
                .setContentTitle("Compiling apps...")
                .setContentText("Dex2oat optimization is running")
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_LOW)
                .setOngoing(true)
                .setProgress(0, 0, true)

            try {
                notificationManager.notify(1001, builder.build())
            } catch (e: SecurityException) {}

            val result = TweakRepository.runDex2OatCompile { current, total, pkg ->
                builder.setProgress(total, current, false)
                builder.setContentText("Compiling ($current/$total): $pkg")
                try {
                    notificationManager.notify(1001, builder.build())
                } catch (e: SecurityException) {}
            }
            
            if (result.isSuccess) {
                builder.setContentTitle("complete!")
                    .setContentText("Dex2oat compile completed!")
                    .setOngoing(false)
                    .setProgress(0, 0, false)
                    .setAutoCancel(true)
                try {
                    notificationManager.notify(1001, builder.build())
                } catch (e: SecurityException) {}
            } else {
                builder.setContentTitle("Failed")
                    .setContentText("Dex2oat compilation failed.")
                    .setOngoing(false)
                    .setProgress(0, 0, false)
                    .setAutoCancel(true)
                try {
                    notificationManager.notify(1001, builder.build())
                } catch (e: SecurityException) {}
            }
        }
    }
}
