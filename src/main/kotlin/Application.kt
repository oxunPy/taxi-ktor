package com.example

import com.example.models.chat.Update
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.server.application.*
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

//fun main(args: Array<String>) {
//    io.ktor.server.netty.EngineMain.main(args)
//}
//
//fun Application.module() {
//    configureHTTP()
//    configureSerialization()
//    configureRouting()
//}


const val BOT_TOKEN = "7735852167:AAEVnYr4dAgYXoAcxtdWcciGJ8UHHLbSmgA"
val markupTemplates = MarkupTemplates()

fun main() {
    embeddedServer(Netty, port = 8080) {
        module()
    }.start(wait = false)

    // Start polling
    runBlocking {
        startLongPolling()
    }
}

fun Application.module() {
    println("✅ Ktor Telegram Bot started")
}

private val json = Json { ignoreUnknownKeys = true }

suspend fun startLongPolling() {
    val client = HttpClient(CIO)
    var offset = 0L
    val api = "https://api.telegram.org/bot$BOT_TOKEN"

    println("🚀 Long polling started...")

    while (true) {
        try {
            val response: HttpResponse = client.get("$api/getUpdates?timeout=300&offset=$offset")
            val body = response.bodyAsText()
            val updates =
                json.decodeFromString<List<Update>>(Json.parseToJsonElement(body).jsonObject["result"].toString())

            for (update in updates) {
                offset = update.updateId + 1
                val text = update.message?.text ?: continue
                val chatId = update.message.chat.id

                client.get("$api/sendMessage") {
                    url {
                        parameters.append("chat_id", chatId.toString())
                        parameters.append("text", "Вы написали: $text")
                        parameters.append("reply_markup", json.encodeToString(markupTemplates.requestContactMarkup()))
                    }
                }
            }
        } catch (_: Exception) {
            // ignore
        }
    }
}
