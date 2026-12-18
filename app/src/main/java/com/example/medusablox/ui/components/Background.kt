package com.example.medusablox.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.medusablox.ui.theme.Amber300
import com.example.medusablox.ui.theme.Cream
import com.example.medusablox.ui.theme.Gold
import com.example.medusablox.ui.theme.PineBackground
import com.example.medusablox.ui.theme.Rose500
import com.example.medusablox.ui.theme.SkyPale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dark pine background with the champagne / cranberry / emerald ambient glow
 * from LandingPageContainer, plus the gentle snowfall overlay.
 */
@Composable
fun ChristmasBackground(
    modifier: Modifier = Modifier,
    snow: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PineBackground)
            .drawBehind {
                val w = size.width
                val h = size.height
                drawRect(
                    Brush.radialGradient(
                        listOf(Color(0x1CF5D08A), Color.Transparent),
                        center = Offset(w * 0.5f, 0f), radius = w * 0.95f,
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        listOf(Color(0x26B91C1C), Color.Transparent),
                        center = Offset(0f, h * 0.06f), radius = w * 0.9f,
                    )
                )
                drawRect(
                    Brush.radialGradient(
                        listOf(Color(0x2410B981), Color.Transparent),
                        center = Offset(w, h * 0.95f), radius = w * 0.95f,
                    )
                )
            },
    ) {
        if (snow) Snowfall(Modifier.fillMaxSize())
        content()
    }
}

private data class Flake(val x: Float, val size: Float, val speed: Float, val offset: Float, val drift: Float, val alpha: Float)

private val Flakes = listOf(
    Flake(0.04f, 6f, 1.0f, 0.10f, 16f, 0.45f),
    Flake(0.11f, 4f, 0.8f, 0.55f, -12f, 0.35f),
    Flake(0.19f, 7f, 0.95f, 0.30f, 20f, 0.50f),
    Flake(0.27f, 4.5f, 0.7f, 0.80f, -16f, 0.30f),
    Flake(0.35f, 5.5f, 0.9f, 0.05f, 12f, 0.45f),
    Flake(0.44f, 7.5f, 1.1f, 0.42f, -14f, 0.40f),
    Flake(0.52f, 4f, 0.75f, 0.68f, 16f, 0.35f),
    Flake(0.61f, 6.5f, 0.95f, 0.22f, -18f, 0.50f),
    Flake(0.69f, 5f, 0.85f, 0.90f, 14f, 0.35f),
    Flake(0.78f, 7f, 1.0f, 0.36f, -12f, 0.45f),
    Flake(0.86f, 4.5f, 0.78f, 0.74f, 18f, 0.35f),
    Flake(0.94f, 6f, 0.9f, 0.48f, -15f, 0.45f),
)

@Composable
fun Snowfall(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "snow")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 16_000, easing = LinearEasing)),
        label = "snow-progress",
    )
    Canvas(modifier) {
        val h = size.height
        val w = size.width
        Flakes.forEach { f ->
            val p = (t * f.speed + f.offset) % 1f
            val y = p * (h + 40f) - 20f
            val x = f.x * w + sin(p * 2 * PI).toFloat() * f.drift * density
            val fade = when {
                p < 0.1f -> p / 0.1f
                p > 0.9f -> (1f - p) / 0.1f
                else -> 1f
            }
            drawSnowflake(Offset(x, y), f.size * density, Cream.copy(alpha = f.alpha * fade * 0.8f), rotation = p * 2 * PI.toFloat())
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSnowflake(
    center: Offset,
    radius: Float,
    color: Color,
    rotation: Float,
) {
    for (i in 0 until 3) {
        val angle = rotation + i * (PI / 3).toFloat()
        val dx = cos(angle) * radius
        val dy = sin(angle) * radius
        drawLine(
            color = color,
            start = Offset(center.x - dx, center.y - dy),
            end = Offset(center.x + dx, center.y + dy),
            strokeWidth = radius * 0.22f,
            cap = StrokeCap.Round,
        )
    }
}

private val LightColors = listOf(Gold, Rose500, Amber300, SkyPale)

/** Warm champagne & cranberry fairy-light strip from the website header. */
@Composable
fun FestiveLights(modifier: Modifier = Modifier, count: Int = 16) {
    val transition = rememberInfiniteTransition(label = "lights")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2_800, easing = LinearEasing), RepeatMode.Restart),
        label = "lights-phase",
    )
    val colors = remember { List(count) { LightColors[it % LightColors.size] } }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(listOf(Color(0xFF0A1C16), Color(0xFF1C0C10), Color(0xFF0A1C16))))
            .padding(vertical = 4.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        colors.forEachIndexed { i, color ->
            val local = (phase + (i % 4) * 0.2f) % 1f
            val alpha = 0.45f + 0.55f * ((sin(local * 2 * PI) + 1) / 2).toFloat()
            Box(
                Modifier
                    .size(5.dp)
                    .alpha(alpha)
                    .shadow(4.dp, CircleShape, ambientColor = color, spotColor = color)
                    .background(color, CircleShape)
            )
        }
    }
}
