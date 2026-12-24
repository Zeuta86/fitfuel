package com.fitfuel.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.R
import com.fitfuel.app.ui.theme.CoastalTokens
import com.fitfuel.app.ui.theme.FitColors

/**
 * Handcrafted 3D glossy & soft-clay duotone icon family for Health Buddy v3.0.0.
 * Combines real 256px transparent WebP enamel sprites with multi-layer vector
 * Canvas illustrations so every icon looks tactile, playful, and crisp at any DPI.
 */

@Composable
fun FancyHomeIcon(
    active: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    val scale by animateFloatAsState(
        targetValue = if (active) 1.08f else 0.96f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "home_scale"
    )
    Canvas(modifier = modifier.size(size).scale(scale)) {
        val w = this.size.width
        val h = this.size.height
        // Soft ground shadow
        drawOval(
            color = CoastalTokens.OceanBlue.copy(alpha = if (active) 0.18f else 0.10f),
            topLeft = Offset(w * 0.18f, h * 0.84f),
            size = Size(w * 0.64f, h * 0.12f)
        )
        // House body
        val bodyGrad = if (active) {
            Brush.verticalGradient(listOf(Color(0xFF4C96DC), CoastalTokens.SkyBlue))
        } else {
            Brush.verticalGradient(listOf(Color(0xFF9AC5E8), Color(0xFF6D9CC7)))
        }
        drawRoundRect(
            brush = bodyGrad,
            topLeft = Offset(w * 0.20f, h * 0.42f),
            size = Size(w * 0.60f, h * 0.45f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )
        // Inner white specular highlight on body
        drawRoundRect(
            color = Color.White.copy(alpha = 0.22f),
            topLeft = Offset(w * 0.24f, h * 0.46f),
            size = Size(w * 0.52f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        // Roof path
        val roof = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.44f)
            lineTo(w * 0.12f, h * 0.44f)
            close()
        }
        drawPath(
            path = roof,
            brush = Brush.verticalGradient(
                if (active) listOf(Color(0xFF1F63AC), CoastalTokens.OceanBlue)
                else listOf(Color(0xFF6D9CC7), Color(0xFF4F7FA9))
            )
        )
        // Roof rounded trim stroke
        drawPath(
            path = roof,
            color = if (active) CoastalTokens.SkyBlue else Color(0xFF7EA9CE),
            style = Stroke(width = w * 0.07f, cap = StrokeCap.Round)
        )
        // Door
        drawRoundRect(
            brush = Brush.verticalGradient(
                if (active) listOf(CoastalTokens.SunnyGlow, CoastalTokens.SunnyYellow)
                else listOf(Color.White, CoastalTokens.SoftBlueTint)
            ),
            topLeft = Offset(w * 0.41f, h * 0.58f),
            size = Size(w * 0.18f, h * 0.29f),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
        )
    }
}

@Composable
fun FancyTrainDumbbellIcon(
    active: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    val scale by animateFloatAsState(
        targetValue = if (active) 1.08f else 0.96f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "train_scale"
    )
    Canvas(modifier = modifier.size(size).scale(scale)) {
        val w = this.size.width
        val h = this.size.height
        rotate(degrees = -26f) {
            val barColor = if (active) listOf(CoastalTokens.SunnyGlow, CoastalTokens.SunnyYellow)
            else listOf(Color(0xFFB5D6EE), Color(0xFF8FB8D9))
            // Bar
            drawRoundRect(
                brush = Brush.verticalGradient(barColor),
                topLeft = Offset(w * 0.20f, h * 0.44f),
                size = Size(w * 0.60f, h * 0.12f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            val plateBrush = Brush.verticalGradient(
                if (active) listOf(Color(0xFF53A0E4), CoastalTokens.SkyBlue, CoastalTokens.OceanBlue)
                else listOf(Color(0xFF8CBCE2), Color(0xFF5F90BC))
            )
            // Left outer & inner plates
            drawRoundRect(plateBrush, Offset(w * 0.08f, h * 0.28f), Size(w * 0.14f, h * 0.44f), CornerRadius(w * 0.06f, w * 0.06f))
            drawRoundRect(plateBrush, Offset(w * 0.20f, h * 0.21f), Size(w * 0.12f, h * 0.58f), CornerRadius(w * 0.06f, w * 0.06f))
            // Right inner & outer plates
            drawRoundRect(plateBrush, Offset(w * 0.68f, h * 0.21f), Size(w * 0.12f, h * 0.58f), CornerRadius(w * 0.06f, w * 0.06f))
            drawRoundRect(plateBrush, Offset(w * 0.78f, h * 0.28f), Size(w * 0.14f, h * 0.44f), CornerRadius(w * 0.06f, w * 0.06f))
            // Specular gleams
            drawRoundRect(
                Color.White.copy(alpha = 0.45f),
                Offset(w * 0.22f, h * 0.25f),
                Size(w * 0.045f, h * 0.20f),
                CornerRadius(w * 0.03f, w * 0.03f)
            )
            drawRoundRect(
                Color.White.copy(alpha = 0.45f),
                Offset(w * 0.70f, h * 0.25f),
                Size(w * 0.045f, h * 0.20f),
                CornerRadius(w * 0.03f, w * 0.03f)
            )
        }
    }
}

@Composable
fun FancyCameraOrbIcon(
    modifier: Modifier = Modifier,
    size: Dp = 52.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(10.dp, CircleShape, ambientColor = CoastalTokens.SunnyYellow, spotColor = CoastalTokens.SunnyYellow.copy(alpha = 0.65f))
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFFFD863), CoastalTokens.SunnyYellow, Color(0xFFF39C00))
                )
            )
            .border(2.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.58f)) {
            val w = this.size.width
            val h = this.size.height
            // Top camera hump
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.31f, h * 0.11f),
                size = Size(w * 0.38f, h * 0.20f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )
            // Body
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.06f, h * 0.24f),
                size = Size(w * 0.88f, h * 0.64f),
                cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
            )
            // Outer dark lens rim
            drawCircle(
                brush = Brush.radialGradient(listOf(CoastalTokens.SkyBlue, CoastalTokens.OceanBlue)),
                radius = w * 0.23f,
                center = Offset(w * 0.50f, h * 0.56f)
            )
            // Inner glossy glass
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CoastalTokens.LightBlue, CoastalTokens.SkyBlue, CoastalTokens.OceanBlue),
                    center = Offset(w * 0.44f, h * 0.49f)
                ),
                radius = w * 0.15f,
                center = Offset(w * 0.50f, h * 0.56f)
            )
            // Lens sparkle dot
            drawCircle(Color.White.copy(alpha = 0.85f), radius = w * 0.055f, center = Offset(w * 0.44f, h * 0.50f))
            // Flash dot
            drawCircle(CoastalTokens.SunnyYellow, radius = w * 0.06f, center = Offset(w * 0.78f, h * 0.38f))
        }
    }
}

@Composable
fun FancyAiSparkleIcon(
    active: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    val scale by animateFloatAsState(
        targetValue = if (active) 1.1f else 0.96f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ai_scale"
    )
    Canvas(modifier = modifier.size(size).scale(scale)) {
        val w = this.size.width
        val h = this.size.height
        fun starPath(cx: Float, cy: Float, r: Float): Path = Path().apply {
            val inner = r * 0.30f
            moveTo(cx, cy - r)
            quadraticTo(cx + inner * 0.45f, cy - inner * 0.45f, cx + r, cy)
            quadraticTo(cx + inner * 0.45f, cy + inner * 0.45f, cx, cy + r)
            quadraticTo(cx - inner * 0.45f, cy + inner * 0.45f, cx - r, cy)
            quadraticTo(cx - inner * 0.45f, cy - inner * 0.45f, cx, cy - r)
            close()
        }
        // Main star
        drawPath(
            path = starPath(w * 0.42f, h * 0.54f, w * 0.35f),
            brush = Brush.linearGradient(
                if (active) listOf(Color(0xFF55A4EC), CoastalTokens.SkyBlue, CoastalTokens.OceanBlue)
                else listOf(Color(0xFF9AC7E9), Color(0xFF6294C1))
            )
        )
        // Secondary gold star
        drawPath(
            path = starPath(w * 0.76f, h * 0.25f, w * 0.19f),
            brush = Brush.linearGradient(
                if (active) listOf(Color(0xFFFFDF73), CoastalTokens.SunnyYellow)
                else listOf(Color(0xFFFFD877), Color(0xFFE7B64C))
            )
        )
        // Tiny gleam dot
        drawCircle(Color.White.copy(alpha = 0.8f), radius = w * 0.045f, center = Offset(w * 0.37f, h * 0.42f))
    }
}

@Composable
fun FancyProfileAvatarIcon(
    initial: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    if (active) Brush.linearGradient(listOf(CoastalTokens.SunnyYellow, CoastalTokens.SkyBlue))
                    else Brush.linearGradient(listOf(CoastalTokens.LightBlue, Color(0xFFB5D8EE)))
                )
                .padding(2.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(listOf(CoastalTokens.SkyBlue, CoastalTokens.OceanBlue))
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial.ifBlank { "H" }.take(1).uppercase(),
                color = Color.White,
                fontSize = (size.value * 0.44f).sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        // Tiny golden active crown dot
        if (active) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(CoastalTokens.SunnyYellow)
                    .border(1.5.dp, Color.White, CircleShape)
            )
        }
    }
}

@Composable
fun FancyPlusPebbleIcon(modifier: Modifier = Modifier, size: Dp = 36.dp) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, CircleShape, ambientColor = CoastalTokens.SkyBlue.copy(alpha = 0.28f), spotColor = CoastalTokens.SkyBlue.copy(alpha = 0.28f))
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(Color(0xFFCDE9F9), CoastalTokens.LightBlue)))
            .border(1.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.48f)) {
            val s = this.size.width
            drawLine(CoastalTokens.OceanBlue, Offset(s * 0.5f, s * 0.14f), Offset(s * 0.5f, s * 0.86f), strokeWidth = s * 0.17f, cap = StrokeCap.Round)
            drawLine(CoastalTokens.OceanBlue, Offset(s * 0.14f, s * 0.5f), Offset(s * 0.86f, s * 0.5f), strokeWidth = s * 0.17f, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun FancyHeartStreakIcon(modifier: Modifier = Modifier, size: Dp = 36.dp) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size * 0.86f)) {
            val w = this.size.width
            val h = this.size.height
            val heart = Path().apply {
                moveTo(w * 0.5f, h * 0.86f)
                cubicTo(w * 0.12f, h * 0.60f, w * 0.04f, h * 0.30f, w * 0.28f, h * 0.20f)
                cubicTo(w * 0.42f, h * 0.14f, w * 0.5f, h * 0.28f, w * 0.5f, h * 0.32f)
                cubicTo(w * 0.5f, h * 0.28f, w * 0.58f, h * 0.14f, w * 0.72f, h * 0.20f)
                cubicTo(w * 0.96f, h * 0.30f, w * 0.88f, h * 0.60f, w * 0.5f, h * 0.86f)
                close()
            }
            drawPath(
                path = heart,
                brush = Brush.verticalGradient(listOf(Color(0xFFFF7A6B), Color(0xFFE94B4B)))
            )
            drawCircle(Color.White.copy(alpha = 0.52f), radius = w * 0.08f, center = Offset(w * 0.32f, h * 0.34f))
        }
        // Tiny sunny spark dot on top-right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-1).dp, y = 2.dp)
                .size(11.dp)
                .clip(CircleShape)
                .background(CoastalTokens.SunnyYellow)
                .border(1.5.dp, Color.White, CircleShape)
        )
    }
}

@Composable
fun FancyCalorieFlameIcon(modifier: Modifier = Modifier, size: Dp = 32.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val outer = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            cubicTo(w * 0.68f, h * 0.26f, w * 0.86f, h * 0.46f, w * 0.82f, h * 0.68f)
            cubicTo(w * 0.78f, h * 0.86f, w * 0.64f, h * 0.94f, w * 0.50f, h * 0.94f)
            cubicTo(w * 0.36f, h * 0.94f, w * 0.22f, h * 0.86f, w * 0.18f, h * 0.68f)
            cubicTo(w * 0.14f, h * 0.48f, w * 0.34f, h * 0.30f, w * 0.50f, h * 0.08f)
            close()
        }
        drawPath(outer, Brush.verticalGradient(listOf(Color(0xFFFFD84D), CoastalTokens.SunnyYellow, Color(0xFFEF6C00))))
        val inner = Path().apply {
            moveTo(w * 0.50f, h * 0.40f)
            cubicTo(w * 0.66f, h * 0.56f, w * 0.68f, h * 0.72f, w * 0.60f, h * 0.82f)
            cubicTo(w * 0.54f, h * 0.88f, w * 0.46f, h * 0.88f, w * 0.40f, h * 0.82f)
            cubicTo(w * 0.32f, h * 0.72f, w * 0.36f, h * 0.56f, w * 0.50f, h * 0.40f)
            close()
        }
        drawPath(inner, Brush.verticalGradient(listOf(Color(0xFFFFF8D6), Color(0xFFFFD54F))))
    }
}

@Composable
fun FancyWaterDropIcon(modifier: Modifier = Modifier, size: Dp = 32.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val drop = Path().apply {
            moveTo(w * 0.50f, h * 0.10f)
            cubicTo(w * 0.78f, h * 0.44f, w * 0.86f, h * 0.62f, w * 0.78f, h * 0.78f)
            cubicTo(w * 0.70f, h * 0.92f, w * 0.58f, h * 0.94f, w * 0.50f, h * 0.94f)
            cubicTo(w * 0.42f, h * 0.94f, w * 0.30f, h * 0.92f, w * 0.22f, h * 0.78f)
            cubicTo(w * 0.14f, h * 0.62f, w * 0.22f, h * 0.44f, w * 0.50f, h * 0.10f)
            close()
        }
        drawPath(drop, Brush.radialGradient(listOf(Color(0xFFCCF0FF), CoastalTokens.LightBlue, CoastalTokens.SkyBlue), center = Offset(w * 0.38f, h * 0.45f)))
        drawOval(Color.White.copy(alpha = 0.72f), Offset(w * 0.32f, h * 0.46f), Size(w * 0.12f, h * 0.20f))
        drawCircle(Color.White.copy(alpha = 0.65f), w * 0.045f, Offset(w * 0.39f, h * 0.72f))
    }
}

@Composable
fun FancyRunningSneakerIcon(modifier: Modifier = Modifier, size: Dp = 32.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        rotate(-14f) {
            // Sole
            drawRoundRect(Color.White, Offset(w * 0.10f, h * 0.60f), Size(w * 0.82f, h * 0.16f), CornerRadius(w * 0.08f, w * 0.08f))
            // Upper
            val shoe = Path().apply {
                moveTo(w * 0.14f, h * 0.62f)
                lineTo(w * 0.18f, h * 0.34f)
                lineTo(w * 0.40f, h * 0.32f)
                lineTo(w * 0.54f, h * 0.46f)
                quadraticTo(w * 0.88f, h * 0.48f, w * 0.90f, h * 0.62f)
                close()
            }
            drawPath(shoe, Brush.verticalGradient(listOf(Color(0xFF56A4EC), CoastalTokens.SkyBlue)))
            // Highlight stripe
            drawLine(CoastalTokens.SunnyYellow, Offset(w * 0.26f, h * 0.54f), Offset(w * 0.68f, h * 0.52f), strokeWidth = h * 0.08f, cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.85f), Offset(w * 0.40f, h * 0.39f), Offset(w * 0.48f, h * 0.43f), strokeWidth = h * 0.05f, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun FancyKettlebellIcon(modifier: Modifier = Modifier, size: Dp = 32.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Handle arch
        drawArc(
            brush = Brush.horizontalGradient(listOf(CoastalTokens.SunnyGlow, CoastalTokens.SunnyYellow, Color(0xFFECA000))),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.28f, h * 0.14f),
            size = Size(w * 0.44f, h * 0.40f),
            style = Stroke(width = w * 0.13f, cap = StrokeCap.Round)
        )
        // Body
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF60ACEE), CoastalTokens.SkyBlue, CoastalTokens.OceanBlue),
                center = Offset(w * 0.38f, h * 0.54f)
            ),
            radius = w * 0.31f,
            center = Offset(w * 0.50f, h * 0.62f)
        )
        // Specular highlight
        drawOval(Color.White.copy(alpha = 0.40f), Offset(w * 0.30f, h * 0.45f), Size(w * 0.16f, h * 0.10f))
    }
}

@Composable
fun FancySerumDropperIcon(modifier: Modifier = Modifier, size: Dp = 32.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        rotate(32f) {
            // Rubber bulb
            drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFF5FA8EA), CoastalTokens.SkyBlue)),
                Offset(w * 0.36f, h * 0.10f),
                Size(w * 0.28f, h * 0.26f),
                CornerRadius(w * 0.14f, w * 0.14f)
            )
            // Collar
            drawRoundRect(Color.White, Offset(w * 0.31f, h * 0.32f), Size(w * 0.38f, h * 0.10f), CornerRadius(w * 0.05f, w * 0.05f))
            // Glass pipette
            drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFFDDF3FF), CoastalTokens.LightBlue)),
                Offset(w * 0.41f, h * 0.42f),
                Size(w * 0.18f, h * 0.36f),
                CornerRadius(w * 0.06f, w * 0.06f)
            )
            // Gold serum fill
            drawRoundRect(CoastalTokens.SunnyYellow, Offset(w * 0.44f, h * 0.56f), Size(w * 0.12f, h * 0.20f), CornerRadius(w * 0.04f, w * 0.04f))
        }
        // Golden drip
        drawCircle(CoastalTokens.SunnyYellow, w * 0.075f, Offset(w * 0.26f, h * 0.80f))
        drawCircle(Color.White.copy(alpha = 0.7f), w * 0.025f, Offset(w * 0.24f, h * 0.78f))
    }
}

@Composable
fun FancyCapsulesIcon(modifier: Modifier = Modifier, size: Dp = 32.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        rotate(-30f, Offset(w * 0.42f, h * 0.52f)) {
            drawRoundRect(CoastalTokens.SunnyYellow, Offset(w * 0.18f, h * 0.36f), Size(w * 0.46f, h * 0.26f), CornerRadius(w * 0.13f, w * 0.13f))
            drawRoundRect(CoastalTokens.SkyBlue, Offset(w * 0.40f, h * 0.36f), Size(w * 0.24f, h * 0.26f), CornerRadius(w * 0.13f, w * 0.13f))
            drawRoundRect(Color.White.copy(alpha = 0.5f), Offset(w * 0.24f, h * 0.40f), Size(w * 0.30f, h * 0.06f), CornerRadius(w * 0.03f, w * 0.03f))
        }
        rotate(34f, Offset(w * 0.60f, h * 0.56f)) {
            drawRoundRect(CoastalTokens.LightBlue, Offset(w * 0.38f, h * 0.44f), Size(w * 0.44f, h * 0.24f), CornerRadius(w * 0.12f, w * 0.12f))
            drawRoundRect(CoastalTokens.OceanBlue, Offset(w * 0.60f, h * 0.44f), Size(w * 0.22f, h * 0.24f), CornerRadius(w * 0.12f, w * 0.12f))
            drawRoundRect(Color.White.copy(alpha = 0.45f), Offset(w * 0.44f, h * 0.48f), Size(w * 0.26f, h * 0.055f), CornerRadius(w * 0.03f, w * 0.03f))
        }
    }
}

@Composable
fun FancyMealBowlIcon(modifier: Modifier = Modifier, size: Dp = 46.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Soft shadow
        drawOval(CoastalTokens.OceanBlue.copy(alpha = 0.12f), Offset(w * 0.16f, h * 0.80f), Size(w * 0.68f, h * 0.12f))
        // Roti tucked on right
        drawCircle(Color(0xFFE7BA7A), w * 0.18f, Offset(w * 0.68f, h * 0.42f))
        drawCircle(Color(0xFFD19A53), w * 0.15f, Offset(w * 0.68f, h * 0.42f), style = Stroke(w * 0.025f))
        // Golden dal curry fill
        drawOval(Brush.verticalGradient(listOf(Color(0xFFFFD458), CoastalTokens.SunnyYellow)), Offset(w * 0.16f, h * 0.40f), Size(w * 0.68f, h * 0.24f))
        // Fluffy white rice scoop
        drawCircle(Color.White, w * 0.15f, Offset(w * 0.36f, h * 0.43f))
        // Ceramic bowl
        val bowl = Path().apply {
            moveTo(w * 0.12f, h * 0.50f)
            lineTo(w * 0.88f, h * 0.50f)
            cubicTo(w * 0.88f, h * 0.82f, w * 0.68f, h * 0.86f, w * 0.50f, h * 0.86f)
            cubicTo(w * 0.32f, h * 0.86f, w * 0.12f, h * 0.82f, w * 0.12f, h * 0.50f)
            close()
        }
        drawPath(bowl, Brush.verticalGradient(listOf(Color.White, Color(0xFFDFF0FA))))
        // Sky blue rim stripe
        drawLine(CoastalTokens.SkyBlue, Offset(w * 0.13f, h * 0.53f), Offset(w * 0.87f, h * 0.53f), strokeWidth = h * 0.065f, cap = StrokeCap.Round)
        // Steam curls
        drawLine(CoastalTokens.LightBlue, Offset(w * 0.42f, h * 0.26f), Offset(w * 0.42f, h * 0.14f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
        drawLine(CoastalTokens.LightBlue, Offset(w * 0.56f, h * 0.24f), Offset(w * 0.56f, h * 0.10f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
    }
}

@Composable
fun FancySunToastSticker(modifier: Modifier = Modifier, size: Dp = 74.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Soft sunlit glow halo behind smiling sun
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFF3B0), Color.Transparent)),
            radius = w * 0.46f,
            center = Offset(w * 0.46f, h * 0.44f)
        )
        // Sun rays
        for (i in 0 until 8) {
            rotate(i * 45f, Offset(w * 0.44f, h * 0.42f)) {
                drawRoundRect(
                    Color(0xFFFFE57F),
                    Offset(w * 0.41f, h * 0.04f),
                    Size(w * 0.06f, h * 0.14f),
                    CornerRadius(w * 0.03f, w * 0.03f)
                )
            }
        }
        // Smiling sun body
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFE87C), CoastalTokens.SunnyYellow, Color(0xFFF39C00)), center = Offset(w * 0.36f, h * 0.32f)),
            radius = w * 0.28f,
            center = Offset(w * 0.44f, h * 0.42f)
        )
        // Cute eyes & smile
        drawCircle(CoastalTokens.OceanBlue, w * 0.03f, Offset(w * 0.36f, h * 0.39f))
        drawCircle(CoastalTokens.OceanBlue, w * 0.03f, Offset(w * 0.50f, h * 0.39f))
        drawArc(
            color = CoastalTokens.OceanBlue,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.37f, h * 0.42f),
            size = Size(w * 0.14f, h * 0.10f),
            style = Stroke(width = w * 0.032f, cap = StrokeCap.Round)
        )
        // Toast with sunny egg peeking on bottom-right
        drawRoundRect(Color(0xFFC98B45), Offset(w * 0.48f, h * 0.50f), Size(w * 0.42f, h * 0.38f), CornerRadius(w * 0.10f, w * 0.10f))
        drawRoundRect(Color(0xFFF8E1B4), Offset(w * 0.53f, h * 0.55f), Size(w * 0.32f, h * 0.28f), CornerRadius(w * 0.07f, w * 0.07f))
        drawCircle(Color.White, w * 0.12f, Offset(w * 0.69f, h * 0.69f))
        drawCircle(CoastalTokens.SunnyYellow, w * 0.065f, Offset(w * 0.70f, h * 0.68f))
    }
}

@Composable
fun FancyCoachBotIcon(modifier: Modifier = Modifier, size: Dp = 56.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Water-drop robot body
        val bot = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            cubicTo(w * 0.80f, h * 0.40f, w * 0.88f, h * 0.58f, w * 0.80f, h * 0.78f)
            cubicTo(w * 0.72f, h * 0.92f, w * 0.60f, h * 0.94f, w * 0.50f, h * 0.94f)
            cubicTo(w * 0.40f, h * 0.94f, w * 0.28f, h * 0.92f, w * 0.20f, h * 0.78f)
            cubicTo(w * 0.12f, h * 0.58f, w * 0.20f, h * 0.40f, w * 0.50f, h * 0.08f)
            close()
        }
        drawPath(bot, Brush.radialGradient(listOf(Color(0xFFD6F4FF), CoastalTokens.LightBlue, CoastalTokens.SkyBlue), center = Offset(w * 0.36f, h * 0.38f)))
        // Visor screen
        drawRoundRect(
            CoastalTokens.OceanBlue,
            Offset(w * 0.26f, h * 0.48f),
            Size(w * 0.48f, h * 0.26f),
            CornerRadius(w * 0.12f, w * 0.12f)
        )
        // Glowing happy eyes
        drawCircle(CoastalTokens.LightBlue, w * 0.055f, Offset(w * 0.40f, h * 0.60f))
        drawCircle(CoastalTokens.LightBlue, w * 0.055f, Offset(w * 0.60f, h * 0.60f))
        drawCircle(Color.White, w * 0.02f, Offset(w * 0.38f, h * 0.58f))
        drawCircle(Color.White, w * 0.02f, Offset(w * 0.58f, h * 0.58f))
        // Cute smile
        drawArc(
            color = CoastalTokens.SunnyYellow,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.44f, h * 0.62f),
            size = Size(w * 0.12f, h * 0.07f),
            style = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
        )
        // Tiny yellow floating star
        drawCircle(CoastalTokens.SunnyYellow, w * 0.07f, Offset(w * 0.80f, h * 0.24f))
        drawCircle(Color.White.copy(alpha = 0.85f), w * 0.025f, Offset(w * 0.78f, h * 0.22f))
    }
}

@Composable
fun FancyCreamJarIcon(modifier: Modifier = Modifier, size: Dp = 46.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Soft shadow
        drawOval(CoastalTokens.OceanBlue.copy(alpha = 0.10f), Offset(w * 0.18f, h * 0.82f), Size(w * 0.64f, h * 0.10f))
        // Jar base
        drawRoundRect(
            Brush.verticalGradient(listOf(Color(0xFFD9F3FF), CoastalTokens.LightBlue)),
            Offset(w * 0.18f, h * 0.42f),
            Size(w * 0.64f, h * 0.42f),
            CornerRadius(w * 0.14f, w * 0.14f)
        )
        // Label stripe
        drawRoundRect(Color.White.copy(alpha = 0.82f), Offset(w * 0.26f, h * 0.54f), Size(w * 0.48f, h * 0.18f), CornerRadius(w * 0.06f, w * 0.06f))
        // Glossy lid
        drawRoundRect(
            Brush.verticalGradient(listOf(Color.White, Color(0xFFEAF5FC))),
            Offset(w * 0.15f, h * 0.28f),
            Size(w * 0.70f, h * 0.16f),
            CornerRadius(w * 0.08f, w * 0.08f)
        )
        // Botanical leaf on right
        val leaf = Path().apply {
            moveTo(w * 0.70f, h * 0.78f)
            quadraticTo(w * 0.94f, h * 0.64f, w * 0.90f, h * 0.44f)
            quadraticTo(w * 0.70f, h * 0.48f, w * 0.70f, h * 0.78f)
            close()
        }
        drawPath(leaf, Brush.linearGradient(listOf(Color(0xFF4CA8C9), CoastalTokens.SkyBlue)))
        // Tiny golden sparkle
        drawCircle(CoastalTokens.SunnyYellow, w * 0.06f, Offset(w * 0.28f, h * 0.20f))
    }
}

@Composable
fun FancyTrendsBarsIcon(modifier: Modifier = Modifier, size: Dp = 46.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(CoastalTokens.LightBlue, Offset(w * 0.16f, h * 0.54f), Size(w * 0.18f, h * 0.30f), CornerRadius(w * 0.06f, w * 0.06f))
        drawRoundRect(CoastalTokens.SkyBlue, Offset(w * 0.41f, h * 0.38f), Size(w * 0.18f, h * 0.46f), CornerRadius(w * 0.06f, w * 0.06f))
        drawRoundRect(
            Brush.verticalGradient(listOf(CoastalTokens.SunnyGlow, CoastalTokens.SunnyYellow)),
            Offset(w * 0.66f, h * 0.22f),
            Size(w * 0.18f, h * 0.62f),
            CornerRadius(w * 0.06f, w * 0.06f)
        )
        // Rising arrow line
        drawLine(CoastalTokens.OceanBlue, Offset(w * 0.18f, h * 0.40f), Offset(w * 0.72f, h * 0.14f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
        drawCircle(CoastalTokens.SunnyYellow, w * 0.065f, Offset(w * 0.74f, h * 0.14f))
    }
}

@Composable
fun FancySearchSparkleIcon(modifier: Modifier = Modifier, size: Dp = 26.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(CoastalTokens.LightBlue.copy(alpha = 0.55f), w * 0.27f, Offset(w * 0.42f, h * 0.44f))
        drawCircle(CoastalTokens.SkyBlue, w * 0.27f, Offset(w * 0.42f, h * 0.44f), style = Stroke(width = w * 0.10f))
        drawLine(CoastalTokens.OceanBlue, Offset(w * 0.62f, h * 0.64f), Offset(w * 0.84f, h * 0.86f), strokeWidth = w * 0.11f, cap = StrokeCap.Round)
        // Gold sparkle on top-right
        drawCircle(CoastalTokens.SunnyYellow, w * 0.11f, Offset(w * 0.76f, h * 0.22f))
        drawCircle(Color.White, w * 0.04f, Offset(w * 0.73f, h * 0.19f))
    }
}

@Composable
fun FancyVoiceMicIcon(modifier: Modifier = Modifier, size: Dp = 26.dp) {
    Image(
        painter = painterResource(R.drawable.ic_3d_search_mic),
        contentDescription = "Voice search",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@Composable
fun FancyLensFrameIcon(modifier: Modifier = Modifier, size: Dp = 26.dp) {
    Image(
        painter = painterResource(R.drawable.ic_3d_search_lens),
        contentDescription = "Camera lens scanner",
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@Composable
fun FancyEnamelBadge(
    resId: Int,
    contentDescription: String,
    unlocked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    val greyFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    Image(
        painter = painterResource(resId),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        colorFilter = if (unlocked) null else greyFilter,
        modifier = modifier
            .size(size)
            .alpha(if (unlocked) 1f else 0.34f)
    )
}

/**
 * Google-style floating smart search pill with bespoke 3D glossy icons:
 * - Clean placeholder text on the left (no redundant plain grey magnifier!)
 * - 3 fancy interactive action icons on the right: AI Sparkle, Voice Mic, Camera Lens
 */
@Composable
fun FancyGoogleSmartSearchPill(
    placeholder: String = "Search Health Buddy…",
    onSearchClick: () -> Unit,
    onAiClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onLensClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(50.dp),
                ambientColor = CoastalTokens.OceanBlue.copy(alpha = 0.14f),
                spotColor = CoastalTokens.SkyBlue.copy(alpha = 0.18f)
            )
            .clip(RoundedCornerShape(50.dp))
            .background(Color.White)
            .border(1.dp, CoastalTokens.LightBlue.copy(alpha = 0.45f), RoundedCornerShape(50.dp))
            .clickable(role = Role.Button, onClick = onSearchClick)
            .padding(start = 18.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = placeholder,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = FitColors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onAiClick)
                    .semantics { contentDescription = "AI Sparkle search" },
                contentAlignment = Alignment.Center
            ) {
                FancySearchSparkleIcon(size = 24.dp)
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onVoiceClick)
                    .semantics { contentDescription = "Voice search" },
                contentAlignment = Alignment.Center
            ) {
                FancyVoiceMicIcon(size = 25.dp)
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onLensClick)
                    .semantics { contentDescription = "Scan meal or barcode" },
                contentAlignment = Alignment.Center
            ) {
                FancyLensFrameIcon(size = 24.dp)
            }
        }
    }
}
