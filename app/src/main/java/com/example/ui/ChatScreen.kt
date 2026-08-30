package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.MessageSender
import com.example.service.VoiceWakeManager
import com.example.ui.components.AppSettingsSheet
import com.example.ui.components.ChatBubble
import com.example.ui.components.ChatInputField
import com.example.ui.components.ChatTopBar
import com.example.ui.components.EmptyChatWelcome
import com.example.ui.components.VoiceInputOverlay
import com.example.ui.components.VoiceWakeSheet
import com.example.util.SpeechRecognitionHelper
import com.example.util.TextToSpeechHelper
import com.example.util.TtsState
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    initialTriggerVoiceInput: Boolean = false,
    onVoiceInputTriggerHandled: () -> Unit = {},
    isDeviceLocked: Boolean = false,
    ttsHelper: TextToSpeechHelper? = null,
    viewModel: ChatViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val voiceWakeState by VoiceWakeManager.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val speechHelper = remember { SpeechRecognitionHelper(context) }
    val speechState by speechHelper.state.collectAsStateWithLifecycle()
    var showVoiceOverlay by remember { mutableStateOf(false) }

    val defaultTtsState = remember { TtsState() }
    val ttsState by ttsHelper?.state?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(defaultTtsState) }

    var wasGenerating by remember { mutableStateOf(false) }

    // Auto-read response via TTS when generation completes
    LaunchedEffect(uiState.isGenerating) {
        if (wasGenerating && !uiState.isGenerating) {
            val lastMsg = uiState.messages.lastOrNull()
            if (lastMsg != null && lastMsg.sender == MessageSender.ASSISTANT && !lastMsg.isError && lastMsg.text.isNotBlank()) {
                if (ttsState.isAutoSpeakEnabled) {
                    ttsHelper?.speak(lastMsg.text, lastMsg.id)
                }
            }
        }
        wasGenerating = uiState.isGenerating
    }

    DisposableEffect(Unit) {
        onDispose {
            speechHelper.stopListening()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showVoiceOverlay = true
            speechHelper.startListening { _ -> }
        } else {
            Toast.makeText(
                context,
                "কথা বলার জন্য মাইক্রোফোন পারমিশন প্রয়োজন",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun initiateVoiceInput() {
        val permissionCheck = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        )
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            showVoiceOverlay = true
            speechHelper.startListening { _ -> }
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(initialTriggerVoiceInput) {
        if (initialTriggerVoiceInput) {
            initiateVoiceInput()
            onVoiceInputTriggerHandled()
        }
    }

    // Auto-scroll to bottom on new messages or streaming chunks
    val messageCount = uiState.messages.size
    val lastMessageTextLength = uiState.messages.lastOrNull()?.text?.length ?: 0

    LaunchedEffect(messageCount, lastMessageTextLength) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    val isScrolledUp by remember {
        derivedStateOf {
            val totalItems = uiState.messages.size
            if (totalItems <= 1) false
            else {
                val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                lastVisibleItem < totalItems - 2
            }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("chat_screen"),
        topBar = {
            ChatTopBar(
                isDarkMode = isDarkMode,
                hasMessages = uiState.messages.isNotEmpty(),
                showNewChatDialog = uiState.showNewChatDialog,
                showClearHistoryDialog = uiState.showClearHistoryDialog,
                isVoiceWakeActive = voiceWakeState.isRunning,
                onVoiceWakeClick = {
                    VoiceWakeManager.setShowWakeWordSheet(true)
                },
                onOpenSettingsClick = {
                    viewModel.setSettingsSheetVisible(true)
                },
                onNewChatClick = {
                    if (uiState.messages.isNotEmpty()) {
                        viewModel.setNewChatDialogVisible(true)
                    } else {
                        viewModel.newChat()
                    }
                },
                onConfirmNewChat = { viewModel.newChat() },
                onDismissNewChatDialog = { viewModel.setNewChatDialogVisible(false) },
                onClearHistoryClick = { viewModel.setClearHistoryDialogVisible(true) },
                onConfirmClearHistory = { viewModel.clearAllHistory() },
                onDismissClearHistoryDialog = { viewModel.setClearHistoryDialogVisible(false) },
                onExportChatClick = { viewModel.exportChatHistory(context) },
                onToggleTheme = onToggleTheme
            )
        },
        bottomBar = {
            ChatInputField(
                input = uiState.currentInput,
                onInputChange = { viewModel.onInputChange(it) },
                isGenerating = uiState.isGenerating,
                onSend = { viewModel.sendMessage() },
                onStop = { viewModel.stopGeneration() },
                onStartVoiceInput = { initiateVoiceInput() }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Lock Screen Active Mode Banner if device is locked
                if (isDeviceLocked) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "লক স্ক্রিন অ্যাসিস্ট্যান্ট সক্রিয় 🔒",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                if (uiState.messages.isEmpty()) {
                    EmptyChatWelcome(
                        quickPrompts = uiState.quickPrompts,
                        onSelectPrompt = { prompt ->
                            viewModel.sendMessage(prompt)
                        },
                        onOpenVoiceWake = {
                            VoiceWakeManager.setShowWakeWordSheet(true)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(modifier = Modifier.weight(1f)) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("chat_messages_list"),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) {
                            items(
                                items = uiState.messages,
                                key = { it.id }
                            ) { message ->
                                val isSpeakingThis = ttsState.isSpeaking && ttsState.currentlySpeakingId == message.id
                                ChatBubble(
                                    message = message,
                                    onRetry = { viewModel.retryLastMessage() },
                                    onSpeak = { text -> ttsHelper?.speak(text, message.id) },
                                    onStopSpeak = { ttsHelper?.stop() },
                                    onDelete = { viewModel.deleteMessage(message.id) },
                                    onSummarize = { text -> viewModel.summarizeMessage(message.id, text) },
                                    onToggleSummary = { viewModel.toggleSummaryExpansion(message.id) },
                                    isSpeaking = isSpeakingThis
                                )
                            }
                        }

                        // Scroll to bottom button
                        androidx.compose.animation.AnimatedVisibility(
                            visible = isScrolledUp,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 16.dp, bottom = 16.dp)
                        ) {
                            SmallFloatingActionButton(
                                onClick = {
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(uiState.messages.size - 1)
                                    }
                                },
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                elevation = FloatingActionButtonDefaults.elevation(4.dp),
                                modifier = Modifier.testTag("scroll_to_bottom_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Scroll to bottom"
                                )
                            }
                        }
                    }
                }
            }

            // Voice input overlay
            AnimatedVisibility(
                visible = showVoiceOverlay,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                VoiceInputOverlay(
                    speechState = speechState,
                    onLanguageChange = { lang ->
                        speechHelper.setLanguage(lang)
                        speechHelper.startListening {}
                    },
                    onCancel = {
                        speechHelper.stopListening()
                        showVoiceOverlay = false
                    },
                    onConfirmSend = { recognizedText ->
                        speechHelper.stopListening()
                        showVoiceOverlay = false
                        viewModel.sendMessage(recognizedText)
                    },
                    onInsertText = { recognizedText ->
                        speechHelper.stopListening()
                        showVoiceOverlay = false
                        val current = uiState.currentInput
                        val combined = if (current.isBlank()) recognizedText else "$current $recognizedText"
                        viewModel.onInputChange(combined)
                    },
                    onRetry = {
                        speechHelper.startListening {}
                    }
                )
            }

            // Settings Bottom Sheet
            if (uiState.showSettingsSheet) {
                AppSettingsSheet(
                    personaConfig = uiState.personaConfig,
                    onPersonaConfigChange = { viewModel.updatePersonaConfig(it) },
                    currentThemeMode = uiState.themeMode,
                    onThemeModeChange = { viewModel.updateThemeMode(it) },
                    ttsHelper = ttsHelper,
                    onExportHistory = { viewModel.exportChatHistory(context) },
                    onClearAllHistory = {
                        viewModel.setClearHistoryDialogVisible(true)
                        viewModel.setSettingsSheetVisible(false)
                    },
                    onDismiss = { viewModel.setSettingsSheetVisible(false) }
                )
            }

            // Voice Wake bottom sheet
            if (voiceWakeState.showWakeWordSheet) {
                VoiceWakeSheet(
                    voiceWakeState = voiceWakeState,
                    onDismiss = {
                        VoiceWakeManager.setShowWakeWordSheet(false)
                    }
                )
            }
        }
    }
}
