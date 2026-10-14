package com.mas.tikdown.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

object AdIds {
    // Test <-> Production di satu tempat: AdsConfig
    val BANNER = if (AdsConfig.USE_TEST_ADS) "ca-app-pub-3940256099942544/6300978111" else AdsConfig.PROD_BANNER
    val INTERSTITIAL = if (AdsConfig.USE_TEST_ADS) "ca-app-pub-3940256099942544/1033173712" else AdsConfig.PROD_INTERSTITIAL
    val NATIVE = if (AdsConfig.USE_TEST_ADS) "ca-app-pub-3940256099942544/2247696110" else AdsConfig.PROD_NATIVE
    val APP_OPEN = if (AdsConfig.USE_TEST_ADS) "ca-app-pub-3940256099942544/9257395921" else AdsConfig.PROD_APP_OPEN
    val REWARDED = if (AdsConfig.USE_TEST_ADS) "ca-app-pub-3940256099942544/5224354917" else AdsConfig.PROD_REWARDED
}

class AdManager(private val context: Context) {
    private var interstitial: InterstitialAd? = null
    private var appOpenAd: AppOpenAd? = null
    private var rewardedAd: RewardedAd? = null
    private var lastInterstitialShow = 0L
    private val capPerHour = 3
    private val showTimes = mutableListOf<Long>()

    fun preloadInterstitial() {
        InterstitialAd.load(context, AdIds.INTERSTITIAL, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitial = ad }
                override fun onAdFailedToLoad(e: LoadAdError) { interstitial = null }
            })
    }
    fun preloadAppOpen() {
        AppOpenAd.load(context, AdIds.APP_OPEN, AdRequest.Builder().build(), AppOpenAd.APP_OPEN_AD_ORIENTATION_PORTRAIT,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) { appOpenAd = ad }
                override fun onAdFailedToLoad(e: LoadAdError) { appOpenAd = null }
            })
    }
    fun canShowInterstitial(): Boolean {
        val now = System.currentTimeMillis()
        showTimes.removeAll { now - it > 3600_000 }
        return showTimes.size < capPerHour
    }
    fun showInterstitialIfAllowed(activity: Activity, onDismiss: () -> Unit) {
        if (!canShowInterstitial() || interstitial == null) { onDismiss(); return }
        interstitial?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { showTimes.add(System.currentTimeMillis()); preloadInterstitial(); onDismiss() }
            override fun onAdFailedToShowFullScreenContent(e: AdError) { preloadInterstitial(); onDismiss() }
        }
        interstitial?.show(activity)
    }
    fun preloadRewarded() {
        RewardedAd.load(context, AdIds.REWARDED, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { rewardedAd = ad }
                override fun onAdFailedToLoad(e: LoadAdError) { rewardedAd = null }
            })
    }
    fun showRewarded(activity: Activity, onReward: () -> Unit, onFail: () -> Unit = {}) {
        val ad = rewardedAd
        if (ad == null) { onFail(); preloadRewarded(); return }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { preloadRewarded() }
            override fun onAdFailedToShowFullScreenContent(e: AdError) { preloadRewarded(); onFail() }
        }
        ad.show(activity) { onReward(); preloadRewarded() }
    }
    fun isRewardedReady(): Boolean = rewardedAd != null
    fun showAppOpenIfAvailable(activity: Activity) {
        appOpenAd?.show(activity)
        preloadAppOpen()
    }
}
