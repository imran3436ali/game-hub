package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LiquidColor
import com.example.model.TubeState
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AquaGlow
import com.example.ui.theme.CoralPop
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.VioletNeon
import com.example.ui.viewmodel.ActivePourAnimation
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GlassTestTube(
    tube: TubeState,
    index: Int,
    tubeWidth: Dp,
    tubeHeight: Dp,
    isSelected: Boolean,
    isQueuedSource: Boolean,
    isQueuedDest: Boolean,
    isHintSource: Boolean,
    isHintDest: Boolean,
    isShaking: Boolean,
    pouringOutAction: ActivePourAnimation?,
    pouringInActions: List<ActivePourAnimation>,
    pourProgress: Float,
    tiltDirection: Float,
    showColorLabels: Boolean,
    onBoundsChanged: (Rect) -> Unit,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "tube_wave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val hintPulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hint_pulse"
    )

    val liftOffset by animateFloatAsState(
        targetValue = when {
            pouringOutAction != null -> -22f
            isSelected -> -16f
            isQueuedSource -> -10f
            else -> 0f
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "lift"
    )

    val shakeAnim = remember { Animatable(0f) }
    LaunchedEffect(isShaking) {
        if (isShaking) {
            val offsets = listOf(-12f, 12f, -9f, 9f, -5f, 5f, 0f)
            offsets.forEach { target ->
                shakeAnim.animateTo(target, tween(48))
            }
        } else {
            shakeAnim.snapTo(0f)
        }
    }

    val tiltAngle = if (pouringOutAction != null) {
        // Lift & tilt smoothly toward destination, then return smoothly
        val tiltEnvelope = sin(pourProgress * PI).toFloat()
        tiltDirection * 34f * tiltEnvelope
    } else 0f

    val borderAccent = when {
        isShaking -> CoralPop
        isSelected -> AquaGlow
        isHintSource -> AquaGlow.copy(alpha = hintPulse)
        isHintDest -> AmberGold.copy(alpha = hintPulse)
        isQueuedSource -> VioletNeon
        isQueuedDest -> EmeraldMint
        tube.isSolvedUniform && !tube.isEmpty -> EmeraldMint
        else -> Color.White.copy(alpha = 0.42f)
    }

    val textMeasurer = rememberTextMeasurer()
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .onGloballyPositioned { coords -> onBoundsChanged(coords.boundsInParent()) }
            .offset { IntOffset(shakeAnim.value.roundToInt(), liftOffset.roundToInt()) }
            .graphicsLayer {
                rotationZ = tiltAngle
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .semantics {
                contentDescription = "Test tube ${index + 1} with ${tube.layers.size} layers"
            }
            .testTag("tube_$index")
    ) {
        Box(
            modifier = Modifier
                .width(tubeWidth)
                .height(tubeHeight),
            contentAlignment = Alignment.TopCenter
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val rimHeight = size.height * 0.085f
                val bodyTop = rimHeight * 0.8f
                val bodyLeft = size.width * 0.12f
                val bodyRight = size.width * 0.88f
                val bodyWidth = bodyRight - bodyLeft
                val bodyBottom = size.height - 4f
                val bodyHeight = bodyBottom - bodyTop
                val bottomRadius = bodyWidth * 0.48f

                val interiorPath = Path().apply {
                    moveTo(bodyLeft, bodyTop)
                    lineTo(bodyLeft, bodyBottom - bottomRadius)
                    quadraticTo(
                        bodyLeft,
                        bodyBottom,
                        bodyLeft + bodyWidth * 0.5f,
                        bodyBottom
                    )
                    quadraticTo(
                        bodyRight,
                        bodyBottom,
                        bodyRight,
                        bodyBottom - bottomRadius
                    )
                    lineTo(bodyRight, bodyTop)
                    close()
                }

                // Subtle translucent glass interior fill
                drawPath(
                    path = interiorPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.10f),
                            Color.White.copy(alpha = 0.04f),
                            Color.White.copy(alpha = 0.12f)
                        ),
                        startX = bodyLeft,
                        endX = bodyRight
                    )
                )

                // Draw liquid layers strictly clipped inside the glass tube interior
                clipPath(interiorPath) {
                    val unitHeight = (bodyHeight * 0.84f) / tube.capacity.toFloat()
                    val pourOutCount = pouringOutAction?.action?.count ?: 0
                    val animatedOutDrop = if (pouringOutAction != null) {
                        pourOutCount * pourProgress
                    } else 0f

                    val totalIncomingCount = pouringInActions.sumOf { it.action.count }
                    val animatedInRise = if (pouringInActions.isNotEmpty()) {
                        totalIncomingCount * pourProgress
                    } else 0f

                    // Base static layers (excluding poured-out layers at top once pouring begins)
                    val remainingLayerCount = (tube.layers.size - pourOutCount).coerceAtLeast(0)
                    val visibleLayers = mutableListOf<Pair<LiquidColor, Float>>()

                    for (layerIdx in tube.layers.indices) {
                        val color = tube.layers[layerIdx]
                        val fraction = if (pouringOutAction != null && layerIdx >= remainingLayerCount) {
                            // Top group draining smoothly
                            val indexInPoured = layerIdx - remainingLayerCount
                            val remaining = (pourOutCount - animatedOutDrop - indexInPoured).coerceIn(0f, 1f)
                            remaining
                        } else {
                            1f
                        }
                        if (fraction > 0.01f) {
                            visibleLayers.add(color to fraction)
                        }
                    }

                    // Incoming pouring liquid layer rising smoothly
                    if (pouringInActions.isNotEmpty() && animatedInRise > 0.01f) {
                        val incomingColor = pouringInActions.first().action.color
                        visibleLayers.add(incomingColor to animatedInRise)
                    }

                    var currentBottom = bodyBottom
                    visibleLayers.forEachIndexed { idx, (liquidColor, heightUnits) ->
                        val layerPx = unitHeight * heightUnits
                        val layerTop = currentBottom - layerPx
                        val isTopVisibleLayer = idx == visibleLayers.lastIndex

                        if (isTopVisibleLayer) {
                            val liquidPath = Path().apply {
                                moveTo(bodyLeft - 2f, currentBottom + 2f)
                                lineTo(bodyLeft - 2f, layerTop)
                                val steps = 12
                                for (s in 0..steps) {
                                    val xFrac = s / steps.toFloat()
                                    val x = bodyLeft + (bodyWidth * xFrac)
                                    val amp = if (pouringInActions.isNotEmpty() || pouringOutAction != null) 4.2f else 2.2f
                                    val yOffset = sin(wavePhase + xFrac * 2f * PI.toFloat()) * amp
                                    lineTo(x, layerTop + yOffset)
                                }
                                lineTo(bodyRight + 2f, currentBottom + 2f)
                                close()
                            }
                            drawPath(
                                path = liquidPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(liquidColor.highlightColor, liquidColor.color),
                                    startY = layerTop - 4f,
                                    endY = currentBottom
                                )
                            )
                            // Meniscus highlight
                            drawLine(
                                color = Color.White.copy(alpha = 0.45f),
                                start = Offset(bodyLeft + 4f, layerTop + 1.5f),
                                end = Offset(bodyRight - 4f, layerTop + 1.5f),
                                strokeWidth = 2.2f,
                                cap = StrokeCap.Round
                            )
                        } else {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        liquidColor.color,
                                        liquidColor.highlightColor.copy(alpha = 0.85f),
                                        liquidColor.color
                                    ),
                                    startX = bodyLeft,
                                    endX = bodyRight
                                ),
                                topLeft = Offset(bodyLeft - 2f, layerTop),
                                size = Size(bodyWidth + 4f, layerPx + 1.5f)
                            )
                        }

                        if (showColorLabels && heightUnits >= 0.45f) {
                            drawColorLabel(
                                textMeasurer = textMeasurer,
                                code = liquidColor.code,
                                center = Offset(bodyLeft + bodyWidth * 0.5f, layerTop + layerPx * 0.5f)
                            )
                        }

                        currentBottom = layerTop
                    }
                }

                // Specular glass sheen along left side
                drawLine(
                    color = Color.White.copy(alpha = 0.34f),
                    start = Offset(bodyLeft + bodyWidth * 0.16f, bodyTop + 10f),
                    end = Offset(bodyLeft + bodyWidth * 0.16f, bodyBottom - bottomRadius * 0.7f),
                    strokeWidth = 3.2f,
                    cap = StrokeCap.Round
                )

                // Outer glass outline
                drawPath(
                    path = interiorPath,
                    color = borderAccent,
                    style = Stroke(
                        width = if (isSelected || isHintSource || isHintDest || isQueuedSource || isQueuedDest) 4.5f else 2.6f
                    )
                )

                // Flared top glass rim
                drawRoundRect(
                    color = borderAccent,
                    topLeft = Offset(bodyLeft - 6f, 2f),
                    size = Size(bodyWidth + 12f, rimHeight),
                    cornerRadius = CornerRadius(rimHeight * 0.5f, rimHeight * 0.5f),
                    style = Stroke(width = 3f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.14f),
                    topLeft = Offset(bodyLeft - 5f, 3f),
                    size = Size(bodyWidth + 10f, rimHeight - 2f),
                    cornerRadius = CornerRadius(rimHeight * 0.5f, rimHeight * 0.5f)
                )
            }

            if (tube.isSolvedUniform && !tube.isEmpty) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Tube Sorted",
                    tint = EmeraldMint,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 2.dp)
                        .size(18.dp)
                )
            }
        }

        if (isHintSource || isHintDest || isQueuedSource) {
            Text(
                text = when {
                    isHintSource -> "FROM"
                    isHintDest -> "HERE"
                    isQueuedSource -> "MOVE 1"
                    else -> ""
                },
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    isHintSource -> AquaGlow
                    isHintDest -> AmberGold
                    else -> VioletNeon
                },
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawColorLabel(
    textMeasurer: TextMeasurer,
    code: String,
    center: Offset
) {
    val result = textMeasurer.measure(
        text = code,
        style = TextStyle(
            color = Color(0xFF0A1024),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.72f),
        radius = 9.dp.toPx(),
        center = center
    )
    drawText(
        textLayoutResult = result,
        topLeft = Offset(
            center.x - result.size.width / 2f,
            center.y - result.size.height / 2f
        )
    )
}

@Composable
fun PourStreamOverlay(
    activeAnimations: List<ActivePourAnimation>,
    pourProgress: Float,
    tubeBounds: Map<Int, Rect>,
    modifier: Modifier = Modifier
) {
    if (activeAnimations.isEmpty()) return

    Canvas(modifier = modifier.fillMaxSize()) {
        activeAnimations.forEach { anim ->
            val fromRect = tubeBounds[anim.action.fromIndex] ?: return@forEach
            val toRect = tubeBounds[anim.action.toIndex] ?: return@forEach

            val dir = if (toRect.center.x >= fromRect.center.x) 1f else -1f
            val start = Offset(
                x = fromRect.center.x + dir * (fromRect.width * 0.25f),
                y = fromRect.top - 10f
            )
            val end = Offset(
                x = toRect.center.x,
                y = toRect.top + toRect.height * 0.24f
            )
            val control = Offset(
                x = (start.x + end.x) * 0.5f + dir * 12f,
                y = minOf(start.y, end.y) - 24f
            )

            val streamAlpha = sin(pourProgress * PI).toFloat().coerceIn(0f, 1f)
            val streamPath = Path().apply {
                moveTo(start.x, start.y)
                quadraticTo(control.x, control.y, end.x, end.y)
            }

            drawPath(
                path = streamPath,
                color = anim.action.color.color.copy(alpha = 0.92f * streamAlpha),
                style = Stroke(width = 11.dp.toPx() * (0.65f + 0.35f * streamAlpha), cap = StrokeCap.Round)
            )
            drawPath(
                path = streamPath,
                color = anim.action.color.highlightColor.copy(alpha = 0.7f * streamAlpha),
                style = Stroke(width = 4.dp.toPx() * streamAlpha, cap = StrokeCap.Round)
            )
            // Splash droplet ring at destination
            drawCircle(
                color = anim.action.color.highlightColor.copy(alpha = 0.6f * streamAlpha),
                radius = 7.dp.toPx() * streamAlpha,
                center = Offset(end.x, end.y)
            )
        }
    }
}
