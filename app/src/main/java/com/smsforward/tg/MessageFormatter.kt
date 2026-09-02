package com.smsforward.tg

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatForwardedMessage(sender: String, toLabel: String, body: String, timestampMs: Long): String {
    val time = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date(timestampMs))
    return "📱 От: $sender\nНа: $toLabel ($time)\n$body"
}
