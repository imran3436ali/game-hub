package com.example.data

import android.app.Activity
import android.content.Context
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

data class AdPlacementConfig(
    val bannerEnabled: Boolean = true,
    val rewardedEnabled: Boolean = true,
    val interstitialEnabled: Boolean = true,
    val interstitialFrequencyLevels: Int = 4,
    val bannerUnitId: String = BuildConfig.ADMOB_BANNER_ID,
    val rewardedUnitId: String = BuildConfig.ADMOB_REWARDED_ID,
    val interstitialUnitId: String = BuildConfig.ADMOB_INTERSTITIAL_ID
)

enum class RewardedPlacement {
    EXTRA_TUBE,
    EXTRA_HINTS,
    BONUS_COINS
}

class AdManager(
    var config: AdPlacementConfig = AdPlacementConfig()
) {
    private var initialized = false
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var isLoadingInterstitial = false
    private var isLoadingRewarded = false
    private var levelsCompletedSinceInterstitial = 0

    fun initialize(context: Context) {
        if (initialized) return
        initialized = true
        runCatching {
            MobileAds.initialize(context.applicationContext) {
                preloadInterstitial(context.applicationContext)
                preloadRewarded(context.applicationContext)
            }
        }
    }

    fun shouldShowBanner(adsEnabled: Boolean, isGameplayActive: Boolean): Boolean {
        return adsEnabled && config.bannerEnabled && !isGameplayActive
    }

    fun shouldShowInterstitialAfterLevel(
        adsEnabled: Boolean,
        interstitialEnabled: Boolean
    ): Boolean {
        if (!adsEnabled || !interstitialEnabled || !config.interstitialEnabled) return false
        levelsCompletedSinceInterstitial++
        if (levelsCompletedSinceInterstitial >= config.interstitialFrequencyLevels) {
            levelsCompletedSinceInterstitial = 0
            return true
        }
        return false
    }

    fun preloadInterstitial(context: Context) {
        if (isLoadingInterstitial || interstitialAd != null) return
        isLoadingInterstitial = true
        val request = AdRequest.Builder().build()
        runCatching {
            InterstitialAd.load(
                context.applicationContext,
                config.interstitialUnitId,
                request,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isLoadingInterstitial = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        isLoadingInterstitial = false
                    }
                }
            )
        }.onFailure {
            isLoadingInterstitial = false
        }
    }

    fun showInterstitialIfReady(activity: Activity?, onDismissed: () -> Unit): Boolean {
        val ad = interstitialAd
        if (ad == null || activity == null) {
            if (activity != null) preloadInterstitial(activity.applicationContext)
            return false
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                preloadInterstitial(activity.applicationContext)
                onDismissed()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                preloadInterstitial(activity.applicationContext)
                onDismissed()
            }
        }
        ad.show(activity)
        return true
    }

    fun preloadRewarded(context: Context) {
        if (isLoadingRewarded || rewardedAd != null) return
        isLoadingRewarded = true
        val request = AdRequest.Builder().build()
        runCatching {
            RewardedAd.load(
                context.applicationContext,
                config.rewardedUnitId,
                request,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        isLoadingRewarded = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        isLoadingRewarded = false
                    }
                }
            )
        }.onFailure {
            isLoadingRewarded = false
        }
    }

    suspend fun showRewardedAd(
        activity: Activity?,
        onLoadingProgress: (Float) -> Unit
    ): Boolean {
        if (activity == null) return false
        onLoadingProgress(0.25f)

        var ad = rewardedAd
        if (ad == null) {
            val loaded = CompletableDeferred<RewardedAd?>()
            isLoadingRewarded = true
            val request = AdRequest.Builder().build()
            runCatching {
                RewardedAd.load(
                    activity.applicationContext,
                    config.rewardedUnitId,
                    request,
                    object : RewardedAdLoadCallback() {
                        override fun onAdLoaded(loadedAd: RewardedAd) {
                            rewardedAd = loadedAd
                            isLoadingRewarded = false
                            loaded.complete(loadedAd)
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            rewardedAd = null
                            isLoadingRewarded = false
                            loaded.complete(null)
                        }
                    }
                )
            }.onFailure {
                isLoadingRewarded = false
                loaded.complete(null)
            }
            onLoadingProgress(0.65f)
            ad = withTimeoutOrNull(4500L) { loaded.await() }
        }

        if (ad == null) {
            return false
        }

        val rewardEarned = CompletableDeferred<Boolean>()
        var earned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                preloadRewarded(activity.applicationContext)
                if (!rewardEarned.isCompleted) rewardEarned.complete(earned)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                preloadRewarded(activity.applicationContext)
                if (!rewardEarned.isCompleted) rewardEarned.complete(false)
            }
        }
        onLoadingProgress(1f)
        ad.show(activity) {
            earned = true
        }
        return rewardEarned.await()
    }
}
