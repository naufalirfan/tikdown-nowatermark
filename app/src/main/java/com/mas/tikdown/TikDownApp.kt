package com.mas.tikdown
import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.mas.tikdown.util.CrashHandler

class TikDownApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashHandler.install(this) // tulis stack trace crash ke files/crash.log
        try { MobileAds.initialize(this) {} } catch (t: Throwable) { android.util.Log.e("TikDown", "ads init gagal", t) }
        // UMP consent moved to MainActivity (needs Activity, not Application)
    }
}
