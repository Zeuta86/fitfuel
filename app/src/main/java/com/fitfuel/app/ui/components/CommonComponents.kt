package com.fitfuel.app.ui.components

import android.graphics.Paint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.RestTimerState
import com.fitfuel.app.data.UiPreferences
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import com.fitfuel.app.ui.theme.FitFuelThemePreset
import com.fitfuel.app.ui.theme.paletteFor
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun FitCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = FitColors.surface,
    borderColor: Color = FitColors.border,
    cornerRadius: Dp = 26.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    val softElev = if (FitColors.isLight) 6.dp else 2.dp
    val shadowTint = if (FitColors.isLight) Color(0x1628211A) else Color(0x33000000)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = softElev,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = shadowTint,
                spotColor = shadowTint
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
            .border(0.75.dp, borderColor.copy(alpha = 0.55f), RoundedCornerShape(cornerRadius))
            .padding(contentPadding)
    ) {
        content()
    }
}

@Composable
fun GradientHeroCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val brush = Brush.linearGradient(
        colors = listOf(FitColors.heroGlowStart, FitColors.heroGlowEnd)
    )
    val softElev = if (FitColors.isLight) 10.dp else 4.dp
    val shadowTint = if (FitColors.isLight) Color(0x203E704D) else Color(0x40000000)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = softElev,
                shape = RoundedCornerShape(30.dp),
                ambientColor = shadowTint,
                spotColor = shadowTint
            )
            .clip(RoundedCornerShape(30.dp))
            .background(brush)
            .border(0.75.dp, FitColors.border.copy(alpha = 0.45f), RoundedCornerShape(30.dp))
            .padding(20.dp)
    ) {
        content()
    }
}

@Composable
fun StatPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50.dp))
            .background(accent.copy(alpha = 0.13f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = FitColors.textPrimary
        )
    }
}

@Composable
fun CalorieRing(
    consumed: Int,
    goal: Int,
    modifier: Modifier = Modifier,
    size: Dp = 142.dp
) {
    val safeGoal = max(goal, 1)
    val rawProgress = consumed.toFloat() / safeGoal.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650),
        label = "calorie_progress"
    )
    val isOver = consumed > goal
    val ringColor = if (isOver) FitColors.danger else FitColors.primary
    val trackColor = FitColors.border.copy(alpha = 0.55f)
    val remaining = goal - consumed

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeWidth = 11.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor.copy(alpha = 0.16f),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokeWidth + 6.dp.toPx(), cap = StrokeCap.Round)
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
                fontFamily = FitFonts.display,
                fontSize = 30.sp,
                color = if (isOver) FitColors.danger else FitColors.textPrimary
            )
            Text(
                text = if (isOver) "kcal over" else "kcal left",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = FitColors.textSecondary
            )
        }
    }
}

@Composable
fun StepRing(
    steps: Int,
    goal: Int,
    modifier: Modifier = Modifier,
    size: Dp = 66.dp
) {
    val safeGoal = max(goal, 1)
    val progress by animateFloatAsState(
        targetValue = (steps.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550),
        label = "step_progress"
    )
    val ringColor = if (steps >= goal) FitColors.primary else FitColors.steps
    val trackColor = FitColors.border.copy(alpha = 0.55f)

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeWidth = 7.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Icon(
            imageVector = Icons.Rounded.DirectionsWalk,
            contentDescription = "Steps",
            tint = ringColor,
            modifier = Modifier.size(22.dp)
        )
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
    val animatedProgress by animateFloatAsState(
        targetValue = (currentG / safeGoal.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 480),
        label = "macro_$label"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = FitColors.textSecondary)
            Text(
                text = "${currentG.roundToInt()}/${goalG}g",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = FitColors.textPrimary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50.dp)),
            color = color,
            trackColor = FitColors.border.copy(alpha = 0.55f)
        )
    }
}

@Composable
fun MacroSplitBar(
    proteinG: Float,
    carbsG: Float,
    fatG: Float,
    modifier: Modifier = Modifier
) {
    val pCal = proteinG * 4f
    val cCal = carbsG * 4f
    val fCal = fatG * 9f
    val total = (pCal + cCal + fCal).coerceAtLeast(1f)
    val hasData = (pCal + cCal + fCal) > 0f
    val pFrac = if (hasData) (pCal / total).coerceAtLeast(0.04f) else 0.33f
    val cFrac = if (hasData) (cCal / total).coerceAtLeast(0.04f) else 0.34f
    val fFrac = if (hasData) (fCal / total).coerceAtLeast(0.04f) else 0.33f

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(FitColors.border.copy(alpha = 0.5f)),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(pFrac)
                    .height(9.dp)
                    .background(if (hasData) FitColors.protein else FitColors.border)
            )
            Box(
                modifier = Modifier
                    .weight(cFrac)
                    .height(9.dp)
                    .background(if (hasData) FitColors.carbs else FitColors.border)
            )
            Box(
                modifier = Modifier
                    .weight(fFrac)
                    .height(9.dp)
                    .background(if (hasData) FitColors.fat else FitColors.border)
            )
        }
        val pPct = if (hasData) ((pCal / total) * 100f).roundToInt() else 0
        val cPct = if (hasData) ((cCal / total) * 100f).roundToInt() else 0
        val fPct = if (hasData) ((fCal / total) * 100f).roundToInt() else 0
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("P $pPct%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = FitColors.protein)
            Text("C $cPct%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = FitColors.carbs)
            Text("F $fPct%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = FitColors.fat)
        }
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
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(FitColors.surface)
            .border(1.dp, if (done) FitColors.primary else FitColors.border, RoundedCornerShape(18.dp))
    ) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp),
            color = if (done) FitColors.primary else FitColors.steps,
            trackColor = FitColors.surfaceElevated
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
                tint = FitColors.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (done) "Rest Done!" else timeText,
                fontFamily = FitFonts.display,
                fontSize = 18.sp,
                color = if (done) FitColors.primary else FitColors.textPrimary
            )
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = { onAddSeconds(15) }) {
                Text("+15s", color = FitColors.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = onTogglePause, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Pause or resume",
                    tint = FitColors.textPrimary
                )
            }
            IconButton(onClick = onReset, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Reset timer",
                    tint = FitColors.textSecondary
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss timer",
                    tint = FitColors.textSecondary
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
                .height(130.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Log entries to see your trend curve", color = FitColors.textMuted, fontSize = 12.sp)
        }
        return
    }

    val stats = remember(points) {
        val values = points.map { it.second }
        val rawMin = values.minOrNull() ?: 0f
        val rawMax = values.maxOrNull() ?: 1f
        val span = if (rawMax - rawMin < 1f) 2f else (rawMax - rawMin)
        (rawMin - span * 0.18f) to (rawMax + span * 0.18f)
    }
    val minY = stats.first
    val maxY = stats.second
    val labelPaintColor = FitColors.textSecondary.toArgb()
    val gridColor = FitColors.border
    val dotBg = FitColors.surface
    val density = LocalDensity.current

    val yPaint = remember(labelPaintColor, density) {
        Paint().apply {
            isAntiAlias = true
            color = labelPaintColor
            textSize = with(density) { 10.sp.toPx() }
            textAlign = Paint.Align.RIGHT
        }
    }
    val xPaint = remember(labelPaintColor, density) {
        Paint().apply {
            isAntiAlias = true
            color = labelPaintColor
            textSize = with(density) { 10.sp.toPx() }
            textAlign = Paint.Align.CENTER
        }
    }
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f) }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(168.dp)
            .padding(top = 8.dp, bottom = 4.dp)
    ) {
        val leftPad = 48.dp.toPx()
        val rightPad = 14.dp.toPx()
        val topPad = 12.dp.toPx()
        val bottomPad = 24.dp.toPx()
        val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
        val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

        val steps = 3
        for (i in 0..steps) {
            val frac = i.toFloat() / steps
            val y = topPad + chartH * (1f - frac)
            val valAtLine = minY + (maxY - minY) * frac
            drawLine(
                color = gridColor.copy(alpha = 0.7f),
                start = Offset(leftPad, y),
                end = Offset(size.width - rightPad, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashEffect
            )
            drawContext.canvas.nativeCanvas.drawText(
                String.format(Locale.US, "%.1f", valAtLine) + unitSuffix,
                leftPad - 6.dp.toPx(),
                y + 3.dp.toPx(),
                yPaint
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
            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) {
                    val prev = coords[i - 1]
                    val curr = coords[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, topPad + chartH)
                lineTo(coords.first().x, topPad + chartH)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.25f), Color.Transparent),
                    startY = topPad,
                    endY = topPad + chartH
                )
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        coords.forEach { offset ->
            drawCircle(color = dotBg, radius = 5.5.dp.toPx(), center = offset)
            drawCircle(color = lineColor, radius = 3.8.dp.toPx(), center = offset)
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
fun MetricBarChart(
    bars: List<Pair<String, Int>>,
    goalValue: Int,
    barColor: Color,
    overGoalColor: Color = barColor,
    modifier: Modifier = Modifier
) {
    if (bars.isEmpty()) return
    val maxVal = remember(bars, goalValue) {
        max(bars.maxOf { it.second }, goalValue).coerceAtLeast(100) * 1.15f
    }
    val labelPaintColor = FitColors.textSecondary.toArgb()
    val valuePaintColor = FitColors.textPrimary.toArgb()
    val emptyBarColor = FitColors.border.copy(alpha = 0.55f)
    val density = LocalDensity.current

    val xPaint = remember(labelPaintColor, density) {
        Paint().apply {
            isAntiAlias = true
            color = labelPaintColor
            textSize = with(density) { 10.sp.toPx() }
            textAlign = Paint.Align.CENTER
        }
    }
    val valPaint = remember(valuePaintColor, density) {
        Paint().apply {
            isAntiAlias = true
            color = valuePaintColor
            textSize = with(density) { 9.sp.toPx() }
            textAlign = Paint.Align.CENTER
        }
    }
    val goalDash = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f) }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(165.dp)
    ) {
        val topPad = 16.dp.toPx()
        val bottomPad = 24.dp.toPx()
        val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
        val slotW = size.width / bars.size.toFloat()
        val barW = slotW * 0.46f

        val goalY = topPad + chartH * (1f - (goalValue / maxVal).coerceIn(0f, 1f))
        drawLine(
            color = barColor.copy(alpha = 0.6f),
            start = Offset(0f, goalY),
            end = Offset(size.width, goalY),
            strokeWidth = 1.4.dp.toPx(),
            pathEffect = goalDash
        )

        bars.forEachIndexed { idx, (label, value) ->
            val centerX = slotW * idx + slotW / 2f
            val h = (value / maxVal).coerceIn(0f, 1f) * chartH
            val fill = when {
                value == 0 -> emptyBarColor
                value > goalValue -> overGoalColor
                else -> barColor
            }
            val barHeight = if (value == 0) 6.dp.toPx() else h.coerceAtLeast(6.dp.toPx())
            drawRoundRect(
                color = fill,
                topLeft = Offset(centerX - barW / 2f, topPad + chartH - barHeight),
                size = Size(barW, barHeight),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
            if (value > 0) {
                val display = if (value >= 10000) String.format(Locale.US, "%.1fk", value / 1000f) else "$value"
                drawContext.canvas.nativeCanvas.drawText(
                    display,
                    centerX,
                    topPad + chartH - barHeight - 5.dp.toPx(),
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

@Composable
fun ThemeCustomizeDialog(
    current: UiPreferences,
    onDismiss: () -> Unit,
    onSave: (themePresetName: String, stepGoal: Int, displayName: String) -> Unit
) {
    var selectedPreset by remember { mutableStateOf(FitFuelThemePreset.fromName(current.themePresetName)) }
    var stepGoalText by remember { mutableStateOf(current.stepGoal.toString()) }
    var nameText by remember { mutableStateOf(current.displayName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = {
            Text(
                "Aesthetic & Vibe",
                fontFamily = FitFonts.display,
                fontSize = 24.sp,
                color = FitColors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Pick your palette",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FitColors.textSecondary
                )
                FitFuelThemePreset.entries.forEach { preset ->
                    val pal = paletteFor(preset)
                    val isSelected = selectedPreset == preset
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) pal.primaryDim else FitColors.surfaceElevated)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) pal.primary else FitColors.border,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { selectedPreset = preset }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy((-4).dp)) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(pal.bg)
                                    .border(1.dp, pal.border, CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(pal.primary)
                            )
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(pal.fat)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(preset.label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FitColors.textPrimary)
                            Text(preset.tagline, fontSize = 10.sp, color = FitColors.textSecondary)
                        }
                        if (isSelected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = pal.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it.take(24) },
                    label = { Text("Your name (for greeting)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stepGoalText,
                    onValueChange = { stepGoalText = it.filter(Char::isDigit) },
                    label = { Text("Daily step goal") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        selectedPreset.name,
                        stepGoalText.toIntOrNull() ?: current.stepGoal,
                        nameText
                    )
                },
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FitColors.primary,
                    contentColor = FitColors.onPrimary
                )
            ) {
                Text("Apply", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = FitColors.textSecondary) }
        }
    )
}
