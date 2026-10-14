package com.mas.tikdown
import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

class TikDownApp : Application() {
    override fun onCreate() {
        super.onCreate()
        MobileAds.initialize(this) {}
        // UMP consent (GDPR/CPRA)
        val params = ConsentRequestParameters.Builder().build()
        val consentInfo: ConsentInformation = UserMessagingPlatform.getConsentInformation(this)
        consentInfo.requestConsentInfoUpdate(params, {
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(this) { _ -> }
        }, {})
    }
}
