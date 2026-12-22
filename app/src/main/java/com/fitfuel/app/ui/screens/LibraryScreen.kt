package com.fitfuel.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.FoodItem
import com.fitfuel.app.ui.theme.FitColors
import kotlin.math.roundToInt

@Composable
fun LibraryScreen(repository: FitFuelRepository) {
    val foods by repository.foods.collectAsState()
    val exercises by repository.exercises.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Foods, 1 = Exercises
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("All") }
    var showAddFood by remember { mutableStateOf(false) }
    var showAddExercise by remember { mutableStateOf(false) }

    val foodCategories = remember(foods) {
        listOf("All", "Indian") + foods.map { it.category }.distinct().sorted()
    }
    val muscleGroups = remember(exercises) {
        listOf("All") + exercises.map { it.muscleGroup }.distinct().sorted()
    }
    val chips = if (selectedTab == 0) foodCategories else muscleGroups

    val filteredFoods = remember(foods, query, activeFilter) {
        foods.filter { f ->
            val catOk = when (activeFilter) {
                "All" -> true
                "Indian" -> f.category.startsWith("Indian", ignoreCase = true)
                else -> f.category == activeFilter
            }
            val qOk = query.isBlank() ||
                f.name.contains(query, ignoreCase = true) ||
                f.category.contains(query, ignoreCase = true)
            catOk && qOk
        }
    }
    val filteredExercises = remember(exercises, query, activeFilter) {
        exercises.filter { ex ->
            (activeFilter == "All" || ex.muscleGroup == activeFilter) &&
                (query.isBlank() || ex.name.contains(query, ignoreCase = true) || ex.equipment.contains(query, ignoreCase = true))
        }
    }
    val indianCount = remember(foods) { foods.count { it.category.startsWith("Indian", ignoreCase = true) } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Library", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = FitColors.textPrimary)
                    Text("$indianCount Indian foods + global staples & exercises", fontSize = 12.sp, color = FitColors.textSecondary)
                }
                Button(
                    onClick = { if (selectedTab == 0) showAddFood = true else showAddExercise = true },
                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (selectedTab == 0) "Food" else "Exercise", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Mode Switch
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = {
                        selectedTab = 0
                        activeFilter = "All"
                        query = ""
                    },
                    label = { Text("Foods (${foods.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FitColors.primaryDim,
                        selectedLabelColor = FitColors.primary
                    )
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = {
                        selectedTab = 1
                        activeFilter = "All"
                        query = ""
                    },
                    label = { Text("Exercises (${exercises.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = FitColors.primaryDim,
                        selectedLabelColor = FitColors.primary
                    )
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(if (selectedTab == 0) "Search dal, biryani, dosa, paneer..." else "Search exercises...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(chips) { chip ->
                    FilterChip(
                        selected = activeFilter == chip,
                        onClick = { activeFilter = chip },
                        label = { Text(chip, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FitColors.primaryDim,
                            selectedLabelColor = FitColors.primary
                        )
                    )
                }
            }
        }

        if (selectedTab == 0) {
            items(filteredFoods, key = { it.id }) { food ->
                val isIndian = food.category.startsWith("Indian", ignoreCase = true)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(FitColors.surface)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(food.name, color = FitColors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            if (food.isCustom) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "CUSTOM",
                                    fontSize = 9.sp,
                                    color = FitColors.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(FitColors.primaryDim)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            } else if (isIndian) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "IN",
                                    fontSize = 9.sp,
                                    color = FitColors.carbs,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(FitColors.carbs.copy(alpha = 0.16f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            "${food.servingLabel} · P ${food.proteinG.roundToInt()}g · C ${food.carbsG.roundToInt()}g · F ${food.fatG.roundToInt()}g",
                            color = FitColors.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Text("${food.calories} kcal", color = FitColors.primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (food.isCustom) {
                        IconButton(onClick = { repository.deleteFood(food.id) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete custom food", tint = FitColors.textMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        } else {
            items(filteredExercises, key = { it.id }) { ex ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(FitColors.surface)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(ex.name, color = FitColors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            if (ex.isCustom) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "CUSTOM",
                                    fontSize = 9.sp,
                                    color = FitColors.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(FitColors.primaryDim)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text("${ex.muscleGroup} · ${ex.equipment}", color = FitColors.protein, fontSize = 11.sp)
                    }
                    if (ex.isCustom) {
                        IconButton(onClick = { repository.deleteExercise(ex.id) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete custom exercise", tint = FitColors.textMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showAddFood) {
        CreateFoodDialog(
            onDismiss = { showAddFood = false },
            onCreate = { food ->
                repository.addCustomFood(food)
                showAddFood = false
            }
        )
    }

    if (showAddExercise) {
        CreateExerciseDialog(
            onDismiss = { showAddExercise = false },
            onCreate = { name, group, equip ->
                repository.addCustomExercise(name, group, equip)
                showAddExercise = false
            }
        )
    }
}

@Composable
private fun CreateFoodDialog(
    onDismiss: () -> Unit,
    onCreate: (FoodItem) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Indian Mains") }
    var grams by remember { mutableStateOf("100") }
    var kcal by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("New Custom Food", color = FitColors.textPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Food name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = grams,
                        onValueChange = { grams = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Serving (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = kcal,
                    onValueChange = { kcal = it.filter(Char::isDigit) },
                    label = { Text("Calories per serving (kcal)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("P (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("C (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("F (g)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val g = grams.toFloatOrNull()?.coerceAtLeast(1f) ?: 100f
                    onCreate(
                        FoodItem(
                            name = name,
                            category = category,
                            servingLabel = "${g.roundToInt()} g",
                            servingGrams = g,
                            calories = kcal.toIntOrNull() ?: 0,
                            proteinG = protein.toFloatOrNull() ?: 0f,
                            carbsG = carbs.toFloatOrNull() ?: 0f,
                            fatG = fat.toFloatOrNull() ?: 0f,
                            isCustom = true
                        )
                    )
                },
                enabled = name.isNotBlank() && (kcal.toIntOrNull() ?: -1) >= 0 && kcal.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
            ) {
                Text("Add Food")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = FitColors.textSecondary) }
        }
    )
}

@Composable
private fun CreateExerciseDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    val groups = listOf("Chest", "Back", "Legs", "Shoulders", "Arms", "Core", "Cardio")
    var selectedGroup by remember { mutableStateOf("Chest") }
    var equipment by remember { mutableStateOf("Dumbbell") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("New Custom Exercise", color = FitColors.textPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Exercise name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Muscle group:", fontSize = 12.sp, color = FitColors.textSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(groups) { group ->
                        FilterChip(
                            selected = selectedGroup == group,
                            onClick = { selectedGroup = group },
                            label = { Text(group, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FitColors.primaryDim,
                                selectedLabelColor = FitColors.primary
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = equipment,
                    onValueChange = { equipment = it },
                    label = { Text("Equipment (Barbell, Machine, etc.)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, selectedGroup, equipment) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
            ) {
                Text("Add Exercise")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = FitColors.textSecondary) }
        }
    )
}
