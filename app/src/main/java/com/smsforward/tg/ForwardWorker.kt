package com.smsforward.tg

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class ForwardWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val sender = inputData.getString(KEY_SENDER) ?: return Result.failure()
        val toLabel = inputData.getString(KEY_TO_LABEL) ?: "неизвестно"
        val chatId = inputData.getString(KEY_CHAT_ID) ?: return Result.failure()
        val body = inputData.getString(KEY_BODY) ?: ""
        val timestamp = inputData.getLong(KEY_TIMESTAMP, System.currentTimeMillis())

        val text = formatForwardedMessage(sender, toLabel, body, timestamp)
        // ponytail: no retries — a failed send just fails, it never re-fires to a chat that already got it.
        val ok = TelegramClient.sendMessage(Settings.TOKEN, chatId, text, Settings.RELAY_URL)
        return if (ok) Result.success() else Result.failure()
    }

    companion object {
        const val KEY_SENDER = "sender"
        const val KEY_TO_LABEL = "to_label"
        const val KEY_CHAT_ID = "chat_id"
        const val KEY_BODY = "body"
        const val KEY_TIMESTAMP = "timestamp"
    }
}
