package com.example.data

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.BuildConfig
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

object UnityAdsState {
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _statusMessage = MutableStateFlow("Initializing Unity Ads...")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private val _bannerError = MutableStateFlow<String?>(null)
    val bannerError: StateFlow<String?> = _bannerError.asStateFlow()

    private val _rewardedError = MutableStateFlow<String?>(null)
    val rewardedError: StateFlow<String?> = _rewardedError.asStateFlow()

    private val _interstitialError = MutableStateFlow<String?>(null)
    val interstitialError: StateFlow<String?> = _interstitialError.asStateFlow()

    private val _bannerRetryTick = MutableStateFlow(0)
    val bannerRetryTick: StateFlow<Int> = _bannerRetryTick.asStateFlow()

    @Volatile
    private var initRetryAction: ((Context) -> Unit)? = null

    internal fun registerInitRetryAction(action: (Context) -> Unit) {
        initRetryAction = action
    }

    fun requestRetry(context: Context) {
        _bannerError.value = null
        _bannerRetryTick.value++
        if (!UnityAds.isInitialized) {
            initRetryAction?.invoke(context.applicationContext)
        }
    }

    fun candidateIdsFor(configuredId: String): List<String> {
        val trimmed = configuredId.trim()
        if (trimmed.isEmpty()) return emptyList()
        return if (trimmed.startsWith("BP_", ignoreCase = true) && trimmed.length > 3) {
            listOf(trimmed, trimmed.substring(3))
        } else {
            listOf(trimmed)
        }
    }

    internal fun markInitialized(ready: Boolean, status: String? = null) {
        _isInitialized.value = ready
        if (ready) {
            _lastError.value = null
            _statusMessage.value = status ?: "Ready (${if (BuildConfig.UNITY_TEST_MODE) "Test Mode" else "Live"})"
        } else if (status != null) {
            _statusMessage.value = status
        }
    }

    internal fun setLastError(message: String?) {
        _lastError.value = message
        if (!message.isNullOrBlank()) {
            _statusMessage.value = message
        }
    }

    fun setBannerError(message: String?) {
        _bannerError.value = message
    }

    internal fun setRewardedError(message: String?) {
        _rewardedError.value = message
    }

    internal fun setInterstitialError(message: String?) {
        _interstitialError.value = message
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
        const val MAX_AUTO_RETRIES = 3
        val RETRY_DELAYS_MS = longArrayOf(2500L, 6000L, 12000L)
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val waitersLock = Any()
    private val rewardedLoadWaiters = mutableListOf<CompletableDeferred<Boolean>>()

    @Volatile
    private var initStarted = false
    @Volatile
    private var isInterstitialLoaded = false
    @Volatile
    private var isRewardedLoaded = false
    @Volatile
    private var isLoadingInterstitial = false
    @Volatile
    private var isLoadingRewarded = false

    private var initRetryAttempts = 0
    private var interstitialRetryAttempts = 0
    private var rewardedRetryAttempts = 0
    private var pendingInitRetry: Runnable? = null
    private var pendingInitWatchdog: Runnable? = null
    private var pendingInterstitialRetry: Runnable? = null
    private var pendingRewardedRetry: Runnable? = null
    private var levelsCompletedSinceInterstitial = 0

    private val interstitialCandidates: List<String>
        get() = UnityAdsState.candidateIdsFor(config.interstitialUnitId)
    private val rewardedCandidates: List<String>
        get() = UnityAdsState.candidateIdsFor(config.rewardedUnitId)
    @Volatile
    private var activeInterstitialUnitId: String? = null
    @Volatile
    private var activeRewardedUnitId: String? = null
    private var interstitialCandidateIdx = 0
    private var rewardedCandidateIdx = 0

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    private fun formatLoadError(error: UnityAds.UnityAdsLoadError, message: String): String {
        val cleanMsg = message.trim()
        return when {
            cleanMsg.isNotEmpty() -> "${error.name}: $cleanMsg"
            else -> error.name
        }
    }

    private fun formatShowError(error: UnityAds.UnityAdsShowError, message: String): String {
        val cleanMsg = message.trim()
        return when {
            cleanMsg.isNotEmpty() -> "${error.name}: $cleanMsg"
            else -> error.name
        }
    }

    fun initialize(context: Context, resetRetries: Boolean = false) {
        val appContext = context.applicationContext
        UnityAdsState.registerInitRetryAction { ctx ->
            initialize(ctx, resetRetries = true)
        }
        if (resetRetries) {
            initRetryAttempts = 0
            interstitialRetryAttempts = 0
            rewardedRetryAttempts = 0
        }

        val gameId = config.gameId.trim()
        if (gameId.isEmpty()) {
            val msg = "Unity Game ID is empty"
            Log.e(TAG, msg)
            UnityAdsState.setLastError(msg)
            return
        }

        runOnMain {
            if (UnityAds.isInitialized) {
                pendingInitRetry?.let { mainHandler.removeCallbacks(it) }
                pendingInitRetry = null
                pendingInitWatchdog?.let { mainHandler.removeCallbacks(it) }
                pendingInitWatchdog = null
                UnityAdsState.markInitialized(true)
                preloadInterstitial()
                preloadRewarded()
                return@runOnMain
            }
            if (initStarted) return@runOnMain
            initStarted = true
            UnityAdsState.markInitialized(false, "Initializing Unity Ads...")

            pendingInitWatchdog?.let { mainHandler.removeCallbacks(it) }
            val watchdog = Runnable {
                pendingInitWatchdog = null
                if (!UnityAds.isInitialized && initStarted) {
                    initStarted = false
                    UnityAdsState.setLastError("Init timed out — check internet & tap Retry")
                }
            }
            pendingInitWatchdog = watchdog
            mainHandler.postDelayed(watchdog, 15000L)

            runCatching {
                UnityAds.initialize(
                    appContext,
                    gameId,
                    config.testMode,
                    object : IUnityAdsInitializationListener {
                        override fun onInitializationComplete() {
                            Log.d(TAG, "Unity Ads initialized (gameId=$gameId, testMode=${config.testMode})")
                            initStarted = false
                            initRetryAttempts = 0
                            pendingInitRetry?.let { mainHandler.removeCallbacks(it) }
                            pendingInitRetry = null
                            pendingInitWatchdog?.let { mainHandler.removeCallbacks(it) }
                            pendingInitWatchdog = null
                            UnityAdsState.markInitialized(true)
                            preloadInterstitial()
                            preloadRewarded()
                        }

                        override fun onInitializationFailed(
                            error: UnityAds.UnityAdsInitializationError?,
                            message: String?
                        ) {
                            val errText = buildString {
                                append("Init failed")
                                if (error != null) append(" (${error.name})")
                                if (!message.isNullOrBlank()) append(": ${message.trim()}")
                            }
                            Log.e(TAG, errText)
                            initStarted = false
                            pendingInitWatchdog?.let { mainHandler.removeCallbacks(it) }
                            pendingInitWatchdog = null
                            UnityAdsState.markInitialized(false, errText)
                            UnityAdsState.setLastError(errText)
                            scheduleInitRetry(appContext)
                        }
                    }
                )
            }.onFailure { throwable ->
                val errText = "Init error: ${throwable.message ?: throwable.javaClass.simpleName}"
                Log.e(TAG, errText, throwable)
                initStarted = false
                pendingInitWatchdog?.let { mainHandler.removeCallbacks(it) }
                pendingInitWatchdog = null
                UnityAdsState.setLastError(errText)
                scheduleInitRetry(appContext)
            }
        }
    }

    fun ensureInitializedAndPreloaded(context: Context) {
        if (!UnityAds.isInitialized) {
            initialize(context, resetRetries = false)
        } else {
            UnityAdsState.markInitialized(true)
            preloadInterstitial()
            preloadRewarded()
        }
    }

    private fun scheduleInitRetry(appContext: Context) {
        if (initRetryAttempts >= MAX_AUTO_RETRIES) return
        val delayMs = RETRY_DELAYS_MS[initRetryAttempts.coerceAtMost(RETRY_DELAYS_MS.lastIndex)]
        initRetryAttempts++
        pendingInitRetry?.let { mainHandler.removeCallbacks(it) }
        val runnable = Runnable {
            pendingInitRetry = null
            if (!UnityAds.isInitialized) {
                Log.d(TAG, "Retrying Unity Ads init (attempt $initRetryAttempts/$MAX_AUTO_RETRIES)")
                initialize(appContext, resetRetries = false)
            }
        }
        pendingInitRetry = runnable
        mainHandler.postDelayed(runnable, delayMs)
    }

    private fun scheduleInterstitialRetry() {
        if (interstitialRetryAttempts >= MAX_AUTO_RETRIES) return
        val delayMs = RETRY_DELAYS_MS[interstitialRetryAttempts.coerceAtMost(RETRY_DELAYS_MS.lastIndex)]
        interstitialRetryAttempts++
        pendingInterstitialRetry?.let { mainHandler.removeCallbacks(it) }
        val runnable = Runnable {
            pendingInterstitialRetry = null
            preloadInterstitial()
        }
        pendingInterstitialRetry = runnable
        mainHandler.postDelayed(runnable, delayMs)
    }

    private fun scheduleRewardedRetry() {
        if (rewardedRetryAttempts >= MAX_AUTO_RETRIES) return
        val delayMs = RETRY_DELAYS_MS[rewardedRetryAttempts.coerceAtMost(RETRY_DELAYS_MS.lastIndex)]
        rewardedRetryAttempts++
        pendingRewardedRetry?.let { mainHandler.removeCallbacks(it) }
        val runnable = Runnable {
            pendingRewardedRetry = null
            preloadRewarded()
        }
        pendingRewardedRetry = runnable
        mainHandler.postDelayed(runnable, delayMs)
    }

    private fun completeRewardedWaiters(success: Boolean) {
        val snapshot = synchronized(waitersLock) {
            if (rewardedLoadWaiters.isEmpty()) return
            rewardedLoadWaiters.toList().also { rewardedLoadWaiters.clear() }
        }
        snapshot.forEach { deferred ->
            if (!deferred.isCompleted) deferred.complete(success)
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
        runOnMain {
            if (!UnityAds.isInitialized || isLoadingInterstitial || isInterstitialLoaded) return@runOnMain
            val candidates = interstitialCandidates
            if (candidates.isEmpty()) return@runOnMain
            val placementToLoad = candidates[interstitialCandidateIdx.coerceIn(0, candidates.lastIndex)]
            isLoadingInterstitial = true
            runCatching {
                UnityAds.load(
                    placementToLoad,
                    object : IUnityAdsLoadListener {
                        override fun onUnityAdsAdLoaded(placementId: String) {
                            Log.d(TAG, "Interstitial loaded: $placementId")
                            interstitialRetryAttempts = 0
                            interstitialCandidateIdx = 0
                            activeInterstitialUnitId = placementId
                            isInterstitialLoaded = true
                            isLoadingInterstitial = false
                            UnityAdsState.setInterstitialError(null)
                        }

                        override fun onUnityAdsFailedToLoad(
                            placementId: String,
                            error: UnityAds.UnityAdsLoadError,
                            message: String
                        ) {
                            val err = "$placementId - ${formatLoadError(error, message)}"
                            Log.w(TAG, "Interstitial failed to load: $err")
                            isInterstitialLoaded = false
                            isLoadingInterstitial = false
                            UnityAdsState.setInterstitialError(err)
                            if (interstitialCandidateIdx + 1 < candidates.size) {
                                interstitialCandidateIdx++
                                preloadInterstitial()
                            } else {
                                interstitialCandidateIdx = 0
                                scheduleInterstitialRetry()
                            }
                        }
                    }
                )
            }.onFailure { throwable ->
                val err = "$placementToLoad - ${throwable.message ?: throwable.javaClass.simpleName}"
                Log.w(TAG, "Interstitial load threw exception: $err", throwable)
                isInterstitialLoaded = false
                isLoadingInterstitial = false
                UnityAdsState.setInterstitialError(err)
                if (interstitialCandidateIdx + 1 < candidates.size) {
                    interstitialCandidateIdx++
                    preloadInterstitial()
                } else {
                    interstitialCandidateIdx = 0
                    scheduleInterstitialRetry()
                }
            }
        }
    }

    fun showInterstitialIfReady(activity: Activity?, onDismissed: () -> Unit): Boolean {
        if (activity == null || activity.isFinishing || activity.isDestroyed || !UnityAds.isInitialized) {
            return false
        }
        val unitId = activeInterstitialUnitId
        if (!isInterstitialLoaded || unitId.isNullOrBlank()) {
            preloadInterstitial()
            return false
        }

        isInterstitialLoaded = false
        activeInterstitialUnitId = null
        val showListener = object : IUnityAdsShowListener {
            override fun onUnityAdsShowFailure(
                placementId: String,
                error: UnityAds.UnityAdsShowError,
                message: String
            ) {
                Log.w(TAG, "Interstitial failed to show ($placementId): ${formatShowError(error, message)}")
                preloadInterstitial()
                runOnMain { onDismissed() }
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
                runOnMain { onDismissed() }
            }
        }

        return runCatching {
            runOnMain {
                if (activity.isFinishing || activity.isDestroyed) {
                    onDismissed()
                } else {
                    UnityAds.show(activity, unitId, UnityAdsShowOptions(), showListener)
                }
            }
            true
        }.getOrElse {
            Log.e(TAG, "Interstitial show threw exception", it)
            preloadInterstitial()
            false
        }
    }

    fun preloadRewarded() {
        runOnMain {
            val candidates = rewardedCandidates
            if (candidates.isEmpty()) {
                UnityAdsState.setRewardedError("Rewarded Placement ID is empty")
                completeRewardedWaiters(false)
                return@runOnMain
            }
            val placementToLoad = synchronized(waitersLock) {
                if (!UnityAds.isInitialized || isLoadingRewarded || isRewardedLoaded) {
                    null
                } else {
                    isLoadingRewarded = true
                    candidates[rewardedCandidateIdx.coerceIn(0, candidates.lastIndex)]
                }
            } ?: return@runOnMain

            runCatching {
                UnityAds.load(
                    placementToLoad,
                    object : IUnityAdsLoadListener {
                        override fun onUnityAdsAdLoaded(placementId: String) {
                            Log.d(TAG, "Rewarded loaded: $placementId")
                            synchronized(waitersLock) {
                                rewardedRetryAttempts = 0
                                rewardedCandidateIdx = 0
                                activeRewardedUnitId = placementId
                                isRewardedLoaded = true
                                isLoadingRewarded = false
                            }
                            UnityAdsState.setRewardedError(null)
                            completeRewardedWaiters(true)
                        }

                        override fun onUnityAdsFailedToLoad(
                            placementId: String,
                            error: UnityAds.UnityAdsLoadError,
                            message: String
                        ) {
                            val err = "$placementId - ${formatLoadError(error, message)}"
                            Log.w(TAG, "Rewarded failed to load: $err")
                            val tryNextFallback = synchronized(waitersLock) {
                                isRewardedLoaded = false
                                isLoadingRewarded = false
                                if (rewardedCandidateIdx + 1 < candidates.size) {
                                    rewardedCandidateIdx++
                                    true
                                } else {
                                    rewardedCandidateIdx = 0
                                    false
                                }
                            }
                            UnityAdsState.setRewardedError(err)
                            if (tryNextFallback) {
                                preloadRewarded()
                            } else {
                                completeRewardedWaiters(false)
                                scheduleRewardedRetry()
                            }
                        }
                    }
                )
            }.onFailure { throwable ->
                val err = "$placementToLoad - ${throwable.message ?: throwable.javaClass.simpleName}"
                Log.w(TAG, "Rewarded load threw exception: $err", throwable)
                val tryNextFallback = synchronized(waitersLock) {
                    isRewardedLoaded = false
                    isLoadingRewarded = false
                    if (rewardedCandidateIdx + 1 < candidates.size) {
                        rewardedCandidateIdx++
                        true
                    } else {
                        rewardedCandidateIdx = 0
                        false
                    }
                }
                UnityAdsState.setRewardedError(err)
                if (tryNextFallback) {
                    preloadRewarded()
                } else {
                    completeRewardedWaiters(false)
                    scheduleRewardedRetry()
                }
            }
        }
    }

    suspend fun showRewardedAd(
        activity: Activity?,
        onLoadingProgress: (Float) -> Unit
    ): Boolean {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            UnityAdsState.setRewardedError("Activity unavailable")
            return false
        }

        UnityAdsState.setRewardedError(null)

        if (!UnityAds.isInitialized) {
            initialize(activity.applicationContext, resetRetries = true)
            onLoadingProgress(0.25f)
            val becameReady = withTimeoutOrNull(10000L) {
                UnityAdsState.isInitialized.first { it }
            } == true || UnityAds.isInitialized
            if (!becameReady) {
                if (UnityAdsState.rewardedError.value.isNullOrBlank()) {
                    UnityAdsState.setRewardedError(
                        UnityAdsState.lastError.value ?: "Unity Ads initialization timed out"
                    )
                }
                return false
            }
        }

        onLoadingProgress(0.45f)

        var waiter: CompletableDeferred<Boolean>? = null
        var shouldStartLoad = false
        synchronized(waitersLock) {
            if (!isRewardedLoaded) {
                val newWaiter = CompletableDeferred<Boolean>()
                rewardedLoadWaiters.add(newWaiter)
                waiter = newWaiter
                shouldStartLoad = !isLoadingRewarded
            }
        }

        if (waiter != null) {
            if (shouldStartLoad) {
                pendingRewardedRetry?.let { mainHandler.removeCallbacks(it) }
                pendingRewardedRetry = null
                preloadRewarded()
            }
            onLoadingProgress(0.75f)
            val ok = withTimeoutOrNull(12000L) { waiter.await() }
            if (ok != true) {
                synchronized(waitersLock) { rewardedLoadWaiters.remove(waiter) }
                if (ok == null && UnityAdsState.rewardedError.value.isNullOrBlank()) {
                    UnityAdsState.setRewardedError("Rewarded ad timed out")
                }
                return false
            }
        }

        val unitIdToShow = synchronized(waitersLock) {
            val id = activeRewardedUnitId ?: rewardedCandidates.firstOrNull()
            isRewardedLoaded = false
            activeRewardedUnitId = null
            id
        } ?: return false

        val rewardEarned = CompletableDeferred<Boolean>()

        val showListener = object : IUnityAdsShowListener {
            override fun onUnityAdsShowFailure(
                placementId: String,
                error: UnityAds.UnityAdsShowError,
                message: String
            ) {
                val err = "$placementId - ${formatShowError(error, message)}"
                Log.w(TAG, "Rewarded failed to show: $err")
                UnityAdsState.setRewardedError(err)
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
                val earned = placementId == unitIdToShow &&
                    state == UnityAds.UnityAdsShowCompletionState.COMPLETED
                Log.d(TAG, "Rewarded completed ($placementId): $state, earned=$earned")
                preloadRewarded()
                if (!rewardEarned.isCompleted) rewardEarned.complete(earned)
            }
        }

        onLoadingProgress(1f)
        val launched = withContext(Dispatchers.Main.immediate) {
            if (activity.isFinishing || activity.isDestroyed) {
                UnityAdsState.setRewardedError("Activity unavailable")
                return@withContext false
            }
            runCatching {
                UnityAds.show(activity, unitIdToShow, UnityAdsShowOptions(), showListener)
                true
            }.getOrElse {
                val err = it.message ?: it.javaClass.simpleName
                Log.e(TAG, "UnityAds.show threw exception: $err", it)
                UnityAdsState.setRewardedError(err)
                preloadRewarded()
                false
            }
        }
        if (!launched) return false

        return rewardEarned.await()
    }
}
