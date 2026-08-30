package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import java.util.Locale

class NewtonVoiceWakeService : Service() {

    private var speechRecognizer: SpeechRecognizer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var isListening = false
    private var shouldKeepRunning = true

    companion object {
        const val CHANNEL_ID = "newton_voice_wake_channel"
        const val NOTIFICATION_ID = 1001
        const val EXTRA_VOICE_LAUNCH = "extra_voice_launch"
        const val EXTRA_INITIAL_QUERY = "extra_initial_query"

        val WAKE_WORDS = listOf(
            "নিউটন", "newton", "hey newton", "হেই নিউটন", "hello newton", "হ্যালো নিউটন", "সহকারী"
        )
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = createNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        shouldKeepRunning = true
        VoiceWakeManager.setServiceRunning(true)
        startRecognitionLoop()

        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "নিউটন ব্যাকগ্রাউন্ড ভয়েস লিসেনার",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "ব্যাকগ্রাউন্ডে 'নিউটন' ওয়েক-ওয়ার্ড শনাক্তকরণের জন্য নোটিফিকেশন"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("নিউটন ব্যাকগ্রাউন্ড ভয়েস সক্রিয় 🎙️")
            .setContentText("'নিউটন' বা 'Hey Newton' বললেই অ্যাপ সক্রিয় হবে")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun startRecognitionLoop() {
        if (!shouldKeepRunning) return

        handler.post {
            try {
                if (speechRecognizer != null) {
                    try {
                        speechRecognizer?.destroy()
                    } catch (_: Exception) {}
                    speechRecognizer = null
                }

                if (!SpeechRecognizer.isRecognitionAvailable(this)) {
                    VoiceWakeManager.setLastError("ডিভাইসে স্পিচ রিকগনিশন উপলব্ধ নেই")
                    return@post
                }

                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            isListening = true
                        }

                        override fun onBeginningOfSpeech() {}
                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}

                        override fun onEndOfSpeech() {
                            isListening = false
                        }

                        override fun onError(error: Int) {
                            isListening = false
                            if (shouldKeepRunning) {
                                // Restart listening after a brief delay
                                handler.postDelayed({
                                    startRecognitionLoop()
                                }, 1000)
                            }
                        }

                        override fun onResults(results: Bundle?) {
                            isListening = false
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val recognized = matches?.firstOrNull()?.trim() ?: ""

                            if (recognized.isNotBlank()) {
                                handleRecognizedSpeech(recognized)
                            }

                            if (shouldKeepRunning) {
                                handler.postDelayed({
                                    startRecognitionLoop()
                                }, 500)
                            }
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val recognized = matches?.firstOrNull()?.trim() ?: ""
                            if (recognized.isNotBlank()) {
                                val containsWakeWord = WAKE_WORDS.any { recognized.contains(it, ignoreCase = true) }
                                if (containsWakeWord) {
                                    handleRecognizedSpeech(recognized)
                                }
                            }
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })
                }

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                }

                speechRecognizer?.startListening(intent)
            } catch (e: Exception) {
                if (shouldKeepRunning) {
                    handler.postDelayed({ startRecognitionLoop() }, 2000)
                }
            }
        }
    }

    private fun handleRecognizedSpeech(text: String) {
        val lowerText = text.lowercase(Locale.ROOT)
        val matchedWord = WAKE_WORDS.firstOrNull { lowerText.contains(it) }

        if (matchedWord != null) {
            // Extract the query after the wake word if any
            var query = ""
            val idx = lowerText.indexOf(matchedWord)
            if (idx != -1) {
                val after = text.substring(idx + matchedWord.length).trim(' ', ',', ':', '?', '!')
                if (after.isNotBlank()) {
                    query = after
                }
            }

            VoiceWakeManager.recordWakeEvent(text)

            // Wake up screen if locked or turned off
            try {
                val powerManager = getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
                val wakeLock = powerManager?.newWakeLock(
                    android.os.PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                            android.os.PowerManager.ACQUIRE_CAUSES_WAKEUP or
                            android.os.PowerManager.ON_AFTER_RELEASE,
                    "newton:LockScreenWakeLock"
                )
                wakeLock?.acquire(3000)
            } catch (_: Exception) {}

            // Launch MainActivity into foreground above lock screen
            val launchIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_VOICE_LAUNCH, true)
                putExtra(EXTRA_INITIAL_QUERY, query)
            }
            startActivity(launchIntent)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        shouldKeepRunning = false
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        } catch (_: Exception) {}
        speechRecognizer = null
        VoiceWakeManager.setServiceRunning(false)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
