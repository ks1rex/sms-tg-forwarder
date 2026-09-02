package com.smsforward.tg

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class ForwardWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val sender = inputData.getString(KEY_SENDER) ?: return Result.failure()
        val toLabel = inputData.getString(KEY_TO_LABEL) ?: "неизвестно"
        val slot = inputData.getInt(KEY_SLOT, -1)
        val body = inputData.getString(KEY_BODY) ?: ""
        val timestamp = inputData.getLong(KEY_TIMESTAMP, System.currentTimeMillis())

        val text = formatForwardedMessage(sender, toLabel, body, timestamp)
        val chatIds = Settings.chatIdsForSlot(applicationContext, slot)
        val allOk = chatIds.map { TelegramClient.sendMessage(Settings.TOKEN, it, text, Settings.RELAY_URL) }.all { it }
        return if (allOk) Result.success() else Result.retry()
    }

    companion object {
        const val KEY_SENDER = "sender"
        const val KEY_TO_LABEL = "to_label"
        const val KEY_SLOT = "slot"
        const val KEY_BODY = "body"
        const val KEY_TIMESTAMP = "timestamp"
    }
}
