package com.mas.tikdown.premium

import android.content.Context
import android.content.SharedPreferences

/**
 * Limit harian dihapus — unduhan gratis unlimited, pembatasnya kualitas (SD 576p).
 * Yang tersisa hanya token HD dari rewarded ad: 1 token = 1x HD/4K tanpa premium.
 */
class QuotaManager(ctx: Context) {
    private val prefs: SharedPreferences = ctx.getSharedPreferences("tikdown_prefs", Context.MODE_PRIVATE)

    fun hasHdToken(): Boolean = prefs.getInt("hd_tokens", 0) > 0
    fun grantHdToken() { prefs.edit().putInt("hd_tokens", prefs.getInt("hd_tokens", 0) + 1).apply() }
    fun consumeHdToken(): Boolean {
        val n = prefs.getInt("hd_tokens", 0)
        if (n <= 0) return false
        prefs.edit().putInt("hd_tokens", n - 1).apply()
        return true
    }
    fun hdTokens(): Int = prefs.getInt("hd_tokens", 0)
}
