package com.example.ui.components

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.widget.FrameLayout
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
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.UnityBannerSize
import kotlinx.coroutines.delay
import com.example.ui.theme.AquaGlow
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightAbyss
import com.example.ui.theme.SlateGlass
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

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
                        MidnightAbyss,
                        DeepIndigo,
                        Color(0xFF0C1530)
                    )
                )
            ),
        content = content
    )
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
        color = SlateGlass.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f))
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
        color = SlateGlass.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, AquaGlow.copy(alpha = 0.35f))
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
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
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
                androidx.compose.foundation.layout.Column {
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
                            color = Color.White.copy(alpha = 0.88f),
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
        color = SlateGlass.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        androidx.compose.foundation.layout.Column(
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

    var bannerLoaded by remember { mutableStateOf(false) }
    var bannerFailedMsg by remember { mutableStateOf<String?>(null) }
    var retryCount by remember { mutableIntStateOf(0) }
    var reloadAttempt by remember { mutableIntStateOf(0) }
    var bannerViewRef by remember { mutableStateOf<BannerView?>(null) }

    LaunchedEffect(retryTick) {
        if (retryTick > 0 && !bannerLoaded) {
            retryCount = 0
            bannerFailedMsg = null
            reloadAttempt++
        }
    }

    LaunchedEffect(bannerFailedMsg, sdkReady, reloadAttempt) {
        if (sdkReady && bannerFailedMsg != null && retryCount < 3) {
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

    DisposableEffect(reloadAttempt, sdkReady) {
        onDispose {
            bannerViewRef?.destroy()
            bannerViewRef = null
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("unity_banner_slot")
            .clickable(enabled = !bannerLoaded && !isInPreview && activity != null) {
                retryCount = 0
                bannerFailedMsg = null
                UnityAdsState.requestRetry(context)
            },
        shape = RoundedCornerShape(14.dp),
        color = SlateGlass.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, GlassBorder.copy(alpha = 0.6f))
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (isInPreview || activity == null) {
                Text(
                    text = "Unity Banner",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            } else if (sdkReady) {
                key(reloadAttempt) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            FrameLayout(ctx).apply {
                                val banner = BannerView(
                                    activity,
                                    BuildConfig.UNITY_BANNER_ID,
                                    UnityBannerSize(320, 50)
                                ).apply {
                                    listener = object : BannerView.Listener() {
                                        override fun onBannerLoaded(bannerAdView: BannerView?) {
                                            Log.d("UnityBanner", "Banner loaded: ${BuildConfig.UNITY_BANNER_ID}")
                                            mainHandler.post {
                                                bannerLoaded = true
                                                bannerFailedMsg = null
                                                retryCount = 0
                                                UnityAdsState.setBannerError(null)
                                            }
                                        }

                                        override fun onBannerFailedToLoad(
                                            bannerAdView: BannerView?,
                                            errorInfo: BannerErrorInfo?
                                        ) {
                                            val err = errorInfo?.errorMessage?.takeIf { it.isNotBlank() }
                                                ?: errorInfo?.errorCode?.name
                                                ?: "No fill"
                                            Log.w("UnityBanner", "Banner failed: $err")
                                            mainHandler.post {
                                                bannerLoaded = false
                                                bannerFailedMsg = err
                                                UnityAdsState.setBannerError(err)
                                            }
                                        }
                                    }
                                }
                                bannerViewRef = banner
                                addView(
                                    banner,
                                    FrameLayout.LayoutParams(
                                        FrameLayout.LayoutParams.WRAP_CONTENT,
                                        FrameLayout.LayoutParams.WRAP_CONTENT,
                                        Gravity.CENTER
                                    )
                                )
                                mainHandler.post {
                                    runCatching { banner.load() }.onFailure { err ->
                                        val msg = err.message ?: err.javaClass.simpleName
                                        Log.w("UnityBanner", "Banner load threw: $msg")
                                        bannerLoaded = false
                                        bannerFailedMsg = msg
                                        UnityAdsState.setBannerError(msg)
                                    }
                                }
                            }
                        }
                    )
                }

                if (!bannerLoaded) {
                    val label = bannerFailedMsg?.let { "Unity Ad: $it (Tap to retry)" }
                        ?: "Loading Unity Ad..."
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
            } else {
                val waitingText = when {
                    !initError.isNullOrBlank() -> "Unity Ad: $initError"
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
