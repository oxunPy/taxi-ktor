package com.example.session

import java.util.concurrent.ConcurrentHashMap

object SessionManager {
    private val memCache = ConcurrentHashMap<Long, String>()
    private val routeCache = ConcurrentHashMap<Long, String>()

    fun setLastCommand(chatId: Long, command: String?) {
        if(command == null) memCache.remove(chatId)
        else memCache[chatId] = command
    }

    fun setRoute(chatId: Long, route: String?) {
        if(route == null) routeCache.remove(chatId)
        else routeCache[chatId] = route
    }

    fun getLastCommand(chatId: Long): String? = memCache[chatId]
    fun getLastRoute(chatId: Long): String? = routeCache[chatId]

    fun clear(chatId: Long) {
        memCache.remove(chatId)
        routeCache.remove(chatId)
    }
}