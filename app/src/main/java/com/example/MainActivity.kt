package com.example

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.service.NewtonVoiceWakeService
import com.example.service.VoiceWakeManager
import com.example.ui.ChatScreen
import com.example.ui.ChatViewModel
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.MyApplicationTheme
import com.example.util.TextToSpeechHelper

class MainActivity : ComponentActivity() {

    private var initialVoiceQuery by mutableStateOf<String?>(null)
    private var triggerVoiceOverlayOnLaunch by mutableStateOf(false)
    private var isDeviceLockedState by mutableStateOf(false)
    private var ttsHelper: TextToSpeechHelper? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        try {
            VoiceWakeManager.init(applicationContext)
        } catch (_: Exception) {}

        try {
            ttsHelper = TextToSpeechHelper(this)
        } catch (_: Exception) {}

        try {
            configureLockScreenFlags(true)
            checkKeyguardStatus()
            handleVoiceIntent(intent)
        } catch (_: Exception) {}

        setContent {
            val chatViewModel: ChatViewModel = viewModel()
            val uiState by chatViewModel.uiState.collectAsStateWithLifecycle()
            val voiceWakeState by VoiceWakeManager.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (uiState.themeMode) {
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
                AppThemeMode.HIGH_CONTRAST -> true
                AppThemeMode.SYSTEM -> systemDark
            }

            val tts = remember { ttsHelper ?: TextToSpeechHelper(this@MainActivity) }

            DisposableEffect(Unit) {
                onDispose {
                    tts.stop()
                }
            }

            LaunchedEffect(voiceWakeState.isLockScreenEnabled) {
                configureLockScreenFlags(voiceWakeState.isLockScreenEnabled)
            }

            LaunchedEffect(initialVoiceQuery) {
                initialVoiceQuery?.let { query ->
                    if (query.isNotBlank()) {
                        chatViewModel.sendMessage(query)
                    }
                    initialVoiceQuery = null
                }
            }

            MyApplicationTheme(themeMode = uiState.themeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ChatScreen(
                        isDarkMode = isDark,
                        onToggleTheme = { chatViewModel.toggleTheme(isDark) },
                        initialTriggerVoiceInput = triggerVoiceOverlayOnLaunch,
                        onVoiceInputTriggerHandled = { triggerVoiceOverlayOnLaunch = false },
                        isDeviceLocked = isDeviceLockedState,
                        ttsHelper = tts,
                        viewModel = chatViewModel
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        checkKeyguardStatus()
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsHelper?.shutdown()
        ttsHelper = null
    }

    private fun checkKeyguardStatus() {
        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        isDeviceLockedState = keyguardManager?.isKeyguardLocked ?: false
    }

    private fun configureLockScreenFlags(enable: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(enable)
            setTurnScreenOn(enable)
        } else {
            @Suppress("DEPRECATION")
            if (enable) {
                window.addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                )
            } else {
                window.clearFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                )
            }
        }
        if (enable) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        checkKeyguardStatus()
        handleVoiceIntent(intent)
    }

    private fun handleVoiceIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(NewtonVoiceWakeService.EXTRA_VOICE_LAUNCH, false) == true) {
            val query = intent.getStringExtra(NewtonVoiceWakeService.EXTRA_INITIAL_QUERY)
            if (!query.isNullOrBlank()) {
                initialVoiceQuery = query
            } else {
                triggerVoiceOverlayOnLaunch = true
            }
        }
    }
}
