package com.fitfuel.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fitfuel.app.ui.theme.CoastalTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class VoiceOrbState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING
}

/**
 * Animated iridescent liquid-glass AI orb rendered smoothly at 60/120fps in Compose Canvas.
 * Colors harmonize directly with Health Buddy's Coastal Sunny palette:
 *   Light Blue #8ECAE6 · Sky Blue #2571BC · Sunny Yellow #FFB703 · White specular sheen
 */
@Composable
fun CoastalVoiceOrb(
    state: VoiceOrbState,
    size: Dp,
    modifier: Modifier = Modifier,
    showRings: Boolean = true
) {
    val infinite = rememberInfiniteTransition(label = "voice_orb")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (state) {
                    VoiceOrbState.THINKING -> 2600
                    VoiceOrbState.SPEAKING -> 3400
                    VoiceOrbState.LISTENING -> 4200
                    VoiceOrbState.IDLE -> 6800
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )
    val ripple by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (state == VoiceOrbState.SPEAKING) 1400 else 1900,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_ripple"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val baseR = w * if (showRings) 0.30f else 0.42f

        val pulse = when (state) {
            VoiceOrbState.SPEAKING -> 1f + 0.08f * sin(phase * 3f) + 0.03f * cos(phase * 5f)
            VoiceOrbState.LISTENING -> 1f + 0.05f * sin(phase * 2f)
            VoiceOrbState.THINKING -> 1f + 0.035f * sin(phase * 4f)
            VoiceOrbState.IDLE -> 1f + 0.025f * sin(phase)
        }
        val r = baseR * pulse

        // Outer ambient iridescent glow halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    CoastalTokens.SkyBlue.copy(alpha = 0.34f),
                    CoastalTokens.SunnyYellow.copy(alpha = if (state == VoiceOrbState.THINKING) 0.30f else 0.18f),
                    CoastalTokens.LightBlue.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = r * 1.62f
            ),
            radius = r * 1.62f,
            center = Offset(cx, cy)
        )

        // Concentric pulsing ripples during active Listening / Speaking
        if (showRings && (state == VoiceOrbState.LISTENING || state == VoiceOrbState.SPEAKING)) {
            for (k in 0..1) {
                val p = (ripple + k * 0.5f) % 1f
                val alpha = (1f - p) * if (state == VoiceOrbState.SPEAKING) 0.36f else 0.26f
                drawCircle(
                    color = if (k == 0) CoastalTokens.SkyBlue.copy(alpha = alpha)
                    else CoastalTokens.SunnyYellow.copy(alpha = alpha * 0.85f),
                    radius = r * (1.06f + p * 0.48f),
                    center = Offset(cx, cy),
                    style = Stroke(width = w * 0.013f)
                )
            }
        }

        // Morphing liquid-glass sphere contour
        val amp = when (state) {
            VoiceOrbState.SPEAKING -> 0.068f
            VoiceOrbState.THINKING -> 0.056f
            VoiceOrbState.LISTENING -> 0.042f
            VoiceOrbState.IDLE -> 0.028f
        }
        val spherePath = Path()
        val steps = 64
        for (i in 0..steps) {
            val a = (i.toFloat() / steps) * (2f * PI).toFloat()
            val wobble = sin(a * 3f + phase * 2f) * amp + cos(a * 2f - phase) * (amp * 0.7f)
            val rr = r * (1f + wobble)
            val x = cx + cos(a) * rr
            val y = cy + sin(a) * rr
            if (i == 0) spherePath.moveTo(x, y) else spherePath.lineTo(x, y)
        }
        spherePath.close()

        clipPath(spherePath) {
            // Pearl coastal base gradient
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, CoastalTokens.LightBlue, CoastalTokens.SkyBlue),
                    center = Offset(cx - r * 0.30f, cy - r * 0.30f),
                    radius = r * 1.38f
                )
            )
            // Swirling internal sunny-gold lobe
            val lx1 = cx + cos(phase) * r * 0.38f
            val ly1 = cy + sin(phase * 1.2f) * r * 0.30f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CoastalTokens.SunnyYellow.copy(alpha = 0.78f), Color.Transparent),
                    center = Offset(lx1, ly1),
                    radius = r * 0.78f
                ),
                radius = r * 0.78f,
                center = Offset(lx1, ly1)
            )
            // Swirling deep cobalt lobe
            val lx2 = cx + cos(-phase + 2f) * r * 0.38f
            val ly2 = cy + sin(phase + 1f) * r * 0.34f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CoastalTokens.SkyBlue.copy(alpha = 0.72f), Color.Transparent),
                    center = Offset(lx2, ly2),
                    radius = r * 0.70f
                ),
                radius = r * 0.70f,
                center = Offset(lx2, ly2)
            )
            // Moving pearl shimmer highlight
            val lx3 = cx + sin(phase * 1.5f) * r * 0.22f
            val ly3 = cy - cos(phase) * r * 0.30f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.65f), Color.Transparent),
                    center = Offset(lx3, ly3),
                    radius = r * 0.56f
                ),
                radius = r * 0.56f,
                center = Offset(lx3, ly3)
            )
            // Crisp curved glass specular arc
            drawArc(
                color = Color.White.copy(alpha = 0.80f),
                startAngle = 195f,
                sweepAngle = 72f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.74f, cy - r * 0.74f),
                size = Size(r * 1.48f, r * 1.48f),
                style = Stroke(width = r * 0.12f, cap = StrokeCap.Round)
            )
        }

        // Counter-rotating frosted glass orbital rings
        if (showRings) {
            val deg = (phase * (180f / PI)).toFloat()
            rotate(degrees = deg * 0.55f, pivot = Offset(cx, cy)) {
                drawOval(
                    color = Color.White.copy(alpha = 0.65f),
                    topLeft = Offset(cx - r * 1.18f, cy - r * 0.52f),
                    size = Size(r * 2.36f, r * 1.04f),
                    style = Stroke(width = w * 0.011f)
                )
            }
            rotate(degrees = -deg * 0.8f, pivot = Offset(cx, cy)) {
                drawOval(
                    color = CoastalTokens.SunnyYellow.copy(alpha = 0.45f),
                    topLeft = Offset(cx - r * 1.08f, cy - r * 0.64f),
                    size = Size(r * 2.16f, r * 1.28f),
                    style = Stroke(width = w * 0.008f)
                )
            }
        }
    }
}
