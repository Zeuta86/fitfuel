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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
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
import com.fitfuel.app.ui.components.MacroProgressBar
import com.fitfuel.app.ui.theme.AccentCarbs
import com.fitfuel.app.ui.theme.AccentFat
import com.fitfuel.app.ui.theme.AccentLime
import com.fitfuel.app.ui.theme.AccentLimeDim
import com.fitfuel.app.ui.theme.AccentProtein
import com.fitfuel.app.ui.theme.BorderDark
import com.fitfuel.app.ui.theme.SurfaceDark
import com.fitfuel.app.ui.theme.SurfaceElevated
import com.fitfuel.app.ui.theme.TextMuted
import com.fitfuel.app.ui.theme.TextPrimary
import com.fitfuel.app.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun NutritionScreen(repository: FitFuelRepository) {
    val selectedDate by repository.selectedDate.collectAsState()
    val goals by repository.goals.collectAsState()
    val entries by repository.mealEntries.collectAsState()
    val foods by repository.foods.collectAsState()

    var showGoalsDialog by remember { mutableStateOf(false) }
    var activeMealPicker by remember { mutableStateOf<MealType?>(null) }

    val totalCalories = entries.sumOf { it.calories }
    val totalProtein = entries.sumOf { it.proteinG.toDouble() }.toFloat()
    val totalCarbs = entries.sumOf { it.carbsG.toDouble() }.toFloat()
    val totalFat = entries.sumOf { it.fatG.toDouble() }.toFloat()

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
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "FitFuel",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Daily Nutrition",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
                IconButton(onClick = { showGoalsDialog = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Edit daily goals",
                        tint = TextSecondary
                    )
                }
            }
        }

        // Date Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(14.dp))
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { repository.shiftSelectedDate(-1) }) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous day", tint = TextPrimary)
                }
                Text(
                    text = displayDate,
                    color = TextPrimary,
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
                        tint = if (isToday) TextMuted else TextPrimary
                    )
                }
            }
        }

        // Calorie Ring + Macros Card
        item {
            FitCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CalorieRing(consumed = totalCalories, goal = goals.calories, size = 138.dp)
                    Spacer(modifier = Modifier.width(18.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Eaten", fontSize = 11.sp, color = TextSecondary)
                                Text(
                                    "$totalCalories kcal",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Goal", fontSize = 11.sp, color = TextSecondary)
                                Text(
                                    "${goals.calories} kcal",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentLime
                                )
                            }
                        }
                        MacroProgressBar("Protein", totalProtein, goals.proteinG, AccentProtein)
                        MacroProgressBar("Carbs", totalCarbs, goals.carbsG, AccentCarbs)
                        MacroProgressBar("Fat", totalFat, goals.fatG, AccentFat)
                    }
                }
            }
        }

        // Meal Sections
        items(MealType.entries) { mealType ->
            val mealItems = entries.filter { it.mealType == mealType }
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
private fun MealSectionCard(
    mealType: MealType,
    totalCalories: Int,
    entries: List<MealEntry>,
    onAddClick: () -> Unit,
    onDeleteEntry: (Long) -> Unit
) {
    FitCard {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = mealType.label,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "$totalCalories kcal",
                        fontSize = 12.sp,
                        color = if (totalCalories > 0) AccentLime else TextMuted
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(AccentLimeDim)
                        .clickable { onAddClick() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = "Add to ${mealType.label}",
                            tint = AccentLime,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AccentLime)
                    }
                }
            }

            if (entries.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                entries.forEachIndexed { idx, entry ->
                    if (idx > 0) {
                        HorizontalDivider(color = BorderDark, modifier = Modifier.padding(vertical = 8.dp))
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
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val qtyLabel = if (entry.grams > 0f) "${entry.grams.roundToInt()} g · " else ""
                            Text(
                                text = "${qtyLabel}P ${entry.proteinG.roundToInt()}g · C ${entry.carbsG.roundToInt()}g · F ${entry.fatG.roundToInt()}g",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "${entry.calories}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = { onDeleteEntry(entry.id) },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = "Delete entry",
                                tint = TextMuted,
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
        containerColor = SurfaceDark,
        title = { Text("Daily Goals", color = TextPrimary, fontWeight = FontWeight.Bold) },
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
                colors = ButtonDefaults.buttonColors(containerColor = AccentLime, contentColor = Color(0xFF0F172A))
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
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
    var selectedFood by remember { mutableStateOf<FoodItem?>(null) }
    var gramsText by remember { mutableStateOf("100") }

    var qName by remember { mutableStateOf("") }
    var qKcal by remember { mutableStateOf("") }
    var qProtein by remember { mutableStateOf("") }
    var qCarbs by remember { mutableStateOf("") }
    var qFat by remember { mutableStateOf("") }

    val filteredFoods = remember(foods, searchQuery) {
        if (searchQuery.isBlank()) foods
        else foods.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text("Add to ${mealType.label}", color = TextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !quickMode,
                        onClick = { quickMode = false },
                        label = { Text("Food List") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentLimeDim,
                            selectedLabelColor = AccentLime
                        )
                    )
                    FilterChip(
                        selected = quickMode,
                        onClick = { quickMode = true },
                        label = { Text("Quick Add") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentLimeDim,
                            selectedLabelColor = AccentLime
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceElevated)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(food.name, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(
                            "Base: ${food.servingLabel} · ${food.calories} kcal",
                            fontSize = 12.sp,
                            color = TextSecondary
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
                            color = AccentLime
                        )
                        TextButton(onClick = { selectedFood = null }) {
                            Text("Choose different food", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search foods...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredFoods, key = { it.id }) { food ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SurfaceElevated)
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
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${food.servingLabel} · P ${food.proteinG.roundToInt()}g C ${food.carbsG.roundToInt()}g F ${food.fatG.roundToInt()}g",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                Text(
                                    "${food.calories}",
                                    color = AccentLime,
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
                    colors = ButtonDefaults.buttonColors(containerColor = AccentLime, contentColor = Color(0xFF0F172A))
                ) {
                    Text("Log Meal")
                }
            } else if (selectedFood != null) {
                Button(
                    onClick = {
                        val g = gramsText.toFloatOrNull() ?: selectedFood!!.servingGrams
                        onLogFood(selectedFood!!, g)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentLime, contentColor = Color(0xFF0F172A))
                ) {
                    Text("Log Food")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = TextSecondary) }
        }
    )
}
