package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiIntegrationMode
import com.example.data.model.AiModelIntegrationConfig
import com.example.data.model.AiPersonaConfig
import com.example.data.model.CompanionSpecialty
import com.example.data.model.IntegratedModelType
import com.example.data.model.PersonaPreset
import com.example.data.model.ToneStyle
import com.example.data.model.VerbosityLevel
import com.example.ui.theme.AppThemeMode
import com.example.util.TextToSpeechHelper

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppSettingsSheet(
    personaConfig: AiPersonaConfig,
    onPersonaConfigChange: (AiPersonaConfig) -> Unit,
    integrationConfig: AiModelIntegrationConfig = AiModelIntegrationConfig(),
    onIntegrationConfigChange: (AiModelIntegrationConfig) -> Unit = {},
    currentThemeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    ttsHelper: TextToSpeechHelper?,
    onExportHistory: () -> Unit,
    onClearAllHistory: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedPreset by remember(personaConfig) { mutableStateOf(personaConfig.preset) }
    var selectedVerbosity by remember(personaConfig) { mutableStateOf(personaConfig.verbosity) }
    var selectedTone by remember(personaConfig) { mutableStateOf(personaConfig.tone) }
    var customInstructions by remember(personaConfig) { mutableStateOf(personaConfig.customInstructions) }

    // Integration States
    var integrationEnabled by remember(integrationConfig) { mutableStateOf(integrationConfig.isEnabled) }
    var selectedModelType by remember(integrationConfig) { mutableStateOf(integrationConfig.modelType) }
    var selectedIntegrationMode by remember(integrationConfig) { mutableStateOf(integrationConfig.integrationMode) }
    var selectedSpecialty by remember(integrationConfig) { mutableStateOf(integrationConfig.companionSpecialty) }
    var customModelName by remember(integrationConfig) { mutableStateOf(integrationConfig.customModelName) }
    var customApiKey by remember(integrationConfig) { mutableStateOf(integrationConfig.customApiKey) }
    var customSystemPrompt by remember(integrationConfig) { mutableStateOf(integrationConfig.customSystemPrompt) }

    var autoSpeak by remember { mutableStateOf(ttsHelper?.state?.value?.isAutoSpeakEnabled ?: true) }
    var speechRate by remember { mutableFloatStateOf(ttsHelper?.state?.value?.speechRate ?: 1.0f) }

    fun notifyIntegrationUpdate(
        enabled: Boolean = integrationEnabled,
        modelType: IntegratedModelType = selectedModelType,
        mode: AiIntegrationMode = selectedIntegrationMode,
        specialty: CompanionSpecialty = selectedSpecialty,
        customName: String = customModelName,
        customKey: String = customApiKey,
        customPrompt: String = customSystemPrompt
    ) {
        onIntegrationConfigChange(
            AiModelIntegrationConfig(
                isEnabled = enabled,
                modelType = modelType,
                integrationMode = mode,
                companionSpecialty = specialty,
                customModelName = customName,
                customEndpointUrl = "",
                customApiKey = customKey,
                customSystemPrompt = customPrompt
            )
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("app_settings_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Face,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "সেটিংস ও এআই পারসোনা",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp).testTag("close_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // SECTION 1: AI PERSONA & TONE
            SettingsSectionHeader(
                icon = Icons.Default.AutoAwesome,
                title = "এআই পারসোনা ও টোন (AI Persona)"
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "পারসোনা প্রিসেট নির্বাচন করুন:",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PersonaPreset.entries.forEach { preset ->
                    val isSelected = selectedPreset == preset
                    Card(
                        onClick = {
                            selectedPreset = preset
                            val updated = personaConfig.copy(
                                preset = preset,
                                verbosity = selectedVerbosity,
                                tone = selectedTone,
                                customInstructions = customInstructions
                            )
                            onPersonaConfigChange(updated)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("preset_option_${preset.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ),
                        border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.title,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = preset.description,
                                    fontSize = 12.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Verbosity Level
            Text(
                text = "উত্তরের দৈর্ঘ্য ও বিবরণ (Verbosity):",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VerbosityLevel.entries.forEach { verbosity ->
                    val isSelected = selectedVerbosity == verbosity
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedVerbosity = verbosity
                                val updated = personaConfig.copy(
                                    preset = selectedPreset,
                                    verbosity = verbosity,
                                    tone = selectedTone,
                                    customInstructions = customInstructions
                                )
                                onPersonaConfigChange(updated)
                            }
                            .testTag("verbosity_option_${verbosity.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = verbosity.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = verbosity.hint,
                                fontSize = 10.sp,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tone Style
            Text(
                text = "কথোপকথনের টোন (Tone):",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ToneStyle.entries.forEach { tone ->
                    val isSelected = selectedTone == tone
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.secondary) else null,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                selectedTone = tone
                                val updated = personaConfig.copy(
                                    preset = selectedPreset,
                                    verbosity = selectedVerbosity,
                                    tone = tone,
                                    customInstructions = customInstructions
                                )
                                onPersonaConfigChange(updated)
                            }
                            .testTag("tone_option_${tone.id}")
                    ) {
                        Text(
                            text = tone.title,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Custom Instructions Box
            Text(
                text = "কাস্টম নির্দেশিকা (Custom Instructions):",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = customInstructions,
                onValueChange = {
                    customInstructions = it
                    val updated = personaConfig.copy(
                        preset = selectedPreset,
                        verbosity = selectedVerbosity,
                        tone = selectedTone,
                        customInstructions = it
                    )
                    onPersonaConfigChange(updated)
                },
                placeholder = {
                    Text(
                        "যেমন: 'সবসময় সহজ ভাষায় উত্তর দাও', 'কোডিং সমস্যায় শুধু কোড স্নsnippet ও সংক্ষেপ ব্যাখ্যা দাও'...",
                        fontSize = 12.sp
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .testTag("custom_instructions_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = DividerDefaults.color.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            // SECTION 2: DYNAMIC THEME SELECTION
            SettingsSectionHeader(
                icon = Icons.Default.Palette,
                title = "থিম ও ডিসপ্লে (Theme Mode)"
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeOptionItem(
                    title = "লাইট মোড (Light)",
                    icon = Icons.Default.LightMode,
                    isSelected = currentThemeMode == AppThemeMode.LIGHT,
                    onClick = { onThemeModeChange(AppThemeMode.LIGHT) }
                )
                ThemeOptionItem(
                    title = "ডার্ক মোড (Dark)",
                    icon = Icons.Default.DarkMode,
                    isSelected = currentThemeMode == AppThemeMode.DARK,
                    onClick = { onThemeModeChange(AppThemeMode.DARK) }
                )
                ThemeOptionItem(
                    title = "হাই-কন্ট্রাস্ট মোড (High Contrast)",
                    icon = Icons.Default.Contrast,
                    isSelected = currentThemeMode == AppThemeMode.HIGH_CONTRAST,
                    onClick = { onThemeModeChange(AppThemeMode.HIGH_CONTRAST) }
                )
                ThemeOptionItem(
                    title = "সিস্টেম ডিফল্ট (System)",
                    icon = Icons.Default.SettingsBrightness,
                    isSelected = currentThemeMode == AppThemeMode.SYSTEM,
                    onClick = { onThemeModeChange(AppThemeMode.SYSTEM) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = DividerDefaults.color.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            // SECTION 3: TEXT-TO-SPEECH (TTS) & VOICE
            SettingsSectionHeader(
                icon = Icons.Default.RecordVoiceOver,
                title = "ভয়েস ও টেক্সট-টু-স্পিচ (TTS Engine)"
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Auto-speak switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "স্বয়ংক্রিয় অডিও পাঠ (Auto-read)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "এআই উত্তর শেষ হলে মুখে পড়ে শোনাবে",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Switch(
                    checked = autoSpeak,
                    onCheckedChange = {
                        autoSpeak = it
                        ttsHelper?.setAutoSpeak(it)
                    },
                    modifier = Modifier.testTag("auto_speak_switch")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Speech Rate Control
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "কথা বলার গতি (Speed):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = String.format("%.1fx", speechRate),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Slider(
                value = speechRate,
                onValueChange = {
                    speechRate = it
                    ttsHelper?.setSpeechRate(it)
                },
                valueRange = 0.6f..1.6f,
                steps = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("speech_rate_slider")
            )

            FilledTonalButton(
                onClick = {
                    ttsHelper?.speak("নমস্কার! আমি নিউটন, আপনার ব্যক্তিগত এআই সহকারী।")
                },
                modifier = Modifier.fillMaxWidth().testTag("test_voice_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("ভয়েস টেস্ট করুন (Test Speech)")
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = DividerDefaults.color.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            // SECTION 4: SECURITY & ANTI-HACK SHIELD
            SettingsSectionHeader(
                icon = Icons.Default.Security,
                title = "নিরাপত্তা ও অ্যান্টি-হ্যাকিং শিল্ড (Security Shield)"
            )

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("security_shield_card"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "মাল্টি-লেয়ার সিকিউরিটি গার্ড সক্রিয় (4 Layers Active)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "• Layer 1: Anti-Tamper, Hooking & Root Detection\n• Layer 2: AI Prompt Injection & Jailbreak Firewall\n• Layer 3: SHA-256 Nonce & Anti-Replay Network Guard\n• Layer 4: XSS Filtering & PII Credential Masking",
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = DividerDefaults.color.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))

            // SECTION 5: DATA & HISTORY
            SettingsSectionHeader(
                icon = Icons.Default.Share,
                title = "ডেটা ও হিস্টোরি (Data & History)"
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onExportHistory,
                    modifier = Modifier.weight(1f).testTag("settings_export_history_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("এক্সপোর্ট (.txt)")
                }

                OutlinedButton(
                    onClick = onClearAllHistory,
                    modifier = Modifier.weight(1f).testTag("settings_clear_history_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("হিস্টোরি মুছুন")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsSectionHeader(icon: ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun ThemeOptionItem(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_mode_item_${title.take(5)}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
