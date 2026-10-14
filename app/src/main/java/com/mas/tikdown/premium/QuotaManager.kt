package com.mas.tikdown.premium

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.*

class QuotaManager(ctx: Context) {
    private val prefs: SharedPreferences = ctx.getSharedPreferences("tikdown_prefs", Context.MODE_PRIVATE)
    private val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun remainingFree(): Int {
        val today = fmt.format(Date())
        val savedDate = prefs.getString("quota_date","")
        val count = if (savedDate == today) prefs.getInt("quota_count",0) else 0
        return maxOf(0, 3 - count)
    }
    fun canDownload(isPremium: Boolean): Boolean = isPremium || remainingFree() > 0

    fun recordDownload(isPremium: Boolean) {
        if (isPremium) return
        val today = fmt.format(Date())
        val savedDate = prefs.getString("quota_date","")
        val count = if (savedDate == today) prefs.getInt("quota_count",0) else 0
        prefs.edit().putString("quota_date", today).putInt("quota_count", count+1).apply()
    }

    // Rewarded HD token: 1 token = 1x HD/4K tanpa premium
    fun hasHdToken(): Boolean = prefs.getInt("hd_tokens",0) > 0
    fun grantHdToken() { prefs.edit().putInt("hd_tokens", prefs.getInt("hd_tokens",0)+1).apply() }
    fun consumeHdToken(): Boolean {
        val n = prefs.getInt("hd_tokens",0)
        if (n <= 0) return false
        prefs.edit().putInt("hd_tokens", n-1).apply()
        return true
    }
    fun hdTokens(): Int = prefs.getInt("hd_tokens",0)
}
