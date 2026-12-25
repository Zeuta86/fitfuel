package com.fitfuel.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
 * Instagram-inspired animated opening splash screen with the official HB Ribbon logo:
 * - Auto Day Light (#F4FAFE) / Ocean Night (#061A30) background matching phone dark mode
 * - Smooth spring logo entrance + expanding soft Coastal aura + diagonal light sheen
 * - Subtle bottom "by Health Buddy" gradient wordmark fading upward
 */
@Composable
fun HealthBuddySplashOverlay(
    visible: Boolean,
    onFinished: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) Color(0xFF061A30) else Color(0xFFF4FAFE)
    val mutedInk = if (isDark) Color(0xFF7B9AB8) else Color(0xFF6B8BAE)

    val logoScale = remember { Animatable(0.66f) }
    val logoAlpha = remember { Animatable(0f) }
    val haloProgress = remember { Animatable(0f) }
    val sheenProgress = remember { Animatable(0f) }
    val footerAlpha = remember { Animatable(0f) }
    val footerShift = remember { Animatable(18f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            haloProgress.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
        }
        launch {
            delay(180)
            sheenProgress.animateTo(1f, tween(680, easing = FastOutSlowInEasing))
        }
        launch {
            delay(220)
            launch { footerAlpha.animateTo(1f, tween(420)) }
            footerShift.animateTo(0f, tween(460, easing = FastOutSlowInEasing))
        }
        delay(1380)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(tween(340)) + scaleOut(targetScale = 1.06f, animationSpec = tween(340))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
        ) {
            // Centered HB Ribbon Logo + Expanding Coastal Aura
            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(280.dp)) {
                    val radius = size.minDimension * (0.28f + 0.24f * haloProgress.value)
                    val auraAlpha = (if (isDark) 0.28f else 0.22f) * (1f - haloProgress.value * 0.35f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                CoastalTokens.SunnyYellow.copy(alpha = auraAlpha),
                                CoastalTokens.LightBlue.copy(alpha = auraAlpha * 0.9f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                    // Subtle shimmering diagonal sweep behind/across the mark
                    if (sheenProgress.value in 0.01f..0.99f) {
                        val sx = size.width * (-0.3f + 1.6f * sheenProgress.value)
                        drawLine(
                            brush = Brush.linearGradient(
                                colors = listOf(Color.Transparent, Color.White.copy(alpha = if (isDark) 0.22f else 0.55f), Color.Transparent),
                                start = Offset(sx - 36f, 0f),
                                end = Offset(sx + 36f, size.height)
                            ),
                            start = Offset(sx - 60f, size.height * 0.15f),
                            end = Offset(sx + 60f, size.height * 0.85f),
                            strokeWidth = 64f
                        )
                    }
                }

                Image(
                    painter = painterResource(R.drawable.logo_hb_ribbon),
                    contentDescription = "Health Buddy logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(144.dp)
                        .graphicsLayer {
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                            alpha = logoAlpha.value
                        }
                )
            }

            // Minimal Instagram-style bottom attribution
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 28.dp)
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
