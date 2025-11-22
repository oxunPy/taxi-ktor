package com.example.common

import com.example.models.markup.KeyboardButton
import com.example.models.markup.KeyboardMarkup

class MarkupTemplates {
    fun primaryActionMarkup(): KeyboardMarkup {
        return KeyboardMarkup(
            keyboard = listOf(
                listOf(
                    KeyboardButton(text = Commands.bookPlayerSeat),
                ),
                listOf(
                    KeyboardButton(text = Commands.deliverItems)
                )
            ),
            resize_keyboard = true,
            one_time_keyboard = false
        )
    }
}