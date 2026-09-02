package com.smsforward.tg

import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object TelegramClient {
    /** Blocking — call from a background thread only. Returns true on HTTP 200. */
    fun sendMessage(token: String, chatId: String, text: String): Boolean {
        val url = URL("https://api.telegram.org/bot$token/sendMessage")
        val connection = url.openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000

            val body = "chat_id=${URLEncoder.encode(chatId, "UTF-8")}" +
                "&text=${URLEncoder.encode(text, "UTF-8")}"

            OutputStreamWriter(connection.outputStream).use { it.write(body) }
            connection.responseCode == 200
        } catch (e: Exception) {
            false
        } finally {
            connection.disconnect()
        }
    }
}
