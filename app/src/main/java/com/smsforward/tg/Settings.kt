package com.smsforward.tg

import android.content.Context

object Settings {
    private const val PREFS = "forwarder_prefs"
    private const val KEY_TOKEN = "bot_token"
    private const val KEY_CHAT_ID = "chat_id"
    private const val KEY_SIM1 = "sim1_enabled"
    private const val KEY_SIM2 = "sim2_enabled"

    fun getToken(context: Context): String = prefs(context).getString(KEY_TOKEN, "") ?: ""
    fun getChatId(context: Context): String = prefs(context).getString(KEY_CHAT_ID, "") ?: ""

    // ponytail: only two slots handled — no field device has more than 2 SIMs
    fun isSim1Enabled(context: Context): Boolean = prefs(context).getBoolean(KEY_SIM1, true)
    fun isSim2Enabled(context: Context): Boolean = prefs(context).getBoolean(KEY_SIM2, true)

    fun save(context: Context, token: String, chatId: String, sim1Enabled: Boolean, sim2Enabled: Boolean) {
        prefs(context).edit()
            .putString(KEY_TOKEN, token.trim())
            .putString(KEY_CHAT_ID, chatId.trim())
            .putBoolean(KEY_SIM1, sim1Enabled)
            .putBoolean(KEY_SIM2, sim2Enabled)
            .apply()
    }

    fun isConfigured(context: Context): Boolean =
        getToken(context).isNotEmpty() && getChatId(context).isNotEmpty()

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
