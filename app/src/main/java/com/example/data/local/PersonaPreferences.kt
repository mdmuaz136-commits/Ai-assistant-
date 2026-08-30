package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.AiModelIntegrationConfig
import com.example.data.model.AiIntegrationMode
import com.example.data.model.AiPersonaConfig
import com.example.data.model.CompanionSpecialty
import com.example.data.model.IntegratedModelType
import com.example.data.model.PersonaPreset
import com.example.data.model.ToneStyle
import com.example.data.model.VerbosityLevel
import com.example.ui.theme.AppThemeMode

class PersonaPreferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "newton_ai_settings_prefs"
        private const val KEY_PRESET = "key_persona_preset"
        private const val KEY_VERBOSITY = "key_verbosity_level"
        private const val KEY_TONE = "key_tone_style"
        private const val KEY_CUSTOM_INSTRUCTIONS = "key_custom_instructions"
        private const val KEY_THEME_MODE = "key_app_theme_mode"
        private const val KEY_AUTO_SPEAK = "key_auto_speak_tts"
        private const val KEY_SPEECH_RATE = "key_speech_rate"
        private const val KEY_SPEECH_PITCH = "key_speech_pitch"

        // Integration Model Keys
        private const val KEY_INTEGRATION_ENABLED = "key_integration_enabled"
        private const val KEY_INTEGRATED_MODEL_TYPE = "key_integrated_model_type"
        private const val KEY_INTEGRATION_MODE = "key_integration_mode"
        private const val KEY_COMPANION_SPECIALTY = "key_companion_specialty"
        private const val KEY_CUSTOM_MODEL_NAME = "key_custom_model_name"
        private const val KEY_CUSTOM_ENDPOINT_URL = "key_custom_endpoint_url"
        private const val KEY_CUSTOM_API_KEY = "key_custom_api_key"
        private const val KEY_CUSTOM_SYSTEM_PROMPT = "key_custom_system_prompt"
    }

    fun getPersonaConfig(): AiPersonaConfig {
        val presetId = prefs.getString(KEY_PRESET, PersonaPreset.FRIENDLY.id) ?: PersonaPreset.FRIENDLY.id
        val verbosityId = prefs.getString(KEY_VERBOSITY, VerbosityLevel.BALANCED.id) ?: VerbosityLevel.BALANCED.id
        val toneId = prefs.getString(KEY_TONE, ToneStyle.FRIENDLY.id) ?: ToneStyle.FRIENDLY.id
        val customInstructions = prefs.getString(KEY_CUSTOM_INSTRUCTIONS, "") ?: ""

        val preset = PersonaPreset.entries.find { it.id == presetId } ?: PersonaPreset.FRIENDLY
        val verbosity = VerbosityLevel.entries.find { it.id == verbosityId } ?: VerbosityLevel.BALANCED
        val tone = ToneStyle.entries.find { it.id == toneId } ?: ToneStyle.FRIENDLY

        return AiPersonaConfig(
            preset = preset,
            verbosity = verbosity,
            tone = tone,
            customInstructions = customInstructions
        )
    }

    fun savePersonaConfig(config: AiPersonaConfig) {
        prefs.edit()
            .putString(KEY_PRESET, config.preset.id)
            .putString(KEY_VERBOSITY, config.verbosity.id)
            .putString(KEY_TONE, config.tone.id)
            .putString(KEY_CUSTOM_INSTRUCTIONS, config.customInstructions)
            .apply()
    }

    fun getThemeMode(): AppThemeMode {
        val themeId = prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.id) ?: AppThemeMode.SYSTEM.id
        return AppThemeMode.entries.find { it.id == themeId } ?: AppThemeMode.SYSTEM
    }

    fun saveThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.id).apply()
    }

    fun isAutoSpeakEnabled(): Boolean {
        return prefs.getBoolean(KEY_AUTO_SPEAK, true)
    }

    fun setAutoSpeakEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SPEAK, enabled).apply()
    }

    fun getSpeechRate(): Float {
        return prefs.getFloat(KEY_SPEECH_RATE, 1.0f)
    }

    fun setSpeechRate(rate: Float) {
        prefs.edit().putFloat(KEY_SPEECH_RATE, rate).apply()
    }

    fun getSpeechPitch(): Float {
        return prefs.getFloat(KEY_SPEECH_PITCH, 1.0f)
    }

    fun setSpeechPitch(pitch: Float) {
        prefs.edit().putFloat(KEY_SPEECH_PITCH, pitch).apply()
    }

    fun getIntegrationConfig(): AiModelIntegrationConfig {
        val enabled = prefs.getBoolean(KEY_INTEGRATION_ENABLED, true)
        val modelTypeId = prefs.getString(KEY_INTEGRATED_MODEL_TYPE, IntegratedModelType.GEMINI_PRO.id) ?: IntegratedModelType.GEMINI_PRO.id
        val integrationModeId = prefs.getString(KEY_INTEGRATION_MODE, AiIntegrationMode.UNIFIED_SYNTHESIS.id) ?: AiIntegrationMode.UNIFIED_SYNTHESIS.id
        val specialtyId = prefs.getString(KEY_COMPANION_SPECIALTY, CompanionSpecialty.GENERAL_INTELLIGENCE.id) ?: CompanionSpecialty.GENERAL_INTELLIGENCE.id
        val customModelName = prefs.getString(KEY_CUSTOM_MODEL_NAME, "") ?: ""
        val customEndpointUrl = prefs.getString(KEY_CUSTOM_ENDPOINT_URL, "") ?: ""
        val customApiKey = prefs.getString(KEY_CUSTOM_API_KEY, "") ?: ""
        val customSystemPrompt = prefs.getString(KEY_CUSTOM_SYSTEM_PROMPT, "") ?: ""

        val modelType = IntegratedModelType.entries.find { it.id == modelTypeId } ?: IntegratedModelType.GEMINI_PRO
        val integrationMode = AiIntegrationMode.entries.find { it.id == integrationModeId } ?: AiIntegrationMode.UNIFIED_SYNTHESIS
        val specialty = CompanionSpecialty.entries.find { it.id == specialtyId } ?: CompanionSpecialty.GENERAL_INTELLIGENCE

        return AiModelIntegrationConfig(
            isEnabled = enabled,
            modelType = modelType,
            integrationMode = integrationMode,
            companionSpecialty = specialty,
            customModelName = customModelName,
            customEndpointUrl = customEndpointUrl,
            customApiKey = customApiKey,
            customSystemPrompt = customSystemPrompt
        )
    }

    fun saveIntegrationConfig(config: AiModelIntegrationConfig) {
        prefs.edit()
            .putBoolean(KEY_INTEGRATION_ENABLED, config.isEnabled)
            .putString(KEY_INTEGRATED_MODEL_TYPE, config.modelType.id)
            .putString(KEY_INTEGRATION_MODE, config.integrationMode.id)
            .putString(KEY_COMPANION_SPECIALTY, config.companionSpecialty.id)
            .putString(KEY_CUSTOM_MODEL_NAME, config.customModelName)
            .putString(KEY_CUSTOM_ENDPOINT_URL, config.customEndpointUrl)
            .putString(KEY_CUSTOM_API_KEY, config.customApiKey)
            .putString(KEY_CUSTOM_SYSTEM_PROMPT, config.customSystemPrompt)
            .apply()
    }
}
