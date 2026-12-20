package com.mas.tikdown.premium

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * - SD 576p: 2x pertama per hari langsung download tanpa iklan interstitial; ke-3 dst. tampilkan ads.
 * - HD/4K: token dari rewarded ad (1 token = 1x HD/4K tanpa premium).
 */
class QuotaManager(ctx: Context) {
    private val prefs: SharedPreferences = ctx.getSharedPreferences("tikdown_prefs", Context.MODE_PRIVATE)
    private val dailySdNoAdLimit = 2

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    /** Returns true if the user still has a free no-ad SD download today (max 2/day), and consumes 1. */
    fun consumeSdNoAdQuota(): Boolean {
        val today = todayKey()
        val savedDay = prefs.getString("sd_noad_day", null)
        val count = if (savedDay == today) prefs.getInt("sd_noad_count", 0) else 0
        if (count >= dailySdNoAdLimit) return false
        prefs.edit()
            .putString("sd_noad_day", today)
            .putInt("sd_noad_count", count + 1)
            .apply()
        return true
    }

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
