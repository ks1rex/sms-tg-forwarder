package com.smsforward.tg

import android.content.Context

object Settings {
    private const val PREFS = "forwarder_prefs"
    private const val KEY_TOKEN = "bot_token"
    private const val KEY_CHAT_ID = "chat_id"
    private const val KEY_SIM1 = "sim1_enabled"
    private const val KEY_SIM2 = "sim2_enabled"
    private const val KEY_SIM1_NUMBER = "sim1_number"
    private const val KEY_SIM2_NUMBER = "sim2_number"
    private const val KEY_SIM1_CHAT_ID = "sim1_chat_id"
    private const val KEY_SIM2_CHAT_ID = "sim2_chat_id"
    private const val KEY_RELAY_URL = "relay_url"

    // ponytail: default token/relay baked in so nothing needs typing on every handset —
    // both still overridable per-device via their fields.
    private const val DEFAULT_TOKEN = "8379905858:AAEZCKwzDbObWdDSoItMB1lQhRWwlpiUksE"
    private const val DEFAULT_RELAY_URL = "https://shrill-cloud-3dad.novyrusshian1.workers.dev/"

    fun getToken(context: Context): String = prefs(context).getString(KEY_TOKEN, DEFAULT_TOKEN) ?: DEFAULT_TOKEN
    fun getChatId(context: Context): String = prefs(context).getString(KEY_CHAT_ID, "") ?: ""
    fun getRelayUrl(context: Context): String =
        prefs(context).getString(KEY_RELAY_URL, DEFAULT_RELAY_URL) ?: DEFAULT_RELAY_URL

    // ponytail: only two slots handled — no field device has more than 2 SIMs
    fun isSim1Enabled(context: Context): Boolean = prefs(context).getBoolean(KEY_SIM1, true)
    fun isSim2Enabled(context: Context): Boolean = prefs(context).getBoolean(KEY_SIM2, true)
    fun getSim1Number(context: Context): String = prefs(context).getString(KEY_SIM1_NUMBER, "") ?: ""
    fun getSim2Number(context: Context): String = prefs(context).getString(KEY_SIM2_NUMBER, "") ?: ""
    fun getSim1ChatId(context: Context): String = prefs(context).getString(KEY_SIM1_CHAT_ID, "") ?: ""
    fun getSim2ChatId(context: Context): String = prefs(context).getString(KEY_SIM2_CHAT_ID, "") ?: ""

    /** Chat id to forward to for a given slot: per-SIM override if set, else the default chat id. */
    fun chatIdForSlot(context: Context, slot: Int): String {
        val override = when (slot) {
            0 -> getSim1ChatId(context)
            1 -> getSim2ChatId(context)
            else -> ""
        }
        return override.ifBlank { getChatId(context) }
    }

    fun save(
        context: Context,
        token: String,
        chatId: String,
        sim1Enabled: Boolean,
        sim2Enabled: Boolean,
        sim1Number: String,
        sim2Number: String,
        sim1ChatId: String,
        sim2ChatId: String,
        relayUrl: String
    ) {
        prefs(context).edit()
            .putString(KEY_TOKEN, token.trim())
            .putString(KEY_CHAT_ID, chatId.trim())
            .putBoolean(KEY_SIM1, sim1Enabled)
            .putBoolean(KEY_SIM2, sim2Enabled)
            .putString(KEY_SIM1_NUMBER, sim1Number.trim())
            .putString(KEY_SIM2_NUMBER, sim2Number.trim())
            .putString(KEY_SIM1_CHAT_ID, sim1ChatId.trim())
            .putString(KEY_SIM2_CHAT_ID, sim2ChatId.trim())
            .putString(KEY_RELAY_URL, relayUrl.trim())
            .apply()
    }

    fun isConfigured(context: Context): Boolean =
        getToken(context).isNotEmpty() && getChatId(context).isNotEmpty()

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
