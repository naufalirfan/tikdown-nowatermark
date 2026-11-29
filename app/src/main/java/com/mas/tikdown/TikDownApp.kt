package com.mas.tikdown
import android.app.Application
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.mas.tikdown.util.CrashHandler

class TikDownApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashHandler.install(this) // tulis stack trace crash ke files/crash.log
        try {
            val config = RequestConfiguration.Builder()
                .setTestDeviceIds(listOf(AdRequest.DEVICE_ID_EMULATOR))
                .build()
            MobileAds.setRequestConfiguration(config)
            MobileAds.initialize(this) { initStatus ->
                android.util.Log.d("TikDownAds", "MobileAds initialized: ${initStatus.adapterStatusMap}")
            }
        } catch (t: Throwable) {
            android.util.Log.e("TikDown", "ads init gagal", t)
        }
        // UMP consent moved to MainActivity (needs Activity, not Application)
    }
}
