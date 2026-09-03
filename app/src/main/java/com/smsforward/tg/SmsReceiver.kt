package com.smsforward.tg

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.telephony.SubscriptionManager
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        if (messages.isEmpty()) return

        val subscriptionId = intent.getIntExtra(SubscriptionManager.EXTRA_SUBSCRIPTION_INDEX, -1)
        val slot = resolveSimSlot(context, subscriptionId)

        val slot1Enabled = Settings.isSim1Enabled(context)
        val slot2Enabled = Settings.isSim2Enabled(context)
        val allowed = when (slot) {
            0 -> slot1Enabled
            1 -> slot2Enabled
            else -> true // unknown slot (single-SIM phone or unresolvable) — don't drop the message
        }
        if (!allowed) return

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
        // re-send an already-delivered message to the others.
        for (chatId in Settings.chatIdsForSlot(context, slot)) {
            val data = Data.Builder()
                .putString(ForwardWorker.KEY_SENDER, sender)
                .putString(ForwardWorker.KEY_TO_LABEL, toLabel)
                .putString(ForwardWorker.KEY_CHAT_ID, chatId)
                .putString(ForwardWorker.KEY_BODY, body)
                .putLong(ForwardWorker.KEY_TIMESTAMP, timestamp)
                .build()

            val request = OneTimeWorkRequestBuilder<ForwardWorker>()
                .setInputData(data)
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "forward_${timestamp}_${sender}_$chatId",
                ExistingWorkPolicy.KEEP,
                request
            )
        }
    }
}
