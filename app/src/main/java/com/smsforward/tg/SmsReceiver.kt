package com.smsforward.tg

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.telephony.SubscriptionManager
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        if (messages.isEmpty()) return

        val subscriptionId = intent.getIntExtra(SubscriptionManager.EXTRA_SUBSCRIPTION_INDEX, -1)
        val slot = resolveSimSlot(context, subscriptionId)

        // "Пересылать с SIM N" only gates that SIM's extra channel — the default channel
        // always gets every SMS from every SIM regardless of this toggle.
        val manualNumber = when (slot) {
            0 -> Settings.getSim1Number(context)
            1 -> Settings.getSim2Number(context)
            else -> ""
        }
        val toLabel = resolveSimLabel(context, subscriptionId, slot, manualNumber)
        val sender = messages[0].originatingAddress ?: "unknown"
        val body = messages.joinToString(separator = "") { it.messageBody ?: "" }
        val timestamp = messages[0].timestampMillis

        // One work item per destination chat — a failure/retry on one channel must not
        // re-send an already-delivered message to the others. Only the default channel
        // retries until delivered; the extra per-SIM channel gets a single attempt.
        for (chatId in Settings.chatIdsForSlot(context, slot)) {
            val data = Data.Builder()
                .putString(ForwardWorker.KEY_SENDER, sender)
                .putString(ForwardWorker.KEY_TO_LABEL, toLabel)
                .putString(ForwardWorker.KEY_CHAT_ID, chatId)
                .putBoolean(ForwardWorker.KEY_IS_DEFAULT, chatId == Settings.DEFAULT_CHAT_ID)
                .putString(ForwardWorker.KEY_BODY, body)
                .putLong(ForwardWorker.KEY_TIMESTAMP, timestamp)
                .build()

            // ponytail: no setExpedited() — on API<31 that requires getForegroundInfo(),
            // which crashes the app (default impl throws) without a foreground notification,
            // and a visible notification would defeat the point of a hidden forwarder.
            val request = OneTimeWorkRequestBuilder<ForwardWorker>()
                .setInputData(data)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "forward_${timestamp}_${sender}_$chatId",
                ExistingWorkPolicy.KEEP,
                request
            )
        }
    }
}
