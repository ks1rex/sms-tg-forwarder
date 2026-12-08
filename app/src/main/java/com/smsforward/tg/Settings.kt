package com.smsforward.tg

import android.content.Context

object Settings {
    private const val PREFS = "forwarder_prefs"
    private const val KEY_SIM1 = "sim1_enabled"
    private const val KEY_SIM2 = "sim2_enabled"
    private const val KEY_SIM1_NUMBER = "sim1_number"
    private const val KEY_SIM2_NUMBER = "sim2_number"
    private const val KEY_SIM1_CHAT_ID = "sim1_chat_id"
    private const val KEY_SIM2_CHAT_ID = "sim2_chat_id"
    private const val KEY_SAVED = "saved_once"

    // ponytail: hardcoded, not user-editable — same bot/relay/default channel on every handset,
    // change here and rebuild if they ever need to change.
    const val TOKEN = "8379905858:AAEZCKwzDbObWdDSoItMB1lQhRWwlpiUksE"
    const val RELAY_URL = "https://tg-check-1ef3ea79.netlify.app/.netlify/functions/worker"
    const val DEFAULT_CHAT_ID = "-1004298180257"

    // ponytail: only two slots handled — no field device has more than 2 SIMs
    fun isSim1Enabled(context: Context): Boolean = prefs(context).getBoolean(KEY_SIM1, true)
    fun isSim2Enabled(context: Context): Boolean = prefs(context).getBoolean(KEY_SIM2, true)
    fun getSim1Number(context: Context): String = prefs(context).getString(KEY_SIM1_NUMBER, "") ?: ""
    fun getSim2Number(context: Context): String = prefs(context).getString(KEY_SIM2_NUMBER, "") ?: ""
    fun getSim1ChatId(context: Context): String = prefs(context).getString(KEY_SIM1_CHAT_ID, "") ?: ""
    fun getSim2ChatId(context: Context): String = prefs(context).getString(KEY_SIM2_CHAT_ID, "") ?: ""

    /**
     * Always includes the default chat, unconditionally — the SIM enable toggle never blocks it.
     * Adds the per-SIM override too, but only when that SIM's toggle is on and an override is set.
     */
    fun chatIdsForSlot(context: Context, slot: Int): List<String> {
        val enabled = when (slot) {
            0 -> isSim1Enabled(context)
            1 -> isSim2Enabled(context)
            else -> true
        }
        val override = when (slot) {
            0 -> getSim1ChatId(context)
            1 -> getSim2ChatId(context)
            else -> ""
        }
        return if (enabled && override.isNotBlank() && override != DEFAULT_CHAT_ID) {
            listOf(DEFAULT_CHAT_ID, override)
        } else {
            listOf(DEFAULT_CHAT_ID)
        }
    }

    fun save(
        context: Context,
        sim1Enabled: Boolean,
        sim2Enabled: Boolean,
        sim1Number: String,
        sim2Number: String,
        sim1ChatId: String,
        sim2ChatId: String
    ) {
        prefs(context).edit()
            .putBoolean(KEY_SIM1, sim1Enabled)
            .putBoolean(KEY_SIM2, sim2Enabled)
            .putString(KEY_SIM1_NUMBER, sim1Number.trim())
            .putString(KEY_SIM2_NUMBER, sim2Number.trim())
            .putString(KEY_SIM1_CHAT_ID, sim1ChatId.trim())
            .putString(KEY_SIM2_CHAT_ID, sim2ChatId.trim())
            .putBoolean(KEY_SAVED, true)
            .apply()
    }

    /** True once the user has saved settings at least once — drives the view/edit toggle in the UI. */
    fun hasSavedOnce(context: Context): Boolean = prefs(context).getBoolean(KEY_SAVED, false)

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
