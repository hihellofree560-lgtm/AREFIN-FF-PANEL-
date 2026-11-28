package com.arefin.ffpanel

import android.content.Context
import android.provider.Settings
import java.util.UUID

object Utils {
    fun getDeviceID(context: Context): String {
        // For Android 11+, use Installation ID or Combine Android ID + Device Model
        val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        val model = android.os.Build.MODEL
        // Simple hash to create a unique ID for this specific device
        return (androidId + model).hashCode().toString().takeLast(8)
    }

    fun generateUniqueKey(): String {
        return "AREFIN-" + UUID.randomUUID().toString().substring(0, 8).uppercase()
    }

    fun checkRoot(): Boolean {
        try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
            val result = process.waitFor()
            return result == 0
        } catch (e: Exception) {
            return false
        }
    }
}
