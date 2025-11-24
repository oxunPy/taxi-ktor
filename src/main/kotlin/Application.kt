package com.example

import com.example.common.MarkupTemplates
import com.example.common.Messages
import com.example.models.chat.Update
import com.example.navigation.MenuTree
import com.example.navigation.MenuTree.maxStepsFurther
import com.example.session.SessionManager as globalUserSessions
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

const val BOT_TOKEN = "8202785313:AAFVbGAdU-mUMyBCAgvxMZsxpb1u9gu64Mc"
const val SEND_CHANNEL_ID = "-1003059207852"
val markupTemplates = MarkupTemplates()

fun main() {
    embeddedServer(Netty, port = 8080) {
        module()
    }.start(wait = true)
}

fun Application.module() {
    configureRouting()
    configureHTTP()

    println("✅ Ktor Telegram Bot started")
    // Start polling
    launch {
        startLongPolling()
    }
}

private val json = Json { ignoreUnknownKeys = true }
val client = HttpClient(CIO)
const val api = "https://api.telegram.org/bot$BOT_TOKEN"

suspend fun startLongPolling() {
    val uzPhoneRegex = Regex("""^(?:\+998)?\d{9}$""")
    var offset = 0L

    println("🚀 Long polling started...")

    while (true) {
        try {
            val response: HttpResponse = client.get("$api/getUpdates?timeout=300&offset=$offset")
            val body = response.bodyAsText()
            val updates =
                json.decodeFromString<List<Update>>(Json.parseToJsonElement(body).jsonObject["result"].toString())

            for (update in updates) {
                offset = update.updateId + 1
                val text = update.message?.text
                if (text.isNullOrEmpty() && update.message?.contact == null) continue
                val chatId = update.message.chat.id

                if(text == "/start") {
                    globalUserSessions.clearUserSession(chatId)
                    sendMessage(chatId.toString(), Messages.welcomeToBot)
                    continue
                }

                if(MenuTree.passengerMenuItemNav.nextMenu?.command == text) {
                    globalUserSessions.clearUserSession(chatId)
                    globalUserSessions.execResponsePassenger(chatId, text.orEmpty())
                    sendMessage(chatId.toString(), MenuTree.passengerMenuItemNav.nextMenu?.message.orEmpty())
                    continue
                }

                if (MenuTree.shippingPackMenuItemNav.nextMenu?.command == text) {
                    globalUserSessions.clearUserSession(chatId)
                    globalUserSessions.execResponseShippingPack(chatId, text.orEmpty())
                    sendMessage(chatId.toString(), MenuTree.shippingPackMenuItemNav.nextMenu?.message.orEmpty())
                    continue
                }

                // after first command
                if(globalUserSessions.firstCommandPassenger(chatId) == MenuTree.passengerMenuItemNav.nextMenu?.command) {
                    val seqSize = globalUserSessions.execResponsePassenger(chatId, text.orEmpty())
                    var posMenu = MenuTree.passengerMenuItemNav
                    for(i in 1 .. seqSize) {
                        posMenu = posMenu.nextMenu ?: continue
                    }

                    if(seqSize == MenuTree.passengerMenuItemNav.maxStepsFurther()) {
                        val manualData = globalUserSessions.passengerCacheData(chatId)
                        sendToChannel(Messages.channelTextBooking
                            .replace("{phone}", manualData?.seqTypos[4].orEmpty())
                            .replace("{departureTime}", manualData?.seqTypos[3].orEmpty())
                            .replace("{route}", manualData?.seqTypos[2].orEmpty())
                            .replace("{people}", manualData?.seqTypos[1].orEmpty())
                        )

                        sendMessage(chatId.toString(), Messages.thanksForBooking)
                    } else {
                        sendMessage(chatId.toString(), posMenu.message)
                    }
                }

                // after first command
                if(globalUserSessions.firstCommandShippingPack(chatId) == MenuTree.shippingPackMenuItemNav.nextMenu?.command) {
                    val seqSize = globalUserSessions.execResponseShippingPack(chatId, text.orEmpty())
                    var posMenu = MenuTree.shippingPackMenuItemNav
                    for(i in 1 .. seqSize) {
                        posMenu = posMenu.nextMenu ?: continue
                    }

                    if(seqSize == MenuTree.shippingPackMenuItemNav.maxStepsFurther()) {
                        val manualData = globalUserSessions.shippingPackCacheData(chatId)
                        sendToChannel(Messages.channelTextDeliveryItem
                            .replace("{phone}", manualData?.seqTypos[3].orEmpty())
                            .replace("{dispatchTime}", manualData?.seqTypos[2].orEmpty())
                            .replace("{route}", manualData?.seqTypos[1].orEmpty())
                        )

                        sendMessage(chatId.toString(), Messages.thanksForBooking)
                    } else {
                        sendMessage(chatId.toString(), posMenu.message)
                    }
                }
            }
        } catch (_: Exception) {
            // ignore
        }
    }
}


private suspend fun sendMessage(chatId: String, text: String) {
    client.get("$api/sendMessage") {
        url {
            parameters.append("chat_id", chatId)
            parameters.append("text", text)
            parameters.append("reply_markup", json.encodeToString(markupTemplates.primaryActionMarkup()))
        }
    }
}

private suspend fun sendToChannel(message: String) {
    try {
        client.get("$api/sendMessage") {
            url {
                parameters.append("chat_id", SEND_CHANNEL_ID)
                parameters.append("text", message)
            }
        }
    } catch (e: Exception) {
        println("Не удалось отправить в канал: ${e.message}")
    }
}