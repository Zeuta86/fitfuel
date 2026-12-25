package com.fitfuel.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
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
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.core.JsonAssetLoader
import com.fitfuel.app.data.remote.ExerciseDatasetAdapters
import com.fitfuel.app.ui.components.ConfirmDeleteDialog
import com.fitfuel.app.ui.components.FitCard
import com.fitfuel.app.ui.components.GradientHeroCard
import com.fitfuel.app.ui.components.MascotBuddyWorkout
import com.fitfuel.app.ui.components.StatPill
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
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
private fun routineMood(name: String): Pair<Color, Color> = when {
    name.contains("push", ignoreCase = true) -> FitColors.fat to FitColors.cardTintRose
    name.contains("pull", ignoreCase = true) -> FitColors.protein to FitColors.cardTintCool
    name.contains("leg", ignoreCase = true) -> FitColors.primary to FitColors.cardTintSage
    else -> FitColors.carbs to FitColors.cardTintWarm
}

@Composable
fun WorkoutsScreen(
    repository: FitFuelRepository,
    ctaTrigger: Int = 0
) {
    val activeWorkout by repository.activeWorkout.collectAsState()
    val routines by repository.routines.collectAsState()
    val sessions by repository.sessions.collectAsState()
    val checkInDates by repository.gymCheckInDates.collectAsState()
    val exercises by repository.exercises.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedSubTab by remember { mutableIntStateOf(0) } // 0 = Routines, 1 = Sessions
    var showCreateRoutine by remember { mutableStateOf(false) }
    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var showFinishEmptyWarning by remember { mutableStateOf(false) }
    var showRestPresetDialog by remember { mutableStateOf(false) }
    var showDatasetDialog by remember { mutableStateOf(false) }
    var pendingDeleteSession by remember { mutableStateOf<WorkoutSession?>(null) }

    LaunchedEffect(ctaTrigger) {
        if (ctaTrigger > 0) {
            if (activeWorkout == null) {
                repository.startWorkout("Freestyle Workout", emptyList())
            }
            showAddExerciseDialog = true
        }
    }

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
        val weekCount = remember(sessions, checkInDates) { repository.workoutsThisWeekCount() }
        val totalGymDays = remember(sessions, checkInDates) { (sessions.map { it.date }.toSet() + checkInDates).size }
        val routineRows = remember(routines) { routines.chunked(2) }

        val subTabHeader: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (selectedSubTab == 0) "MOVEMENT STUDIO" else "GYM ATTENDANCE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = FitColors.primary
                        )
                        Text(
                            text = "Workouts",
                            fontFamily = FitFonts.display,
                            fontSize = 30.sp,
                            color = FitColors.textPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(FitColors.primaryDim)
                            .border(1.dp, FitColors.primary.copy(alpha = 0.25f), CircleShape)
                            .clickable { showRestPresetDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = "Rest timer", tint = FitColors.primary, modifier = Modifier.size(19.dp))
                    }
                }

                // Segmented Sub-tab Switch: Routines | Sessions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50.dp))
                        .background(FitColors.surfaceElevated)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        Triple(0, "Routines", Icons.Rounded.FitnessCenter),
                        Triple(1, "Sessions ($totalGymDays)", Icons.Rounded.CalendarMonth)
                    ).forEach { (idx, label, icon) ->
                        val active = selectedSubTab == idx
                        val bg by animateColorAsState(if (active) FitColors.surface else Color.Transparent, tween(200), label = "train_sub_$idx")
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(bg)
                                .clickable(role = Role.Tab) { selectedSubTab = idx },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                icon,
                                contentDescription = null,
                                tint = if (active) FitColors.primary else FitColors.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) FitColors.textPrimary else FitColors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        if (selectedSubTab == 1) {
            GymSessionsTabContent(
                repository = repository,
                sessions = sessions,
                checkInDates = checkInDates,
                subTabHeader = subTabHeader
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().statusBarsPadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "header") { subTabHeader() }

            item(key = "hero") {
                GradientHeroCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatPill(
                                    icon = Icons.Rounded.FitnessCenter,
                                    label = "$weekCount this week",
                                    accent = FitColors.primary
                                )
                                StatPill(
                                    icon = Icons.Rounded.History,
                                    label = "$totalVolume kg lifted",
                                    accent = FitColors.protein
                                )
                            }
                            MascotBuddyWorkout(size = 56.dp)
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
                                shape = RoundedCornerShape(50.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Quick Start", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            OutlinedButton(
                                onClick = { showCreateRoutine = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(50.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = FitColors.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("New Routine", color = FitColors.textPrimary, fontSize = 13.sp)
                            }
                        }
                        OutlinedButton(
                            onClick = { showDatasetDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                "Exercise Library (${exercises.size}) · RepDB / MoveKit / Import",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = FitColors.textPrimary
                            )
                        }
                    }
                }
            }

            item(key = "routines_title") {
                Text(
                    text = "Your Routines",
                    fontFamily = FitFonts.display,
                    fontSize = 22.sp,
                    color = FitColors.textPrimary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // 2-Column Pinterest Bento Routine Grid
            items(routineRows) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { routine ->
                        RoutineBentoCard(
                            routine = routine,
                            onStart = { repository.startWorkout(routine.name, routine.exerciseNames) },
                            onDelete = { repository.deleteRoutine(routine.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item(key = "history_title") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    Text(
                        text = "Session Journal",
                        fontFamily = FitFonts.display,
                        fontSize = 22.sp,
                        color = FitColors.textPrimary
                    )
                    Text("${sessions.size} total", fontSize = 11.sp, color = FitColors.textMuted)
                }
            }

            if (sessions.isEmpty()) {
                item(key = "empty_history") {
                    FitCard(backgroundColor = FitColors.cardTintWarm) {
                        Text(
                            text = "Your workout story starts here. Pick a routine above to log your first session!",
                            color = FitColors.textSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(sessions.take(15), key = { it.id }, contentType = { "session" }) { session ->
                    SessionHistoryCard(
                        session = session,
                        onDelete = { pendingDeleteSession = session }
                    )
                }
            }

            item(key = "bottom_pad") { Spacer(modifier = Modifier.height(6.dp)) }
        }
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

    pendingDeleteSession?.let { s ->
        ConfirmDeleteDialog(
            title = "Delete Workout Session?",
            message = "This removes \"${s.routineName}\" (${s.date}) and all of its logged sets.",
            confirmLabel = "Delete",
            onConfirm = {
                repository.deleteSession(s.id)
                pendingDeleteSession = null
            },
            onDismiss = { pendingDeleteSession = null }
        )
    }

    if (showFinishEmptyWarning) {
        AlertDialog(
            onDismissRequest = { showFinishEmptyWarning = false },
            containerColor = FitColors.surface,
            title = { Text("No Completed Sets", fontFamily = FitFonts.display, fontSize = 22.sp, color = FitColors.textPrimary) },
            text = {
                Text(
                    "Check off at least one set with reps greater than 0 before finishing the workout.",
                    color = FitColors.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showFinishEmptyWarning = false }) {
                    Text("OK", color = FitColors.primary, fontWeight = FontWeight.Bold)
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

    if (showDatasetDialog) {
        var importSource by remember { mutableStateOf("repdb") }
        var statusMsg by remember { mutableStateOf<String?>(null) }
        var searchAlias by remember { mutableStateOf("") }
        val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            scope.launch {
                when (val f = JsonAssetLoader.readUriText(context, uri)) {
                    is ApiResult.Success -> {
                        val isCsv = importSource == "movekit" && f.data.trimStart().firstOrNull() !in listOf('{', '[')
                        statusMsg = when (val imp = repository.importExerciseDataset(importSource, f.data, isCsv)) {
                            is ApiResult.Success -> "Imported ${imp.data} exercise(s) from ${importSource.uppercase()}!"
                            is ApiResult.InvalidCode -> imp.message
                            is ApiResult.Offline -> imp.message
                            is ApiResult.RateLimited -> imp.message
                            is ApiResult.Error -> imp.message
                        }
                    }
                    is ApiResult.InvalidCode -> statusMsg = f.message
                    is ApiResult.Offline -> statusMsg = f.message
                    is ApiResult.RateLimited -> statusMsg = f.message
                    is ApiResult.Error -> statusMsg = f.message
                }
            }
        }
        val filteredEx = remember(exercises, searchAlias) {
            if (searchAlias.isBlank()) exercises.take(25)
            else exercises.filter {
                it.name.contains(searchAlias, true) ||
                    it.muscleGroup.contains(searchAlias, true) ||
                    it.equipment.contains(searchAlias, true) ||
                    it.aliases.contains(searchAlias, true)
            }.take(30)
        }
        AlertDialog(
            onDismissRequest = { showDatasetDialog = false },
            containerColor = FitColors.surface,
            title = { Text("Exercise Datasets", fontFamily = FitFonts.display, fontSize = 22.sp, color = FitColors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Static open datasets with zero runtime rate limits. Attribution: ${ExerciseDatasetAdapters.REPDB_ATTRIBUTION}",
                        fontSize = 10.sp,
                        color = FitColors.textSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("repdb" to "RepDB", "movekit" to "MoveKit", "exercisedb" to "ExerciseDB").forEach { (k, lbl) ->
                            FilterChip(
                                selected = importSource == k,
                                onClick = { importSource = k },
                                label = { Text(lbl, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FitColors.primaryDim,
                                    selectedLabelColor = FitColors.primary
                                )
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val added = repository.loadExerciseFixtures()
                                    statusMsg = "Loaded $added sample exercise(s) from RepDB/MoveKit/ExerciseDB fixtures."
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                        ) { Text("Load Samples", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                        OutlinedButton(
                            onClick = { picker.launch(arrayOf("application/json", "text/csv", "text/*")) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(50.dp)
                        ) { Text("Import File", fontSize = 10.sp) }
                    }
                    if (importSource == "exercisedb") {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(onClick = {
                                scope.launch {
                                    statusMsg = when (val r = repository.fetchSelfHostedExerciseDb(searchAlias)) {
                                        is ApiResult.Success -> "Synced ${r.data} exercise(s) from self-hosted server."
                                        is ApiResult.InvalidCode -> r.message
                                        is ApiResult.Offline -> r.message
                                        is ApiResult.RateLimited -> r.message
                                        is ApiResult.Error -> r.message
                                    }
                                }
                            }) { Text("Sync Self-Hosted", fontSize = 11.sp, color = FitColors.primary) }
                        }
                    }
                    OutlinedTextField(
                        value = searchAlias,
                        onValueChange = { searchAlias = it },
                        placeholder = { Text("Filter muscle, equipment, or alias...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    statusMsg?.let { Text(it, fontSize = 10.sp, color = FitColors.primary) }
                    LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        items(filteredEx, key = { it.id }) { ex ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(FitColors.surfaceElevated)
                                    .padding(8.dp)
                            ) {
                                Text(ex.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FitColors.textPrimary)
                                Text(
                                    "${ex.muscleGroup} · ${ex.equipment} · ${ex.source.uppercase()}" +
                                        if (ex.aliases.isNotBlank()) " · alias: ${ex.aliases}" else "",
                                    fontSize = 10.sp,
                                    color = FitColors.textSecondary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showDatasetDialog = false }) { Text("Close", color = FitColors.textSecondary) } }
        )
    }
}

@Composable
private fun RoutineBentoCard(
    routine: WorkoutRoutine,
    onStart: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (accent, tint) = routineMood(routine.name)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(tint)
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${routine.exerciseNames.size} moves",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .background(FitColors.surface)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete routine", tint = FitColors.textMuted, modifier = Modifier.size(15.dp))
                }
            }

            Text(
                text = routine.name,
                fontFamily = FitFonts.display,
                fontSize = 21.sp,
                color = FitColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (routine.description.isNotBlank()) {
                Text(
                    text = routine.description,
                    fontSize = 11.sp,
                    color = FitColors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                shape = RoundedCornerShape(50.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Start", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
internal fun SessionHistoryCard(
    session: WorkoutSession,
    onDelete: () -> Unit
) {
    val (accent, _) = routineMood(session.routineName)
    FitCard(cornerRadius = 22.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(session.routineName, fontFamily = FitFonts.display, fontSize = 19.sp, color = FitColors.textPrimary)
                    Text(
                        "${session.date} · ${session.durationMinutes} min · ${session.sets.size} sets · ${session.totalVolumeKg.roundToInt()} kg",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accent
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete session", tint = FitColors.textMuted, modifier = Modifier.size(17.dp))
                }
            }
            val grouped = session.sets.groupBy { it.exerciseName }
            grouped.forEach { (name, sets) ->
                val top = sets.maxByOrNull { it.weightKg }
                val topLabel = top?.let { "${FitFuelRepository.formatWeight(it.weightKg)} kg × ${it.reps}" } ?: ""
                Text(
                    text = "${sets.size}× $name  ·  best $topLabel",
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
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
                            fontFamily = FitFonts.display,
                            fontSize = 24.sp,
                            color = FitColors.textPrimary
                        )
                        Text(
                            text = "$completedCount / $totalSets sets done · Rest timer auto-starts",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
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
                shape = RoundedCornerShape(50.dp)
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
                    shape = RoundedCornerShape(50.dp)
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
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Finish Workout", fontWeight = FontWeight.Bold)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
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
                        .clip(RoundedCornerShape(12.dp))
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
                it.muscleGroup.contains(query, ignoreCase = true) ||
                it.equipment.contains(query, ignoreCase = true) ||
                it.aliases.contains(query, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("Add Exercise", fontFamily = FitFonts.display, fontSize = 23.sp, color = FitColors.textPrimary) },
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
                                .clip(RoundedCornerShape(12.dp))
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
        title = { Text("New Routine", fontFamily = FitFonts.display, fontSize = 23.sp, color = FitColors.textPrimary) },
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
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
            ) { Text("Create") }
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
        title = { Text("Start Rest Timer", fontFamily = FitFonts.display, fontSize = 23.sp, color = FitColors.textPrimary) },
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
