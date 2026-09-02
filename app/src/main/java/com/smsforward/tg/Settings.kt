package com.smsforward.tg

import android.content.Context

object Settings {
    private const val PREFS = "forwarder_prefs"
    private const val KEY_TOKEN = "bot_token"
    private const val KEY_CHAT_ID = "chat_id"

    fun getToken(context: Context): String = prefs(context).getString(KEY_TOKEN, "") ?: ""
    fun getChatId(context: Context): String = prefs(context).getString(KEY_CHAT_ID, "") ?: ""

    fun save(context: Context, token: String, chatId: String) {
        prefs(context).edit()
            .putString(KEY_TOKEN, token.trim())
            .putString(KEY_CHAT_ID, chatId.trim())
            .apply()
    }

    fun isConfigured(context: Context): Boolean =
        getToken(context).isNotEmpty() && getChatId(context).isNotEmpty()

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
