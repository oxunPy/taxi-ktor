package com.example.models.markup

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KeyboardButton(
    val text: String,
    @SerialName("request_contact")
    val requestContact: Boolean = false,
    @SerialName("request_location")
    val requestLocation: Boolean = false,
)
