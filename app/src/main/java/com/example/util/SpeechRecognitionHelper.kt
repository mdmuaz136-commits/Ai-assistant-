package com.example.util

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

enum class SpeechLanguage(val code: String, val label: String) {
    BENGALI("bn-BD", "বাংলা"),
    ENGLISH("en-US", "English"),
    AUTO("", "স্বয়ংক্রিয় (Auto)")
}

data class SpeechRecognitionState(
    val isListening: Boolean = false,
    val spokenText: String = "",
    val rmsLevel: Float = 0f,
    val selectedLanguage: SpeechLanguage = SpeechLanguage.BENGALI,
    val error: String? = null
)

class SpeechRecognitionHelper(private val context: Context) {

    private var speechRecognizer: SpeechRecognizer? = null

    private val _state = MutableStateFlow(SpeechRecognitionState())
    val state: StateFlow<SpeechRecognitionState> = _state.asStateFlow()

    fun setLanguage(language: SpeechLanguage) {
        _state.update { it.copy(selectedLanguage = language) }
    }

    fun isRecognitionAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }

    fun startListening(onTextFinalized: (String) -> Unit) {
        if (!isRecognitionAvailable()) {
            _state.update {
                it.copy(
                    isListening = false,
                    error = "আপনার ডিভাইসে স্পিচ রিকগনিশন সেবা উপলব্ধ নেই।"
                )
            }
            return
        }

        stopListening()

        try {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _state.update { it.copy(isListening = true, error = null, spokenText = "") }
                    }

                    override fun onBeginningOfSpeech() {}

                    override fun onRmsChanged(rmsdB: Float) {
                        _state.update { it.copy(rmsLevel = rmsdB.coerceIn(0f, 10f)) }
                    }

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        _state.update { it.copy(isListening = false) }
                    }

                    override fun onError(errorCode: Int) {
                        val errorMessage = when (errorCode) {
                            SpeechRecognizer.ERROR_AUDIO -> "অডিও রেকর্ডিং ত্রুটি"
                            SpeechRecognizer.ERROR_CLIENT -> "ক্লায়েন্ট ত্রুটি"
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "মাইক্রোফোন পারমিশন প্রয়োজন"
                            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "নেটওয়ার্ক সমস্যা"
                            SpeechRecognizer.ERROR_NO_MATCH -> "কিছু শোনা যায়নি, আবার বলুন"
                            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "রিকগনাইজার ব্যস্ত"
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "কোনো কথা শোনা যায়নি"
                            else -> "স্পিচ সনাক্তকরণে সমস্যা হয়েছে ($errorCode)"
                        }
                        _state.update {
                            it.copy(
                                isListening = false,
                                rmsLevel = 0f,
                                error = if (errorCode == SpeechRecognizer.ERROR_NO_MATCH) null else errorMessage
                            )
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val recognized = matches?.firstOrNull() ?: ""
                        _state.update {
                            it.copy(
                                isListening = false,
                                spokenText = recognized,
                                rmsLevel = 0f
                            )
                        }
                        if (recognized.isNotBlank()) {
                            onTextFinalized(recognized)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val partial = matches?.firstOrNull() ?: ""
                        if (partial.isNotBlank()) {
                            _state.update { it.copy(spokenText = partial) }
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)

                val selectedLang = _state.value.selectedLanguage
                if (selectedLang.code.isNotEmpty()) {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, selectedLang.code)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, selectedLang.code)
                } else {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                }
            }

            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isListening = false,
                    error = e.localizedMessage ?: "মাইক্রোফোন চালু করা যায়নি"
                )
            }
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        } catch (_: Exception) {}
        speechRecognizer = null
        _state.update { it.copy(isListening = false, rmsLevel = 0f) }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
