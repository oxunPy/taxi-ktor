package com.example

import com.example.common.Commands
import com.example.common.MarkupTemplates
import com.example.common.Messages
import com.example.models.chat.Update
import com.example.models.markup.KeyboardMarkup
import com.example.session.SessionManager as sm
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

const val BOT_TOKEN = "8202785313:AAFVbGAdU-mUMyBCAgvxMZsxpb1u9gu64Mc"
const val SEND_CHANNEL_ID = "-1003059207852"
val markupTemplates = MarkupTemplates()

fun main() {
    embeddedServer(Netty, port = 8080) {
        module()
    }.start(wait = false)
}

fun Application.module() {
    println("✅ Ktor Telegram Bot started")
    // Start polling
    runBlocking {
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
                    sm.clear(chatId)
                    sendMessage(chatId.toString(), Messages.welcomeToBot, markupTemplates.primaryActionMarkup())
                    continue
                }

                if(text == Commands.bookPlayerSeat) {
                    sm.setLastCommand(chatId, Commands.bookPlayerSeat)
                    sendMessage(chatId.toString(), Messages.chooseHowManySeats, markupTemplates.availableOfSeatsMarkup())
                    continue
                }

                if(text == Commands.deliverItems) {
                    sm.setLastCommand(chatId, Commands.deliverItems)
                    sendMessage(chatId.toString(), Messages.chooseRouteForDelivery, markupTemplates.routesMarkup())
                    continue
                }

                if(sm.getLastCommand(chatId) == Commands.bookPlayerSeat) {
                    if(text == "1" || text == "2" || text == "3" || text == "4") {
                        sm.setLastCommand(chatId, "PLACE_$text")
                        sendMessage(chatId.toString(), Messages.chooseRouteForPassenger, markupTemplates.routesMarkup())
                        continue
                    }
                }

                if(text == Commands.countyToCapital || text == Commands.capitalToCounty) {
                    sm.setRoute(chatId, text)
                    sendMessage(chatId.toString(), Messages.contactUs, markupTemplates.requestContactMarkup())
                    continue
                }

                if(uzPhoneRegex.matches(text.orEmpty()) || update.message.contact != null) {
                    val phoneNumber = update.message.contact?.phoneNumber ?: text.orEmpty()

                    if(sm.getLastCommand(chatId)?.startsWith("PLACE") == true) {
                        val people = sm.getLastCommand(chatId)?.split("_")?.get(1).orEmpty()
                        val route = sm.getLastRoute(chatId).orEmpty()
                        sendToChannel(Messages.channelTextBooking
                            .replace("{phone}", phoneNumber)
                            .replace("{people}", people)
                            .replace("{route}", route)
                        )
                    }

                    if(sm.getLastCommand(chatId) == Commands.deliverItems) {
                        val route = sm.getLastRoute(chatId).orEmpty()
                        sendToChannel(Messages.channelTextDeliveryItem
                            .replace("{phone}", phoneNumber)
                            .replace("{route}", route)
                        )
                    }

                    sendMessage(chatId.toString(), Messages.thanksForBooking, markupTemplates.primaryActionMarkup())
                    continue
                }
            }
        } catch (_: Exception) {
            // ignore
        }
    }
}


private suspend fun sendMessage(chatId: String, text: String, markup: KeyboardMarkup) {
    client.get("$api/sendMessage") {
        url {
            parameters.append("chat_id", chatId)
            parameters.append("text", text)
            parameters.append("reply_markup", json.encodeToString(markup))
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