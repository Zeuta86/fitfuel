package com.fitfuel.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import com.fitfuel.app.data.core.ApiKeyStore
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.core.ApiSettings
import com.fitfuel.app.data.core.JsonAssetLoader
import com.fitfuel.app.data.remote.CloudSyncManager
import com.fitfuel.app.data.remote.CloudSyncUiState
import com.fitfuel.app.data.remote.ExerciseDatasetAdapters
import com.fitfuel.app.data.remote.GeminiClient
import com.fitfuel.app.data.remote.NihDsldClient
import com.fitfuel.app.data.remote.NihOdsClient
import com.fitfuel.app.data.remote.OpenBeautyFactsClient
import com.fitfuel.app.data.remote.OpenFoodFactsClient
import com.fitfuel.app.data.remote.UsdaFdcClient
import com.fitfuel.app.data.rules.SkincareRuleEngine
import com.fitfuel.app.data.rules.SupplementContextBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.roundToInt

class FitFuelRepository(context: Context) {
    private val appContext = context.applicationContext
    private val db = FitFuelDatabase(appContext)
    private val keyStore = ApiKeyStore(appContext)
    private val prefs = appContext.getSharedPreferences("fitfuel_prefs", Context.MODE_PRIVATE)
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val cloudSync = CloudSyncManager(appContext)
    val cloudSyncState: StateFlow<CloudSyncUiState> = cloudSync.state
    private var autoSyncJob: Job? = null

    @Volatile private var lastStepPersistMillis = 0L
    @Volatile private var pendingStepPersist = false

    private val _selectedDate = MutableStateFlow(todayString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _goals = MutableStateFlow(loadGoals())
    val goals: StateFlow<DailyGoals> = _goals.asStateFlow()

    private val _uiPrefs = MutableStateFlow(loadUiPrefs())
    val uiPrefs: StateFlow<UiPreferences> = _uiPrefs.asStateFlow()

    private val _apiSettings = MutableStateFlow(keyStore.load())
    val apiSettings: StateFlow<ApiSettings> = _apiSettings.asStateFlow()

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

    private val _healthConnectConnected = MutableStateFlow(false)
    val healthConnectConnected: StateFlow<Boolean> = _healthConnectConnected.asStateFlow()

    private val _stepSyncStatus = MutableStateFlow<String?>(null)
    val stepSyncStatus: StateFlow<String?> = _stepSyncStatus.asStateFlow()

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

    // Module 3: Skincare
    private val _skincareRules = MutableStateFlow<List<SkincareRule>>(emptyList())
    val skincareRules: StateFlow<List<SkincareRule>> = _skincareRules.asStateFlow()

    private val _skincareProducts = MutableStateFlow<List<SkincareProduct>>(emptyList())
    val skincareProducts: StateFlow<List<SkincareProduct>> = _skincareProducts.asStateFlow()

    // Module 4: Supplements
    private val _supplements = MutableStateFlow<List<SupplementEntry>>(emptyList())
    val supplements: StateFlow<List<SupplementEntry>> = _supplements.asStateFlow()

    private val _nihOdsSheets = MutableStateFlow<List<NihOdsSheet>>(emptyList())
    val nihOdsSheets: StateFlow<List<NihOdsSheet>> = _nihOdsSheets.asStateFlow()

    private val _dsldLabels = MutableStateFlow<List<DsldLabelRecord>>(emptyList())
    val dsldLabels: StateFlow<List<DsldLabelRecord>> = _dsldLabels.asStateFlow()

    private val _supplementQaLogs = MutableStateFlow<List<SupplementQaEntry>>(emptyList())
    val supplementQaLogs: StateFlow<List<SupplementQaEntry>> = _supplementQaLogs.asStateFlow()

    private val _takenSupplementsToday = MutableStateFlow<Set<Long>>(emptySet())
    val takenSupplementsToday: StateFlow<Set<Long>> = _takenSupplementsToday.asStateFlow()

    // v1.5.0: Daily Skincare Checklist, Skin Check-in Mood, Hydration & Sleep
    private val _takenSkincareToday = MutableStateFlow<Set<Long>>(emptySet())
    val takenSkincareToday: StateFlow<Set<Long>> = _takenSkincareToday.asStateFlow()

    private val _skinMoodToday = MutableStateFlow("")
    val skinMoodToday: StateFlow<String> = _skinMoodToday.asStateFlow()

    private val _waterMlToday = MutableStateFlow(0)
    val waterMlToday: StateFlow<Int> = _waterMlToday.asStateFlow()

    private val _waterGoalMl = MutableStateFlow(2500)
    val waterGoalMl: StateFlow<Int> = _waterGoalMl.asStateFlow()

    private val _sleepHoursToday = MutableStateFlow(7.0f)
    val sleepHoursToday: StateFlow<Float> = _sleepHoursToday.asStateFlow()

    // v1.5.1: Quick 1-tap gym visit check-ins (counted alongside logged workout sessions)
    private val _gymCheckInDates = MutableStateFlow<Set<String>>(emptySet())
    val gymCheckInDates: StateFlow<Set<String>> = _gymCheckInDates.asStateFlow()

    // v1.7.0: First-launch welcome & sign-in completion flag
    private val _hasCompletedOnboarding = MutableStateFlow(prefs.getBoolean("onboarding_done", false))
    val hasCompletedOnboarding: StateFlow<Boolean> = _hasCompletedOnboarding.asStateFlow()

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

    private fun loadUiPrefs(): UiPreferences {
        if (!prefs.getBoolean("v3_coastal_default_applied", false)) {
            prefs.edit()
                .putString("theme_preset", "COASTAL_SUNNY")
                .putBoolean("v3_coastal_default_applied", true)
                .apply()
        }
        return UiPreferences(
            themePresetName = prefs.getString("theme_preset", "COASTAL_SUNNY") ?: "COASTAL_SUNNY",
            stepGoal = prefs.getInt("step_goal", 8000),
            displayName = prefs.getString("display_name", "") ?: "",
            avatarId = prefs.getString("avatar_id", "wave_bot") ?: "wave_bot",
            avatarPhotoPath = prefs.getString("avatar_photo_path", "") ?: ""
        )
    }

    fun saveApiSettings(geminiKey: String, geminiModel: String, usdaKey: String, exerciseDbUrl: String) {
        keyStore.save(geminiKey, geminiModel, usdaKey, exerciseDbUrl)
        _apiSettings.value = keyStore.load()
    }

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
        scheduleAutoSync()
    }

    fun saveUiPrefs(
        themePresetName: String? = null,
        stepGoal: Int? = null,
        displayName: String? = null,
        avatarId: String? = null,
        avatarPhotoPath: String? = null,
        clearAvatarPhoto: Boolean = false
    ) {
        val current = _uiPrefs.value
        val nextPhotoPath = when {
            clearAvatarPhoto -> {
                if (current.avatarPhotoPath.isNotBlank()) runCatching { File(current.avatarPhotoPath).delete() }
                ""
            }
            avatarPhotoPath != null -> avatarPhotoPath
            else -> current.avatarPhotoPath
        }
        val updated = UiPreferences(
            themePresetName = themePresetName ?: current.themePresetName,
            stepGoal = (stepGoal ?: current.stepGoal).coerceIn(1000, 50000),
            displayName = (displayName ?: current.displayName).trim().take(24),
            avatarId = avatarId ?: current.avatarId,
            avatarPhotoPath = nextPhotoPath
        )
        prefs.edit()
            .putString("theme_preset", updated.themePresetName)
            .putInt("step_goal", updated.stepGoal)
            .putString("display_name", updated.displayName)
            .putString("avatar_id", updated.avatarId)
            .putString("avatar_photo_path", updated.avatarPhotoPath)
            .apply()
        _uiPrefs.value = updated
        val today = todayString()
        val currentSteps = db.getStepsForDate(today, updated.stepGoal).steps
        db.upsertSteps(today, currentSteps, updated.stepGoal)
        refreshSteps()
        refreshStreak()
        scheduleAutoSync()
    }

    suspend fun saveAvatarPhotoFromUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = appContext.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext false
            val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: return@withContext false
            val maxDim = 320
            val scale = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
            val targetW = (original.width * scale).toInt().coerceAtLeast(1)
            val targetH = (original.height * scale).toInt().coerceAtLeast(1)
            val resized = if (scale < 1f) Bitmap.createScaledBitmap(original, targetW, targetH, true) else original
            val outFile = File(appContext.filesDir, "profile_avatar.jpg")
            FileOutputStream(outFile).use { out ->
                resized.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            if (resized !== original) resized.recycle()
            original.recycle()
            withContext(Dispatchers.Main) {
                saveUiPrefs(avatarId = "photo", avatarPhotoPath = outFile.absolutePath)
            }
            true
        }.getOrDefault(false)
    }

    fun refreshAll() {
        _foods.value = db.getAllFoods()
        _exercises.value = db.getAllExercises()
        _routines.value = db.getAllRoutines()
        _sessions.value = db.getAllWorkoutSessions()
        _weights.value = db.getWeightEntries()
        _skincareRules.value = db.getAllSkincareRules()
        _skincareProducts.value = db.getAllSkincareProducts()
        _supplements.value = db.getAllSupplements()
        _nihOdsSheets.value = db.getAllNihOdsSheets()
        _dsldLabels.value = db.getAllDsldLabels()
        _supplementQaLogs.value = db.getSupplementQaLogs()
        _takenSupplementsToday.value = loadTakenSupplementsToday()
        _takenSkincareToday.value = loadTakenSkincareToday()
        _skinMoodToday.value = prefs.getString("skin_mood_${todayString()}", "").orEmpty()
        _waterMlToday.value = prefs.getInt("water_ml_${todayString()}", 0)
        _waterGoalMl.value = prefs.getInt("water_goal_ml", 2500)
        _sleepHoursToday.value = prefs.getFloat("sleep_hrs_${todayString()}", 7.0f)
        _gymCheckInDates.value = loadGymCheckInDates()
        refreshNutrition()
        refreshSteps()
        refreshStreak()
    }

    fun refreshNutrition() {
        _mealEntries.value = db.getMealsForDate(_selectedDate.value)
        val last7Days = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()).format(dateFormatter) }
        _weeklyCalories.value = db.getRecentDailySummaries(last7Days)
        refreshStreak()
    }

    fun refreshSteps() {
        val goal = _uiPrefs.value.stepGoal
        val today = todayString()
        _todaySteps.value = db.getStepsForDate(today, goal).steps
        val last7Days = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()).format(dateFormatter) }
        _weeklySteps.value = db.getStepEntries(last7Days, goal)
    }

    private fun refreshStreak() {
        val activeDates = mutableSetOf<String>()
        activeDates.addAll(db.getAllDatesWithMeals())
        activeDates.addAll(_sessions.value.map { it.date })
        activeDates.addAll(_gymCheckInDates.value)
        val stepThreshold = (_uiPrefs.value.stepGoal * 0.5f).roundToInt()
        _weeklySteps.value.filter { it.steps >= stepThreshold && it.steps > 0 }.forEach { activeDates.add(it.date) }

        var streak = 0
        var day = LocalDate.now()
        if (!activeDates.contains(day.format(dateFormatter))) day = day.minusDays(1)
        while (activeDates.contains(day.format(dateFormatter))) {
            streak++
            day = day.minusDays(1)
        }
        _streakDays.value = streak
    }

    // Step Counter
    fun setStepSensorState(available: Boolean, permissionGranted: Boolean) {
        _hasStepSensor.value = available
        _stepPermissionGranted.value = permissionGranted
    }

    fun setHealthConnectConnected(connected: Boolean) {
        _healthConnectConnected.value = connected
    }

    /**
     * Pulls exact deduplicated daily step counts from Google Fit / Samsung Health /
     * Fitbit via Android Health Connect and persists them into SQLite for charts.
     */
    suspend fun syncHealthConnectSteps(): Boolean = withContext(Dispatchers.IO) {
        val map = HealthConnectStepsManager.readLast7DaysSteps(appContext)
        if (map == null) {
            _healthConnectConnected.value = false
            return@withContext false
        }
        _healthConnectConnected.value = true
        val goal = _uiPrefs.value.stepGoal
        map.forEach { (date, count) ->
            // Keep whichever is higher on today if user added manual steps, else trust Health Connect
            db.upsertSteps(date, count, goal)
        }
        refreshSteps()
        refreshStreak()
        val todayCount = map[todayString()] ?: 0
        _stepSyncStatus.value = "Synced $todayCount steps from Health Connect"
        true
    }

    fun clearStepSyncStatus() {
        _stepSyncStatus.value = null
    }

    fun recordSensorSteps(rawCumulativeSinceBoot: Long) {
        // When Health Connect is actively syncing steps from Google Fit, avoid double-counting hardware deltas
        if (_healthConnectConnected.value) return
        val today = todayString()
        val savedDate = prefs.getString("step_sensor_date", null)
        val lastRaw = prefs.getLong("step_last_raw", -1L)
        if (lastRaw < 0L) {
            prefs.edit().putString("step_sensor_date", today).putLong("step_last_raw", rawCumulativeSinceBoot).apply()
            return
        }
        val delta = if (rawCumulativeSinceBoot >= lastRaw) rawCumulativeSinceBoot - lastRaw else rawCumulativeSinceBoot
        prefs.edit().putString("step_sensor_date", today).putLong("step_last_raw", rawCumulativeSinceBoot).apply()
        if (delta > 0L) {
            val baseSteps = if (savedDate != null && savedDate != today) db.getStepsForDate(today, _uiPrefs.value.stepGoal).steps else _todaySteps.value
            _todaySteps.value = (baseSteps + delta.coerceAtMost(100_000L).toInt()).coerceAtLeast(0)
            pendingStepPersist = true
            if (System.currentTimeMillis() - lastStepPersistMillis >= 5000L) flushPendingSteps()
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
            val last7Days = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()).format(dateFormatter) }
            _weeklySteps.value = db.getStepEntries(last7Days, goalSnapshot)
            refreshStreak()
        }
    }

    fun addManualSteps(delta: Int) {
        val today = todayString()
        val goal = _uiPrefs.value.stepGoal
        val next = (db.getStepsForDate(today, goal).steps + delta).coerceAtLeast(0)
        db.upsertSteps(today, next, goal)
        refreshSteps()
        refreshStreak()
        scheduleAutoSync()
    }

    fun setStepsForToday(steps: Int) {
        val today = todayString()
        db.upsertSteps(today, steps.coerceAtLeast(0), _uiPrefs.value.stepGoal)
        refreshSteps()
        refreshStreak()
        scheduleAutoSync()
    }

    fun estimateStepCalories(steps: Int): Int {
        val weightKg = _weights.value.lastOrNull()?.weightKg ?: 70f
        return (steps * weightKg * 0.0005f).roundToInt()
    }

    fun estimateDistanceKm(steps: Int): Float = steps * 0.00076f

    fun workoutsThisWeekCount(): Int {
        val cutoff = LocalDate.now().minusDays(6).format(dateFormatter)
        val sessionDates = _sessions.value.filter { it.date >= cutoff }.map { it.date }.toSet()
        val checkIns = _gymCheckInDates.value.filter { it >= cutoff }.toSet()
        return (sessionDates + checkIns).size
    }

    private fun loadGymCheckInDates(): Set<String> {
        val raw = prefs.getString("gym_check_in_dates", "").orEmpty()
        if (raw.isBlank()) return emptySet()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    fun toggleGymCheckIn(date: String = todayString()) {
        val next = _gymCheckInDates.value.toMutableSet()
        if (!next.add(date)) next.remove(date)
        _gymCheckInDates.value = next
        prefs.edit().putString("gym_check_in_dates", next.sorted().joinToString(",")).apply()
        refreshStreak()
        scheduleAutoSync()
    }

    fun shiftSelectedDate(deltaDays: Long) {
        _selectedDate.value = LocalDate.parse(_selectedDate.value, dateFormatter).plusDays(deltaDays).format(dateFormatter)
        refreshNutrition()
    }

    fun selectToday() {
        _selectedDate.value = todayString()
        refreshNutrition()
    }

    // --- Module 1: Foods, OFF, USDA FDC & NL Meal Parser ---
    fun addCustomFood(food: FoodItem) {
        db.insertFood(food.copy(isCustom = true, source = "custom"))
        _foods.value = db.getAllFoods()
    }

    fun saveImportedFood(food: FoodItem): Long {
        val id = db.insertFood(food)
        _foods.value = db.getAllFoods()
        return id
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
        scheduleAutoSync()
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
        scheduleAutoSync()
    }

    fun deleteMealEntry(id: Long) {
        db.deleteMealEntry(id)
        refreshNutrition()
        scheduleAutoSync()
    }

    fun restoreMealEntry(entry: MealEntry) {
        db.insertMealEntry(entry)
        refreshNutrition()
        scheduleAutoSync()
    }

    suspend fun lookupOffBarcode(barcode: String): ApiResult<FoodItem> = withContext(Dispatchers.IO) {
        val clean = barcode.trim()
        if (clean.isNotEmpty()) {
            db.getCachedFoodBarcode(clean)?.let { cachedJson ->
                val parsed = OpenFoodFactsClient.parseProductResponse(cachedJson, clean)
                if (parsed is ApiResult.Success) return@withContext ApiResult.Success(parsed.data, fromCache = true)
            }
        }
        when (val res = OpenFoodFactsClient.lookupBarcode(clean, _apiSettings.value.userAgent)) {
            is ApiResult.Success -> {
                val (item, rawJson) = res.data
                if (item.barcode.isNotBlank()) db.cacheFoodBarcode(item.barcode, "off", rawJson)
                ApiResult.Success(item)
            }
            is ApiResult.InvalidCode -> res
            is ApiResult.Offline -> res
            is ApiResult.RateLimited -> res
            is ApiResult.Error -> res
        }
    }

    fun loadOffFixture(valid: Boolean): ApiResult<FoodItem> {
        val path = if (valid) "data/fixtures/off_sample_ok.json" else "data/fixtures/off_sample_invalid.json"
        return OpenFoodFactsClient.parseProductResponse(JsonAssetLoader.readAssetText(appContext, path))
    }

    suspend fun searchOffByName(query: String): ApiResult<List<FoodItem>> = withContext(Dispatchers.IO) {
        OpenFoodFactsClient.searchByName(query, _apiSettings.value.userAgent)
    }

    suspend fun searchUsdaFoods(query: String): ApiResult<List<FoodItem>> = withContext(Dispatchers.IO) {
        UsdaFdcClient.searchFoods(query, _apiSettings.value.effectiveUsdaKey)
    }

    fun loadUsdaFixture(): ApiResult<List<FoodItem>> {
        val raw = JsonAssetLoader.readAssetText(appContext, "data/fixtures/usda_sample.json")
        return UsdaFdcClient.parseFoodsJson(raw)
    }

    suspend fun importFoodsText(rawText: String, isCsv: Boolean): ApiResult<Int> = withContext(Dispatchers.IO) {
        val parsed = if (isCsv) UsdaFdcClient.parseFoodsCsv(rawText) else UsdaFdcClient.parseFoodsJson(rawText)
        when (parsed) {
            is ApiResult.Success -> {
                val added = db.upsertFoodsBulk(parsed.data)
                _foods.value = db.getAllFoods()
                ApiResult.Success(added)
            }
            is ApiResult.InvalidCode -> parsed
            is ApiResult.Offline -> parsed
            is ApiResult.RateLimited -> parsed
            is ApiResult.Error -> parsed
        }
    }

    /**
     * Parses free-text meal descriptions using Gemini (when key set) or a local regex fallback,
     * then matches items strictly against SQLite and computes ALL calories/macros in Kotlin.
     */
    suspend fun parseAndMatchMealText(text: String): Pair<List<ResolvedMealSuggestion>, String> = withContext(Dispatchers.IO) {
        val settings = _apiSettings.value
        val intentsResult = if (settings.hasGeminiKey) GeminiClient.parseMealText(settings, text) else null
        val (intents, modeNote) = when (intentsResult) {
            is ApiResult.Success -> intentsResult.data to "Parsed by Gemini · numbers computed locally from SQLite"
            else -> parseMealTextOffline(text) to if (settings.hasGeminiKey) "Fallback local parser · numbers from SQLite" else "Offline local parser · numbers from SQLite"
        }
        val catalog = _foods.value
        val resolved = intents.mapNotNull { intent ->
            val matched = findBestFoodMatch(intent.query, catalog) ?: return@mapNotNull null
            val grams = when (intent.amountUnit.lowercase()) {
                "katori", "bowl" -> intent.amountValue * matched.katoriGrams.coerceAtLeast(50f)
                "piece", "roti", "phulka", "paratha", "egg", "idli", "dosa" -> intent.amountValue * matched.servingGrams.coerceAtLeast(15f)
                "ml" -> intent.amountValue
                else -> if (intent.amountValue <= 6f && matched.servingGrams > 15f) intent.amountValue * matched.servingGrams else intent.amountValue
            }.coerceAtLeast(1f)
            val ratio = grams / matched.servingGrams.coerceAtLeast(1f)
            ResolvedMealSuggestion(
                intent = intent,
                matchedFood = matched,
                computedGrams = grams,
                computedCalories = (matched.calories * ratio).roundToInt(),
                computedProteinG = matched.proteinG * ratio,
                computedCarbsG = matched.carbsG * ratio,
                computedFatG = matched.fatG * ratio
            )
        }
        resolved to modeNote
    }

    private fun parseMealTextOffline(text: String): List<ParsedMealIntent> {
        val chunks = text.split(Regex("[,;\\n]|\\band\\b|\\+", RegexOption.IGNORE_CASE))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val pattern = Regex("^(\\d+(?:\\.\\d+)?)\\s*(katori|bowl|g|gm|grams|ml|piece|roti|phulka|paratha|idli|dosa|eggs?)?\\s*(.*)$", RegexOption.IGNORE_CASE)
        return chunks.mapNotNull { chunk ->
            val m = pattern.find(chunk)
            if (m != null) {
                val qty = m.groupValues[1].toFloatOrNull() ?: 1f
                val unit = m.groupValues[2].lowercase().ifEmpty { "piece" }
                val q = m.groupValues[3].trim().ifEmpty { chunk }
                ParsedMealIntent(q, qty, unit)
            } else {
                ParsedMealIntent(chunk, 1f, "katori")
            }
        }
    }

    private fun findBestFoodMatch(query: String, catalog: List<FoodItem>): FoodItem? {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return null
        val tokens = q.split(Regex("\\s+")).filter { it.length >= 2 }
        return catalog.maxByOrNull { f ->
            val name = f.name.lowercase()
            var score = 0
            if (name == q) score += 100
            if (name.contains(q)) score += 40
            if (f.source == "indian_homemade") score += 8
            tokens.forEach { t -> if (name.contains(t)) score += 12 }
            score
        }?.takeIf { f ->
            val name = f.name.lowercase()
            name.contains(q) || tokens.any { name.contains(it) }
        }
    }

    // --- Module 2: Exercises, Datasets & Routines ---
    fun addCustomExercise(name: String, muscleGroup: String, equipment: String) {
        db.insertExercise(ExerciseItem(name = name, muscleGroup = muscleGroup, equipment = equipment, isCustom = true, source = "custom"))
        _exercises.value = db.getAllExercises()
    }

    fun deleteExercise(id: Long) {
        db.deleteExercise(id)
        _exercises.value = db.getAllExercises()
    }

    suspend fun importExerciseDataset(source: String, rawText: String, isCsv: Boolean = false): ApiResult<Int> = withContext(Dispatchers.IO) {
        val parsed = when (source) {
            "repdb" -> ExerciseDatasetAdapters.parseRepDbJson(rawText)
            "movekit" -> if (isCsv) ExerciseDatasetAdapters.parseMoveKitCsv(rawText) else ExerciseDatasetAdapters.parseMoveKitJson(rawText)
            "exercisedb" -> ExerciseDatasetAdapters.parseExerciseDbJson(rawText)
            else -> ApiResult.InvalidCode("Unknown exercise dataset source.")
        }
        when (parsed) {
            is ApiResult.Success -> {
                val added = db.upsertExercisesBulk(parsed.data)
                _exercises.value = db.getAllExercises()
                ApiResult.Success(added)
            }
            is ApiResult.InvalidCode -> parsed
            is ApiResult.Offline -> parsed
            is ApiResult.RateLimited -> parsed
            is ApiResult.Error -> parsed
        }
    }

    suspend fun loadExerciseFixtures(): Int = withContext(Dispatchers.IO) {
        var added = 0
        val rep = ExerciseDatasetAdapters.parseRepDbJson(JsonAssetLoader.readAssetText(appContext, "data/fixtures/repdb_sample.json"))
        if (rep is ApiResult.Success) added += db.upsertExercisesBulk(rep.data)
        val mk = ExerciseDatasetAdapters.parseMoveKitJson(JsonAssetLoader.readAssetText(appContext, "data/fixtures/movekit_sample.json"))
        if (mk is ApiResult.Success) added += db.upsertExercisesBulk(mk.data)
        val edb = ExerciseDatasetAdapters.parseExerciseDbJson(JsonAssetLoader.readAssetText(appContext, "data/fixtures/exercisedb_sample.json"))
        if (edb is ApiResult.Success) added += db.upsertExercisesBulk(edb.data)
        _exercises.value = db.getAllExercises()
        added
    }

    suspend fun fetchSelfHostedExerciseDb(query: String): ApiResult<Int> = withContext(Dispatchers.IO) {
        when (val res = ExerciseDatasetAdapters.fetchSelfHostedExerciseDb(_apiSettings.value.exerciseDbBaseUrl, query)) {
            is ApiResult.Success -> {
                val added = db.upsertExercisesBulk(res.data)
                _exercises.value = db.getAllExercises()
                ApiResult.Success(added)
            }
            is ApiResult.InvalidCode -> res
            is ApiResult.Offline -> res
            is ApiResult.RateLimited -> res
            is ApiResult.Error -> res
        }
    }

    fun addRoutine(name: String, description: String, exerciseNames: List<String>) {
        if (name.isBlank() || exerciseNames.isEmpty()) return
        db.insertRoutine(WorkoutRoutine(name = name, description = description, exerciseNames = exerciseNames))
        _routines.value = db.getAllRoutines()
        scheduleAutoSync()
    }

    fun deleteRoutine(id: Long) {
        db.deleteRoutine(id)
        _routines.value = db.getAllRoutines()
        scheduleAutoSync()
    }

    // Active Workout Session
    private fun findPreviousBestText(exerciseName: String): Pair<String?, Pair<Float, Int>?> {
        val sets = _sessions.value.flatMap { it.sets }.filter { it.exerciseName.equals(exerciseName, ignoreCase = true) }
        if (sets.isEmpty()) return null to null
        val best = sets.maxByOrNull { it.weightKg * (1f + it.reps / 30f) } ?: return null to null
        return "${formatWeight(best.weightKg)} kg × ${best.reps}" to (best.weightKg to best.reps)
    }

    private fun muscleGroupFor(exerciseName: String): String =
        _exercises.value.firstOrNull { it.name.equals(exerciseName, ignoreCase = true) }?.muscleGroup ?: "Other"

    fun startWorkout(routineName: String, exerciseNames: List<String>) {
        val activeExercises = exerciseNames.map { exName ->
            val (hint, bestPair) = findPreviousBestText(exName)
            val defaultW = bestPair?.first?.let { formatWeight(it) } ?: ""
            val defaultR = bestPair?.second?.toString() ?: "10"
            ActiveExercise(exName, muscleGroupFor(exName), (1..3).map { ActiveSet(nextSetTempId++, defaultW, defaultR, false, hint) })
        }
        _activeWorkout.value = ActiveWorkout(routineName, System.currentTimeMillis(), activeExercises)
    }

    fun addExerciseToActiveWorkout(exercise: ExerciseItem) {
        val current = _activeWorkout.value ?: return
        val (hint, bestPair) = findPreviousBestText(exercise.name)
        val newEx = ActiveExercise(
            exercise.name,
            exercise.muscleGroup,
            listOf(ActiveSet(nextSetTempId++, bestPair?.first?.let { formatWeight(it) } ?: "", bestPair?.second?.toString() ?: "10", false, hint))
        )
        _activeWorkout.value = current.copy(exercises = current.exercises + newEx)
    }

    fun addSetToExercise(exerciseIndex: Int) {
        val current = _activeWorkout.value ?: return
        val list = current.exercises.toMutableList()
        if (exerciseIndex !in list.indices) return
        val target = list[exerciseIndex]
        val last = target.sets.lastOrNull()
        list[exerciseIndex] = target.copy(sets = target.sets + ActiveSet(nextSetTempId++, last?.weightKg.orEmpty(), last?.reps ?: "10", false, last?.previousBest))
        _activeWorkout.value = current.copy(exercises = list)
    }

    fun removeSetFromExercise(exerciseIndex: Int, setId: Long) {
        val current = _activeWorkout.value ?: return
        val list = current.exercises.toMutableList()
        if (exerciseIndex !in list.indices) return
        val target = list[exerciseIndex]
        val updatedSets = target.sets.filterNot { it.id == setId }
        if (updatedSets.isEmpty()) list.removeAt(exerciseIndex) else list[exerciseIndex] = target.copy(sets = updatedSets)
        _activeWorkout.value = current.copy(exercises = list)
    }

    fun updateActiveSet(exerciseIndex: Int, setId: Long, weightKg: String? = null, reps: String? = null, completed: Boolean? = null) {
        val current = _activeWorkout.value ?: return
        val list = current.exercises.toMutableList()
        if (exerciseIndex !in list.indices) return
        val target = list[exerciseIndex]
        list[exerciseIndex] = target.copy(sets = target.sets.map { s ->
            if (s.id == setId) s.copy(weightKg = weightKg ?: s.weightKg, reps = reps ?: s.reps, completed = completed ?: s.completed) else s
        })
        _activeWorkout.value = current.copy(exercises = list)
        if (completed == true) startRestTimer(_restTimer.value.totalSeconds.coerceAtLeast(30))
    }

    fun finishActiveWorkout(): Boolean {
        val current = _activeWorkout.value ?: return false
        val completedLogs = mutableListOf<WorkoutSetLog>()
        current.exercises.forEach { ex ->
            var setNum = 1
            ex.sets.forEach { s ->
                val w = s.weightKg.toFloatOrNull() ?: 0f
                val r = s.reps.toIntOrNull() ?: 0
                if (s.completed && r > 0) completedLogs.add(WorkoutSetLog(exerciseName = ex.exerciseName, setNumber = setNum++, weightKg = w.coerceAtLeast(0f), reps = r))
            }
        }
        if (completedLogs.isEmpty()) return false
        val durationMin = max(1, ((System.currentTimeMillis() - current.startedAtMillis) / 60000L).toInt())
        val totalVolume = completedLogs.sumOf { (it.weightKg * it.reps).toDouble() }.toFloat()
        db.insertWorkoutSession(WorkoutSession(date = todayString(), routineName = current.routineName, durationMinutes = durationMin, totalVolumeKg = totalVolume, sets = completedLogs))
        _activeWorkout.value = null
        dismissRestTimer()
        _sessions.value = db.getAllWorkoutSessions()
        refreshStreak()
        scheduleAutoSync()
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
        scheduleAutoSync()
    }

    // Rest Timer
    fun startRestTimer(seconds: Int = _restTimer.value.totalSeconds) {
        val clamped = seconds.coerceIn(15, 600)
        _restTimer.value = RestTimerState(clamped, clamped, true, true)
    }

    fun tickRestTimer() {
        val t = _restTimer.value
        if (!t.isRunning) return
        _restTimer.value = if (t.remainingSeconds <= 1) t.copy(remainingSeconds = 0, isRunning = false) else t.copy(remainingSeconds = t.remainingSeconds - 1)
    }

    fun toggleRestTimerPause() {
        val t = _restTimer.value
        if (!t.isVisible) return
        _restTimer.value = if (t.remainingSeconds == 0) t.copy(remainingSeconds = t.totalSeconds, isRunning = true) else t.copy(isRunning = !t.isRunning)
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        val t = _restTimer.value
        val next = (t.remainingSeconds + deltaSeconds).coerceIn(0, 600)
        _restTimer.value = t.copy(remainingSeconds = next, totalSeconds = max(t.totalSeconds, next).coerceAtLeast(15), isVisible = true)
    }

    fun resetRestTimer() {
        val t = _restTimer.value
        _restTimer.value = t.copy(remainingSeconds = t.totalSeconds, isRunning = true, isVisible = true)
    }

    fun dismissRestTimer() {
        _restTimer.value = _restTimer.value.copy(isRunning = false, isVisible = false)
    }

    // Weight & PRs
    fun logWeight(weightKg: Float, date: String = todayString()) {
        if (weightKg <= 0f) return
        db.upsertWeightEntry(date, weightKg)
        _weights.value = db.getWeightEntries()
        scheduleAutoSync()
    }

    fun deleteWeightEntry(id: Long) {
        db.deleteWeightEntry(id)
        _weights.value = db.getWeightEntries()
        scheduleAutoSync()
    }

    fun computePersonalRecords(): List<ExercisePR> {
        val byExercise = mutableMapOf<String, ExercisePR>()
        _sessions.value.forEach { session ->
            session.sets.forEach { s ->
                val e1rm = if (s.reps <= 1) s.weightKg else s.weightKg * (1f + s.reps / 30f)
                val existing = byExercise[s.exerciseName]
                if (existing == null || s.weightKg > existing.maxWeightKg || (s.weightKg == existing.maxWeightKg && s.reps > existing.maxWeightReps)) {
                    byExercise[s.exerciseName] = ExercisePR(s.exerciseName, s.weightKg, s.reps, max(e1rm, existing?.estimatedOneRmKg ?: 0f), session.date)
                } else if (e1rm > existing.estimatedOneRmKg) {
                    byExercise[s.exerciseName] = existing.copy(estimatedOneRmKg = e1rm)
                }
            }
        }
        return byExercise.values.sortedByDescending { it.maxWeightKg }
    }

    fun getExerciseHistory(exerciseName: String): List<ExerciseHistoryPoint> {
        return _sessions.value.sortedBy { it.id }.mapNotNull { session ->
            val sets = session.sets.filter { it.exerciseName == exerciseName }
            if (sets.isEmpty()) null else ExerciseHistoryPoint(session.date, sets.maxOf { it.weightKg }, sets.sumOf { (it.weightKg * it.reps).toDouble() }.toFloat())
        }
    }

    // --- Module 3: Skincare ---
    suspend fun lookupObfBarcode(barcode: String): ApiResult<SkincareProduct> = withContext(Dispatchers.IO) {
        OpenBeautyFactsClient.lookupBarcode(barcode, _apiSettings.value.userAgent)
    }

    suspend fun searchObfByName(query: String): ApiResult<List<SkincareProduct>> = withContext(Dispatchers.IO) {
        OpenBeautyFactsClient.searchByName(query, _apiSettings.value.userAgent)
    }

    fun loadObfFixture(valid: Boolean): ApiResult<SkincareProduct> {
        val path = if (valid) "data/fixtures/obf_sample_ok.json" else "data/fixtures/obf_sample_invalid.json"
        return OpenBeautyFactsClient.parseProductResponse(JsonAssetLoader.readAssetText(appContext, path))
    }

    fun saveSkincareProduct(product: SkincareProduct) {
        val matched = SkincareRuleEngine.matchRules(product.inciRaw, _skincareRules.value)
        db.insertSkincareProduct(product.copy(matchedRuleIds = matched.map { it.id }))
        _skincareProducts.value = db.getAllSkincareProducts()
        scheduleAutoSync()
    }

    fun updateSkincareSlot(id: Long, slot: String) {
        db.updateSkincareSlot(id, slot)
        _skincareProducts.value = db.getAllSkincareProducts()
        scheduleAutoSync()
    }

    fun deleteSkincareProduct(id: Long) {
        db.deleteSkincareProduct(id)
        _skincareProducts.value = db.getAllSkincareProducts()
        val nextTaken = _takenSkincareToday.value - id
        if (nextTaken.size != _takenSkincareToday.value.size) {
            _takenSkincareToday.value = nextTaken
            prefs.edit().putString("skin_taken_${todayString()}", nextTaken.joinToString(",")).apply()
        }
        scheduleAutoSync()
    }

    private fun loadTakenSkincareToday(): Set<Long> {
        val raw = prefs.getString("skin_taken_${todayString()}", "").orEmpty()
        if (raw.isBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.toLongOrNull() }.toSet()
    }

    fun toggleSkincareTakenToday(id: Long) {
        val next = _takenSkincareToday.value.toMutableSet()
        if (!next.add(id)) next.remove(id)
        _takenSkincareToday.value = next
        prefs.edit().putString("skin_taken_${todayString()}", next.joinToString(",")).apply()
        scheduleAutoSync()
    }

    fun setSkinMoodToday(mood: String) {
        val next = if (_skinMoodToday.value == mood) "" else mood
        _skinMoodToday.value = next
        prefs.edit().putString("skin_mood_${todayString()}", next).apply()
        scheduleAutoSync()
    }

    fun applySkincareTemplate(templateKey: String) {
        val items = when (templateKey) {
            "simple" -> listOf(
                SkincareProduct(name = "Gentle Foaming Cleanser", brand = "Daily Basic", inciRaw = "Aqua, Glycerin, Cocamidopropyl Betaine, Niacinamide, Ceramide NP", source = "manual", routineSlot = "BOTH"),
                SkincareProduct(name = "Barrier Moisturizer", brand = "Daily Basic", inciRaw = "Aqua, Glycerin, Ceramide NP, Ceramide AP, Panthenol, Sodium Hyaluronate", source = "manual", routineSlot = "BOTH"),
                SkincareProduct(name = "Broad-Spectrum SPF 50", brand = "Daily Basic", inciRaw = "Aqua, Zinc Oxide, Ethylhexyl Methoxycinnamate, Niacinamide, Glycerin", source = "manual", routineSlot = "AM")
            )
            "glow" -> listOf(
                SkincareProduct(name = "Gentle Cleanser", brand = "Starter", inciRaw = "Aqua, Glycerin, Sodium Hyaluronate, Panthenol", source = "manual", routineSlot = "BOTH"),
                SkincareProduct(name = "Vitamin C 10% Serum", brand = "Glow", inciRaw = "Aqua, Ascorbic Acid, Tocopherol, Ferulic Acid, Glycerin", source = "manual", routineSlot = "AM"),
                SkincareProduct(name = "SPF 50 Fluid", brand = "Glow", inciRaw = "Aqua, Niacinamide, Glycerin, Zinc Oxide", source = "manual", routineSlot = "AM"),
                SkincareProduct(name = "Retinol 0.3% Night Serum", brand = "Glow", inciRaw = "Aqua, Squalane, Retinol, Ceramide NP, Glycerin", source = "manual", routineSlot = "PM"),
                SkincareProduct(name = "Ceramide Night Cream", brand = "Glow", inciRaw = "Aqua, Ceramide NP, Ceramide AP, Ceramide EOP, Panthenol, Glycerin", source = "manual", routineSlot = "PM")
            )
            "acne" -> listOf(
                SkincareProduct(name = "Salicylic Acid 2% Cleanser", brand = "Clear", inciRaw = "Aqua, Salicylic Acid, Glycerin, Niacinamide", source = "manual", routineSlot = "AM"),
                SkincareProduct(name = "Niacinamide 5% Serum", brand = "Clear", inciRaw = "Aqua, Niacinamide, Zinc PCA, Glycerin, Sodium Hyaluronate", source = "manual", routineSlot = "BOTH"),
                SkincareProduct(name = "Gel Moisturizer", brand = "Clear", inciRaw = "Aqua, Glycerin, Sodium Hyaluronate, Ceramide NP, Panthenol", source = "manual", routineSlot = "BOTH"),
                SkincareProduct(name = "SPF 50 Matte Gel", brand = "Clear", inciRaw = "Aqua, Niacinamide, Glycerin, Zinc Oxide", source = "manual", routineSlot = "AM"),
                SkincareProduct(name = "Adapalene / Retinoid Gel", brand = "Clear", inciRaw = "Aqua, Adapalene, Glycerin, Carbomer", source = "manual", routineSlot = "PM")
            )
            else -> emptyList()
        }
        items.forEach { saveSkincareProduct(it) }
    }

    fun quickAddSkincareProduct(presetKey: String, slot: String) {
        val product = when (presetKey) {
            "cleanser" -> SkincareProduct(name = "Gentle Cleanser", brand = "Essential", inciRaw = "Aqua, Glycerin, Panthenol, Ceramide NP", source = "manual", routineSlot = slot)
            "vit_c" -> SkincareProduct(name = "Vitamin C Serum", brand = "Active", inciRaw = "Aqua, Ascorbic Acid, Ferulic Acid, Glycerin", source = "manual", routineSlot = "AM")
            "niacinamide" -> SkincareProduct(name = "Niacinamide 5% Serum", brand = "Active", inciRaw = "Aqua, Niacinamide, Glycerin, Sodium Hyaluronate", source = "manual", routineSlot = slot)
            "retinol" -> SkincareProduct(name = "Retinol Serum", brand = "Active", inciRaw = "Aqua, Retinol, Squalane, Ceramide NP", source = "manual", routineSlot = "PM")
            "salicylic" -> SkincareProduct(name = "Salicylic Acid 2%", brand = "Active", inciRaw = "Aqua, Salicylic Acid, Glycerin", source = "manual", routineSlot = slot)
            "glycolic" -> SkincareProduct(name = "Glycolic Acid Toner", brand = "Active", inciRaw = "Aqua, Glycolic Acid, Glycerin, Aloe Barbadensis", source = "manual", routineSlot = "PM")
            "moisturizer" -> SkincareProduct(name = "Ceramide Moisturizer", brand = "Essential", inciRaw = "Aqua, Glycerin, Ceramide NP, Ceramide AP, Panthenol", source = "manual", routineSlot = slot)
            "spf" -> SkincareProduct(name = "Sunscreen SPF 50", brand = "Essential", inciRaw = "Aqua, Zinc Oxide, Niacinamide, Glycerin", source = "manual", routineSlot = "AM")
            else -> return
        }
        saveSkincareProduct(product)
    }

    // --- v1.5.0: Hydration, Sleep & Indian Meal Bowls ---
    fun addWaterMl(deltaMl: Int) {
        val next = (_waterMlToday.value + deltaMl).coerceIn(0, 8000)
        _waterMlToday.value = next
        prefs.edit().putInt("water_ml_${todayString()}", next).apply()
        scheduleAutoSync()
    }

    fun setWaterGoalMl(goalMl: Int) {
        val clean = goalMl.coerceIn(500, 8000)
        _waterGoalMl.value = clean
        prefs.edit().putInt("water_goal_ml", clean).apply()
        scheduleAutoSync()
    }

    fun adjustSleepHours(deltaHours: Float) {
        val next = ((_sleepHoursToday.value + deltaHours) * 2f).roundToInt() / 2f
        val clamped = next.coerceIn(0f, 16f)
        _sleepHoursToday.value = clamped
        prefs.edit().putFloat("sleep_hrs_${todayString()}", clamped).apply()
        scheduleAutoSync()
    }

    fun getIndianMealTemplates(): List<IndianMealTemplate> {
        return try {
            val raw = JsonAssetLoader.readAssetText(appContext, "data/indian_meal_templates.json")
            val arr = JSONObject(raw).optJSONArray("templates") ?: return emptyList()
            val out = mutableListOf<IndianMealTemplate>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                out.add(
                    IndianMealTemplate(
                        name = o.optString("name"),
                        mealType = o.optString("meal_type", "LUNCH"),
                        tag = o.optString("tag", "Home Classic"),
                        calories = o.optInt("calories", 300),
                        proteinG = o.optDouble("protein_g", 10.0).toFloat(),
                        carbsG = o.optDouble("carbs_g", 40.0).toFloat(),
                        fatG = o.optDouble("fat_g", 8.0).toFloat(),
                        description = o.optString("description")
                    )
                )
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun analyzeSkincareRoutine(): SkincareAnalysisResult = withContext(Dispatchers.IO) {
        val products = _skincareProducts.value
        val rules = _skincareRules.value
        val (matchedMap, conflicts) = SkincareRuleEngine.detectConflicts(products, rules)
        val uniqueRules = matchedMap.values.flatten().distinctBy { it.id }
        val settings = _apiSettings.value
        if (settings.hasGeminiKey && products.isNotEmpty()) {
            val productText = products.joinToString("\n") { p -> "- [${p.routineSlot}] ${p.brand} ${p.name}: ${p.inciRaw}" }
            val llmRes = GeminiClient.summarizeSkincareRoutine(settings, productText, uniqueRules, conflicts)
            if (llmRes is ApiResult.Success) {
                return@withContext SkincareAnalysisResult(matchedMap, conflicts, llmRes.data, usedLlm = true)
            }
        }
        SkincareAnalysisResult(matchedMap, conflicts, SkincareRuleEngine.buildOfflineSummary(matchedMap, products, conflicts), usedLlm = false)
    }

    // --- Module 4: Supplements, Daily Checklist, NIH ODS & DSLD ---
    private fun loadTakenSupplementsToday(): Set<Long> {
        val raw = prefs.getString("supp_taken_${todayString()}", "").orEmpty()
        if (raw.isBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.toLongOrNull() }.toSet()
    }

    fun toggleSupplementTakenToday(id: Long) {
        val next = _takenSupplementsToday.value.toMutableSet()
        if (!next.add(id)) next.remove(id)
        _takenSupplementsToday.value = next
        prefs.edit().putString("supp_taken_${todayString()}", next.joinToString(",")).apply()
        scheduleAutoSync()
    }

    fun addSupplement(entry: SupplementEntry) {
        db.insertSupplement(entry)
        _supplements.value = db.getAllSupplements()
        scheduleAutoSync()
    }

    fun deleteSupplement(id: Long) {
        db.deleteSupplement(id)
        _supplements.value = db.getAllSupplements()
        scheduleAutoSync()
    }

    suspend fun fetchAndCacheNihOds(resourceName: String): ApiResult<NihOdsSheet> = withContext(Dispatchers.IO) {
        when (val res = NihOdsClient.fetchFactSheet(resourceName)) {
            is ApiResult.Success -> {
                db.upsertNihOdsSheet(res.data)
                _nihOdsSheets.value = db.getAllNihOdsSheets()
                res
            }
            is ApiResult.InvalidCode -> res
            is ApiResult.Offline -> res
            is ApiResult.RateLimited -> res
            is ApiResult.Error -> res
        }
    }

    fun loadNihOdsFixture(): ApiResult<NihOdsSheet> {
        val xml = JsonAssetLoader.readAssetText(appContext, "data/fixtures/nih_ods_sample.xml")
        val res = NihOdsClient.parseXml(xml, "VitaminD")
        if (res is ApiResult.Success) {
            db.upsertNihOdsSheet(res.data)
            _nihOdsSheets.value = db.getAllNihOdsSheets()
        }
        return res
    }

    suspend fun searchAndCacheDsld(query: String): ApiResult<List<DsldLabelRecord>> = withContext(Dispatchers.IO) {
        when (val res = NihDsldClient.searchLabels(query)) {
            is ApiResult.Success -> {
                db.upsertDsldLabels(res.data)
                _dsldLabels.value = db.getAllDsldLabels()
                res
            }
            is ApiResult.InvalidCode -> res
            is ApiResult.Offline -> res
            is ApiResult.RateLimited -> res
            is ApiResult.Error -> res
        }
    }

    fun loadDsldFixture(): ApiResult<List<DsldLabelRecord>> {
        val json = JsonAssetLoader.readAssetText(appContext, "data/fixtures/nih_dsld_sample.json")
        val res = NihDsldClient.parseSearchJson(json)
        if (res is ApiResult.Success) {
            db.upsertDsldLabels(res.data)
            _dsldLabels.value = db.getAllDsldLabels()
        }
        return res
    }

    fun deleteSupplementQa(id: Long) {
        db.deleteSupplementQa(id)
        _supplementQaLogs.value = db.getSupplementQaLogs()
    }

    private data class BuiltInGuide(
        val resourceName: String,
        val title: String,
        val keywords: List<String>,
        val summary: String
    )

    private fun loadBuiltInSupplementGuides(): List<BuiltInGuide> {
        return try {
            val raw = JsonAssetLoader.readAssetText(appContext, "data/supplement_guides.json")
            val arr = JSONObject(raw).optJSONArray("guides") ?: return emptyList()
            val out = mutableListOf<BuiltInGuide>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val kwArr = o.optJSONArray("keywords")
                val kws = mutableListOf<String>()
                if (kwArr != null) {
                    for (j in 0 until kwArr.length()) kws.add(kwArr.optString(j).lowercase())
                }
                out.add(
                    BuiltInGuide(
                        resourceName = o.optString("resource_name"),
                        title = o.optString("title"),
                        keywords = kws,
                        summary = o.optString("summary")
                    )
                )
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getBuiltInGuideForResource(resourceName: String): NihOdsSheet? {
        val g = loadBuiltInSupplementGuides().firstOrNull { it.resourceName.equals(resourceName, ignoreCase = true) } ?: return null
        return NihOdsSheet(
            resourceName = g.resourceName,
            title = g.title,
            plainText = g.summary,
            sourceUrl = "https://ods.od.nih.gov/factsheets/${g.resourceName}-Consumer/"
        )
    }

    suspend fun askSupplementQuestion(question: String): SupplementQaEntry = withContext(Dispatchers.IO) {
        val cleanQ = question.trim()
        val lowerQ = cleanQ.lowercase()
        val builtIns = loadBuiltInSupplementGuides()

        // 1. Seed any matching built-in offline summary & auto-fetch full NIH ODS sheet if online
        val matchedBuiltIn = builtIns.filter { g ->
            g.keywords.any { kw -> lowerQ.contains(kw) } || lowerQ.contains(g.title.lowercase().substringBefore(" "))
        }
        matchedBuiltIn.forEach { g ->
            val alreadyCached = _nihOdsSheets.value.any { it.resourceName.equals(g.resourceName, ignoreCase = true) }
            if (!alreadyCached) {
                val live = NihOdsClient.fetchFactSheet(g.resourceName)
                if (live is ApiResult.Success) {
                    db.upsertNihOdsSheet(live.data)
                    _nihOdsSheets.value = db.getAllNihOdsSheets()
                }
            }
        }

        val stack = _supplements.value
        val sheets = _nihOdsSheets.value
        val dsld = _dsldLabels.value
        val (context, citations) = SupplementContextBuilder.buildContext(stack, sheets, dsld)
        val settings = _apiSettings.value

        val entry = when {
            settings.hasGeminiKey && (sheets.isNotEmpty() || dsld.isNotEmpty() || stack.isNotEmpty()) -> {
                val llm = GeminiClient.answerSupplementQuestion(settings, cleanQ, context)
                if (llm is ApiResult.Success && !llm.data.contains("Not found", true)) {
                    SupplementQaEntry(question = cleanQ, answer = llm.data, citations = citations.distinct().joinToString(" · "), usedLlm = true)
                } else if (matchedBuiltIn.isNotEmpty()) {
                    val top = matchedBuiltIn.first()
                    SupplementQaEntry(question = cleanQ, answer = top.summary, citations = "NIH ODS Summary: ${top.title}", usedLlm = false)
                } else {
                    val (ans, cit) = SupplementContextBuilder.offlineAnswer(cleanQ, stack, sheets, dsld)
                    SupplementQaEntry(question = cleanQ, answer = ans, citations = cit, usedLlm = false)
                }
            }
            matchedBuiltIn.isNotEmpty() -> {
                val top = matchedBuiltIn.first()
                SupplementQaEntry(question = cleanQ, answer = top.summary, citations = "NIH ODS Summary: ${top.title}", usedLlm = false)
            }
            else -> {
                val (ans, cit) = SupplementContextBuilder.offlineAnswer(cleanQ, stack, sheets, dsld)
                val friendlyAns = if (ans.startsWith("Not found in your cached")) {
                    "No summary found for \"$cleanQ\" yet. Try tapping a topic chip above (Vitamin D, Magnesium, Creatine, Omega-3, Iron, B12, Zinc, Calcium)."
                } else ans
                SupplementQaEntry(question = cleanQ, answer = friendlyAns, citations = cit, usedLlm = false)
            }
        }
        db.insertSupplementQa(entry)
        _supplementQaLogs.value = db.getSupplementQaLogs()
        entry
    }

    companion object {
        fun formatWeight(value: Float): String =
            if (value % 1f == 0f) value.toInt().toString()
            else String.format(java.util.Locale.US, "%.1f", value)
    }

    // --- v1.6.0: Hybrid Offline-First Firebase Cloud Sync & Local Backup ---
    private fun scheduleAutoSync() {
        val now = System.currentTimeMillis()
        prefs.edit().putLong("local_updated_at", now).apply()
        if (!cloudSync.isSignedIn) return
        autoSyncJob?.cancel()
        autoSyncJob = ioScope.launch {
            delay(2500L)
            syncNow()
        }
    }

    private fun collectDailyPrefs(): Map<String, String> {
        val out = mutableMapOf<String, String>()
        prefs.all.forEach { (k, v) ->
            if (k.startsWith("water_ml_") || k.startsWith("sleep_hrs_") || k.startsWith("skin_mood_") ||
                k.startsWith("skin_taken_") || k.startsWith("supp_taken_")
            ) {
                if (v != null) out[k] = v.toString()
            }
        }
        return out
    }

    fun buildBackupSections(): Map<String, String> {
        val profile = BackupSerializer.ProfileData(
            goals = _goals.value,
            uiPrefs = _uiPrefs.value,
            waterGoalMl = _waterGoalMl.value,
            dailyPrefs = collectDailyPrefs()
        )
        val nutrition = BackupSerializer.NutritionData(
            meals = db.getAllMealEntries(),
            customFoods = db.getAllFoods().filter { it.isCustom }
        )
        val fitness = BackupSerializer.FitnessData(
            customExercises = db.getAllExercises().filter { it.isCustom },
            routines = db.getAllRoutines(),
            sessions = db.getAllWorkoutSessions(),
            weights = db.getWeightEntries(),
            steps = db.getAllStepEntries(),
            gymCheckInDates = _gymCheckInDates.value
        )
        val wellness = BackupSerializer.WellnessData(
            skincareProducts = db.getAllSkincareProducts(),
            supplements = db.getAllSupplements(),
            qaLogs = db.getSupplementQaLogs()
        )
        return BackupSerializer.encodeSections(profile, nutrition, fitness, wellness)
    }

    fun exportBackupJson(): String {
        val updatedAt = prefs.getLong("local_updated_at", System.currentTimeMillis())
        return BackupSerializer.encodeFullBackup(updatedAt, buildBackupSections())
    }

    fun importBackupJson(rawJson: String): Boolean {
        val (updatedAt, sections) = BackupSerializer.decodeFullBackup(rawJson) ?: return false
        applyBackupSections(sections, updatedAt)
        scheduleAutoSync()
        return true
    }

    private fun applyBackupSections(sections: Map<String, String>, updatedAtMillis: Long) {
        val profile = sections["profile"]?.let { BackupSerializer.decodeProfile(it) }
        val nutrition = sections["nutrition"]?.let { BackupSerializer.decodeNutrition(it) }
        val fitness = sections["fitness"]?.let { BackupSerializer.decodeFitness(it) }
        val wellness = sections["wellness"]?.let { BackupSerializer.decodeWellness(it) }

        if (profile != null) {
            val ed = prefs.edit()
                .putInt("goal_calories", profile.goals.calories)
                .putInt("goal_protein", profile.goals.proteinG)
                .putInt("goal_carbs", profile.goals.carbsG)
                .putInt("goal_fat", profile.goals.fatG)
                .putString("theme_preset", profile.uiPrefs.themePresetName)
                .putInt("step_goal", profile.uiPrefs.stepGoal)
                .putString("display_name", profile.uiPrefs.displayName)
                .putString("avatar_id", profile.uiPrefs.avatarId)
                .putInt("water_goal_ml", profile.waterGoalMl)
            profile.dailyPrefs.forEach { (k, v) ->
                when {
                    k.startsWith("water_ml_") -> v.toIntOrNull()?.let { ed.putInt(k, it) }
                    k.startsWith("sleep_hrs_") -> v.toFloatOrNull()?.let { ed.putFloat(k, it) }
                    else -> ed.putString(k, v)
                }
            }
            ed.apply()
            _goals.value = profile.goals
            _uiPrefs.value = profile.uiPrefs.copy(avatarPhotoPath = _uiPrefs.value.avatarPhotoPath)
            _waterGoalMl.value = profile.waterGoalMl
        }
        if (fitness != null) {
            prefs.edit().putString("gym_check_in_dates", fitness.gymCheckInDates.sorted().joinToString(",")).apply()
            _gymCheckInDates.value = fitness.gymCheckInDates
        }
        db.replaceUserTablesFromSnapshot(
            meals = nutrition?.meals,
            customFoods = nutrition?.customFoods,
            customExercises = fitness?.customExercises,
            routines = fitness?.routines,
            sessions = fitness?.sessions,
            weights = fitness?.weights,
            steps = fitness?.steps,
            skincareProducts = wellness?.skincareProducts,
            supplements = wellness?.supplements,
            qaLogs = wellness?.qaLogs
        )
        prefs.edit().putLong("local_updated_at", updatedAtMillis).apply()
        refreshAll()
    }

    suspend fun syncNow(): Boolean = withContext(Dispatchers.IO) {
        if (!cloudSync.isSignedIn) return@withContext false
        val updatedAt = System.currentTimeMillis()
        prefs.edit().putLong("local_updated_at", updatedAt).apply()
        cloudSync.uploadSections(buildBackupSections(), updatedAt)
    }

    suspend fun pullFromCloud(): Boolean = withContext(Dispatchers.IO) {
        val (cloudUpdatedAt, sections) = cloudSync.downloadSections() ?: return@withContext false
        if (sections.isEmpty()) return@withContext false
        withContext(Dispatchers.Main) {
            applyBackupSections(sections, cloudUpdatedAt)
        }
        true
    }

    suspend fun signInCloud(email: String, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        val res = cloudSync.signIn(email, password)
        if (res.isFailure) return@withContext Result.failure(res.exceptionOrNull() ?: Exception("Sign-in failed"))
        val localUpdatedAt = prefs.getLong("local_updated_at", 0L)
        val cloud = cloudSync.downloadSections()
        if (cloud != null && cloud.second.isNotEmpty() && cloud.first > localUpdatedAt) {
            withContext(Dispatchers.Main) {
                applyBackupSections(cloud.second, cloud.first)
            }
        } else {
            syncNow()
        }
        Result.success(Unit)
    }

    suspend fun signUpCloud(email: String, password: String): Result<Unit> = withContext(Dispatchers.IO) {
        val res = cloudSync.signUp(email, password)
        if (res.isFailure) return@withContext Result.failure(res.exceptionOrNull() ?: Exception("Account creation failed"))
        syncNow()
        Result.success(Unit)
    }

    suspend fun signInWithGoogleCloud(idToken: String): Result<Unit> = withContext(Dispatchers.IO) {
        val res = cloudSync.signInWithGoogleIdToken(idToken)
        if (res.isFailure) return@withContext Result.failure(res.exceptionOrNull() ?: Exception("Google Sign-In failed"))
        val localUpdatedAt = prefs.getLong("local_updated_at", 0L)
        val cloud = cloudSync.downloadSections()
        if (cloud != null && cloud.second.isNotEmpty() && cloud.first > localUpdatedAt) {
            withContext(Dispatchers.Main) {
                applyBackupSections(cloud.second, cloud.first)
            }
        } else {
            syncNow()
        }
        Result.success(Unit)
    }

    suspend fun signInWithGoogleWebCloud(activity: android.app.Activity): Result<Unit> = withContext(Dispatchers.IO) {
        val res = withContext(Dispatchers.Main) { cloudSync.signInWithGoogleWebFallback(activity) }
        if (res.isFailure) return@withContext Result.failure(res.exceptionOrNull() ?: Exception("Google Sign-In failed"))
        val localUpdatedAt = prefs.getLong("local_updated_at", 0L)
        val cloud = cloudSync.downloadSections()
        if (cloud != null && cloud.second.isNotEmpty() && cloud.first > localUpdatedAt) {
            withContext(Dispatchers.Main) {
                applyBackupSections(cloud.second, cloud.first)
            }
        } else {
            syncNow()
        }
        Result.success(Unit)
    }

    fun completeOnboarding() {
        _hasCompletedOnboarding.value = true
        prefs.edit().putBoolean("onboarding_done", true).apply()
    }

    fun signOutCloud() {
        autoSyncJob?.cancel()
        cloudSync.signOut()
    }
}
