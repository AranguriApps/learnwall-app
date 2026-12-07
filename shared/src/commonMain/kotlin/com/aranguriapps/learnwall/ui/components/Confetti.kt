package com.aranguriapps.learnwall.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.Preview
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.SubjectPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val CONFETTI_DURATION_MS = 3200
private const val GRAVITY = 1.35f
private const val FADE_START = 0.7f
private const val LAUNCH_POWER = 1.3f

private class Particle(
    val angle: Float,
    val speed: Float,
    val spin: Float,
    val wobble: Float,
    val color: Color,
    val width: Float,
    val height: Float,
    val round: Boolean,
)

/**
 * A one shot burst of confetti from [origin] (fractions of the canvas size). Particles fly up and out, fall with
 * gravity, wobble and fade. Restart it by changing [key].
 */
@Composable
fun ConfettiBurst(
    modifier: Modifier = Modifier,
    key: Any? = Unit,
    origin: Offset = Offset(0.5f, 0.4f),
    particleCount: Int = 140,
    colors: List<Color> = SubjectPalette,
    direction: Float = (-PI / 2).toFloat(),
    spread: Float = 1.7f,
) {
    val particles =
        remember(key) {
            val random = Random(key.hashCode())
            List(particleCount) {
                val jitter = (random.nextFloat() - 0.5f) * spread
                Particle(
                    angle = direction + jitter,
                    speed = 0.55f + random.nextFloat() * 0.95f,
                    spin = (random.nextFloat() - 0.5f) * 1440f,
                    wobble = random.nextFloat() * 6f,
                    color = colors[random.nextInt(colors.size)],
                    width = 6f + random.nextFloat() * 8f,
                    height = 10f + random.nextFloat() * 10f,
                    round = random.nextFloat() < 0.3f,
                )
            }
        }
    val time = remember(key) { Animatable(0f) }
    LaunchedEffect(key) { time.animateTo(1f, tween(CONFETTI_DURATION_MS, easing = LinearEasing)) }
    Canvas(modifier) {
        val t = time.value
        if (t <= 0f || t >= 1f) return@Canvas
        val seconds = t * CONFETTI_DURATION_MS / 1000f
        val start = Offset(size.width * origin.x, size.height * origin.y)
        val alpha = if (t < FADE_START) 1f else 1f - (t - FADE_START) / (1f - FADE_START)
        particles.forEach { p ->
            // Air drag slows the burst, gravity pulls everything down.
            val drag = 1f - (1f - 1f / (1f + seconds * 1.6f))
            val vx = cos(p.angle) * p.speed * size.height * LAUNCH_POWER
            val vy = sin(p.angle) * p.speed * size.height * LAUNCH_POWER
            val x = start.x + vx * seconds * drag + sin(seconds * p.wobble) * 18f
            val y = start.y + vy * seconds * drag + 0.5f * GRAVITY * size.height * 0.45f * seconds * seconds
            rotate(p.spin * seconds, Offset(x, y)) {
                if (p.round) {
                    drawCircle(p.color.copy(alpha = alpha), radius = p.width / 2, center = Offset(x, y))
                } else {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(x - p.width / 2, y - p.height / 2),
                        size = Size(p.width, p.height * (0.4f + 0.6f * kotlin.math.abs(cos(seconds * p.wobble)))),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun ConfettiBurstPreview() {
    LearnWallTheme { ConfettiBurst() }
}
