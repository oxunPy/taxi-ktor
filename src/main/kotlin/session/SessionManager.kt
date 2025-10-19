package com.example.session

import java.util.concurrent.ConcurrentHashMap

object SessionManager {
    private val lastCommands = ConcurrentHashMap<Long, String>()

    fun setLastCommand(chatId: Long, command: String?) {
        if(command == null) lastCommands.remove(chatId)
        else lastCommands[chatId] = command
    }

    fun getLastCommand(chatId: Long): String? = lastCommands[chatId]

    fun clear(chatId: Long) {
        lastCommands.remove(chatId)
    }
}