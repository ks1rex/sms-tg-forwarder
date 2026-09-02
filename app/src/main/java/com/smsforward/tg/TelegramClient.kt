package com.smsforward.tg

import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object TelegramClient {
    /** Blocking — call from a background thread only. Returns true on HTTP 200. */
    fun sendMessage(token: String, chatId: String, text: String): Boolean =
        sendMessageVerbose(token, chatId, text).first

    /** Same as [sendMessage] but also returns a human-readable reason on failure, for on-device diagnostics. */
    fun sendMessageVerbose(token: String, chatId: String, text: String): Pair<Boolean, String> {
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
            val code = connection.responseCode
            if (code == 200) {
                true to "OK"
            } else {
                val errorBody = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                false to "HTTP $code: $errorBody"
            }
        } catch (e: Exception) {
            false to "${e.javaClass.simpleName}: ${e.message}"
        } finally {
            connection.disconnect()
        }
    }
}
