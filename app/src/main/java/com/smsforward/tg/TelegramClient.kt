package com.smsforward.tg

import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object TelegramClient {
    /** Blocking — call from a background thread only. Returns true on success. */
    fun sendMessage(token: String, chatId: String, text: String, relayUrl: String = ""): Boolean =
        sendMessageVerbose(token, chatId, text, relayUrl).first

    /** Same as [sendMessage] but also returns a human-readable reason on failure, for on-device diagnostics. */
    fun sendMessageVerbose(token: String, chatId: String, text: String, relayUrl: String = ""): Pair<Boolean, String> {
        val useRelay = relayUrl.isNotBlank()
        val url = if (useRelay) URL(relayUrl) else URL("https://api.telegram.org/bot$token/sendMessage")
        val connection = url.openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000

            if (useRelay) {
                // ponytail: relay speaks JSON (token/chat_id/text) and forwards to Telegram itself —
                // exists because api.telegram.org gets DPI-blocked on some carriers without a VPN.
                connection.setRequestProperty("Content-Type", "application/json")
                val json = JSONObject()
                    .put("token", token)
                    .put("chat_id", chatId)
                    .put("text", text)
                    .toString()
                OutputStreamWriter(connection.outputStream).use { it.write(json) }
            } else {
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                val body = "chat_id=${URLEncoder.encode(chatId, "UTF-8")}" +
                    "&text=${URLEncoder.encode(text, "UTF-8")}"
                OutputStreamWriter(connection.outputStream).use { it.write(body) }
            }

            val code = connection.responseCode
            if (code in 200..299) {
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
