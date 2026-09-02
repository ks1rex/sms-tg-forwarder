package com.smsforward.tg

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class ForwardWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val sender = inputData.getString(KEY_SENDER) ?: return Result.failure()
        val body = inputData.getString(KEY_BODY) ?: ""
        val timestamp = inputData.getLong(KEY_TIMESTAMP, System.currentTimeMillis())

        val token = Settings.getToken(applicationContext)
        val chatId = Settings.getChatId(applicationContext)
        if (token.isEmpty() || chatId.isEmpty()) return Result.failure()

        val text = formatForwardedMessage(sender, body, timestamp)
        val ok = TelegramClient.sendMessage(token, chatId, text)
        return if (ok) Result.success() else Result.retry()
    }

    companion object {
        const val KEY_SENDER = "sender"
        const val KEY_BODY = "body"
        const val KEY_TIMESTAMP = "timestamp"
    }
}
