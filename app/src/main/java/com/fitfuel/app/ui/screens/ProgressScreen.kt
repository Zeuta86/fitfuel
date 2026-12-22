package com.fitfuel.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.ExercisePR
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.ui.components.FitCard
import com.fitfuel.app.ui.components.MetricBarChart
import com.fitfuel.app.ui.components.SimpleLineChart
import com.fitfuel.app.ui.theme.FitColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ProgressScreen(repository: FitFuelRepository) {
    val weights by repository.weights.collectAsState()
    val weeklyCalories by repository.weeklyCalories.collectAsState()
    val weeklySteps by repository.weeklySteps.collectAsState()
    val goals by repository.goals.collectAsState()
    val uiPrefs by repository.uiPrefs.collectAsState()
    val sessions by repository.sessions.collectAsState()

    var showWeightDialog by remember { mutableStateOf(false) }
    var selectedPrExercise by remember { mutableStateOf<String?>(null) }

    val personalRecords = remember(sessions) { repository.computePersonalRecords() }
    val latestWeight = weights.lastOrNull()
    val weightDelta = remember(weights) {
        if (weights.size >= 2) weights.last().weightKg - weights.first().weightKg else null
    }
    val calorieBarData = remember(weeklyCalories) {
        weeklyCalories.map { summary ->
            val d = LocalDate.parse(summary.date, DateTimeFormatter.ISO_LOCAL_DATE)
            val label = d.format(DateTimeFormatter.ofPattern("EEE", Locale.US)).take(2)
            label to summary.calories
        }
    }
    val stepBarData = remember(weeklySteps) {
        weeklySteps.map { entry ->
            val d = LocalDate.parse(entry.date, DateTimeFormatter.ISO_LOCAL_DATE)
            val label = d.format(DateTimeFormatter.ofPattern("EEE", Locale.US)).take(2)
            label to entry.steps
        }
    }
    val weightChartPoints = remember(weights) {
        weights.map { entry ->
            val d = LocalDate.parse(entry.date, DateTimeFormatter.ISO_LOCAL_DATE)
            d.format(DateTimeFormatter.ofPattern("M/d", Locale.US)) to entry.weightKg
        }
    }
    val totalWeeklySteps = remember(weeklySteps) { weeklySteps.sumOf { it.steps } }
    val totalWeeklyDistKm = remember(totalWeeklySteps) { repository.estimateDistanceKm(totalWeeklySteps) }
    val selectedExerciseChartPoints = remember(selectedPrExercise, sessions) {
        selectedPrExercise?.let { exName ->
            repository.getExerciseHistory(exName).map { h ->
                val d = LocalDate.parse(h.date, DateTimeFormatter.ISO_LOCAL_DATE)
                d.format(DateTimeFormatter.ofPattern("M/d", Locale.US)) to h.topWeightKg
            }
        }.orEmpty()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Progress",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FitColors.textPrimary
            )
            Text(
                text = "Weight, steps, calories & PRs",
                fontSize = 13.sp,
                color = FitColors.textSecondary
            )
        }

        // Body Weight Card
        item {
            FitCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Scale, contentDescription = null, tint = FitColors.protein, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Body Weight (kg)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FitColors.textPrimary)
                                val subtitle = when {
                                    latestWeight == null -> "Log your first weigh-in"
                                    weightDelta == null -> "${FitFuelRepository.formatWeight(latestWeight.weightKg)} kg"
                                    else -> {
                                        val sign = if (weightDelta >= 0f) "+" else ""
                                        "${FitFuelRepository.formatWeight(latestWeight.weightKg)} kg  (${sign}${String.format(Locale.US, "%.1f", weightDelta)} kg total)"
                                    }
                                }
                                Text(subtitle, fontSize = 12.sp, color = FitColors.protein)
                            }
                        }
                        Button(
                            onClick = { showWeightDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = FitColors.primaryDim, contentColor = FitColors.primary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Log", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    SimpleLineChart(
                        points = weightChartPoints,
                        lineColor = FitColors.protein,
                        unitSuffix = ""
                    )

                    if (weights.isNotEmpty()) {
                        HorizontalDivider(color = FitColors.border)
                        weights.takeLast(4).reversed().forEach { entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(entry.date, color = FitColors.textSecondary, fontSize = 12.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "${FitFuelRepository.formatWeight(entry.weightKg)} kg",
                                        color = FitColors.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                    IconButton(
                                        onClick = { repository.deleteWeightEntry(entry.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = FitColors.textMuted, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7-Day Steps Chart Card
        item {
            FitCard(borderColor = FitColors.steps.copy(alpha = 0.28f)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.DirectionsWalk, contentDescription = null, tint = FitColors.steps, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("7-Day Steps", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FitColors.textPrimary)
                            Text(
                                "Goal: ${uiPrefs.stepGoal} · Total: $totalWeeklySteps (${String.format(Locale.US, "%.1f", totalWeeklyDistKm)} km)",
                                fontSize = 12.sp,
                                color = FitColors.textSecondary
                            )
                        }
                    }
                    MetricBarChart(
                        bars = stepBarData,
                        goalValue = uiPrefs.stepGoal,
                        barColor = FitColors.steps,
                        overGoalColor = FitColors.primary
                    )
                }
            }
        }

        // 7-Day Calorie Chart
        item {
            FitCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = FitColors.carbs, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("7-Day Calorie Intake", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FitColors.textPrimary)
                            val avg = if (weeklyCalories.any { it.calories > 0 }) {
                                weeklyCalories.filter { it.calories > 0 }.map { it.calories }.average().toInt()
                            } else 0
                            Text("Daily goal: ${goals.calories} kcal · Avg: $avg kcal", fontSize = 12.sp, color = FitColors.textSecondary)
                        }
                    }
                    MetricBarChart(
                        bars = calorieBarData,
                        goalValue = goals.calories,
                        barColor = FitColors.primary,
                        overGoalColor = FitColors.danger
                    )
                }
            }
        }

        // Selected Exercise Progression Chart
        selectedPrExercise?.let { exName ->
            if (selectedExerciseChartPoints.isNotEmpty()) {
                item(key = "selected_pr_chart") {
                    FitCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = FitColors.primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("$exName (Top kg)", fontWeight = FontWeight.Bold, color = FitColors.textPrimary, fontSize = 14.sp)
                                }
                                TextButton(onClick = { selectedPrExercise = null }) {
                                    Text("Hide", color = FitColors.textSecondary, fontSize = 12.sp)
                                }
                            }
                            SimpleLineChart(
                                points = selectedExerciseChartPoints,
                                lineColor = FitColors.primary,
                                unitSuffix = ""
                            )
                        }
                    }
                }
            }
        }

        // Personal Records Header
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = FitColors.carbs, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Personal Records", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FitColors.textPrimary)
            }
        }

        if (personalRecords.isEmpty()) {
            item {
                FitCard {
                    Text(
                        "Finish your first workout to automatically track personal records and estimated 1RM!",
                        color = FitColors.textSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(personalRecords, key = { it.exerciseName }) { pr ->
                PersonalRecordRow(
                    pr = pr,
                    selected = selectedPrExercise == pr.exerciseName,
                    onClick = { selectedPrExercise = pr.exerciseName }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showWeightDialog) {
        LogWeightDialog(
            initial = latestWeight?.weightKg?.let { FitFuelRepository.formatWeight(it) }.orEmpty(),
            onDismiss = { showWeightDialog = false },
            onSave = { kg ->
                repository.logWeight(kg)
                showWeightDialog = false
            }
        )
    }
}

@Composable
private fun PersonalRecordRow(
    pr: ExercisePR,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) FitColors.primaryDim else FitColors.surface)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(pr.exerciseName, color = FitColors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text("Best on ${pr.bestDate} · tap to chart", color = FitColors.textSecondary, fontSize = 11.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "${FitFuelRepository.formatWeight(pr.maxWeightKg)} kg × ${pr.maxWeightReps}",
                color = FitColors.primary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                "Est. 1RM: ${String.format(Locale.US, "%.1f", pr.estimatedOneRmKg)} kg",
                color = FitColors.textSecondary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun LogWeightDialog(
    initial: String,
    onDismiss: () -> Unit,
    onSave: (Float) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    val parsed = text.toFloatOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("Log Body Weight", color = FitColors.textPrimary, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("Weight (kg)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { if (parsed != null && parsed > 0f) onSave(parsed) },
                enabled = parsed != null && parsed > 0f,
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = FitColors.textSecondary) }
        }
    )
}
