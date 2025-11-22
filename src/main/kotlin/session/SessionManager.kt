package com.example.session

import com.example.session.cachedata.ManualTypingData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Date
import java.util.HashMap
import java.util.concurrent.ConcurrentHashMap

private const val CACHE_TIME_OUT = 10 * 60 * 60L

object SessionManager {
    val passengerCache = ConcurrentHashMap<Long, ManualTypingData>()
    val shippingPackCache = ConcurrentHashMap<Long, ManualTypingData>()

    private val cleanupScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    init {
        cleanupScope.launch {
            while(true) {
                delay(CACHE_TIME_OUT)
                val obsoleteData = mutableSetOf<Long>()
                passengerCache.entries.forEach { entry ->
                    if(entry.value.editDate.time + CACHE_TIME_OUT > Date().time)
                        obsoleteData.add(entry.key)
                }

                shippingPackCache.entries.forEach { entry ->
                    if(entry.value.editDate.time + CACHE_TIME_OUT > Date().time)
                        obsoleteData.add(entry.key)
                }
            }
        }
    }

    fun execResponsePassenger(chatId: Long, response: String): Int {
        val passengerData = passengerCache[chatId] ?: ManualTypingData()
        passengerData.editDate = Date()
        passengerData.lastCommand = response
        passengerData.seqTypos.add(response)
        passengerCache[chatId] = passengerData
        return passengerData.seqTypos.size
    }

    fun execResponseShippingPack(chatId: Long, response: String): Int {
        val shippingData = shippingPackCache[chatId] ?: ManualTypingData()
        shippingData.editDate = Date()
        shippingData.lastCommand = response
        shippingData.seqTypos.add(response)
        shippingPackCache[chatId] = shippingData
        return shippingData.seqTypos.size
    }

    fun firstCommandPassenger(chatId: Long): String? {
        try {
            passengerCache.putIfAbsent(chatId, ManualTypingData())
            return passengerCache[chatId]?.seqTypos[0]
        } catch (e: Exception) {
            return null
        }
    }

    fun firstCommandShippingPack(chatId: Long): String? {
        try {
            shippingPackCache.putIfAbsent(chatId, ManualTypingData())
            return shippingPackCache[chatId]?.seqTypos[0] ?: "/start"
        } catch (e: Exception) {
            return null
        }
    }

    fun passengerCacheData(chatId: Long): ManualTypingData? {
        return passengerCache[chatId]
    }

    fun shippingPackCacheData(chatId: Long): ManualTypingData? {
        return shippingPackCache[chatId]
    }

    fun clearUserSession(chatId: Long) {
        if(passengerCache.containsKey(chatId)) {
            passengerCache.remove(chatId)
        }

        if(shippingPackCache.containsKey(chatId)) {
            shippingPackCache.remove(chatId)
        }
    }
}