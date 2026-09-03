package com.smsforward.tg

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class ForwardWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val sender = inputData.getString(KEY_SENDER) ?: return Result.failure()
        val toLabel = inputData.getString(KEY_TO_LABEL) ?: "неизвестно"
        val chatId = inputData.getString(KEY_CHAT_ID) ?: return Result.failure()
        val isDefault = inputData.getBoolean(KEY_IS_DEFAULT, false)
        val body = inputData.getString(KEY_BODY) ?: ""
        val timestamp = inputData.getLong(KEY_TIMESTAMP, System.currentTimeMillis())

        val text = formatForwardedMessage(sender, toLabel, body, timestamp)
        val ok = TelegramClient.sendMessage(Settings.TOKEN, chatId, text, Settings.RELAY_URL)
        if (ok) return Result.success()
        // Default channel keeps retrying until it gets through; the extra per-SIM
        // channel is fire-and-forget so a broken second destination can't loop forever.
        return if (isDefault) Result.retry() else Result.failure()
    }

    companion object {
        const val KEY_SENDER = "sender"
        const val KEY_TO_LABEL = "to_label"
        const val KEY_CHAT_ID = "chat_id"
        const val KEY_IS_DEFAULT = "is_default"
        const val KEY_BODY = "body"
        const val KEY_TIMESTAMP = "timestamp"
    }
}
