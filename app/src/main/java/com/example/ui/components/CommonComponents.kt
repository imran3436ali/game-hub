package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.BuildConfig
import com.example.data.UnityAdsState
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AquaGlow
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.SlateGlass
import com.example.ui.theme.StudioBlueMid
import com.example.ui.theme.StudioBlueTop
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.unity3d.ads.UnityAds
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.UnityBannerSize
import kotlinx.coroutines.delay

@Composable
fun MidnightBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        StudioBlueTop,
                        StudioBlueMid,
                        MidnightAbyss
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            AquaGlow.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(540f, 680f),
                        radius = 900f
                    )
                )
        )
        content()
    }
}

@Composable
fun CoinCounterPill(
    coins: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .testTag("coin_counter_pill"),
        shape = RoundedCornerShape(20.dp),
        color = SlateGlass.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = "Coins",
                tint = AmberGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = coins.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
        }
    }
}

@Composable
fun StarCounterPill(
    stars: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(20.dp),
        color = SlateGlass.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, AquaGlow.copy(alpha = 0.42f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Total Stars",
                tint = AmberGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stars.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary
            )
        }
    }
}

@Composable
fun BouncyGradientButton(
    text: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    testTagName: String = "gradient_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f),
        label = "btn_scale"
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .fillMaxWidth()
            .height(62.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White),
                onClick = onClick
            )
            .testTag(testTagName),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
        shadowElevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(gradientColors))
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GlassTileButton(
    title: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
    testTagName: String = "tile_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.6f),
        label = "tile_scale"
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = accent),
                onClick = onClick
            )
            .testTag(testTagName),
        shape = RoundedCornerShape(18.dp),
        color = SlateGlass.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (badge != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accent.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

@Composable
fun AdBannerSlot(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    if (!visible) return
    val isInPreview = LocalInspectionMode.current
    val sdkReady by UnityAdsState.isInitialized.collectAsState()
    val initError by UnityAdsState.lastError.collectAsState()
    val statusMessage by UnityAdsState.statusMessage.collectAsState()
    val retryTick by UnityAdsState.bannerRetryTick.collectAsState()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val bannerActive = sdkReady || UnityAds.isInitialized

    val bannerCandidates = remember { UnityAdsState.candidateIdsFor(BuildConfig.UNITY_BANNER_ID) }
    var bannerCandidateIdx by remember { mutableIntStateOf(0) }
    val activeBannerId = bannerCandidates.getOrElse(bannerCandidateIdx) { BuildConfig.UNITY_BANNER_ID }

    var bannerLoaded by remember { mutableStateOf(false) }
    var bannerFailedMsg by remember { mutableStateOf<String?>(null) }
    var retryCount by remember { mutableIntStateOf(0) }
    var reloadAttempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(retryTick) {
        if (retryTick > 0 && !bannerLoaded) {
            retryCount = 0
            bannerCandidateIdx = 0
            bannerFailedMsg = null
            reloadAttempt++
        }
    }

    LaunchedEffect(bannerFailedMsg, bannerActive, reloadAttempt) {
        if (bannerActive && bannerFailedMsg != null && retryCount < 3) {
            val waitMs = when (retryCount) {
                0 -> 3000L
                1 -> 6000L
                else -> 12000L
            }
            delay(waitMs)
            retryCount++
            bannerFailedMsg = null
            reloadAttempt++
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("unity_banner_slot"),
        contentAlignment = Alignment.Center
    ) {
        if (isInPreview || activity == null) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(14.dp),
                color = SlateGlass.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, GlassBorder.copy(alpha = 0.55f))
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Unity Banner",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        } else if (bannerActive) {
            val widthPx = remember(context) {
                TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    320f,
                    context.resources.displayMetrics
                ).toInt()
            }
            val heightPx = remember(context) {
                TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    50f,
                    context.resources.displayMetrics
                ).toInt()
            }

            key(reloadAttempt, activeBannerId) {
                val bannerView = remember(activity, reloadAttempt, activeBannerId) {
                    BannerView(
                        activity,
                        activeBannerId,
                        UnityBannerSize(320, 50)
                    ).apply {
                        layoutParams = ViewGroup.LayoutParams(widthPx, heightPx)
                    }
                }

                DisposableEffect(bannerView) {
                    var disposed = false
                    var loadRequested = false

                    fun triggerLoad() {
                        if (disposed || loadRequested) return
                        loadRequested = true
                        Log.d("ScrewSortBanner", "Loading Unity banner: $activeBannerId")
                        runCatching { bannerView.load() }.onFailure { err ->
                            val msg = "$activeBannerId: ${err.message ?: err.javaClass.simpleName}"
                            mainHandler.post {
                                if (!disposed) {
                                    bannerLoaded = false
                                    UnityAdsState.setBannerError(msg)
                                    if (bannerCandidateIdx + 1 < bannerCandidates.size) {
                                        bannerCandidateIdx++
                                        bannerFailedMsg = null
                                        reloadAttempt++
                                    } else {
                                        bannerCandidateIdx = 0
                                        bannerFailedMsg = msg
                                    }
                                }
                            }
                        }
                    }

                    bannerView.listener = object : BannerView.Listener() {
                        override fun onBannerLoaded(bannerAdView: BannerView?) {
                            mainHandler.post {
                                if (!disposed) {
                                    bannerLoaded = true
                                    bannerFailedMsg = null
                                    retryCount = 0
                                    UnityAdsState.setBannerError(null)
                                }
                            }
                        }

                        override fun onBannerShown(bannerAdView: BannerView?) {
                            mainHandler.post {
                                if (!disposed) {
                                    bannerLoaded = true
                                    bannerFailedMsg = null
                                    UnityAdsState.setBannerError(null)
                                }
                            }
                        }

                        override fun onBannerFailedToLoad(
                            bannerAdView: BannerView?,
                            errorInfo: BannerErrorInfo?
                        ) {
                            val code = errorInfo?.errorCode?.name
                            val detail = errorInfo?.errorMessage?.takeIf { it.isNotBlank() }
                            val err = listOfNotNull(code, detail).joinToString(": ").ifBlank { "No fill" }
                            val fullErr = "$activeBannerId - $err"
                            mainHandler.post {
                                if (!disposed) {
                                    bannerLoaded = false
                                    UnityAdsState.setBannerError(fullErr)
                                    if (bannerCandidateIdx + 1 < bannerCandidates.size) {
                                        bannerCandidateIdx++
                                        bannerFailedMsg = null
                                        reloadAttempt++
                                    } else {
                                        bannerCandidateIdx = 0
                                        bannerFailedMsg = fullErr
                                    }
                                }
                            }
                        }
                    }

                    val attachListener = object : View.OnAttachStateChangeListener {
                        override fun onViewAttachedToWindow(v: View) {
                            v.post { triggerLoad() }
                        }

                        override fun onViewDetachedFromWindow(v: View) = Unit
                    }
                    bannerView.addOnAttachStateChangeListener(attachListener)
                    if (bannerView.isAttachedToWindow) {
                        bannerView.post { triggerLoad() }
                    }

                    onDispose {
                        disposed = true
                        bannerView.removeOnAttachStateChangeListener(attachListener)
                        bannerView.listener = null
                        runCatching { bannerView.destroy() }
                    }
                }

                AndroidView(
                    modifier = Modifier
                        .width(320.dp)
                        .height(50.dp),
                    factory = {
                        (bannerView.parent as? ViewGroup)?.removeView(bannerView)
                        bannerView
                    },
                    update = { view ->
                        val lp = view.layoutParams
                        if (lp == null || lp.width != widthPx || lp.height != heightPx) {
                            view.layoutParams = ViewGroup.LayoutParams(widthPx, heightPx)
                        }
                    }
                )
            }

            if (!bannerLoaded) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable {
                            retryCount = 0
                            bannerCandidateIdx = 0
                            bannerFailedMsg = null
                            UnityAdsState.requestRetry(context)
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = SlateGlass.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, GlassBorder.copy(alpha = 0.6f))
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        val label = bannerFailedMsg?.let { "Banner: $it (Tap to retry)" }
                            ?: "Loading Banner ($activeBannerId)..."
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            maxLines = 2,
                            textAlign = TextAlign.Center,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        retryCount = 0
                        bannerFailedMsg = null
                        UnityAdsState.requestRetry(context)
                    },
                shape = RoundedCornerShape(14.dp),
                color = SlateGlass.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, GlassBorder.copy(alpha = 0.55f))
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    val waitingText = when {
                        !initError.isNullOrBlank() -> "Unity Ad: $initError (Tap to retry)"
                        else -> statusMessage
                    }
                    Text(
                        text = waitingText,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        maxLines = 2,
                        textAlign = TextAlign.Center,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                }
            }
        }
    }
}
