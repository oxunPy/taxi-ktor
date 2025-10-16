package com.example.models.chat

import kotlinx.serialization.Serializable

@Serializable
data class Chat(
    val id: Long,
    val first_name: String? = null,
    val username: String? = null,
    val type: String? = null
)