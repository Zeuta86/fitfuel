package com.fitfuel.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LunchDining
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.DailyGoals
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.FoodItem
import com.fitfuel.app.data.MealEntry
import com.fitfuel.app.data.MealType
import com.fitfuel.app.ui.components.CalorieRing
import com.fitfuel.app.ui.components.FitCard
import com.fitfuel.app.ui.components.GradientHeroCard
import com.fitfuel.app.ui.components.MacroProgressBar
import com.fitfuel.app.ui.components.StatPill
import com.fitfuel.app.ui.components.StepRing
import com.fitfuel.app.ui.components.ThemeCustomizeDialog
import com.fitfuel.app.ui.theme.FitColors
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun NutritionScreen(
    repository: FitFuelRepository,
    onRequestStepPermission: () -> Unit,
    onOpenFitApp: () -> Unit
) {
    val selectedDate by repository.selectedDate.collectAsState()
    val goals by repository.goals.collectAsState()
    val uiPrefs by repository.uiPrefs.collectAsState()
    val entries by repository.mealEntries.collectAsState()
    val foods by repository.foods.collectAsState()
    val todaySteps by repository.todaySteps.collectAsState()
    val hasStepSensor by repository.hasStepSensor.collectAsState()
    val stepPermissionGranted by repository.stepPermissionGranted.collectAsState()
    val streakDays by repository.streakDays.collectAsState()
    val sessions by repository.sessions.collectAsState()

    var showGoalsDialog by remember { mutableStateOf(false) }
    var showCustomizeDialog by remember { mutableStateOf(false) }
    var showStepEditDialog by remember { mutableStateOf(false) }
    var activeMealPicker by remember { mutableStateOf<MealType?>(null) }

    val totals = remember(entries) {
        var kcal = 0
        var p = 0.0
        var c = 0.0
        var f = 0.0
        entries.forEach {
            kcal += it.calories
            p += it.proteinG
            c += it.carbsG
            f += it.fatG
        }
        listOf(kcal, p, c, f)
    }
    val totalCalories = totals[0] as Int
    val totalProtein = (totals[1] as Double).toFloat()
    val totalCarbs = (totals[2] as Double).toFloat()
    val totalFat = (totals[3] as Double).toFloat()
    val mealItemsByType = remember(entries) { entries.groupBy { it.mealType } }
    val stepBurnKcal = remember(todaySteps) { repository.estimateStepCalories(todaySteps) }
    val stepDistKm = remember(todaySteps) { repository.estimateDistanceKm(todaySteps) }
    val weeklyWorkouts = remember(sessions) { repository.workoutsThisWeekCount() }

    val greeting = remember(uiPrefs.displayName) {
        val hour = LocalTime.now().hour
        val base = when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
        if (uiPrefs.displayName.isBlank()) base else "$base, ${uiPrefs.displayName}"
    }

    val isToday = selectedDate == repository.todayString()
    val displayDate = remember(selectedDate) {
        val parsed = LocalDate.parse(selectedDate, DateTimeFormatter.ISO_LOCAL_DATE)
        val today = LocalDate.now()
        when (parsed) {
            today -> "Today · ${parsed.format(DateTimeFormatter.ofPattern("MMM d", Locale.US))}"
            today.minusDays(1) -> "Yesterday · ${parsed.format(DateTimeFormatter.ofPattern("MMM d", Locale.US))}"
            else -> parsed.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Lively Greeting Header + Theme & Goal Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = FitColors.primary
                    )
                    Text(
                        text = "FitFuel",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FitColors.textPrimary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = { showCustomizeDialog = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(FitColors.primaryDim)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Customize theme & vibe",
                            tint = FitColors.primary
                        )
                    }
                    IconButton(
                        onClick = { showGoalsDialog = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(FitColors.surface)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Edit daily goals",
                            tint = FitColors.textSecondary
                        )
                    }
                }
            }
        }

        // Date Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(FitColors.surface)
                    .border(1.dp, FitColors.border, RoundedCornerShape(16.dp))
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { repository.shiftSelectedDate(-1) }) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous day", tint = FitColors.textPrimary)
                }
                Text(
                    text = displayDate,
                    color = FitColors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    modifier = Modifier.clickable { repository.selectToday() }
                )
                IconButton(
                    onClick = { repository.shiftSelectedDate(1) },
                    enabled = !isToday
                ) {
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = "Next day",
                        tint = if (isToday) FitColors.textMuted else FitColors.textPrimary
                    )
                }
            }
        }

        // Vibrant Gradient Hero Calorie & Macros Card
        item {
            GradientHeroCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalorieRing(consumed = totalCalories, goal = goals.calories, size = 140.dp)
                        Spacer(modifier = Modifier.width(18.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Eaten", fontSize = 11.sp, color = FitColors.textSecondary)
                                    Text(
                                        "$totalCalories kcal",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = FitColors.textPrimary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Goal", fontSize = 11.sp, color = FitColors.textSecondary)
                                    Text(
                                        "${goals.calories} kcal",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = FitColors.primary
                                    )
                                }
                            }
                            MacroProgressBar("Protein", totalProtein, goals.proteinG, FitColors.protein)
                            MacroProgressBar("Carbs", totalCarbs, goals.carbsG, FitColors.carbs)
                            MacroProgressBar("Fat", totalFat, goals.fatG, FitColors.fat)
                        }
                    }

                    // Lively Status Pills Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatPill(
                            icon = Icons.Rounded.LocalFireDepartment,
                            label = "$streakDays day streak",
                            accent = FitColors.carbs
                        )
                        StatPill(
                            icon = Icons.Rounded.FitnessCenter,
                            label = "$weeklyWorkouts / wk",
                            accent = FitColors.protein
                        )
                        if (stepBurnKcal > 0) {
                            StatPill(
                                icon = Icons.Rounded.LocalFireDepartment,
                                label = "-$stepBurnKcal walk",
                                accent = FitColors.steps
                            )
                        }
                    }
                }
            }
        }

        // Live Inbuilt Step Counter Card
        item {
            StepCounterCard(
                steps = todaySteps,
                goal = uiPrefs.stepGoal,
                distanceKm = stepDistKm,
                burnKcal = stepBurnKcal,
                hasSensor = hasStepSensor,
                permissionGranted = stepPermissionGranted,
                onRequestPermission = onRequestStepPermission,
                onAddSteps = { repository.addManualSteps(it) },
                onEditClick = { showStepEditDialog = true },
                onOpenFitApp = onOpenFitApp
            )
        }

        // Meal Sections
        items(
            items = MealType.entries,
            key = { it.name },
            contentType = { "meal_section" }
        ) { mealType ->
            val mealItems = mealItemsByType[mealType].orEmpty()
            val mealKcal = mealItems.sumOf { it.calories }
            MealSectionCard(
                mealType = mealType,
                totalCalories = mealKcal,
                entries = mealItems,
                onAddClick = { activeMealPicker = mealType },
                onDeleteEntry = { repository.deleteMealEntry(it) }
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showGoalsDialog) {
        EditGoalsDialog(
            current = goals,
            onDismiss = { showGoalsDialog = false },
            onSave = {
                repository.saveGoals(it)
                showGoalsDialog = false
            }
        )
    }

    if (showCustomizeDialog) {
        ThemeCustomizeDialog(
            current = uiPrefs,
            onDismiss = { showCustomizeDialog = false },
            onSave = { presetName, stepGoal, name ->
                repository.saveUiPrefs(
                    themePresetName = presetName,
                    stepGoal = stepGoal,
                    displayName = name
                )
                showCustomizeDialog = false
            }
        )
    }

    if (showStepEditDialog) {
        EditStepsDialog(
            currentSteps = todaySteps,
            onDismiss = { showStepEditDialog = false },
            onSave = {
                repository.setStepsForToday(it)
                showStepEditDialog = false
            }
        )
    }

    activeMealPicker?.let { mealType ->
        AddFoodDialog(
            mealType = mealType,
            foods = foods,
            onDismiss = { activeMealPicker = null },
            onLogFood = { food, grams ->
                repository.logFood(food, mealType, grams)
                activeMealPicker = null
            },
            onQuickLog = { name, kcal, p, c, f ->
                repository.logQuickEntry(name, mealType, kcal, p, c, f)
                activeMealPicker = null
            }
        )
    }
}

@Composable
private fun StepCounterCard(
    steps: Int,
    goal: Int,
    distanceKm: Float,
    burnKcal: Int,
    hasSensor: Boolean,
    permissionGranted: Boolean,
    onRequestPermission: () -> Unit,
    onAddSteps: (Int) -> Unit,
    onEditClick: () -> Unit,
    onOpenFitApp: () -> Unit
) {
    FitCard(borderColor = FitColors.steps.copy(alpha = 0.35f)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepRing(steps = steps, goal = goal, size = 72.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Steps Today",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = FitColors.textPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        val badgeText = when {
                            !hasSensor -> "MANUAL"
                            !permissionGranted -> "ENABLE"
                            else -> "LIVE"
                        }
                        val badgeColor = if (hasSensor && permissionGranted) FitColors.steps else FitColors.carbs
                        Text(
                            text = badgeText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(badgeColor.copy(alpha = 0.16f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "$steps / $goal",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FitColors.steps
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.2f", distanceKm)} km · ~$burnKcal kcal burned",
                        fontSize = 11.sp,
                        color = FitColors.textSecondary
                    )
                }
                IconButton(onClick = onEditClick, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Set steps", tint = FitColors.textSecondary, modifier = Modifier.size(18.dp))
                }
            }

            if (hasSensor && !permissionGranted) {
                Button(
                    onClick = onRequestPermission,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FitColors.steps,
                        contentColor = Color(0xFF062018)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Enable Phone Step Sensor", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepQuickChip("+500", onClick = { onAddSteps(500) })
                StepQuickChip("+1k", onClick = { onAddSteps(1000) })
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(FitColors.surfaceElevated)
                        .clickable { onOpenFitApp() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = FitColors.protein,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Google Fit", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = FitColors.textPrimary)
                }
            }
        }
    }
}

@Composable
private fun StepQuickChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(FitColors.steps.copy(alpha = 0.14f))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FitColors.steps)
    }
}

@Composable
private fun mealStyle(mealType: MealType): Pair<ImageVector, Color> = when (mealType) {
    MealType.BREAKFAST -> Icons.Rounded.WbSunny to FitColors.carbs
    MealType.LUNCH -> Icons.Rounded.LunchDining to FitColors.primary
    MealType.DINNER -> Icons.Rounded.NightsStay to FitColors.protein
    MealType.SNACK -> Icons.Rounded.LocalCafe to FitColors.fat
}

@Composable
private fun MealSectionCard(
    mealType: MealType,
    totalCalories: Int,
    entries: List<MealEntry>,
    onAddClick: () -> Unit,
    onDeleteEntry: (Long) -> Unit
) {
    val (mealIcon, mealAccent) = mealStyle(mealType)
    FitCard {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(mealAccent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(mealIcon, contentDescription = null, tint = mealAccent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = mealType.label,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = FitColors.textPrimary
                        )
                        Text(
                            text = "$totalCalories kcal",
                            fontSize = 12.sp,
                            color = if (totalCalories > 0) mealAccent else FitColors.textMuted
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(FitColors.primaryDim)
                        .clickable { onAddClick() }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = "Add to ${mealType.label}",
                            tint = FitColors.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FitColors.primary)
                    }
                }
            }

            if (entries.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                entries.forEachIndexed { idx, entry ->
                    if (idx > 0) {
                        HorizontalDivider(color = FitColors.border, modifier = Modifier.padding(vertical = 8.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.foodName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = FitColors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val qtyLabel = if (entry.grams > 0f) "${entry.grams.roundToInt()} g · " else ""
                            Text(
                                text = "${qtyLabel}P ${entry.proteinG.roundToInt()}g · C ${entry.carbsG.roundToInt()}g · F ${entry.fatG.roundToInt()}g",
                                fontSize = 11.sp,
                                color = FitColors.textSecondary
                            )
                        }
                        Text(
                            text = "${entry.calories}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = FitColors.textPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = { onDeleteEntry(entry.id) },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = "Delete entry",
                                tint = FitColors.textMuted,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditStepsDialog(
    currentSteps: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var text by remember { mutableStateOf(currentSteps.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("Set Today's Steps", color = FitColors.textPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Sync from your watch/Google Fit or adjust today's step count manually.",
                    fontSize = 12.sp,
                    color = FitColors.textSecondary
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.filter(Char::isDigit) },
                    label = { Text("Steps") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(text.toIntOrNull() ?: currentSteps) },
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

@Composable
private fun EditGoalsDialog(
    current: DailyGoals,
    onDismiss: () -> Unit,
    onSave: (DailyGoals) -> Unit
) {
    var calories by remember { mutableStateOf(current.calories.toString()) }
    var protein by remember { mutableStateOf(current.proteinG.toString()) }
    var carbs by remember { mutableStateOf(current.carbsG.toString()) }
    var fat by remember { mutableStateOf(current.fatG.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("Daily Macro Goals", color = FitColors.textPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it.filter(Char::isDigit) },
                    label = { Text("Calories (kcal)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = protein,
                    onValueChange = { protein = it.filter(Char::isDigit) },
                    label = { Text("Protein (g)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = carbs,
                    onValueChange = { carbs = it.filter(Char::isDigit) },
                    label = { Text("Carbs (g)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fat,
                    onValueChange = { fat = it.filter(Char::isDigit) },
                    label = { Text("Fat (g)") },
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
                        DailyGoals(
                            calories = calories.toIntOrNull() ?: current.calories,
                            proteinG = protein.toIntOrNull() ?: current.proteinG,
                            carbsG = carbs.toIntOrNull() ?: current.carbsG,
                            fatG = fat.toIntOrNull() ?: current.fatG
                        )
                    )
                },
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

@Composable
private fun AddFoodDialog(
    mealType: MealType,
    foods: List<FoodItem>,
    onDismiss: () -> Unit,
    onLogFood: (FoodItem, Float) -> Unit,
    onQuickLog: (String, Int, Float, Float, Float) -> Unit
) {
    var quickMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var categoryChip by remember { mutableStateOf("All") }
    var selectedFood by remember { mutableStateOf<FoodItem?>(null) }
    var gramsText by remember { mutableStateOf("100") }

    var qName by remember { mutableStateOf("") }
    var qKcal by remember { mutableStateOf("") }
    var qProtein by remember { mutableStateOf("") }
    var qCarbs by remember { mutableStateOf("") }
    var qFat by remember { mutableStateOf("") }

    val quickCategories = listOf("All", "Indian", "Protein", "Carbs", "Fruit", "Snack")

    val filteredFoods = remember(foods, searchQuery, categoryChip) {
        foods.filter { f ->
            val catOk = when (categoryChip) {
                "All" -> true
                "Indian" -> f.category.startsWith("Indian", ignoreCase = true)
                else -> f.category.contains(categoryChip, ignoreCase = true)
            }
            val qOk = searchQuery.isBlank() ||
                f.name.contains(searchQuery, ignoreCase = true) ||
                f.category.contains(searchQuery, ignoreCase = true)
            catOk && qOk
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = {
            Text("Add to ${mealType.label}", color = FitColors.textPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !quickMode,
                        onClick = { quickMode = false },
                        label = { Text("Food List") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FitColors.primaryDim,
                            selectedLabelColor = FitColors.primary
                        )
                    )
                    FilterChip(
                        selected = quickMode,
                        onClick = { quickMode = true },
                        label = { Text("Quick Add") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FitColors.primaryDim,
                            selectedLabelColor = FitColors.primary
                        )
                    )
                }

                if (quickMode) {
                    OutlinedTextField(
                        value = qName,
                        onValueChange = { qName = it },
                        label = { Text("Meal / food name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = qKcal,
                        onValueChange = { qKcal = it.filter(Char::isDigit) },
                        label = { Text("Calories (kcal)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = qProtein,
                            onValueChange = { qProtein = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("P (g)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = qCarbs,
                            onValueChange = { qCarbs = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("C (g)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = qFat,
                            onValueChange = { qFat = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("F (g)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else if (selectedFood != null) {
                    val food = selectedFood!!
                    val grams = gramsText.toFloatOrNull() ?: food.servingGrams
                    val ratio = grams / food.servingGrams.coerceAtLeast(1f)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(FitColors.surfaceElevated)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(food.name, fontWeight = FontWeight.Bold, color = FitColors.textPrimary)
                        Text(
                            "Base: ${food.servingLabel} · ${food.calories} kcal",
                            fontSize = 12.sp,
                            color = FitColors.textSecondary
                        )
                        OutlinedTextField(
                            value = gramsText,
                            onValueChange = { gramsText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Amount (grams / ml)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "Logged: ${(food.calories * ratio).roundToInt()} kcal · " +
                                "P ${(food.proteinG * ratio).roundToInt()}g · " +
                                "C ${(food.carbsG * ratio).roundToInt()}g · " +
                                "F ${(food.fatG * ratio).roundToInt()}g",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FitColors.primary
                        )
                        TextButton(onClick = { selectedFood = null }) {
                            Text("Choose different food", color = FitColors.textSecondary, fontSize = 12.sp)
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search poha, paneer, chicken...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(quickCategories) { chip ->
                            FilterChip(
                                selected = categoryChip == chip,
                                onClick = { categoryChip = chip },
                                label = { Text(chip, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FitColors.primaryDim,
                                    selectedLabelColor = FitColors.primary
                                )
                            )
                        }
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredFoods, key = { it.id }) { food ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(FitColors.surfaceElevated)
                                    .clickable {
                                        selectedFood = food
                                        gramsText = FitFuelRepository.formatWeight(food.servingGrams)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        food.name,
                                        color = FitColors.textPrimary,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${food.servingLabel} · P ${food.proteinG.roundToInt()}g C ${food.carbsG.roundToInt()}g F ${food.fatG.roundToInt()}g",
                                        color = FitColors.textSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                Text(
                                    "${food.calories}",
                                    color = FitColors.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (quickMode) {
                Button(
                    onClick = {
                        onQuickLog(
                            qName,
                            qKcal.toIntOrNull() ?: 0,
                            qProtein.toFloatOrNull() ?: 0f,
                            qCarbs.toFloatOrNull() ?: 0f,
                            qFat.toFloatOrNull() ?: 0f
                        )
                    },
                    enabled = (qKcal.toIntOrNull() ?: 0) > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                ) {
                    Text("Log Meal")
                }
            } else if (selectedFood != null) {
                Button(
                    onClick = {
                        val g = gramsText.toFloatOrNull() ?: selectedFood!!.servingGrams
                        onLogFood(selectedFood!!, g)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                ) {
                    Text("Log Food")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = FitColors.textSecondary) }
        }
    )
}
