package com.fitfuel.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.R
import com.fitfuel.app.ui.theme.CoastalTokens
import com.fitfuel.app.ui.theme.FitFonts
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Instagram-inspired animated opening splash screen that literally forms the
 * official H ♡ B folded-ribbon logo left-to-right before your eyes:
 *   1. Ambient Coastal aura blooms softly in Day (#F4FAFE) or Ocean Night (#061A30).
 *   2. A glowing ribbon spark travels H -> Heart -> B unveiling the razor-sharp native logo.
 *   3. A delicate heartbeat ring ripples outward as the center heart finishes weaving.
 *   4. Glossy diagonal light sheen sweeps across the finished logo + "by Health Buddy" lockup.
 */
@Composable
fun HealthBuddySplashOverlay(
    visible: Boolean,
    onFinished: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) Color(0xFF061A30) else Color(0xFFF4FAFE)
    val mutedInk = if (isDark) Color(0xFF7B9AB8) else Color(0xFF6B8BAE)

    val revealProgress = remember { Animatable(0f) }
    val pulseScale = remember { Animatable(0.94f) }
    val heartRipple = remember { Animatable(0f) }
    val auraProgress = remember { Animatable(0f) }
    val sheenProgress = remember { Animatable(0f) }
    val footerAlpha = remember { Animatable(0f) }
    val footerShift = remember { Animatable(20f) }

    val ribbonEase = remember { CubicBezierEasing(0.32f, 0.08f, 0.22f, 1f) }

    LaunchedEffect(Unit) {
        launch {
            auraProgress.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
        }
        // Flowing left-to-right H -> Heart -> B ribbon reveal
        launch {
            delay(100)
            revealProgress.animateTo(1f, tween(1220, easing = ribbonEase))
        }
        // Subtle heartbeat pulse right when the center Heart finishes forming
        launch {
            delay(680)
            launch { heartRipple.animateTo(1f, tween(760, easing = FastOutSlowInEasing)) }
            pulseScale.animateTo(1.07f, tween(190, easing = FastOutSlowInEasing))
            pulseScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        // Glossy sheen sweep across the finished ribbon logo
        launch {
            delay(1240)
            sheenProgress.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        }
        // Subtle bottom attribution rising gently
        launch {
            delay(860)
            launch { footerAlpha.animateTo(1f, tween(460)) }
            footerShift.animateTo(0f, tween(480, easing = FastOutSlowInEasing))
        }
        delay(2050)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(tween(340)) + scaleOut(targetScale = 1.05f, animationSpec = tween(340))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
        ) {
            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                // Expanding Coastal ambient aura + heart weave ripple ring
                Canvas(modifier = Modifier.size(300.dp)) {
                    val auraRadius = size.minDimension * (0.28f + 0.24f * auraProgress.value)
                    val auraAlpha = (if (isDark) 0.26f else 0.20f) * (1f - auraProgress.value * 0.28f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                CoastalTokens.SunnyYellow.copy(alpha = auraAlpha),
                                CoastalTokens.LightBlue.copy(alpha = auraAlpha * 0.95f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = auraRadius
                        ),
                        radius = auraRadius,
                        center = center
                    )

                    if (heartRipple.value in 0.01f..0.99f) {
                        val rr = size.minDimension * (0.14f + 0.34f * heartRipple.value)
                        drawCircle(
                            color = CoastalTokens.LightBlue.copy(alpha = (1f - heartRipple.value) * (if (isDark) 0.42f else 0.34f)),
                            radius = rr,
                            center = center,
                            style = Stroke(width = 3.dp.toPx() * (1f - heartRipple.value * 0.5f))
                        )
                    }
                }

                // Native high-res H ♡ B logo smoothly revealed left-to-right + trailing glowing spark
                Box(
                    modifier = Modifier
                        .width(244.dp)
                        .height(117.dp)
                        .graphicsLayer {
                            scaleX = pulseScale.value
                            scaleY = pulseScale.value
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo_hb_ribbon),
                        contentDescription = "Health Buddy logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithContent {
                                val revealX = size.width * revealProgress.value
                                clipRect(right = revealX) {
                                    this@drawWithContent.drawContent()
                                }
                            }
                    )

                    // Glowing drawing spark leading H (yellow) -> Heart (light blue) -> B (sky blue)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val p = revealProgress.value
                        if (p in 0.01f..0.985f) {
                            val sparkX = size.width * p
                            val sparkY = size.height * (0.50f + kotlin.math.sin(p * Math.PI * 3.0).toFloat() * 0.14f)
                            val sparkColor = when {
                                p < 0.40f -> lerp(CoastalTokens.SunnyYellow, CoastalTokens.LightBlue, p / 0.40f)
                                else -> lerp(CoastalTokens.LightBlue, CoastalTokens.SkyBlue, ((p - 0.40f) / 0.60f).coerceIn(0f, 1f))
                            }
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color.White, sparkColor.copy(alpha = 0.85f), Color.Transparent),
                                    center = Offset(sparkX, sparkY),
                                    radius = 28.dp.toPx()
                                ),
                                radius = 28.dp.toPx(),
                                center = Offset(sparkX, sparkY)
                            )
                        }

                        // Final glossy sheen sweep diagonally across the completed H ♡ B logo
                        if (sheenProgress.value in 0.01f..0.99f) {
                            val sx = size.width * (-0.25f + 1.5f * sheenProgress.value)
                            drawLine(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color.Transparent, Color.White.copy(alpha = if (isDark) 0.24f else 0.50f), Color.Transparent),
                                    start = Offset(sx - 28f, 0f),
                                    end = Offset(sx + 28f, size.height)
                                ),
                                start = Offset(sx - 40f, 0f),
                                end = Offset(sx + 40f, size.height),
                                strokeWidth = 56f
                            )
                        }
                    }
                }
            }

            // Minimal Instagram-style bottom attribution
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 30.dp)
                    .graphicsLayer {
                        alpha = footerAlpha.value
                        translationY = footerShift.value
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "by",
                    fontFamily = FitFonts.body,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = mutedInk
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = if (isDark) CoastalTokens.SunnyYellow else CoastalTokens.OceanBlue,
                                fontWeight = FontWeight.ExtraBold
                            )
                        ) { append("Health ") }
                        withStyle(
                            SpanStyle(
                                brush = Brush.linearGradient(
                                    listOf(CoastalTokens.LightBlue, CoastalTokens.SkyBlue)
                                ),
                                fontWeight = FontWeight.ExtraBold
                            )
                        ) { append("Buddy") }
                    },
                    fontFamily = FitFonts.body,
                    fontSize = 17.sp,
                    letterSpacing = 0.2.sp
                )
            }
        }
    }
}
