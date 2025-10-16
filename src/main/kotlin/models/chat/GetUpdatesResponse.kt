package com.example.models.chat

import kotlinx.serialization.Serializable

@Serializable
data class GetUpdatesResponse(
    val ok: Boolean,
    val result: List<Update>
)