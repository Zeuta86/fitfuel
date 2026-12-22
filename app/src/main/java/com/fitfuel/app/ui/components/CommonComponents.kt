package com.fitfuel.app.ui.components

import android.graphics.Paint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.RestTimerState
import com.fitfuel.app.ui.theme.AccentLime
import com.fitfuel.app.ui.theme.BorderDark
import com.fitfuel.app.ui.theme.DangerRed
import com.fitfuel.app.ui.theme.SurfaceDark
import com.fitfuel.app.ui.theme.SurfaceElevated
import com.fitfuel.app.ui.theme.TextPrimary
import com.fitfuel.app.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun FitCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = SurfaceDark,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(backgroundColor)
            .border(1.dp, BorderDark, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
fun CalorieRing(
    consumed: Int,
    goal: Int,
    modifier: Modifier = Modifier,
    size: Dp = 148.dp
) {
    val safeGoal = max(goal, 1)
    val rawProgress = consumed.toFloat() / safeGoal.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500),
        label = "calorie_progress"
    )
    val isOver = consumed > goal
    val ringColor = if (isOver) DangerRed else AccentLime
    val remaining = goal - consumed

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeWidth = 14.dp.toPx()
            drawArc(
                color = SurfaceElevated,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isOver) "+${consumed - goal}" else "$remaining",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = if (isOver) DangerRed else TextPrimary
            )
            Text(
                text = if (isOver) "kcal over" else "kcal left",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    currentG: Float,
    goalG: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val safeGoal = max(goalG, 1)
    val progress = (currentG / safeGoal.toFloat()).coerceIn(0f, 1f)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextSecondary)
            Text(
                text = "${currentG.roundToInt()} / ${goalG}g",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = SurfaceElevated
        )
    }
}

@Composable
fun RestTimerBar(
    state: RestTimerState,
    onTogglePause: () -> Unit,
    onAddSeconds: (Int) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mins = state.remainingSeconds / 60
    val secs = state.remainingSeconds % 60
    val timeText = String.format(Locale.US, "%d:%02d", mins, secs)
    val progress = if (state.totalSeconds > 0) {
        (state.remainingSeconds.toFloat() / state.totalSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val done = state.remainingSeconds == 0

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceElevated)
            .border(1.dp, if (done) AccentLime else BorderDark)
    ) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp),
            color = if (done) AccentLime else MaterialTheme.colorScheme.secondary,
            trackColor = SurfaceDark
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = "Rest timer",
                tint = AccentLime,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (done) "Rest Done!" else timeText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (done) AccentLime else TextPrimary
            )
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = { onAddSeconds(15) }) {
                Text("+15s", color = AccentLime, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            IconButton(onClick = onTogglePause, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Pause or resume",
                    tint = TextPrimary
                )
            }
            IconButton(onClick = onReset, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Reset timer",
                    tint = TextSecondary
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss timer",
                    tint = TextSecondary
                )
            }
        }
    }
}

@Composable
fun SimpleLineChart(
    points: List<Pair<String, Float>>,
    lineColor: Color,
    unitSuffix: String,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No data yet", color = TextSecondary, fontSize = 13.sp)
        }
        return
    }

    val values = points.map { it.second }
    val rawMin = values.minOrNull() ?: 0f
    val rawMax = values.maxOrNull() ?: 1f
    val span = if (rawMax - rawMin < 1f) 2f else (rawMax - rawMin)
    val minY = rawMin - span * 0.15f
    val maxY = rawMax + span * 0.15f
    val labelPaintColor = TextSecondary.toArgb()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(170.dp)
            .padding(top = 8.dp, bottom = 4.dp)
    ) {
        val leftPad = 48.dp.toPx()
        val rightPad = 14.dp.toPx()
        val topPad = 12.dp.toPx()
        val bottomPad = 24.dp.toPx()
        val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
        val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

        val paint = Paint().apply {
            isAntiAlias = true
            color = labelPaintColor
            textSize = 10.sp.toPx()
            textAlign = Paint.Align.RIGHT
        }

        // Horizontal gridlines & Y labels
        val steps = 3
        for (i in 0..steps) {
            val frac = i.toFloat() / steps
            val y = topPad + chartH * (1f - frac)
            val valAtLine = minY + (maxY - minY) * frac
            drawLine(
                color = BorderDark,
                start = Offset(leftPad, y),
                end = Offset(size.width - rightPad, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            )
            drawContext.canvas.nativeCanvas.drawText(
                String.format(Locale.US, "%.1f", valAtLine) + unitSuffix,
                leftPad - 6.dp.toPx(),
                y + 3.dp.toPx(),
                paint
            )
        }

        val coords = points.mapIndexed { idx, (_, value) ->
            val x = if (points.size == 1) leftPad + chartW / 2f
            else leftPad + (idx.toFloat() / (points.size - 1)) * chartW
            val norm = ((value - minY) / (maxY - minY).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
            val y = topPad + chartH * (1f - norm)
            Offset(x, y)
        }

        if (coords.size > 1) {
            val path = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) {
                    lineTo(coords[i].x, coords[i].y)
                }
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        coords.forEach { offset ->
            drawCircle(color = SurfaceDark, radius = 5.5.dp.toPx(), center = offset)
            drawCircle(color = lineColor, radius = 3.8.dp.toPx(), center = offset)
        }

        // First & last X labels
        val xPaint = Paint().apply {
            isAntiAlias = true
            color = labelPaintColor
            textSize = 10.sp.toPx()
            textAlign = Paint.Align.CENTER
        }
        drawContext.canvas.nativeCanvas.drawText(
            points.first().first,
            coords.first().x,
            size.height - 4.dp.toPx(),
            xPaint
        )
        if (points.size > 1) {
            drawContext.canvas.nativeCanvas.drawText(
                points.last().first,
                coords.last().x,
                size.height - 4.dp.toPx(),
                xPaint
            )
        }
    }
}

@Composable
fun CalorieBarChart(
    bars: List<Pair<String, Int>>,
    goalCalories: Int,
    modifier: Modifier = Modifier
) {
    if (bars.isEmpty()) return
    val maxVal = max(bars.maxOf { it.second }, goalCalories).coerceAtLeast(500) * 1.1f
    val labelPaintColor = TextSecondary.toArgb()
    val goalColor = AccentLime

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(165.dp)
    ) {
        val topPad = 14.dp.toPx()
        val bottomPad = 24.dp.toPx()
        val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
        val slotW = size.width / bars.size.toFloat()
        val barW = slotW * 0.56f

        // Goal dashed line
        val goalY = topPad + chartH * (1f - (goalCalories / maxVal).coerceIn(0f, 1f))
        drawLine(
            color = goalColor.copy(alpha = 0.65f),
            start = Offset(0f, goalY),
            end = Offset(size.width, goalY),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )

        val xPaint = Paint().apply {
            isAntiAlias = true
            color = labelPaintColor
            textSize = 10.sp.toPx()
            textAlign = Paint.Align.CENTER
        }
        val valPaint = Paint().apply {
            isAntiAlias = true
            color = TextPrimary.toArgb()
            textSize = 9.5.sp.toPx()
            textAlign = Paint.Align.CENTER
        }

        bars.forEachIndexed { idx, (label, kcal) ->
            val centerX = slotW * idx + slotW / 2f
            val h = (kcal / maxVal).coerceIn(0f, 1f) * chartH
            val barColor = when {
                kcal == 0 -> SurfaceElevated
                kcal > goalCalories -> DangerRed
                else -> AccentLime
            }
            val barHeight = if (kcal == 0) 4.dp.toPx() else h.coerceAtLeast(4.dp.toPx())
            drawRoundRect(
                color = barColor,
                topLeft = Offset(centerX - barW / 2f, topPad + chartH - barHeight),
                size = Size(barW, barHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            if (kcal > 0) {
                drawContext.canvas.nativeCanvas.drawText(
                    "$kcal",
                    centerX,
                    topPad + chartH - barHeight - 4.dp.toPx(),
                    valPaint
                )
            }
            drawContext.canvas.nativeCanvas.drawText(
                label,
                centerX,
                size.height - 4.dp.toPx(),
                xPaint
            )
        }
    }
}
