package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ChatMessage
import com.example.data.model.MessageSender

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey
    val id: String,
    val sender: String,
    val text: String,
    val timestamp: Long,
    val isError: Boolean = false,
    val summary: String? = null
)

fun ChatMessageEntity.toDomain(): ChatMessage {
    return ChatMessage(
        id = id,
        sender = if (sender == MessageSender.USER.name) MessageSender.USER else MessageSender.ASSISTANT,
        text = text,
        timestamp = timestamp,
        isStreaming = false,
        isError = isError,
        summary = summary,
        isSummarizing = false,
        isSummaryExpanded = true
    )
}

fun ChatMessage.toEntity(): ChatMessageEntity {
    return ChatMessageEntity(
        id = id,
        sender = sender.name,
        text = text,
        timestamp = timestamp,
        isError = isError,
        summary = summary
    )
}
