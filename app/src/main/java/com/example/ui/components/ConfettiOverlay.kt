package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.LiquidColor
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val startXFraction: Float,
    val vx: Float,
    val vy: Float,
    val sizeDp: Float,
    val rotationSpeed: Float,
    val color: Color,
    val isCircle: Boolean
)

@Composable
fun ConfettiOverlay(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    if (!active) return

    val particles = remember {
        val rng = Random(42)
        val colors = LiquidColor.entries.map { it.color }
        List(70) {
            val angle = rng.nextDouble(-Math.PI * 0.88, -Math.PI * 0.12)
            val speed = rng.nextDouble(0.35, 1.05).toFloat()
            ConfettiParticle(
                startXFraction = rng.nextFloat() * 0.8f + 0.1f,
                vx = (cos(angle) * speed).toFloat(),
                vy = (sin(angle) * speed).toFloat(),
                sizeDp = rng.nextFloat() * 8f + 5f,
                rotationSpeed = rng.nextFloat() * 540f - 270f,
                color = colors[it % colors.size],
                isCircle = it % 3 == 0
            )
        }
    }

    val progress = remember { Animatable(0f) }
    LaunchedEffect(active) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2300, easing = LinearEasing)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        val gravity = 1.65f
        particles.forEach { p ->
            val x = size.width * (p.startXFraction + p.vx * t * 0.65f)
            val y = size.height * (0.42f + p.vy * t * 0.55f + 0.5f * gravity * t * t)
            val alpha = (1f - t * 0.85f).coerceIn(0f, 1f)
            if (y <= size.height + 40f) {
                val pxSize = p.sizeDp * density
                if (p.isCircle) {
                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = pxSize * 0.5f,
                        center = Offset(x, y)
                    )
                } else {
                    rotate(degrees = p.rotationSpeed * t, pivot = Offset(x, y)) {
                        drawRect(
                            color = p.color.copy(alpha = alpha),
                            topLeft = Offset(x - pxSize * 0.5f, y - pxSize * 0.3f),
                            size = Size(pxSize, pxSize * 0.6f)
                        )
                    }
                }
            }
        }
    }
}
