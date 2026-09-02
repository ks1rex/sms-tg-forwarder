package com.smsforward.tg

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SubscriptionManager
import androidx.core.app.ActivityCompat

/** Slot index (0-based) for a subscription id, or -1 if unknown. */
fun resolveSimSlot(context: Context, subscriptionId: Int): Int {
    if (subscriptionId < 0) return -1
    if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
        != PackageManager.PERMISSION_GRANTED
    ) return -1

    return try {
        val sm = context.getSystemService(SubscriptionManager::class.java) ?: return -1
        val info = sm.activeSubscriptionInfoList ?: return -1
        info.firstOrNull { it.subscriptionId == subscriptionId }?.simSlotIndex ?: -1
    } catch (e: SecurityException) {
        -1
    }
}

/**
 * The receiving SIM's own phone number. Falls back to [manualNumber] (set by the user in
 * Settings) if the carrier doesn't expose it, then to a "SIM N" label if even that is empty.
 */
fun resolveSimLabel(context: Context, subscriptionId: Int, slotIndex: Int, manualNumber: String): String {
    if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE)
        == PackageManager.PERMISSION_GRANTED && subscriptionId >= 0
    ) {
        try {
            val sm = context.getSystemService(SubscriptionManager::class.java)
            val info = sm?.activeSubscriptionInfoList?.firstOrNull { it.subscriptionId == subscriptionId }
            @Suppress("DEPRECATION")
            val number = info?.number
            if (!number.isNullOrBlank()) return number
        } catch (e: SecurityException) {
            // fall through
        }
    }
    if (manualNumber.isNotBlank()) return manualNumber
    return if (slotIndex >= 0) "SIM ${slotIndex + 1}" else "неизвестно"
}
