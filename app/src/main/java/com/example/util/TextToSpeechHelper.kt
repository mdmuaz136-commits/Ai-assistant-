package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.local.PersonaPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

data class TtsState(
    val isSpeaking: Boolean = false,
    val currentlySpeakingId: String? = null,
    val isTtsInitialized: Boolean = false,
    val isAutoSpeakEnabled: Boolean = true,
    val speechRate: Float = 1.0f,
    val speechPitch: Float = 1.0f
)

class TextToSpeechHelper(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private val prefs = PersonaPreferences(context)
    private val _state = MutableStateFlow(
        TtsState(
            isAutoSpeakEnabled = prefs.isAutoSpeakEnabled(),
            speechRate = prefs.getSpeechRate(),
            speechPitch = prefs.getSpeechPitch()
        )
    )
    val state: StateFlow<TtsState> = _state.asStateFlow()

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (e: Exception) {
            Log.e("TtsHelper", "Error initializing TTS: ${e.message}")
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val banglaLocale = Locale("bn", "BD")
            val langResult = tts?.setLanguage(banglaLocale)

            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.language = Locale.US
            }

            tts?.setSpeechRate(_state.value.speechRate)
            tts?.setPitch(_state.value.speechPitch)

            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _state.update { it.copy(isSpeaking = true, currentlySpeakingId = utteranceId) }
                }

                override fun onDone(utteranceId: String?) {
                    _state.update { it.copy(isSpeaking = false, currentlySpeakingId = null) }
                }

                override fun onError(utteranceId: String?) {
                    _state.update { it.copy(isSpeaking = false, currentlySpeakingId = null) }
                }
            })

            _state.update { it.copy(isTtsInitialized = true) }
        }
    }

    fun setSpeechRate(rate: Float) {
        val clampedRate = rate.coerceIn(0.5f, 2.0f)
        tts?.setSpeechRate(clampedRate)
        prefs.setSpeechRate(clampedRate)
        _state.update { it.copy(speechRate = clampedRate) }
    }

    fun setSpeechPitch(pitch: Float) {
        val clampedPitch = pitch.coerceIn(0.5f, 2.0f)
        tts?.setPitch(clampedPitch)
        prefs.setSpeechPitch(clampedPitch)
        _state.update { it.copy(speechPitch = clampedPitch) }
    }

    fun setAutoSpeak(enabled: Boolean) {
        prefs.setAutoSpeakEnabled(enabled)
        _state.update { it.copy(isAutoSpeakEnabled = enabled) }
    }

    fun speak(text: String, messageId: String = System.currentTimeMillis().toString()) {
        if (text.isBlank() || tts == null) return

        // Clean markdown characters for natural audio speech
        val cleanText = text
            .replace(Regex("""```[\s\S]*?```"""), " কোড ব্লক বাদ দেওয়া হয়েছে ")
            .replace("**", "")
            .replace("`", "")
            .replace("#", "")
            .replace("*", "")
            .replace("_", "")
            .replace("•", "")
            .trim()

        if (cleanText.isBlank()) return

        stop()

        val hasBangla = cleanText.any { it in '\u0980'..'\u09FF' }
        if (hasBangla) {
            tts?.language = Locale("bn", "BD")
        } else {
            tts?.language = Locale.US
        }

        tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, messageId)
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {}
        _state.update { it.copy(isSpeaking = false, currentlySpeakingId = null) }
    }

    fun shutdown() {
        try {
            stop()
            tts?.shutdown()
        } catch (_: Exception) {}
        tts = null
    }
}
