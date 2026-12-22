package com.fitfuel.app.data

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.roundToInt

class FitFuelRepository(context: Context) {
    private val db = FitFuelDatabase(context.applicationContext)
    private val prefs = context.applicationContext.getSharedPreferences("fitfuel_prefs", Context.MODE_PRIVATE)
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var lastStepPersistMillis = 0L
    @Volatile
    private var pendingStepPersist = false

    private val _selectedDate = MutableStateFlow(todayString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _goals = MutableStateFlow(loadGoals())
    val goals: StateFlow<DailyGoals> = _goals.asStateFlow()

    private val _uiPrefs = MutableStateFlow(loadUiPrefs())
    val uiPrefs: StateFlow<UiPreferences> = _uiPrefs.asStateFlow()

    private val _foods = MutableStateFlow<List<FoodItem>>(emptyList())
    val foods: StateFlow<List<FoodItem>> = _foods.asStateFlow()

    private val _mealEntries = MutableStateFlow<List<MealEntry>>(emptyList())
    val mealEntries: StateFlow<List<MealEntry>> = _mealEntries.asStateFlow()

    private val _weeklyCalories = MutableStateFlow<List<DailyNutritionSummary>>(emptyList())
    val weeklyCalories: StateFlow<List<DailyNutritionSummary>> = _weeklyCalories.asStateFlow()

    private val _todaySteps = MutableStateFlow(0)
    val todaySteps: StateFlow<Int> = _todaySteps.asStateFlow()

    private val _weeklySteps = MutableStateFlow<List<StepEntry>>(emptyList())
    val weeklySteps: StateFlow<List<StepEntry>> = _weeklySteps.asStateFlow()

    private val _hasStepSensor = MutableStateFlow(false)
    val hasStepSensor: StateFlow<Boolean> = _hasStepSensor.asStateFlow()

    private val _stepPermissionGranted = MutableStateFlow(false)
    val stepPermissionGranted: StateFlow<Boolean> = _stepPermissionGranted.asStateFlow()

    private val _streakDays = MutableStateFlow(0)
    val streakDays: StateFlow<Int> = _streakDays.asStateFlow()

    private val _exercises = MutableStateFlow<List<ExerciseItem>>(emptyList())
    val exercises: StateFlow<List<ExerciseItem>> = _exercises.asStateFlow()

    private val _routines = MutableStateFlow<List<WorkoutRoutine>>(emptyList())
    val routines: StateFlow<List<WorkoutRoutine>> = _routines.asStateFlow()

    private val _sessions = MutableStateFlow<List<WorkoutSession>>(emptyList())
    val sessions: StateFlow<List<WorkoutSession>> = _sessions.asStateFlow()

    private val _weights = MutableStateFlow<List<WeightEntry>>(emptyList())
    val weights: StateFlow<List<WeightEntry>> = _weights.asStateFlow()

    private val _activeWorkout = MutableStateFlow<ActiveWorkout?>(null)
    val activeWorkout: StateFlow<ActiveWorkout?> = _activeWorkout.asStateFlow()

    private val _restTimer = MutableStateFlow(RestTimerState())
    val restTimer: StateFlow<RestTimerState> = _restTimer.asStateFlow()

    private var nextSetTempId = 1L

    init {
        refreshAll()
    }

    fun todayString(): String = LocalDate.now().format(dateFormatter)

    private fun loadGoals(): DailyGoals = DailyGoals(
        calories = prefs.getInt("goal_calories", 2200),
        proteinG = prefs.getInt("goal_protein", 150),
        carbsG = prefs.getInt("goal_carbs", 230),
        fatG = prefs.getInt("goal_fat", 70)
    )

    private fun loadUiPrefs(): UiPreferences = UiPreferences(
        themePresetName = prefs.getString("theme_preset", "INK_PARCHMENT") ?: "INK_PARCHMENT",
        stepGoal = prefs.getInt("step_goal", 8000),
        displayName = prefs.getString("display_name", "") ?: ""
    )

    fun saveGoals(goals: DailyGoals) {
        val clean = DailyGoals(
            calories = goals.calories.coerceIn(800, 10000),
            proteinG = goals.proteinG.coerceIn(20, 500),
            carbsG = goals.carbsG.coerceIn(0, 1000),
            fatG = goals.fatG.coerceIn(10, 400)
        )
        prefs.edit()
            .putInt("goal_calories", clean.calories)
            .putInt("goal_protein", clean.proteinG)
            .putInt("goal_carbs", clean.carbsG)
            .putInt("goal_fat", clean.fatG)
            .apply()
        _goals.value = clean
    }

    fun saveUiPrefs(themePresetName: String? = null, stepGoal: Int? = null, displayName: String? = null) {
        val current = _uiPrefs.value
        val updated = UiPreferences(
            themePresetName = themePresetName ?: current.themePresetName,
            stepGoal = (stepGoal ?: current.stepGoal).coerceIn(1000, 50000),
            displayName = (displayName ?: current.displayName).trim().take(24)
        )
        prefs.edit()
            .putString("theme_preset", updated.themePresetName)
            .putInt("step_goal", updated.stepGoal)
            .putString("display_name", updated.displayName)
            .apply()
        _uiPrefs.value = updated
        // Update today's stored goal so charts reflect latest target
        val today = todayString()
        val currentSteps = db.getStepsForDate(today, updated.stepGoal).steps
        db.upsertSteps(today, currentSteps, updated.stepGoal)
        refreshSteps()
        refreshStreak()
    }

    fun refreshAll() {
        _foods.value = db.getAllFoods()
        _exercises.value = db.getAllExercises()
        _routines.value = db.getAllRoutines()
        _sessions.value = db.getAllWorkoutSessions()
        _weights.value = db.getWeightEntries()
        refreshNutrition()
        refreshSteps()
        refreshStreak()
    }

    fun refreshNutrition() {
        _mealEntries.value = db.getMealsForDate(_selectedDate.value)
        val last7Days = (6 downTo 0).map { offset ->
            LocalDate.now().minusDays(offset.toLong()).format(dateFormatter)
        }
        _weeklyCalories.value = db.getRecentDailySummaries(last7Days)
        refreshStreak()
    }

    fun refreshSteps() {
        val goal = _uiPrefs.value.stepGoal
        val today = todayString()
        _todaySteps.value = db.getStepsForDate(today, goal).steps
        val last7Days = (6 downTo 0).map { offset ->
            LocalDate.now().minusDays(offset.toLong()).format(dateFormatter)
        }
        _weeklySteps.value = db.getStepEntries(last7Days, goal)
    }

    private fun refreshStreak() {
        val activeDates = mutableSetOf<String>()
        activeDates.addAll(db.getAllDatesWithMeals())
        activeDates.addAll(_sessions.value.map { it.date })
        val stepThreshold = (_uiPrefs.value.stepGoal * 0.5f).roundToInt()
        _weeklySteps.value.filter { it.steps >= stepThreshold && it.steps > 0 }.forEach {
            activeDates.add(it.date)
        }

        var streak = 0
        var day = LocalDate.now()
        // If today has no log yet, still check streak ending yesterday
        if (!activeDates.contains(day.format(dateFormatter))) {
            day = day.minusDays(1)
        }
        while (activeDates.contains(day.format(dateFormatter))) {
            streak++
            day = day.minusDays(1)
        }
        _streakDays.value = streak
    }

    // Step Counter Sensor State
    fun setStepSensorState(available: Boolean, permissionGranted: Boolean) {
        _hasStepSensor.value = available
        _stepPermissionGranted.value = permissionGranted
    }

    fun recordSensorSteps(rawCumulativeSinceBoot: Long) {
        val today = todayString()
        val savedDate = prefs.getString("step_sensor_date", null)
        val lastRaw = prefs.getLong("step_last_raw", -1L)
        if (lastRaw < 0L) {
            // First ever reading: store baseline without adding old pre-install boot steps
            prefs.edit()
                .putString("step_sensor_date", today)
                .putLong("step_last_raw", rawCumulativeSinceBoot)
                .apply()
            return
        }
        val delta = if (rawCumulativeSinceBoot >= lastRaw) {
            rawCumulativeSinceBoot - lastRaw
        } else {
            // Device rebooted since last reading
            rawCumulativeSinceBoot
        }
        prefs.edit()
            .putString("step_sensor_date", today)
            .putLong("step_last_raw", rawCumulativeSinceBoot)
            .apply()

        if (delta > 0L) {
            val baseSteps = if (savedDate != null && savedDate != today) {
                db.getStepsForDate(today, _uiPrefs.value.stepGoal).steps
            } else {
                _todaySteps.value
            }
            val next = (baseSteps + delta.coerceAtMost(100_000L).toInt()).coerceAtLeast(0)
            _todaySteps.value = next
            pendingStepPersist = true
            val now = System.currentTimeMillis()
            // Throttle SQLite writes to at most once every 5s while walking (flushed immediately on pause)
            if (now - lastStepPersistMillis >= 5000L) {
                flushPendingSteps()
            }
        }
    }

    fun flushPendingSteps() {
        if (!pendingStepPersist) return
        pendingStepPersist = false
        lastStepPersistMillis = System.currentTimeMillis()
        val stepsSnapshot = _todaySteps.value
        val goalSnapshot = _uiPrefs.value.stepGoal
        val today = todayString()
        ioScope.launch {
            db.upsertSteps(today, stepsSnapshot, goalSnapshot)
            val last7Days = (6 downTo 0).map { offset ->
                LocalDate.now().minusDays(offset.toLong()).format(dateFormatter)
            }
            _weeklySteps.value = db.getStepEntries(last7Days, goalSnapshot)
            refreshStreak()
        }
    }

    fun addManualSteps(delta: Int) {
        val today = todayString()
        val goal = _uiPrefs.value.stepGoal
        val current = db.getStepsForDate(today, goal).steps
        val next = (current + delta).coerceAtLeast(0)
        db.upsertSteps(today, next, goal)
        refreshSteps()
        refreshStreak()
    }

    fun setStepsForToday(steps: Int) {
        val today = todayString()
        val goal = _uiPrefs.value.stepGoal
        db.upsertSteps(today, steps.coerceAtLeast(0), goal)
        refreshSteps()
        refreshStreak()
    }

    fun estimateStepCalories(steps: Int): Int {
        val weightKg = _weights.value.lastOrNull()?.weightKg ?: 70f
        return (steps * weightKg * 0.0005f).roundToInt()
    }

    fun estimateDistanceKm(steps: Int): Float = steps * 0.00076f

    fun workoutsThisWeekCount(): Int {
        val cutoff = LocalDate.now().minusDays(6).format(dateFormatter)
        return _sessions.value.count { it.date >= cutoff }
    }

    fun shiftSelectedDate(deltaDays: Long) {
        val current = LocalDate.parse(_selectedDate.value, dateFormatter)
        _selectedDate.value = current.plusDays(deltaDays).format(dateFormatter)
        refreshNutrition()
    }

    fun selectToday() {
        _selectedDate.value = todayString()
        refreshNutrition()
    }

    // Foods & Meals
    fun addCustomFood(food: FoodItem) {
        db.insertFood(food.copy(isCustom = true))
        _foods.value = db.getAllFoods()
    }

    fun deleteFood(id: Long) {
        db.deleteFood(id)
        _foods.value = db.getAllFoods()
    }

    fun logFood(food: FoodItem, mealType: MealType, grams: Float) {
        val ratio = (grams.coerceAtLeast(1f)) / food.servingGrams.coerceAtLeast(1f)
        db.insertMealEntry(
            MealEntry(
                date = _selectedDate.value,
                mealType = mealType,
                foodName = food.name,
                grams = grams.coerceAtLeast(1f),
                calories = (food.calories * ratio).roundToInt(),
                proteinG = food.proteinG * ratio,
                carbsG = food.carbsG * ratio,
                fatG = food.fatG * ratio
            )
        )
        refreshNutrition()
    }

    fun logQuickEntry(name: String, mealType: MealType, calories: Int, protein: Float, carbs: Float, fat: Float) {
        db.insertMealEntry(
            MealEntry(
                date = _selectedDate.value,
                mealType = mealType,
                foodName = name.ifBlank { "Quick Entry" },
                grams = 0f,
                calories = calories.coerceAtLeast(0),
                proteinG = protein.coerceAtLeast(0f),
                carbsG = carbs.coerceAtLeast(0f),
                fatG = fat.coerceAtLeast(0f)
            )
        )
        refreshNutrition()
    }

    fun deleteMealEntry(id: Long) {
        db.deleteMealEntry(id)
        refreshNutrition()
    }

    // Exercises & Routines
    fun addCustomExercise(name: String, muscleGroup: String, equipment: String) {
        db.insertExercise(ExerciseItem(name = name, muscleGroup = muscleGroup, equipment = equipment, isCustom = true))
        _exercises.value = db.getAllExercises()
    }

    fun deleteExercise(id: Long) {
        db.deleteExercise(id)
        _exercises.value = db.getAllExercises()
    }

    fun addRoutine(name: String, description: String, exerciseNames: List<String>) {
        if (name.isBlank() || exerciseNames.isEmpty()) return
        db.insertRoutine(WorkoutRoutine(name = name, description = description, exerciseNames = exerciseNames))
        _routines.value = db.getAllRoutines()
    }

    fun deleteRoutine(id: Long) {
        db.deleteRoutine(id)
        _routines.value = db.getAllRoutines()
    }

    // Active Workout Session
    private fun findPreviousBestText(exerciseName: String): Pair<String?, Pair<Float, Int>?> {
        val sets = _sessions.value
            .flatMap { it.sets }
            .filter { it.exerciseName.equals(exerciseName, ignoreCase = true) }
        if (sets.isEmpty()) return null to null
        val best = sets.maxByOrNull { it.weightKg * (1f + it.reps / 30f) } ?: return null to null
        val label = "${formatWeight(best.weightKg)} kg × ${best.reps}"
        return label to (best.weightKg to best.reps)
    }

    private fun muscleGroupFor(exerciseName: String): String {
        return _exercises.value.firstOrNull { it.name.equals(exerciseName, ignoreCase = true) }?.muscleGroup ?: "Other"
    }

    fun startWorkout(routineName: String, exerciseNames: List<String>) {
        val activeExercises = exerciseNames.map { exName ->
            val (hint, bestPair) = findPreviousBestText(exName)
            val defaultW = bestPair?.first?.let { formatWeight(it) } ?: ""
            val defaultR = bestPair?.second?.toString() ?: "10"
            ActiveExercise(
                exerciseName = exName,
                muscleGroup = muscleGroupFor(exName),
                sets = (1..3).map {
                    ActiveSet(
                        id = nextSetTempId++,
                        weightKg = defaultW,
                        reps = defaultR,
                        completed = false,
                        previousBest = hint
                    )
                }
            )
        }
        _activeWorkout.value = ActiveWorkout(
            routineName = routineName,
            startedAtMillis = System.currentTimeMillis(),
            exercises = activeExercises
        )
    }

    fun addExerciseToActiveWorkout(exercise: ExerciseItem) {
        val current = _activeWorkout.value ?: return
        val (hint, bestPair) = findPreviousBestText(exercise.name)
        val newEx = ActiveExercise(
            exerciseName = exercise.name,
            muscleGroup = exercise.muscleGroup,
            sets = listOf(
                ActiveSet(
                    id = nextSetTempId++,
                    weightKg = bestPair?.first?.let { formatWeight(it) } ?: "",
                    reps = bestPair?.second?.toString() ?: "10",
                    completed = false,
                    previousBest = hint
                )
            )
        )
        _activeWorkout.value = current.copy(exercises = current.exercises + newEx)
    }

    fun addSetToExercise(exerciseIndex: Int) {
        val current = _activeWorkout.value ?: return
        val list = current.exercises.toMutableList()
        if (exerciseIndex !in list.indices) return
        val target = list[exerciseIndex]
        val last = target.sets.lastOrNull()
        val newSet = ActiveSet(
            id = nextSetTempId++,
            weightKg = last?.weightKg.orEmpty(),
            reps = last?.reps ?: "10",
            completed = false,
            previousBest = last?.previousBest
        )
        list[exerciseIndex] = target.copy(sets = target.sets + newSet)
        _activeWorkout.value = current.copy(exercises = list)
    }

    fun removeSetFromExercise(exerciseIndex: Int, setId: Long) {
        val current = _activeWorkout.value ?: return
        val list = current.exercises.toMutableList()
        if (exerciseIndex !in list.indices) return
        val target = list[exerciseIndex]
        val updatedSets = target.sets.filterNot { it.id == setId }
        if (updatedSets.isEmpty()) {
            list.removeAt(exerciseIndex)
        } else {
            list[exerciseIndex] = target.copy(sets = updatedSets)
        }
        _activeWorkout.value = current.copy(exercises = list)
    }

    fun updateActiveSet(exerciseIndex: Int, setId: Long, weightKg: String? = null, reps: String? = null, completed: Boolean? = null) {
        val current = _activeWorkout.value ?: return
        val list = current.exercises.toMutableList()
        if (exerciseIndex !in list.indices) return
        val target = list[exerciseIndex]
        val updatedSets = target.sets.map { s ->
            if (s.id == setId) {
                s.copy(
                    weightKg = weightKg ?: s.weightKg,
                    reps = reps ?: s.reps,
                    completed = completed ?: s.completed
                )
            } else s
        }
        list[exerciseIndex] = target.copy(sets = updatedSets)
        _activeWorkout.value = current.copy(exercises = list)

        if (completed == true) {
            startRestTimer(_restTimer.value.totalSeconds.coerceAtLeast(30))
        }
    }

    fun finishActiveWorkout(): Boolean {
        val current = _activeWorkout.value ?: return false
        val completedLogs = mutableListOf<WorkoutSetLog>()
        current.exercises.forEach { ex ->
            var setNum = 1
            ex.sets.forEach { s ->
                val w = s.weightKg.toFloatOrNull() ?: 0f
                val r = s.reps.toIntOrNull() ?: 0
                if (s.completed && r > 0) {
                    completedLogs.add(
                        WorkoutSetLog(
                            exerciseName = ex.exerciseName,
                            setNumber = setNum++,
                            weightKg = w.coerceAtLeast(0f),
                            reps = r
                        )
                    )
                }
            }
        }
        if (completedLogs.isEmpty()) {
            return false
        }
        val durationMin = max(1, ((System.currentTimeMillis() - current.startedAtMillis) / 60000L).toInt())
        val totalVolume = completedLogs.sumOf { (it.weightKg * it.reps).toDouble() }.toFloat()
        db.insertWorkoutSession(
            WorkoutSession(
                date = todayString(),
                routineName = current.routineName,
                durationMinutes = durationMin,
                totalVolumeKg = totalVolume,
                sets = completedLogs
            )
        )
        _activeWorkout.value = null
        dismissRestTimer()
        _sessions.value = db.getAllWorkoutSessions()
        refreshStreak()
        return true
    }

    fun discardActiveWorkout() {
        _activeWorkout.value = null
        dismissRestTimer()
    }

    fun deleteSession(sessionId: Long) {
        db.deleteWorkoutSession(sessionId)
        _sessions.value = db.getAllWorkoutSessions()
        refreshStreak()
    }

    // Rest Timer
    fun startRestTimer(seconds: Int = _restTimer.value.totalSeconds) {
        val clamped = seconds.coerceIn(15, 600)
        _restTimer.value = RestTimerState(
            remainingSeconds = clamped,
            totalSeconds = clamped,
            isRunning = true,
            isVisible = true
        )
    }

    fun tickRestTimer() {
        val t = _restTimer.value
        if (!t.isRunning) return
        if (t.remainingSeconds <= 1) {
            _restTimer.value = t.copy(remainingSeconds = 0, isRunning = false)
        } else {
            _restTimer.value = t.copy(remainingSeconds = t.remainingSeconds - 1)
        }
    }

    fun toggleRestTimerPause() {
        val t = _restTimer.value
        if (!t.isVisible) return
        if (t.remainingSeconds == 0) {
            _restTimer.value = t.copy(remainingSeconds = t.totalSeconds, isRunning = true)
        } else {
            _restTimer.value = t.copy(isRunning = !t.isRunning)
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        val t = _restTimer.value
        val nextRemaining = (t.remainingSeconds + deltaSeconds).coerceIn(0, 600)
        val nextTotal = max(t.totalSeconds, nextRemaining)
        _restTimer.value = t.copy(
            remainingSeconds = nextRemaining,
            totalSeconds = nextTotal.coerceAtLeast(15),
            isVisible = true
        )
    }

    fun resetRestTimer() {
        val t = _restTimer.value
        _restTimer.value = t.copy(remainingSeconds = t.totalSeconds, isRunning = true, isVisible = true)
    }

    fun dismissRestTimer() {
        _restTimer.value = _restTimer.value.copy(isRunning = false, isVisible = false)
    }

    // Weight Tracking
    fun logWeight(weightKg: Float, date: String = todayString()) {
        if (weightKg <= 0f) return
        db.upsertWeightEntry(date, weightKg)
        _weights.value = db.getWeightEntries()
    }

    fun deleteWeightEntry(id: Long) {
        db.deleteWeightEntry(id)
        _weights.value = db.getWeightEntries()
    }

    // Progress & PRs
    fun computePersonalRecords(): List<ExercisePR> {
        val byExercise = mutableMapOf<String, ExercisePR>()
        _sessions.value.forEach { session ->
            session.sets.forEach { s ->
                val e1rm = if (s.reps <= 1) s.weightKg else s.weightKg * (1f + s.reps / 30f)
                val existing = byExercise[s.exerciseName]
                if (existing == null || s.weightKg > existing.maxWeightKg || (s.weightKg == existing.maxWeightKg && s.reps > existing.maxWeightReps)) {
                    byExercise[s.exerciseName] = ExercisePR(
                        exerciseName = s.exerciseName,
                        maxWeightKg = s.weightKg,
                        maxWeightReps = s.reps,
                        estimatedOneRmKg = max(e1rm, existing?.estimatedOneRmKg ?: 0f),
                        bestDate = session.date
                    )
                } else if (e1rm > existing.estimatedOneRmKg) {
                    byExercise[s.exerciseName] = existing.copy(estimatedOneRmKg = e1rm)
                }
            }
        }
        return byExercise.values.sortedByDescending { it.maxWeightKg }
    }

    fun getExerciseHistory(exerciseName: String): List<ExerciseHistoryPoint> {
        return _sessions.value
            .sortedBy { it.id }
            .mapNotNull { session ->
                val sets = session.sets.filter { it.exerciseName == exerciseName }
                if (sets.isEmpty()) null
                else ExerciseHistoryPoint(
                    date = session.date,
                    topWeightKg = sets.maxOf { it.weightKg },
                    totalVolumeKg = sets.sumOf { (it.weightKg * it.reps).toDouble() }.toFloat()
                )
            }
    }

    companion object {
        fun formatWeight(value: Float): String {
            return if (value % 1f == 0f) value.toInt().toString()
            else String.format(java.util.Locale.US, "%.1f", value)
        }
    }
}
