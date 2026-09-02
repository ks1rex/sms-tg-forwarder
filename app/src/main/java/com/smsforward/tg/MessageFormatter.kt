package com.smsforward.tg

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatForwardedMessage(sender: String, body: String, timestampMs: Long): String {
    val time = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date(timestampMs))
    return "📱 $sender ($time)\n$body"
}
