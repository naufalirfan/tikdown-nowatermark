package com.mas.tikdown
import android.app.Application
import com.google.android.gms.ads.MobileAds

class TikDownApp : Application() {
    override fun onCreate() {
        super.onCreate()
        MobileAds.initialize(this) {}
        // UMP consent moved to MainActivity (needs Activity, not Application)
    }
}
