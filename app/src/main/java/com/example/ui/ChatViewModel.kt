package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NewtonApplication
import com.example.data.gemini.GeminiChatService
import com.example.data.local.AppDatabase
import com.example.data.local.PersonaPreferences
import com.example.data.model.AiModelIntegrationConfig
import com.example.data.model.AiPersonaConfig
import com.example.data.model.ChatMessage
import com.example.data.model.MessageSender
import com.example.data.model.QuickPrompt
import com.example.data.repository.ChatRepository
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val currentInput: String = "",
    val isDarkThemeOverride: Boolean? = null,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val personaConfig: AiPersonaConfig = AiPersonaConfig(),
    val integrationConfig: AiModelIntegrationConfig = AiModelIntegrationConfig(),
    val showNewChatDialog: Boolean = false,
    val showClearHistoryDialog: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val quickPrompts: List<QuickPrompt> = defaultQuickPrompts
)

val defaultQuickPrompts = listOf(
    QuickPrompt(
        icon = "💡",
        categoryBn = "পরিকল্পনা",
        titleBn = "দৈনিক কাজের পরিকল্পনা",
        prompt = "আজকের সারাদিনের কাজগুলো দক্ষতার সাথে শেষ করার জন্য একটি সুন্দর সময়সূচি ও কর্মপরিকল্পনা তৈরি করে দাও।"
    ),
    QuickPrompt(
        icon = "✍️",
        categoryBn = "লেখালেখি",
        titleBn = "অফিসিয়াল ইমেইল ড্রাফট",
        prompt = "ছুটির আবেদন জানিয়ে বসের কাছে একটি ভদ্র ও সংক্ষিপ্ত অফিসিয়াল ইমেইল ড্রাফট লিখে দাও।"
    ),
    QuickPrompt(
        icon = "🧠",
        categoryBn = "আইডিয়া",
        titleBn = "নতুন ব্যবসার আইডিয়া",
        prompt = "কম খরচে শুরু করা যায় এমন ৩টি উদ্ভাবনী অনলাইন বা লোকাল বিজনেস আইডিয়া দাও এবং প্রতিটি কীভাবে শুরু করা যায় তা সংক্ষেপে বলো।"
    ),
    QuickPrompt(
        icon = "🔍",
        categoryBn = "সম্পাদনা",
        titleBn = "বানান ও ভাষা শুদ্ধিকরণ",
        prompt = "নিচের লেখার বানান ও ব্যাকরণ ঠিক করে সহজ-সুন্দর ভাষায় সাজিয়ে দাও:\n[এখানে আপনার লেখা লিখুন]"
    ),
    QuickPrompt(
        icon = "🌍",
        categoryBn = "অনুবাদ",
        titleBn = "বাংলা ⇄ ইংরেজি অনুবাদ",
        prompt = "Translate this into natural, professional English: 'আমি আপনার সাথে এই প্রজেক্টে কাজ করতে অত্যন্ত আগ্রহী।'"
    ),
    QuickPrompt(
        icon = "⚡",
        categoryBn = "পরামর্শ",
        titleBn = "দ্রুত সিদ্ধান্ত গ্রহণ",
        prompt = "কাজের ফাঁকে মনোযোগ ধরে রাখা এবং ক্লান্তি দূর করার জন্য কয়েকটি সহজ ও কার্যকর টিপস দাও।"
    )
)

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val chatRepository: ChatRepository = (application as? NewtonApplication)?.chatRepository
        ?: ChatRepository(AppDatabase.getDatabase(application).chatMessageDao())
    private val geminiService: GeminiChatService = GeminiChatService()
    private val prefs = PersonaPreferences(application)

    private val _uiState = MutableStateFlow(
        ChatUiState(
            themeMode = prefs.getThemeMode(),
            personaConfig = prefs.getPersonaConfig(),
            integrationConfig = prefs.getIntegrationConfig()
        )
    )
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var activeJob: Job? = null

    init {
        // Collect saved messages from Room Database
        viewModelScope.launch {
            chatRepository.allMessages.collect { persistedList ->
                // Only update when not currently generating in-memory streaming messages
                if (!_uiState.value.isGenerating) {
                    _uiState.update { it.copy(messages = persistedList) }
                }
            }
        }
    }

    fun onInputChange(newText: String) {
        _uiState.update { it.copy(currentInput = newText) }
    }

    fun setNewChatDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showNewChatDialog = visible) }
    }

    fun setClearHistoryDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showClearHistoryDialog = visible) }
    }

    fun setSettingsSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showSettingsSheet = visible) }
    }

    fun updatePersonaConfig(newConfig: AiPersonaConfig) {
        prefs.savePersonaConfig(newConfig)
        _uiState.update { it.copy(personaConfig = newConfig) }
    }

    fun updateIntegrationConfig(newConfig: AiModelIntegrationConfig) {
        prefs.saveIntegrationConfig(newConfig)
        _uiState.update { it.copy(integrationConfig = newConfig) }
    }

    fun updateThemeMode(newMode: AppThemeMode) {
        prefs.saveThemeMode(newMode)
        _uiState.update { it.copy(themeMode = newMode) }
    }

    fun toggleTheme(currentIsDark: Boolean) {
        val nextMode = if (currentIsDark) AppThemeMode.LIGHT else AppThemeMode.DARK
        updateThemeMode(nextMode)
    }

    fun deleteMessage(messageId: String) {
        viewModelScope.launch {
            chatRepository.deleteMessage(messageId)
        }
        _uiState.update { state ->
            state.copy(messages = state.messages.filter { it.id != messageId })
        }
    }

    fun clearAllHistory() {
        stopGeneration()
        viewModelScope.launch {
            chatRepository.clearHistory()
        }
        _uiState.update {
            it.copy(
                messages = emptyList(),
                currentInput = "",
                showNewChatDialog = false,
                showClearHistoryDialog = false,
                isGenerating = false
            )
        }
    }

    fun summarizeMessage(messageId: String, textToSummarize: String) {
        val targetMsg = _uiState.value.messages.find { it.id == messageId } ?: return
        if (targetMsg.isSummarizing) return

        // Set isSummarizing state
        _uiState.update { state ->
            val updated = state.messages.map {
                if (it.id == messageId) it.copy(isSummarizing = true, isSummaryExpanded = true) else it
            }
            state.copy(messages = updated)
        }

        viewModelScope.launch {
            try {
                geminiService.generateBulletSummary(textToSummarize).collect { summaryResult ->
                    _uiState.update { state ->
                        val updated = state.messages.map {
                            if (it.id == messageId) {
                                val msgWithSummary = it.copy(
                                    summary = summaryResult,
                                    isSummarizing = false,
                                    isSummaryExpanded = true
                                )
                                viewModelScope.launch {
                                    chatRepository.saveMessage(msgWithSummary)
                                }
                                msgWithSummary
                            } else it
                        }
                        state.copy(messages = updated)
                    }
                }
            } catch (e: Exception) {
                _uiState.update { state ->
                    val updated = state.messages.map {
                        if (it.id == messageId) it.copy(
                            summary = "• সারাংশ তৈরি করতে ব্যর্থ হয়েছে (${e.message})",
                            isSummarizing = false,
                            isSummaryExpanded = true
                        ) else it
                    }
                    state.copy(messages = updated)
                }
            }
        }
    }

    fun toggleSummaryExpansion(messageId: String) {
        _uiState.update { state ->
            val updated = state.messages.map {
                if (it.id == messageId) it.copy(isSummaryExpanded = !it.isSummaryExpanded) else it
            }
            state.copy(messages = updated)
        }
    }

    fun exportChatHistory(context: Context) {
        val messages = _uiState.value.messages
        if (messages.isEmpty()) {
            Toast.makeText(context, "এক্সপোর্ট করার মতো কোনো কথোপকথন নেই", Toast.LENGTH_SHORT).show()
            return
        }

        val sb = StringBuilder()
        sb.append("=========================================\n")
        sb.append("   নিউটন এআই চ্যাট কথোপকথন হিস্টোরি\n")
        sb.append("   তারিখ: ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())}\n")
        sb.append("=========================================\n\n")

        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        messages.forEach { msg ->
            val senderName = if (msg.sender == MessageSender.USER) "ব্যবহারকারী (User)" else "নিউটন এআই (Newton AI)"
            val time = sdf.format(Date(msg.timestamp))
            sb.append("[$time] $senderName:\n")
            sb.append("${msg.text}\n")
            if (!msg.summary.isNullOrBlank()) {
                sb.append("[সারাংশ / Summary]:\n${msg.summary}\n")
            }
            sb.append("-----------------------------------------\n\n")
        }

        val exportText = sb.toString()
        try {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, exportText)
                putExtra(Intent.EXTRA_TITLE, "নিউটন এআই চ্যাট হিস্টোরি.txt")
                putExtra(Intent.EXTRA_SUBJECT, "নিউটন এআই চ্যাট হিস্টোরি")
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, "চ্যাট হিস্টোরি এক্সপোর্ট / শেয়ার করুন")
            shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(shareIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "এক্সপোর্ট করতে সমস্যা হয়েছে: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun newChat() {
        clearAllHistory()
    }

    fun sendMessage(explicitText: String? = null) {
        val textToSend = (explicitText ?: _uiState.value.currentInput).trim()
        if (textToSend.isBlank() || _uiState.value.isGenerating) return

        val userMessage = ChatMessage(
            sender = MessageSender.USER,
            text = textToSend
        )

        val assistantMessage = ChatMessage(
            sender = MessageSender.ASSISTANT,
            text = "",
            isStreaming = true
        )

        val historySnapshot = _uiState.value.messages
        val currentPersona = _uiState.value.personaConfig
        val currentIntegration = _uiState.value.integrationConfig

        // Save user message to Room database immediately
        viewModelScope.launch {
            chatRepository.saveMessage(userMessage)
        }

        _uiState.update { state ->
            state.copy(
                messages = state.messages + userMessage + assistantMessage,
                currentInput = "",
                isGenerating = true
            )
        }

        activeJob?.cancel()
        activeJob = viewModelScope.launch {
            try {
                val assistantMsgId = assistantMessage.id
                var accumulatedText = ""

                geminiService.streamChatResponse(
                    history = historySnapshot,
                    newUserMessage = textToSend,
                    personaConfig = currentPersona,
                    integrationConfig = currentIntegration
                ).collect { chunk ->
                    if (chunk.length > 2) {
                        // Smooth character-level typing interpolation for larger bursts
                        val step = if (chunk.length > 15) 3 else 1
                        for (i in 0 until chunk.length step step) {
                            val slice = chunk.substring(i, minOf(i + step, chunk.length))
                            accumulatedText += slice
                            _uiState.update { state ->
                                val updatedList = state.messages.map { msg ->
                                    if (msg.id == assistantMsgId) {
                                        msg.copy(text = accumulatedText, isStreaming = true)
                                    } else {
                                        msg
                                    }
                                }
                                state.copy(messages = updatedList)
                            }
                            delay(10)
                        }
                    } else {
                        accumulatedText += chunk
                        _uiState.update { state ->
                            val updatedList = state.messages.map { msg ->
                                if (msg.id == assistantMsgId) {
                                    msg.copy(text = accumulatedText, isStreaming = true)
                                } else {
                                    msg
                                }
                            }
                            state.copy(messages = updatedList)
                        }
                        delay(12)
                    }
                }

                // Finalize streaming
                val finalText = if (accumulatedText.isBlank()) "কোনো রেসপন্স আসেনি।" else accumulatedText
                val finalAssistantMessage = assistantMessage.copy(
                    text = finalText,
                    isStreaming = false
                )

                // Save final assistant message to Room database
                chatRepository.saveMessage(finalAssistantMessage)

                _uiState.update { state ->
                    val updatedList = state.messages.map { msg ->
                        if (msg.id == assistantMsgId) {
                            finalAssistantMessage
                        } else {
                            msg
                        }
                    }
                    state.copy(messages = updatedList, isGenerating = false)
                }
            } catch (e: Exception) {
                val assistantMsgId = assistantMessage.id
                val errorText = "ত্রুটি ঘটেছে: ${e.localizedMessage ?: "অজানা সমস্যা"}"
                val currentText = _uiState.value.messages.find { it.id == assistantMsgId }?.text ?: ""
                val finalErrorText = if (currentText.isNotEmpty()) "$currentText\n\n[$errorText]" else errorText
                val errorAssistantMessage = assistantMessage.copy(
                    text = finalErrorText,
                    isStreaming = false,
                    isError = true
                )

                // Save error assistant message to Room database
                chatRepository.saveMessage(errorAssistantMessage)

                _uiState.update { state ->
                    val updatedList = state.messages.map { msg ->
                        if (msg.id == assistantMsgId) {
                            errorAssistantMessage
                        } else {
                            msg
                        }
                    }
                    state.copy(messages = updatedList, isGenerating = false)
                }
            }
        }
    }

    fun stopGeneration() {
        val currentStreamingMsg = _uiState.value.messages.firstOrNull { it.isStreaming }
        if (currentStreamingMsg != null) {
            val stoppedMessage = currentStreamingMsg.copy(isStreaming = false)
            viewModelScope.launch {
                chatRepository.saveMessage(stoppedMessage)
            }
        }
        activeJob?.cancel()
        activeJob = null
        _uiState.update { state ->
            val updatedList = state.messages.map { msg ->
                if (msg.isStreaming) msg.copy(isStreaming = false) else msg
            }
            state.copy(messages = updatedList, isGenerating = false)
        }
    }

    fun retryLastMessage() {
        val messages = _uiState.value.messages
        val lastUserMsg = messages.lastOrNull { it.sender == MessageSender.USER } ?: return
        val lastAssistantMsg = messages.lastOrNull()

        // Remove trailing assistant error message if exists from DB and state
        if (lastAssistantMsg != null && lastAssistantMsg.sender == MessageSender.ASSISTANT) {
            viewModelScope.launch {
                chatRepository.deleteMessage(lastAssistantMsg.id)
            }
        }

        _uiState.update { state ->
            val trimmed = if (state.messages.lastOrNull()?.sender == MessageSender.ASSISTANT) {
                state.messages.dropLast(1)
            } else {
                state.messages
            }
            state.copy(messages = trimmed)
        }
        sendMessage(lastUserMsg.text)
    }
}
