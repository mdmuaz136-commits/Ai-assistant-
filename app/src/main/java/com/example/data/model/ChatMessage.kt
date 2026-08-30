package com.example.data.model

import java.util.UUID

enum class MessageSender {
    USER,
    ASSISTANT
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: MessageSender,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isStreaming: Boolean = false,
    val isError: Boolean = false,
    val summary: String? = null,
    val isSummarizing: Boolean = false,
    val isSummaryExpanded: Boolean = true
)

data class QuickPrompt(
    val icon: String,
    val categoryBn: String,
    val titleBn: String,
    val prompt: String
)
