package com.example.data

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withTimeoutOrNull

object UnityAdsState {
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    internal fun markInitialized(ready: Boolean) {
        _isInitialized.value = ready
    }
}

data class AdPlacementConfig(
    val bannerEnabled: Boolean = true,
    val rewardedEnabled: Boolean = true,
    val interstitialEnabled: Boolean = true,
    val interstitialFrequencyLevels: Int = 4,
    val gameId: String = BuildConfig.UNITY_GAME_ID,
    val bannerUnitId: String = BuildConfig.UNITY_BANNER_ID,
    val rewardedUnitId: String = BuildConfig.UNITY_REWARDED_ID,
    val interstitialUnitId: String = BuildConfig.UNITY_INTERSTITIAL_ID,
    val testMode: Boolean = BuildConfig.UNITY_TEST_MODE
)

enum class RewardedPlacement {
    EXTRA_TUBE,
    EXTRA_HINTS,
    BONUS_COINS
}

class AdManager(
    var config: AdPlacementConfig = AdPlacementConfig()
) {
    private companion object {
        const val TAG = "UnityAdManager"
    }

    private var initStarted = false
    @Volatile
    private var isInterstitialLoaded = false
    @Volatile
    private var isRewardedLoaded = false
    @Volatile
    private var isLoadingInterstitial = false
    @Volatile
    private var isLoadingRewarded = false
    private var levelsCompletedSinceInterstitial = 0

    fun initialize(context: Context) {
        if (UnityAds.isInitialized) {
            UnityAdsState.markInitialized(true)
            preloadInterstitial()
            preloadRewarded()
            return
        }
        if (initStarted) return
        initStarted = true

        runCatching {
            UnityAds.initialize(
                context.applicationContext,
                config.gameId,
                config.testMode,
                object : IUnityAdsInitializationListener {
                    override fun onInitializationComplete() {
                        Log.d(TAG, "Unity Ads initialized (gameId=${config.gameId}, testMode=${config.testMode})")
                        UnityAdsState.markInitialized(true)
                        preloadInterstitial()
                        preloadRewarded()
                    }

                    override fun onInitializationFailed(
                        error: UnityAds.UnityAdsInitializationError?,
                        message: String?
                    ) {
                        Log.e(TAG, "Unity Ads init failed: $error - $message")
                        initStarted = false
                        UnityAdsState.markInitialized(false)
                    }
                }
            )
        }.onFailure { throwable ->
            Log.e(TAG, "Unity Ads initialize threw exception", throwable)
            initStarted = false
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

    fun preloadInterstitial() {
        if (!UnityAds.isInitialized || isLoadingInterstitial || isInterstitialLoaded) return
        isLoadingInterstitial = true
        runCatching {
            UnityAds.load(
                config.interstitialUnitId,
                object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String) {
                        Log.d(TAG, "Interstitial loaded: $placementId")
                        isInterstitialLoaded = true
                        isLoadingInterstitial = false
                    }

                    override fun onUnityAdsFailedToLoad(
                        placementId: String,
                        error: UnityAds.UnityAdsLoadError,
                        message: String
                    ) {
                        Log.w(TAG, "Interstitial failed to load ($placementId): $error - $message")
                        isInterstitialLoaded = false
                        isLoadingInterstitial = false
                    }
                }
            )
        }.onFailure {
            isInterstitialLoaded = false
            isLoadingInterstitial = false
        }
    }

    fun showInterstitialIfReady(activity: Activity?, onDismissed: () -> Unit): Boolean {
        if (activity == null || !UnityAds.isInitialized) {
            return false
        }
        if (!isInterstitialLoaded) {
            preloadInterstitial()
            return false
        }

        isInterstitialLoaded = false
        val showListener = object : IUnityAdsShowListener {
            override fun onUnityAdsShowFailure(
                placementId: String,
                error: UnityAds.UnityAdsShowError,
                message: String
            ) {
                Log.w(TAG, "Interstitial failed to show ($placementId): $error - $message")
                preloadInterstitial()
                onDismissed()
            }

            override fun onUnityAdsShowStart(placementId: String) {
                Log.d(TAG, "Interstitial started: $placementId")
            }

            override fun onUnityAdsShowClick(placementId: String) {
                Log.d(TAG, "Interstitial clicked: $placementId")
            }

            override fun onUnityAdsShowComplete(
                placementId: String,
                state: UnityAds.UnityAdsShowCompletionState
            ) {
                Log.d(TAG, "Interstitial completed ($placementId): $state")
                preloadInterstitial()
                onDismissed()
            }
        }

        return runCatching {
            UnityAds.show(activity, config.interstitialUnitId, UnityAdsShowOptions(), showListener)
            true
        }.getOrElse {
            preloadInterstitial()
            false
        }
    }

    fun preloadRewarded() {
        if (!UnityAds.isInitialized || isLoadingRewarded || isRewardedLoaded) return
        isLoadingRewarded = true
        runCatching {
            UnityAds.load(
                config.rewardedUnitId,
                object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String) {
                        Log.d(TAG, "Rewarded loaded: $placementId")
                        isRewardedLoaded = true
                        isLoadingRewarded = false
                    }

                    override fun onUnityAdsFailedToLoad(
                        placementId: String,
                        error: UnityAds.UnityAdsLoadError,
                        message: String
                    ) {
                        Log.w(TAG, "Rewarded failed to load ($placementId): $error - $message")
                        isRewardedLoaded = false
                        isLoadingRewarded = false
                    }
                }
            )
        }.onFailure {
            isRewardedLoaded = false
            isLoadingRewarded = false
        }
    }

    suspend fun showRewardedAd(
        activity: Activity?,
        onLoadingProgress: (Float) -> Unit
    ): Boolean {
        if (activity == null) return false
        if (!UnityAds.isInitialized) {
            initialize(activity.applicationContext)
            onLoadingProgress(0.25f)
            val becameReady = withTimeoutOrNull(5000L) {
                UnityAdsState.isInitialized.collect { ready ->
                    if (ready) throw InitReadySignal()
                }
            } == null && UnityAds.isInitialized
            if (!becameReady) return false
        }

        onLoadingProgress(0.45f)

        if (!isRewardedLoaded) {
            val loaded = CompletableDeferred<Boolean>()
            isLoadingRewarded = true
            runCatching {
                UnityAds.load(
                    config.rewardedUnitId,
                    object : IUnityAdsLoadListener {
                        override fun onUnityAdsAdLoaded(placementId: String) {
                            Log.d(TAG, "Rewarded loaded on demand: $placementId")
                            isRewardedLoaded = true
                            isLoadingRewarded = false
                            if (!loaded.isCompleted) loaded.complete(true)
                        }

                        override fun onUnityAdsFailedToLoad(
                            placementId: String,
                            error: UnityAds.UnityAdsLoadError,
                            message: String
                        ) {
                            Log.w(TAG, "Rewarded on-demand load failed ($placementId): $error - $message")
                            isRewardedLoaded = false
                            isLoadingRewarded = false
                            if (!loaded.isCompleted) loaded.complete(false)
                        }
                    }
                )
            }.onFailure {
                isRewardedLoaded = false
                isLoadingRewarded = false
                if (!loaded.isCompleted) loaded.complete(false)
            }
            onLoadingProgress(0.75f)
            val ok = withTimeoutOrNull(6000L) { loaded.await() } ?: false
            if (!ok) return false
        }

        val rewardEarned = CompletableDeferred<Boolean>()
        isRewardedLoaded = false

        val showListener = object : IUnityAdsShowListener {
            override fun onUnityAdsShowFailure(
                placementId: String,
                error: UnityAds.UnityAdsShowError,
                message: String
            ) {
                Log.w(TAG, "Rewarded failed to show ($placementId): $error - $message")
                preloadRewarded()
                if (!rewardEarned.isCompleted) rewardEarned.complete(false)
            }

            override fun onUnityAdsShowStart(placementId: String) {
                Log.d(TAG, "Rewarded started: $placementId")
            }

            override fun onUnityAdsShowClick(placementId: String) {
                Log.d(TAG, "Rewarded clicked: $placementId")
            }

            override fun onUnityAdsShowComplete(
                placementId: String,
                state: UnityAds.UnityAdsShowCompletionState
            ) {
                val earned = placementId == config.rewardedUnitId &&
                    state == UnityAds.UnityAdsShowCompletionState.COMPLETED
                Log.d(TAG, "Rewarded completed ($placementId): $state, earned=$earned")
                preloadRewarded()
                if (!rewardEarned.isCompleted) rewardEarned.complete(earned)
            }
        }

        onLoadingProgress(1f)
        val launched = runCatching {
            UnityAds.show(activity, config.rewardedUnitId, UnityAdsShowOptions(), showListener)
            true
        }.getOrElse {
            Log.e(TAG, "UnityAds.show threw exception", it)
            preloadRewarded()
            false
        }
        if (!launched) return false

        return rewardEarned.await()
    }

    private class InitReadySignal : Exception()
}
