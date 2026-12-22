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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.ActiveExercise
import com.fitfuel.app.data.ActiveWorkout
import com.fitfuel.app.data.ExerciseItem
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.WorkoutRoutine
import com.fitfuel.app.data.WorkoutSession
import com.fitfuel.app.ui.components.FitCard
import com.fitfuel.app.ui.components.GradientHeroCard
import com.fitfuel.app.ui.components.StatPill
import com.fitfuel.app.ui.theme.FitColors
import kotlin.math.roundToInt

@Composable
private fun muscleAccent(group: String): Color = when (group.lowercase()) {
    "chest" -> FitColors.fat
    "back" -> FitColors.protein
    "legs" -> FitColors.primary
    "shoulders" -> FitColors.carbs
    "arms" -> FitColors.steps
    else -> FitColors.textSecondary
}

@Composable
fun WorkoutsScreen(repository: FitFuelRepository) {
    val activeWorkout by repository.activeWorkout.collectAsState()
    val routines by repository.routines.collectAsState()
    val sessions by repository.sessions.collectAsState()
    val exercises by repository.exercises.collectAsState()

    var showCreateRoutine by remember { mutableStateOf(false) }
    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var showFinishEmptyWarning by remember { mutableStateOf(false) }
    var showRestPresetDialog by remember { mutableStateOf(false) }

    if (activeWorkout != null) {
        ActiveWorkoutView(
            workout = activeWorkout!!,
            onUpdateSet = { exIdx, setId, w, r, done ->
                repository.updateActiveSet(exIdx, setId, w, r, done)
            },
            onAddSet = { exIdx -> repository.addSetToExercise(exIdx) },
            onRemoveSet = { exIdx, setId -> repository.removeSetFromExercise(exIdx, setId) },
            onAddExercise = { showAddExerciseDialog = true },
            onOpenTimerPresets = { showRestPresetDialog = true },
            onFinish = {
                val saved = repository.finishActiveWorkout()
                if (!saved) showFinishEmptyWarning = true
            },
            onDiscard = { repository.discardActiveWorkout() }
        )
    } else {
        val totalVolume = remember(sessions) { sessions.sumOf { it.totalVolumeKg.toDouble() }.roundToInt() }
        val weekCount = remember(sessions) { repository.workoutsThisWeekCount() }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Workouts",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FitColors.textPrimary
                        )
                        Text(
                            text = "Train hard, log every rep",
                            fontSize = 13.sp,
                            color = FitColors.textSecondary
                        )
                    }
                    IconButton(onClick = { showRestPresetDialog = true }) {
                        Icon(Icons.Rounded.Timer, contentDescription = "Rest timer", tint = FitColors.primary)
                    }
                }
            }

            // Lively Gradient Quick-Start Hero Card
            item {
                GradientHeroCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatPill(
                                icon = Icons.Rounded.FitnessCenter,
                                label = "$weekCount this week",
                                accent = FitColors.primary
                            )
                            StatPill(
                                icon = Icons.Rounded.History,
                                label = "$totalVolume kg total",
                                accent = FitColors.protein
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    repository.startWorkout("Freestyle Workout", emptyList())
                                    showAddExerciseDialog = true
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FitColors.primary,
                                    contentColor = FitColors.onPrimary
                                ),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Quick Start", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            OutlinedButton(
                                onClick = { showCreateRoutine = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = FitColors.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("New Routine", color = FitColors.textPrimary, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Your Routines",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = FitColors.textPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(routines, key = { it.id }) { routine ->
                RoutineCard(
                    routine = routine,
                    onStart = { repository.startWorkout(routine.name, routine.exerciseNames) },
                    onDelete = { repository.deleteRoutine(routine.id) }
                )
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = FitColors.textSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Recent Sessions (${sessions.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = FitColors.textPrimary
                    )
                }
            }

            if (sessions.isEmpty()) {
                item {
                    FitCard {
                        Text(
                            text = "No completed workouts yet. Pick a routine above to start logging sets, reps, and weights!",
                            color = FitColors.textSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(sessions.take(15), key = { it.id }) { session ->
                    SessionHistoryCard(
                        session = session,
                        onDelete = { repository.deleteSession(session.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showCreateRoutine) {
        CreateRoutineDialog(
            exercises = exercises,
            onDismiss = { showCreateRoutine = false },
            onCreate = { name, desc, chosen ->
                repository.addRoutine(name, desc, chosen)
                showCreateRoutine = false
            }
        )
    }

    if (showAddExerciseDialog) {
        PickExerciseDialog(
            exercises = exercises,
            onDismiss = { showAddExerciseDialog = false },
            onPick = {
                repository.addExerciseToActiveWorkout(it)
                showAddExerciseDialog = false
            }
        )
    }

    if (showFinishEmptyWarning) {
        AlertDialog(
            onDismissRequest = { showFinishEmptyWarning = false },
            containerColor = FitColors.surface,
            title = { Text("No Completed Sets", color = FitColors.textPrimary) },
            text = {
                Text(
                    "Check off at least one set with reps greater than 0 before finishing the workout.",
                    color = FitColors.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showFinishEmptyWarning = false }) {
                    Text("OK", color = FitColors.primary)
                }
            }
        )
    }

    if (showRestPresetDialog) {
        RestTimerPresetDialog(
            onDismiss = { showRestPresetDialog = false },
            onStart = { seconds ->
                repository.startRestTimer(seconds)
                showRestPresetDialog = false
            }
        )
    }
}

@Composable
private fun RoutineCard(
    routine: WorkoutRoutine,
    onStart: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = when {
        routine.name.contains("push", ignoreCase = true) -> FitColors.fat
        routine.name.contains("pull", ignoreCase = true) -> FitColors.protein
        routine.name.contains("leg", ignoreCase = true) -> FitColors.primary
        else -> FitColors.carbs
    }
    FitCard(borderColor = accent.copy(alpha = 0.28f)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = routine.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = FitColors.textPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${routine.exerciseNames.size} exercises",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(accent.copy(alpha = 0.16f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (routine.description.isNotBlank()) {
                        Text(
                            text = routine.description,
                            fontSize = 12.sp,
                            color = FitColors.textSecondary
                        )
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete routine", tint = FitColors.textMuted, modifier = Modifier.size(18.dp))
                }
            }
            Text(
                text = routine.exerciseNames.joinToString(" · "),
                fontSize = 12.sp,
                color = FitColors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primaryDim, contentColor = FitColors.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Start Routine", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SessionHistoryCard(
    session: WorkoutSession,
    onDelete: () -> Unit
) {
    FitCard {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(session.routineName, fontWeight = FontWeight.Bold, color = FitColors.textPrimary, fontSize = 15.sp)
                    Text(
                        "${session.date} · ${session.durationMinutes} min · ${session.sets.size} sets · ${session.totalVolumeKg.roundToInt()} kg vol",
                        fontSize = 12.sp,
                        color = FitColors.primary
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete session", tint = FitColors.textMuted, modifier = Modifier.size(18.dp))
                }
            }
            val grouped = session.sets.groupBy { it.exerciseName }
            grouped.forEach { (name, sets) ->
                val top = sets.maxByOrNull { it.weightKg }
                val topLabel = top?.let { "${FitFuelRepository.formatWeight(it.weightKg)} kg × ${it.reps}" } ?: ""
                Text(
                    text = "${sets.size}× $name  (best: $topLabel)",
                    fontSize = 12.sp,
                    color = FitColors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ActiveWorkoutView(
    workout: ActiveWorkout,
    onUpdateSet: (Int, Long, String?, String?, Boolean?) -> Unit,
    onAddSet: (Int) -> Unit,
    onRemoveSet: (Int, Long) -> Unit,
    onAddExercise: () -> Unit,
    onOpenTimerPresets: () -> Unit,
    onFinish: () -> Unit,
    onDiscard: () -> Unit
) {
    val completedCount = workout.exercises.sumOf { ex -> ex.sets.count { it.completed } }
    val totalSets = workout.exercises.sumOf { it.sets.size }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GradientHeroCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = workout.routineName,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FitColors.textPrimary
                        )
                        Text(
                            text = "$completedCount / $totalSets sets done · Rest timer auto-starts",
                            fontSize = 12.sp,
                            color = FitColors.primary
                        )
                    }
                    IconButton(onClick = onOpenTimerPresets) {
                        Icon(Icons.Rounded.Timer, contentDescription = "Timer", tint = FitColors.primary)
                    }
                }
            }
        }

        itemsIndexed(workout.exercises, key = { idx, ex -> "${idx}_${ex.exerciseName}" }) { exIndex, ex ->
            ActiveExerciseCard(
                exercise = ex,
                onUpdateSet = { setId, w, r, done -> onUpdateSet(exIndex, setId, w, r, done) },
                onAddSet = { onAddSet(exIndex) },
                onRemoveSet = { setId -> onRemoveSet(exIndex, setId) }
            )
        }

        item {
            OutlinedButton(
                onClick = onAddExercise,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = FitColors.primary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Exercise", color = FitColors.textPrimary, fontWeight = FontWeight.SemiBold)
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDiscard,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = FitColors.danger, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Discard", color = FitColors.danger)
                }
                Button(
                    onClick = onFinish,
                    modifier = Modifier.weight(1.4f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FitColors.primary,
                        contentColor = FitColors.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Finish Workout", fontWeight = FontWeight.Bold)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
private fun ActiveExerciseCard(
    exercise: ActiveExercise,
    onUpdateSet: (Long, String?, String?, Boolean?) -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: (Long) -> Unit
) {
    val prevHint = exercise.sets.firstOrNull()?.previousBest
    val accent = muscleAccent(exercise.muscleGroup)
    FitCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.exerciseName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = FitColors.textPrimary
                    )
                    Text(
                        text = if (prevHint != null) "${exercise.muscleGroup} · Best: $prevHint" else exercise.muscleGroup,
                        fontSize = 11.sp,
                        color = accent
                    )
                }
                TextButton(onClick = onAddSet) {
                    Text("+ Set", color = FitColors.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SET", fontSize = 10.sp, color = FitColors.textMuted, fontWeight = FontWeight.Bold, modifier = Modifier.width(34.dp))
                Text("KG", fontSize = 10.sp, color = FitColors.textMuted, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                Text("REPS", fontSize = 10.sp, color = FitColors.textMuted, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                Text("DONE", fontSize = 10.sp, color = FitColors.textMuted, fontWeight = FontWeight.Bold, modifier = Modifier.width(44.dp))
                Spacer(modifier = Modifier.width(28.dp))
            }

            exercise.sets.forEachIndexed { idx, set ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (set.completed) FitColors.primaryDim else FitColors.surfaceElevated)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${idx + 1}",
                        color = if (set.completed) FitColors.primary else FitColors.textSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.width(28.dp)
                    )
                    CompactNumberInput(
                        value = set.weightKg,
                        placeholder = "0",
                        keyboardType = KeyboardType.Decimal,
                        onValueChange = { v -> onUpdateSet(set.id, v.filter { it.isDigit() || it == '.' }, null, null) },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    CompactNumberInput(
                        value = set.reps,
                        placeholder = "0",
                        keyboardType = KeyboardType.Number,
                        onValueChange = { v -> onUpdateSet(set.id, null, v.filter(Char::isDigit), null) },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Checkbox(
                        checked = set.completed,
                        onCheckedChange = { checked -> onUpdateSet(set.id, null, null, checked) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = FitColors.primary,
                            checkmarkColor = FitColors.onPrimary
                        )
                    )
                    IconButton(onClick = { onRemoveSet(set.id) }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove set", tint = FitColors.textMuted, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactNumberInput(
    value: String,
    placeholder: String,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = FitColors.textPrimary
    val mutedColor = FitColors.textMuted
    val cursorColor = FitColors.primary
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(FitColors.surface)
            .border(1.dp, FitColors.border, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                color = mutedColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            cursorBrush = SolidColor(cursorColor),
            textStyle = TextStyle(
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PickExerciseDialog(
    exercises: List<ExerciseItem>,
    onDismiss: () -> Unit,
    onPick: (ExerciseItem) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(exercises, query) {
        if (query.isBlank()) exercises
        else exercises.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.muscleGroup.contains(query, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("Add Exercise", color = FitColors.textPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search exercises...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { ex ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(FitColors.surfaceElevated)
                                .clickable { onPick(ex) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ex.name, color = FitColors.textPrimary, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                Text("${ex.muscleGroup} · ${ex.equipment}", color = FitColors.textSecondary, fontSize = 11.sp)
                            }
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = FitColors.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close", color = FitColors.textSecondary) } }
    )
}

@Composable
private fun CreateRoutineDialog(
    exercises: List<ExerciseItem>,
    onDismiss: () -> Unit,
    onCreate: (String, String, List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    val selected = remember { mutableStateListOf<String>() }

    val filtered = remember(exercises, query) {
        if (query.isBlank()) exercises
        else exercises.filter { it.name.contains(query, ignoreCase = true) || it.muscleGroup.contains(query, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("New Routine", color = FitColors.textPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Routine name (e.g., Upper Body)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Focus / notes (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Filter exercises...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Selected (${selected.size}): ${selected.joinToString(", ").ifEmpty { "Tap below to add" }}",
                    fontSize = 11.sp,
                    color = FitColors.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                HorizontalDivider(color = FitColors.border)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { ex ->
                        val isChosen = selected.contains(ex.name)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isChosen) FitColors.primaryDim else FitColors.surfaceElevated)
                                .clickable {
                                    if (isChosen) selected.remove(ex.name) else selected.add(ex.name)
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ex.name, color = FitColors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text(ex.muscleGroup, color = FitColors.textSecondary, fontSize = 11.sp)
                            }
                            if (isChosen) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = FitColors.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, description, selected.toList()) },
                enabled = name.isNotBlank() && selected.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = FitColors.textSecondary) }
        }
    )
}

@Composable
private fun RestTimerPresetDialog(
    onDismiss: () -> Unit,
    onStart: (Int) -> Unit
) {
    val presets = listOf(45, 60, 90, 120, 180)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("Start Rest Timer", color = FitColors.textPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Choose rest duration:", color = FitColors.textSecondary, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.take(3).forEach { sec ->
                        FilterChip(
                            selected = false,
                            onClick = { onStart(sec) },
                            label = { Text("${sec}s") },
                            colors = FilterChipDefaults.filterChipColors(containerColor = FitColors.surfaceElevated)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.drop(3).forEach { sec ->
                        FilterChip(
                            selected = false,
                            onClick = { onStart(sec) },
                            label = { Text("${sec / 60}m") },
                            colors = FilterChipDefaults.filterChipColors(containerColor = FitColors.surfaceElevated)
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = FitColors.textSecondary) }
        }
    )
}
