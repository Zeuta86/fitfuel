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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.ExerciseItem
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.FoodItem
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import kotlin.math.roundToInt

@Composable
private fun categoryTint(category: String): Pair<Color, Color> = when {
    category.contains("Breakfast", ignoreCase = true) -> FitColors.cardTintWarm to FitColors.carbs
    category.contains("Bread", ignoreCase = true) -> FitColors.cardTintWarm to FitColors.carbs
    category.contains("Mains", ignoreCase = true) -> FitColors.cardTintRose to FitColors.fat
    category.contains("Protein", ignoreCase = true) -> FitColors.cardTintCool to FitColors.protein
    category.contains("Drink", ignoreCase = true) -> FitColors.cardTintSage to FitColors.steps
    category.contains("Fruit", ignoreCase = true) || category.contains("Veg", ignoreCase = true) -> FitColors.cardTintSage to FitColors.primary
    else -> FitColors.surface to FitColors.primary
}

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
    val foodRows = remember(filteredFoods) { filteredFoods.chunked(2) }
    val exerciseRows = remember(filteredExercises) { filteredExercises.chunked(2) }
    val indianCount = remember(foods) { foods.count { it.category.startsWith("Indian", ignoreCase = true) } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "CURATED BOARD",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = FitColors.primary
                    )
                    Text("Discover", fontFamily = FitFonts.display, fontSize = 30.sp, color = FitColors.textPrimary)
                    Text("$indianCount Indian foods + global staples", fontSize = 11.sp, color = FitColors.textSecondary)
                }
                Button(
                    onClick = { if (selectedTab == 0) showAddFood = true else showAddExercise = true },
                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (selectedTab == 0) "Food" else "Exercise", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Pill Segmented Switch
        item(key = "segment") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50.dp))
                    .background(FitColors.surfaceElevated)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Foods (${foods.size})", "Exercises (${exercises.size})").forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (active) FitColors.surface else Color.Transparent)
                            .clickable {
                                selectedTab = idx
                                activeFilter = "All"
                                query = ""
                            }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) FitColors.textPrimary else FitColors.textSecondary
                        )
                    }
                }
            }
        }

        item(key = "search") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(if (selectedTab == 0) "Search dal, biryani, dosa, paneer..." else "Search exercises...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item(key = "chips") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(chips) { chip ->
                    FilterChip(
                        selected = activeFilter == chip,
                        onClick = { activeFilter = chip },
                        label = { Text(chip, fontSize = 12.sp) },
                        shape = RoundedCornerShape(50.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FitColors.primaryDim,
                            selectedLabelColor = FitColors.primary
                        )
                    )
                }
            }
        }

        if (selectedTab == 0) {
            items(foodRows, contentType = { "food_row" }) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { food ->
                        FoodPinCard(
                            food = food,
                            onDelete = { repository.deleteFood(food.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        } else {
            items(exerciseRows, contentType = { "ex_row" }) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { ex ->
                        ExercisePinCard(
                            exercise = ex,
                            onDelete = { repository.deleteExercise(ex.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        item(key = "bottom_pad") { Spacer(modifier = Modifier.height(6.dp)) }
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
private fun FoodPinCard(
    food: FoodItem,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isIndian = food.category.startsWith("Indian", ignoreCase = true)
    val (tint, accent) = categoryTint(food.category)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(tint)
            .border(1.dp, accent.copy(alpha = 0.2f), RoundedCornerShape(22.dp))
            .padding(13.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (food.isCustom) "CUSTOM" else if (isIndian) "INDIAN" else food.category.uppercase(),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(FitColors.surface)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                )
                if (food.isCustom) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(22.dp)) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = FitColors.textMuted, modifier = Modifier.size(14.dp))
                    }
                }
            }
            Text(
                text = food.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = FitColors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = food.servingLabel,
                fontSize = 10.sp,
                color = FitColors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "${food.calories}",
                    fontFamily = FitFonts.display,
                    fontSize = 22.sp,
                    color = accent
                )
                Text(
                    text = "kcal",
                    fontSize = 10.sp,
                    color = FitColors.textMuted,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("P ${food.proteinG.roundToInt()}g", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = FitColors.protein)
                Text("C ${food.carbsG.roundToInt()}g", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = FitColors.carbs)
                Text("F ${food.fatG.roundToInt()}g", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = FitColors.fat)
            }
        }
    }
}

@Composable
private fun ExercisePinCard(
    exercise: ExerciseItem,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (tint, accent) = when (exercise.muscleGroup.lowercase()) {
        "chest" -> FitColors.cardTintRose to FitColors.fat
        "back" -> FitColors.cardTintCool to FitColors.protein
        "legs" -> FitColors.cardTintSage to FitColors.primary
        "shoulders" -> FitColors.cardTintWarm to FitColors.carbs
        "arms" -> FitColors.cardTintSage to FitColors.steps
        else -> FitColors.surface to FitColors.textSecondary
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(tint)
            .border(1.dp, accent.copy(alpha = 0.2f), RoundedCornerShape(22.dp))
            .padding(13.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (exercise.isCustom) "CUSTOM" else exercise.muscleGroup.uppercase(),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(FitColors.surface)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                )
                if (exercise.isCustom) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(22.dp)) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = FitColors.textMuted, modifier = Modifier.size(14.dp))
                    }
                }
            }
            Text(
                text = exercise.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = FitColors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = exercise.equipment,
                fontSize = 11.sp,
                color = FitColors.textSecondary
            )
        }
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
        title = { Text("New Custom Food", fontFamily = FitFonts.display, fontSize = 23.sp, color = FitColors.textPrimary) },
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
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
            ) { Text("Add Food") }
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
        title = { Text("New Custom Exercise", fontFamily = FitFonts.display, fontSize = 23.sp, color = FitColors.textPrimary) },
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
                            shape = RoundedCornerShape(50.dp),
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
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
            ) { Text("Add Exercise") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = FitColors.textSecondary) }
        }
    )
}
