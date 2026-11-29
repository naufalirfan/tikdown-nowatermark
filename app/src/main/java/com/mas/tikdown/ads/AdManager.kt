package com.mas.tikdown.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

object AdIds {
    const val TEST_BANNER       = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_NATIVE       = "ca-app-pub-3940256099942544/2247696110"
    const val TEST_APP_OPEN     = "ca-app-pub-3940256099942544/9257395921"
    const val TEST_REWARDED     = "ca-app-pub-3940256099942544/5224354917"

    val BANNER: String
        get() = if (AdsConfig.USE_TEST_ADS) TEST_BANNER else AdsConfig.PROD_BANNER

    val INTERSTITIAL: String
        get() = if (AdsConfig.USE_TEST_ADS) TEST_INTERSTITIAL else AdsConfig.PROD_INTERSTITIAL

    val NATIVE: String
        get() = if (AdsConfig.USE_TEST_ADS) TEST_NATIVE else AdsConfig.PROD_NATIVE

    val APP_OPEN: String
        get() = if (AdsConfig.USE_TEST_ADS) TEST_APP_OPEN else AdsConfig.PROD_APP_OPEN

    val REWARDED: String
        get() = if (AdsConfig.USE_TEST_ADS) TEST_REWARDED else AdsConfig.PROD_REWARDED
}

class AdManager(private val context: Context) {
    private val tag = "TikDownAds"

    private var interstitial: InterstitialAd? = null
    private var isInterstitialLoading = false

    private var appOpenAd: AppOpenAd? = null
    private var isAppOpenLoading = false

    private var rewardedAd: RewardedAd? = null
    private var isRewardedLoading = false

    private val capPerHour = 3
    private val showTimes = mutableListOf<Long>()

    // ==========================================
    // Interstitial Ads
    // ==========================================
    fun preloadInterstitial(onLoaded: ((InterstitialAd) -> Unit)? = null) {
        if (interstitial != null || isInterstitialLoading) return
        isInterstitialLoading = true
        loadInterstitialInternal(AdIds.INTERSTITIAL, isFallback = false, onLoaded = onLoaded)
    }

    private fun loadInterstitialInternal(
        unitId: String,
        isFallback: Boolean,
        onLoaded: ((InterstitialAd) -> Unit)? = null,
        onFailed: ((LoadAdError) -> Unit)? = null
    ) {
        val request = AdRequest.Builder().build()
        InterstitialAd.load(context, unitId, request, object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) {
                Log.d(tag, "Interstitial loaded (unitId: $unitId, fallback: $isFallback)")
                interstitial = ad
                isInterstitialLoading = false
                onLoaded?.invoke(ad)
            }

            override fun onAdFailedToLoad(e: LoadAdError) {
                Log.w(tag, "Interstitial failed (unitId: $unitId, code: ${e.code}, msg: ${e.message})")
                interstitial = null
                if (!isFallback && AdsConfig.FALLBACK_TO_TEST_ADS_ON_NO_FILL && unitId != AdIds.TEST_INTERSTITIAL) {
                    Log.d(tag, "Retrying Interstitial with Test Ad unit...")
                    loadInterstitialInternal(AdIds.TEST_INTERSTITIAL, isFallback = true, onLoaded = onLoaded, onFailed = onFailed)
                } else {
                    isInterstitialLoading = false
                    onFailed?.invoke(e)
                }
            }
        })
    }

    fun canShowInterstitial(): Boolean {
        val now = System.currentTimeMillis()
        showTimes.removeAll { now - it > 3600_000 }
        return showTimes.size < capPerHour
    }

    fun showInterstitialIfAllowed(activity: Activity, onDismiss: () -> Unit) {
        if (!canShowInterstitial() || interstitial == null) {
            onDismiss()
            preloadInterstitial()
            return
        }
        interstitial?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                showTimes.add(System.currentTimeMillis())
                interstitial = null
                preloadInterstitial()
                onDismiss()
            }

            override fun onAdFailedToShowFullScreenContent(e: AdError) {
                Log.w(tag, "Interstitial show failed: ${e.message}")
                interstitial = null
                preloadInterstitial()
                onDismiss()
            }
        }
        interstitial?.show(activity)
    }

    // ==========================================
    // App Open Ads
    // ==========================================
    fun preloadAppOpen() {
        if (appOpenAd != null || isAppOpenLoading) return
        isAppOpenLoading = true
        loadAppOpenInternal(AdIds.APP_OPEN, isFallback = false)
    }

    private fun loadAppOpenInternal(unitId: String, isFallback: Boolean) {
        val request = AdRequest.Builder().build()
        AppOpenAd.load(context, unitId, request, AppOpenAd.APP_OPEN_AD_ORIENTATION_PORTRAIT,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    Log.d(tag, "AppOpen loaded (unitId: $unitId, fallback: $isFallback)")
                    appOpenAd = ad
                    isAppOpenLoading = false
                }

                override fun onAdFailedToLoad(e: LoadAdError) {
                    Log.w(tag, "AppOpen failed (unitId: $unitId, code: ${e.code}, msg: ${e.message})")
                    appOpenAd = null
                    if (!isFallback && AdsConfig.FALLBACK_TO_TEST_ADS_ON_NO_FILL && unitId != AdIds.TEST_APP_OPEN) {
                        loadAppOpenInternal(AdIds.TEST_APP_OPEN, isFallback = true)
                    } else {
                        isAppOpenLoading = false
                    }
                }
            })
    }

    fun showAppOpenIfAvailable(activity: Activity) {
        appOpenAd?.show(activity)
        appOpenAd = null
        preloadAppOpen()
    }

    // ==========================================
    // Rewarded Video Ads
    // ==========================================
    fun preloadRewarded(onLoaded: ((RewardedAd) -> Unit)? = null) {
        if (rewardedAd != null || isRewardedLoading) return
        isRewardedLoading = true
        loadRewardedInternal(AdIds.REWARDED, isFallback = false, onLoaded = onLoaded)
    }

    private fun loadRewardedInternal(
        unitId: String,
        isFallback: Boolean,
        onLoaded: ((RewardedAd) -> Unit)? = null,
        onFailed: ((LoadAdError) -> Unit)? = null
    ) {
        val request = AdRequest.Builder().build()
        RewardedAd.load(context, unitId, request, object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) {
                Log.d(tag, "Rewarded loaded successfully (unitId: $unitId, fallback: $isFallback)")
                rewardedAd = ad
                isRewardedLoading = false
                onLoaded?.invoke(ad)
            }

            override fun onAdFailedToLoad(e: LoadAdError) {
                Log.w(tag, "Rewarded failed to load (unitId: $unitId, code: ${e.code}, msg: ${e.message})")
                rewardedAd = null
                if (!isFallback && AdsConfig.FALLBACK_TO_TEST_ADS_ON_NO_FILL && unitId != AdIds.TEST_REWARDED) {
                    Log.d(tag, "Retrying Rewarded ad with Test Ad unit...")
                    loadRewardedInternal(AdIds.TEST_REWARDED, isFallback = true, onLoaded = onLoaded, onFailed = onFailed)
                } else {
                    isRewardedLoading = false
                    onFailed?.invoke(e)
                }
            }
        })
    }

    fun isRewardedReady(): Boolean = rewardedAd != null

    fun showRewarded(
        activity: Activity,
        onReward: () -> Unit,
        onFail: (String) -> Unit = {}
    ) {
        val ad = rewardedAd
        if (ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    rewardedAd = null
                    preloadRewarded()
                }

                override fun onAdFailedToShowFullScreenContent(e: AdError) {
                    Log.e(tag, "Rewarded show failed: ${e.message}")
                    rewardedAd = null
                    preloadRewarded()
                    onFail(e.message)
                }
            }
            ad.show(activity) {
                Log.d(tag, "User earned rewarded reward")
                rewardedAd = null
                onReward()
                preloadRewarded()
            }
        } else {
            // Belum ready: beri feedback ke user lalu muat langsung on-demand
            Toast.makeText(activity, "Memuat iklan video, mohon tunggu sebentar...", Toast.LENGTH_SHORT).show()
            loadRewardedInternal(
                unitId = AdIds.REWARDED,
                isFallback = false,
                onLoaded = { loadedAd ->
                    loadedAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            rewardedAd = null
                            preloadRewarded()
                        }

                        override fun onAdFailedToShowFullScreenContent(e: AdError) {
                            Log.e(tag, "Rewarded on-demand show failed: ${e.message}")
                            rewardedAd = null
                            preloadRewarded()
                            onFail(e.message)
                        }
                    }
                    loadedAd.show(activity) {
                        Log.d(tag, "User earned rewarded reward (on-demand)")
                        rewardedAd = null
                        onReward()
                        preloadRewarded()
                    }
                },
                onFailed = { error ->
                    val errorMsg = "Iklan belum tersedia (${error.code}: ${error.message}). Coba sesaat lagi."
                    Toast.makeText(activity, errorMsg, Toast.LENGTH_LONG).show()
                    onFail(errorMsg)
                }
            )
        }
    }
}
