package com.example.models.markup

import kotlinx.serialization.Serializable

@Serializable
data class KeyboardMarkup (
    val keyboard: List<List<KeyboardButton>> = emptyList(),
    val resize_keyboard: Boolean = false,
    val one_time_keyboard: Boolean = true
)