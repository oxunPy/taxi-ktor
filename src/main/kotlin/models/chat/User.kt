package com.example.models.chat

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Long,
    val is_bot: Boolean,
    val first_name: String? = null,
    val username: String? = null
)