package com.mas.tikdown

import android.app.Application
import android.provider.Settings
import android.util.Log
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.mas.tikdown.util.CrashHandler
import java.security.MessageDigest

class TikDownApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashHandler.install(this) // tulis stack trace crash ke files/crash.log
        try {
            val testDeviceIds = mutableListOf(AdRequest.DEVICE_ID_EMULATOR)
            // Otomatis daftarkan hash ANDROID_ID perangkat tester agar AdMob menyajikan Test Ads
            // untuk unit produksi tanpa terkena risiko blokir akun invalid click ataupun no-fill.
            val androidId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
            if (!androidId.isNullOrBlank()) {
                try {
                    val md = MessageDigest.getInstance("MD5")
                    val hash = md.digest(androidId.toByteArray(Charsets.UTF_8)).joinToString("") { "%02X".format(it) }
                    testDeviceIds.add(hash)
                    Log.i("TikDownAds", "AdMob Test Device registered: $hash")
                } catch (e: Exception) {
                    Log.w("TikDownAds", "Failed to compute test device hash", e)
                }
            }

            val config = RequestConfiguration.Builder()
                .setTestDeviceIds(testDeviceIds)
                .build()
            MobileAds.setRequestConfiguration(config)
            MobileAds.initialize(this) { initStatus ->
                Log.d("TikDownAds", "MobileAds initialized: ${initStatus.adapterStatusMap}")
            }
        } catch (t: Throwable) {
            Log.e("TikDown", "ads init gagal", t)
        }
    }
}
