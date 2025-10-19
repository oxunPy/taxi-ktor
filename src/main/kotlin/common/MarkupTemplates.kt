package com.example.common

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

    fun routesMarkup(): KeyboardMarkup {
        return KeyboardMarkup(
            keyboard = listOf(
                listOf(
                    KeyboardButton(text = Commands.countyToCapital),
                ),
                listOf(
                    KeyboardButton(text = Commands.capitalToCounty),
                )
            ),
            resize_keyboard = true,
            one_time_keyboard = true
        )
    }

    fun availableOfSeatsMarkup(): KeyboardMarkup {
        return KeyboardMarkup(
            keyboard = listOf(
                listOf(
                    KeyboardButton(text = "1"),
                    KeyboardButton(text = "2"),
                ),
                listOf(
                    KeyboardButton(text = "3"),
                    KeyboardButton(text = "4"),
                ),
            ),
            resize_keyboard = true,
            one_time_keyboard = true
        )
    }
}