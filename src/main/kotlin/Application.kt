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

const val BOT_TOKEN = "8369620139:AAEtfxmnWd-ht2S7Z3g7VnTMJwiVv8k6kQA"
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

                if(text == "/start") {
                    client.get("$api/sendMessage") {
                        url {
                            parameters.append("chat_id", chatId.toString())
                            parameters.append("text", buildString {
                                append("Assalomu alaykum! \uD83D\uDC4B\n")
                                append("“Uchqorgon (qogay) – Toshkent ” yo‘nalishidagi taksi va pochta botiga xush kelibsiz!\n")
                                append("Quyidagi bo‘limlardan birini tanlang \uD83D\uDC47\n")
                            })
                            parameters.append("reply_markup", json.encodeToString(markupTemplates.primaryActionMarkup()))
                        }
                    }
                    continue
                }

                if(text == "\uD83E\uDDCD\u200D♂\uFE0F Yo‘lovchi sifatida band qilish") {
                    client.get("$api/sendMessage") {
                        url {
                            parameters.append("chat_id", chatId.toString())
                            parameters.append("text", buildString {
                                append("Necha kishilik joy band qilmoqchisiz? \uD83D\uDC65")
                            })
                            parameters.append("reply_markup", json.encodeToString(markupTemplates.availableOfSeatsMarkup()))
                        }
                    }
                    continue
                }

                if(text == "\uD83D\uDCE6 Yuk / pochta yuborish") {
                    client.get("$api/sendMessage") {
                        url {
                            parameters.append("chat_id", chatId.toString())
                            parameters.append("text", buildString {
                                append("Pochtani qaysi yo‘nalish bo‘yicha yubormoqchisiz? \uD83D\uDCE6")
                            })
                            parameters.append("reply_markup", json.encodeToString(markupTemplates.routesMarkup()))
                        }
                    }
                    continue
                }


                if(text == "Uchqorgon(qogay) – Toshkent" || text == "Toshkent – Uchqorgon(qogay)") {
                    client.get("$api/sendMessage") {
                        url {
                            parameters.append("chat_id", chatId.toString())
                            parameters.append("text", buildString {
                                append(buildString {
                                    append("Iltimos, siz bilan bog‘lanishimiz uchun telefon raqamingizni yozib yuboring \uD83D\uDCF1\n")
                                    append("(Masalan: +99890xxxxxxx | 90xxxxxxx)")
                                })
                            })
                            parameters.append("reply_markup", json.encodeToString(markupTemplates.requestContactMarkup()))
                        }
                    }
                    continue

                }
            }
        } catch (_: Exception) {
            // ignore
        }
    }
}
