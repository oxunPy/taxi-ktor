package com.example.models.chat

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Message(
    @SerialName("message_id") val messageId: Long,
    val from: User? = null,
    val chat: Chat,
    val text: String? = null,
    val contact: Contact? = null
)