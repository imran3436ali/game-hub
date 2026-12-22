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
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.ui.theme.PlateEdge
import com.example.ui.theme.PlateFront
import com.example.ui.theme.PlateTop
import com.example.ui.theme.SteelDark
import com.example.ui.theme.SteelHighlight
import com.example.ui.theme.SteelLight
import com.example.ui.theme.SteelMid
import com.example.ui.theme.SteelShadow
import com.example.ui.theme.VioletNeon
import com.example.ui.viewmodel.ActivePourAnimation
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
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
    val infiniteTransition = rememberInfiniteTransition(label = "bolt_anim")
    val spinPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "nut_spin"
    )

    val hintPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 620, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hint_pulse"
    )

    val selectedLift by animateFloatAsState(
        targetValue = when {
            isSelected -> 1f
            isQueuedSource -> 0.65f
            else -> 0f
        },
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
        label = "nut_lift"
    )

    val shakeAnim = remember { Animatable(0f) }
    LaunchedEffect(isShaking) {
        if (isShaking) {
            listOf(-11f, 11f, -8f, 8f, -4f, 4f, 0f).forEach { target ->
                shakeAnim.animateTo(target, tween(45))
            }
        } else {
            shakeAnim.snapTo(0f)
        }
    }

    val ringAccent = when {
        isShaking -> CoralPop
        isSelected -> AquaGlow
        isHintSource -> AquaGlow.copy(alpha = hintPulse)
        isHintDest -> AmberGold.copy(alpha = hintPulse)
        isQueuedSource -> VioletNeon
        isQueuedDest -> EmeraldMint
        tube.isSolvedUniform && !tube.isEmpty -> EmeraldMint
        else -> null
    }

    val textMeasurer = rememberTextMeasurer()
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .onGloballyPositioned { coords -> onBoundsChanged(coords.boundsInParent()) }
            .offset { IntOffset(shakeAnim.value.roundToInt(), 0) }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .semantics {
                contentDescription = "Bolt ${index + 1} with ${tube.layers.size} nuts"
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
                val centerX = size.width * 0.5f
                val plateHeight = (size.height * 0.088f).coerceAtLeast(12f)
                val plateTop = size.height - plateHeight - 6f
                val shaftWidth = (size.width * 0.27f).coerceIn(14f, 34f)
                val shaftLeft = centerX - shaftWidth * 0.5f
                val shaftRight = centerX + shaftWidth * 0.5f
                val shaftTop = size.height * 0.145f
                val shaftBottom = plateTop + 3f
                val shaftHeight = (shaftBottom - shaftTop).coerceAtLeast(40f)

                val nutHeight = ((shaftHeight * 0.84f) / tube.capacity.toFloat())
                val nutGap = (nutHeight * 0.085f).coerceAtLeast(1.8f)
                val effectiveNutHeight = nutHeight - nutGap
                val nutWidth = (size.width * 0.82f).coerceAtLeast(shaftWidth + 18f)

                // Floor shadow under metallic base plate
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.42f),
                    topLeft = Offset(size.width * 0.06f, plateTop + plateHeight * 0.65f),
                    size = Size(size.width * 0.88f, plateHeight * 0.72f),
                    cornerRadius = CornerRadius(10f, 10f)
                )

                // Selection/Hint/Solved glow halo behind the bolt
                if (ringAccent != null) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                ringAccent.copy(alpha = 0.28f),
                                ringAccent.copy(alpha = 0.08f)
                            )
                        ),
                        topLeft = Offset(size.width * 0.05f, shaftTop - 16f),
                        size = Size(size.width * 0.90f, plateTop - shaftTop + 20f),
                        cornerRadius = CornerRadius(18f, 18f)
                    )
                    drawRoundRect(
                        color = ringAccent.copy(alpha = 0.85f),
                        topLeft = Offset(size.width * 0.05f, shaftTop - 16f),
                        size = Size(size.width * 0.90f, plateTop - shaftTop + 20f),
                        cornerRadius = CornerRadius(18f, 18f),
                        style = Stroke(width = if (isSelected || isHintSource || isHintDest) 3.2f else 2f)
                    )
                }

                // 1. Metallic threaded bolt shaft (back layer)
                drawThreadedBoltShaft(
                    centerX = centerX,
                    shaftLeft = shaftLeft,
                    shaftRight = shaftRight,
                    shaftTop = shaftTop,
                    shaftBottom = shaftBottom,
                    shaftWidth = shaftWidth
                )

                // 2. Brushed aluminum base plate socket + flange
                drawBoltBasePlate(
                    centerX = centerX,
                    plateTop = plateTop,
                    plateHeight = plateHeight,
                    shaftWidth = shaftWidth,
                    accentColor = ringAccent
                )

                // 3. Determine which nuts remain stationary vs lifting off
                val pouringOutCount = pouringOutAction?.action?.count ?: 0
                val visibleStaticCount = (tube.layers.size - pouringOutCount).coerceAtLeast(0)
                val topGroupStartIdx = (tube.layers.size - tube.topGroupCount).coerceAtLeast(0)

                for (layerIdx in 0 until visibleStaticCount) {
                    val nutColor = tube.layers[layerIdx]
                    val isPartOfSelectedGroup =
                        (isSelected || isQueuedSource) && layerIdx >= topGroupStartIdx && pouringOutAction == null

                    val stackCenterY = plateTop - 4f - (layerIdx + 0.5f) * nutHeight
                    val liftDistance = if (isPartOfSelectedGroup) {
                        val hoverTargetY = shaftTop - (effectiveNutHeight * 0.25f) -
                            ((layerIdx - topGroupStartIdx) * (effectiveNutHeight * 0.92f))
                        val targetDelta = (stackCenterY - hoverTargetY).coerceAtLeast(18f)
                        targetDelta * selectedLift
                    } else 0f

                    val nutCenterY = stackCenterY - liftDistance
                    val facetShift = if (isPartOfSelectedGroup) sin(spinPhase) * 0.22f else 0f

                    // Drop shadow beneath nut onto plate or lower nut
                    drawOval(
                        color = Color.Black.copy(alpha = if (isPartOfSelectedGroup) 0.16f else 0.34f),
                        topLeft = Offset(
                            centerX - nutWidth * 0.44f,
                            nutCenterY + effectiveNutHeight * 0.38f + (liftDistance * 0.1f)
                        ),
                        size = Size(nutWidth * 0.88f, effectiveNutHeight * 0.26f)
                    )

                    drawHexNut3D(
                        centerX = centerX,
                        centerY = nutCenterY,
                        width = nutWidth,
                        height = effectiveNutHeight,
                        shaftWidth = shaftWidth,
                        nutColor = nutColor,
                        facetShift = facetShift,
                        isHighlighted = isPartOfSelectedGroup || (isHintSource && layerIdx >= topGroupStartIdx),
                        showLabel = showColorLabels,
                        textMeasurer = textMeasurer
                    )
                }

                // 4. Redraw threaded bolt tip peeking above the nut stack when not completely full/lifted
                val tipHighlightAlpha = if (tube.layers.isEmpty()) 0.7f else 0.5f
                drawOval(
                    color = Color.White.copy(alpha = tipHighlightAlpha),
                    topLeft = Offset(centerX - shaftWidth * 0.3f, shaftTop - shaftWidth * 0.38f),
                    size = Size(shaftWidth * 0.6f, shaftWidth * 0.26f)
                )

                // 5. Solved bolt top lock cap washer
                if (tube.isSolvedUniform && !tube.isEmpty && pouringOutAction == null) {
                    val capY = plateTop - 4f - (tube.layers.size * nutHeight) - 5f
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF047857), EmeraldMint, Color(0xFFA7F3D0), EmeraldMint, Color(0xFF047857)),
                            startX = centerX - shaftWidth * 0.85f,
                            endX = centerX + shaftWidth * 0.85f
                        ),
                        topLeft = Offset(centerX - shaftWidth * 0.85f, capY),
                        size = Size(shaftWidth * 1.7f, 10f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                }
            }

            if (tube.isSolvedUniform && !tube.isEmpty) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "Bolt Sorted",
                    tint = EmeraldMint,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 0.dp)
                        .size(18.dp)
                )
            }
        }

        if (isHintSource || isHintDest || isQueuedSource) {
            Text(
                text = when {
                    isHintSource -> "FROM"
                    isHintDest -> "DROP"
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

private fun DrawScope.drawThreadedBoltShaft(
    centerX: Float,
    shaftLeft: Float,
    shaftRight: Float,
    shaftTop: Float,
    shaftBottom: Float,
    shaftWidth: Float
) {
    val capHeight = shaftWidth * 0.48f

    // Cylindrical steel shaft body
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                SteelShadow,
                SteelDark,
                SteelMid,
                SteelHighlight,
                SteelLight,
                SteelMid,
                SteelDark
            ),
            startX = shaftLeft,
            endX = shaftRight
        ),
        topLeft = Offset(shaftLeft, shaftTop),
        size = Size(shaftWidth, shaftBottom - shaftTop)
    )

    // Machined rounded dome tip at the top of the bolt
    drawOval(
        brush = Brush.horizontalGradient(
            colors = listOf(SteelDark, SteelMid, SteelHighlight, SteelLight, SteelDark),
            startX = shaftLeft,
            endX = shaftRight
        ),
        topLeft = Offset(shaftLeft, shaftTop - capHeight * 0.65f),
        size = Size(shaftWidth, capHeight * 1.2f)
    )

    // Helical diagonal screw threads along the shaft
    val threadSpacing = (shaftWidth * 0.42f).coerceIn(7f, 13f)
    var y = shaftTop + 5f
    while (y < shaftBottom - 6f) {
        // Dark thread groove
        drawLine(
            color = SteelShadow.copy(alpha = 0.62f),
            start = Offset(shaftLeft - 0.5f, y + 2.5f),
            end = Offset(shaftRight + 0.5f, y - 1.5f),
            strokeWidth = 2.4f,
            cap = StrokeCap.Round
        )
        // Bright silver thread crest
        drawLine(
            color = SteelHighlight.copy(alpha = 0.72f),
            start = Offset(shaftLeft + 1f, y + 0.5f),
            end = Offset(shaftRight - 1f, y - 3.3f),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round
        )
        y += threadSpacing
    }

    // Subtle crisp metallic edge outlines
    drawLine(
        color = Color.Black.copy(alpha = 0.35f),
        start = Offset(shaftLeft, shaftTop),
        end = Offset(shaftLeft, shaftBottom),
        strokeWidth = 1.2f
    )
    drawLine(
        color = Color.White.copy(alpha = 0.25f),
        start = Offset(centerX - shaftWidth * 0.14f, shaftTop),
        end = Offset(centerX - shaftWidth * 0.14f, shaftBottom),
        strokeWidth = 1.5f
    )
}

private fun DrawScope.drawBoltBasePlate(
    centerX: Float,
    plateTop: Float,
    plateHeight: Float,
    shaftWidth: Float,
    accentColor: Color?
) {
    val plateWidth = size.width * 0.90f
    val plateLeft = centerX - plateWidth * 0.5f

    // Brushed steel hex washer collar directly beneath the bottom nut
    val washerW = shaftWidth * 1.95f
    drawOval(
        brush = Brush.horizontalGradient(
            colors = listOf(SteelDark, SteelLight, SteelHighlight, SteelMid, SteelDark),
            startX = centerX - washerW * 0.5f,
            endX = centerX + washerW * 0.5f
        ),
        topLeft = Offset(centerX - washerW * 0.5f, plateTop - 4.5f),
        size = Size(washerW, 9f)
    )

    // Front bevel face of base plate
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(PlateEdge, PlateFront, SteelLight, PlateFront, PlateEdge),
            startX = plateLeft,
            endX = plateLeft + plateWidth
        ),
        topLeft = Offset(plateLeft, plateTop + plateHeight * 0.35f),
        size = Size(plateWidth, plateHeight * 0.68f),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Top brushed deck surface
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(SteelHighlight, PlateTop, SteelMid),
            startY = plateTop,
            endY = plateTop + plateHeight * 0.55f
        ),
        topLeft = Offset(plateLeft, plateTop),
        size = Size(plateWidth, plateHeight * 0.54f),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Subtle specular top edge line
    drawLine(
        color = accentColor?.copy(alpha = 0.85f) ?: Color.White.copy(alpha = 0.72f),
        start = Offset(plateLeft + 6f, plateTop + 1.5f),
        end = Offset(plateLeft + plateWidth - 6f, plateTop + 1.5f),
        strokeWidth = if (accentColor != null) 2.2f else 1.4f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawHexNut3D(
    centerX: Float,
    centerY: Float,
    width: Float,
    height: Float,
    shaftWidth: Float,
    nutColor: LiquidColor,
    facetShift: Float,
    isHighlighted: Boolean,
    showLabel: Boolean,
    textMeasurer: TextMeasurer
) {
    val halfW = width * 0.5f
    val halfH = height * 0.5f
    val chamferH = (height * 0.16f).coerceAtLeast(2.2f)
    val left = centerX - halfW
    val right = centerX + halfW
    val top = centerY - halfH
    val bottom = centerY + halfH

    // Split front visible faces of a hex nut: left facet, bright center facet, right facet
    val splitLeftX = centerX - width * (0.24f - facetShift * 0.35f)
    val splitRightX = centerX + width * (0.24f + facetShift * 0.35f)

    // Outer hexagonal profile with bevelled corners
    val outerPath = Path().apply {
        moveTo(left + 4f, top + chamferH)
        lineTo(splitLeftX, top)
        lineTo(splitRightX, top)
        lineTo(right - 4f, top + chamferH)
        lineTo(right, top + chamferH + 2.5f)
        lineTo(right, bottom - chamferH - 2.5f)
        lineTo(right - 4f, bottom - chamferH)
        lineTo(splitRightX, bottom)
        lineTo(splitLeftX, bottom)
        lineTo(left + 4f, bottom - chamferH)
        lineTo(left, bottom - chamferH - 2.5f)
        lineTo(left, top + chamferH + 2.5f)
        close()
    }

    // Left shadow facet
    val leftFacet = Path().apply {
        moveTo(left + 4f, top + chamferH)
        lineTo(splitLeftX, top)
        lineTo(splitLeftX, bottom)
        lineTo(left + 4f, bottom - chamferH)
        lineTo(left, bottom - chamferH - 2.5f)
        lineTo(left, top + chamferH + 2.5f)
        close()
    }
    drawPath(
        path = leftFacet,
        brush = Brush.verticalGradient(
            colors = listOf(nutColor.color, nutColor.shadowColor),
            startY = top,
            endY = bottom
        )
    )

    // Center bright metallic facet
    val centerFacet = Path().apply {
        moveTo(splitLeftX - 0.5f, top)
        lineTo(splitRightX + 0.5f, top)
        lineTo(splitRightX + 0.5f, bottom)
        lineTo(splitLeftX - 0.5f, bottom)
        close()
    }
    drawPath(
        path = centerFacet,
        brush = Brush.verticalGradient(
            colors = listOf(
                nutColor.highlightColor,
                nutColor.color,
                nutColor.shadowColor.copy(alpha = 0.92f)
            ),
            startY = top,
            endY = bottom
        )
    )

    // Right mid-tone facet
    val rightFacet = Path().apply {
        moveTo(splitRightX, top)
        lineTo(right - 4f, top + chamferH)
        lineTo(right, top + chamferH + 2.5f)
        lineTo(right, bottom - chamferH - 2.5f)
        lineTo(right - 4f, bottom - chamferH)
        lineTo(splitRightX, bottom)
        close()
    }
    drawPath(
        path = rightFacet,
        brush = Brush.verticalGradient(
            colors = listOf(
                nutColor.color.copy(alpha = 0.95f),
                nutColor.shadowColor
            ),
            startY = top,
            endY = bottom
        )
    )

    // Specular metallic top bevel highlight
    drawLine(
        color = Color.White.copy(alpha = if (isHighlighted) 0.85f else 0.55f),
        start = Offset(splitLeftX + 1.5f, top + 2f),
        end = Offset(splitRightX - 1.5f, top + 2f),
        strokeWidth = 2.2f,
        cap = StrokeCap.Round
    )
    // Specular vertical glint along left edge of center facet
    drawLine(
        color = Color.White.copy(alpha = 0.35f),
        start = Offset(splitLeftX + 2.5f, top + 4f),
        end = Offset(splitLeftX + 2.5f, bottom - 4f),
        strokeWidth = 2.4f,
        cap = StrokeCap.Round
    )

    // Crisp facet seam edges
    drawLine(
        color = Color.Black.copy(alpha = 0.24f),
        start = Offset(splitLeftX, top + 1f),
        end = Offset(splitLeftX, bottom - 1f),
        strokeWidth = 1.4f
    )
    drawLine(
        color = Color.Black.copy(alpha = 0.24f),
        start = Offset(splitRightX, top + 1f),
        end = Offset(splitRightX, bottom - 1f),
        strokeWidth = 1.4f
    )

    // Subtle dark collar shadow indicating the nut wraps around the bolt
    drawLine(
        color = Color.Black.copy(alpha = 0.30f),
        start = Offset(centerX - shaftWidth * 0.55f, top + 1f),
        end = Offset(centerX + shaftWidth * 0.55f, top + 1f),
        strokeWidth = 2.6f,
        cap = StrokeCap.Round
    )

    // Crisp outer rim stroke
    drawPath(
        path = outerPath,
        color = if (isHighlighted) Color.White.copy(alpha = 0.92f) else nutColor.shadowColor.copy(alpha = 0.85f),
        style = Stroke(width = if (isHighlighted) 2.2f else 1.4f)
    )

    if (showLabel) {
        drawColorLabel(
            textMeasurer = textMeasurer,
            code = nutColor.code,
            center = Offset((splitLeftX + splitRightX) * 0.5f, centerY)
        )
    }
}

private fun DrawScope.drawColorLabel(
    textMeasurer: TextMeasurer,
    code: String,
    center: Offset
) {
    val result = textMeasurer.measure(
        text = code,
        style = TextStyle(
            color = Color(0xFF071638),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.82f),
        radius = 8.dp.toPx(),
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
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier.fillMaxSize()) {
        activeAnimations.forEach { anim ->
            val fromRect = tubeBounds[anim.action.fromIndex] ?: return@forEach
            val toRect = tubeBounds[anim.action.toIndex] ?: return@forEach

            val count = anim.action.count.coerceAtLeast(1)
            val nutWidth = (fromRect.width * 0.78f).coerceIn(34f, 96f)
            val nutHeight = (fromRect.height * 0.145f).coerceIn(18f, 36f)
            val shaftWidth = fromRect.width * 0.27f

            val startPos = Offset(fromRect.center.x, fromRect.top + fromRect.height * 0.08f)
            val endPos = Offset(toRect.center.x, toRect.top + toRect.height * 0.12f)
            val apexY = minOf(startPos.y, endPos.y) - (fromRect.height * 0.42f).coerceAtLeast(48f)

            for (i in 0 until count) {
                val stagger = (i * 0.08f)
                val t = ((pourProgress - stagger) / (1f - stagger.coerceAtMost(0.4f))).coerceIn(0f, 1f)
                // Smooth quadratic Bezier arc
                val oneMinusT = 1f - t
                val cx = (startPos.x + endPos.x) * 0.5f
                val x = oneMinusT * oneMinusT * startPos.x + 2f * oneMinusT * t * cx + t * t * endPos.x
                val y = oneMinusT * oneMinusT * startPos.y + 2f * oneMinusT * t * apexY + t * t * endPos.y

                val scale = 1f + 0.12f * sin(t * PI).toFloat()
                val spinShift = cos(t * 2.5f * PI).toFloat() * 0.28f

                // Motion shadow directly below flying nut
                drawOval(
                    color = Color.Black.copy(alpha = 0.22f * abs(sin(t * PI)).toFloat()),
                    topLeft = Offset(x - nutWidth * 0.35f, y + nutHeight * 0.7f),
                    size = Size(nutWidth * 0.7f, nutHeight * 0.28f)
                )

                drawHexNut3D(
                    centerX = x,
                    centerY = y,
                    width = nutWidth * scale,
                    height = nutHeight * scale,
                    shaftWidth = shaftWidth,
                    nutColor = anim.action.color,
                    facetShift = spinShift,
                    isHighlighted = true,
                    showLabel = false,
                    textMeasurer = textMeasurer
                )
            }
        }
    }
}
