package com.example.data

import kotlinx.coroutines.delay

/**
 * Configurable AdMob-ready advertisement module.
 *
 * Keeps ads strictly out of active liquid-pouring gameplay and only surfaces
 * optional banner slots on non-gameplay screens, optional interstitials between
 * levels, and opt-in rewarded placements for extra tubes or hints.
 *
 * To connect live Google Mobile Ads in production:
 * 1. Add `com.google.android.gms:play-services-ads` to `app/build.gradle.kts`
 * 2. Declare `com.google.android.gms.ads.APPLICATION_ID` in `AndroidManifest.xml`
 * 3. Implement `AdManager` with `RewardedAd`, `InterstitialAd`, and `AdView`.
 */
data class AdPlacementConfig(
    val bannerEnabled: Boolean = true,
    val rewardedEnabled: Boolean = true,
    val interstitialEnabled: Boolean = true,
    val interstitialFrequencyLevels: Int = 4,
    val testBannerUnitId: String = "ca-app-pub-3940256099942544/6300978111",
    val testRewardedUnitId: String = "ca-app-pub-3940256099942544/5224354917",
    val testInterstitialUnitId: String = "ca-app-pub-3940256099942544/1033173712"
)

enum class RewardedPlacement {
    EXTRA_TUBE,
    EXTRA_HINTS,
    BONUS_COINS
}

class AdManager(
    var config: AdPlacementConfig = AdPlacementConfig()
) {
    private var levelsCompletedSinceInterstitial = 0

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

    suspend fun showRewardedPlacement(
        placement: RewardedPlacement,
        onProgressTick: (Float) -> Unit
    ): Boolean {
        val steps = 20
        for (i in 1..steps) {
            delay(90L)
            onProgressTick(i.toFloat() / steps)
        }
        return true
    }
}
