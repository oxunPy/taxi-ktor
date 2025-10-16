package com.example

import com.example.models.markup.KeyboardButton
import com.example.models.markup.KeyboardMarkup


class MarkupTemplates {
    fun requestContactMarkup(): KeyboardMarkup {
        return KeyboardMarkup(
            keyboard = listOf(
                listOf(
                    KeyboardButton(
                        text = "Share Contact",
                        requestContact = true
                    )
                )
            ),
            resize_keyboard = true,
            one_time_keyboard = true
        )
    }
}