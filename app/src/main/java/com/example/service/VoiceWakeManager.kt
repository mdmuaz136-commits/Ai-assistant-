package com.example.service

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class VoiceWakeUiState(
    val isRunning: Boolean = false,
    val isFeatureEnabled: Boolean = false,
    val isLockScreenEnabled: Boolean = true,
    val isAutoTtsEnabled: Boolean = true,
    val lastDetectedWakeWord: String? = null,
    val lastError: String? = null,
    val showWakeWordSheet: Boolean = false
)

object VoiceWakeManager {

    private const val PREFS_NAME = "newton_voice_wake_prefs"
    private const val KEY_ENABLED = "key_voice_wake_enabled"
    private const val KEY_LOCK_SCREEN = "key_lock_screen_enabled"
    private const val KEY_AUTO_TTS = "key_auto_tts_enabled"

    private val _uiState = MutableStateFlow(VoiceWakeUiState())
    val uiState: StateFlow<VoiceWakeUiState> = _uiState.asStateFlow()

    fun init(context: Context) {
        try {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val enabled = prefs.getBoolean(KEY_ENABLED, false)
            val lockScreen = prefs.getBoolean(KEY_LOCK_SCREEN, true)
            val autoTts = prefs.getBoolean(KEY_AUTO_TTS, true)

            _uiState.update {
                it.copy(
                    isFeatureEnabled = enabled,
                    isLockScreenEnabled = lockScreen,
                    isAutoTtsEnabled = autoTts
                )
            }

            if (enabled) {
                val hasAudioPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED

                if (hasAudioPermission) {
                    startService(context)
                } else {
                    _uiState.update { it.copy(isRunning = false) }
                }
            }
        } catch (_: Exception) {}
    }

    fun setShowWakeWordSheet(show: Boolean) {
        _uiState.update { it.copy(showWakeWordSheet = show) }
    }

    fun toggleVoiceWake(context: Context, enable: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_ENABLED, enable).apply()
        _uiState.update { it.copy(isFeatureEnabled = enable, lastError = null) }

        if (enable) {
            val hasAudioPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED

            if (hasAudioPermission) {
                startService(context)
            } else {
                _uiState.update { it.copy(lastError = "মাইক্রোফোন পারমিশন মঞ্জুর করা হয়নি") }
            }
        } else {
            stopService(context)
        }
    }

    fun toggleLockScreenSupport(context: Context, enable: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_LOCK_SCREEN, enable).apply()
        _uiState.update { it.copy(isLockScreenEnabled = enable) }
    }

    fun toggleAutoTts(context: Context, enable: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_AUTO_TTS, enable).apply()
        _uiState.update { it.copy(isAutoTtsEnabled = enable) }
    }

    fun startService(context: Context) {
        try {
            val intent = Intent(context, NewtonVoiceWakeService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(lastError = e.localizedMessage ?: "সার্ভিস চালু করা যায়নি") }
        }
    }

    fun stopService(context: Context) {
        try {
            val intent = Intent(context, NewtonVoiceWakeService::class.java)
            context.stopService(intent)
        } catch (_: Exception) {}
        _uiState.update { it.copy(isRunning = false) }
    }

    internal fun setServiceRunning(running: Boolean) {
        _uiState.update { it.copy(isRunning = running) }
    }

    internal fun recordWakeEvent(text: String) {
        _uiState.update { it.copy(lastDetectedWakeWord = text) }
    }

    internal fun setLastError(error: String?) {
        _uiState.update { it.copy(lastError = error) }
    }
}
