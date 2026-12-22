package com.fitfuel.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlin.math.roundToInt

class FitFuelDatabase(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "fitfuel.db"
        private const val DB_VERSION = 2

        private const val T_FOODS = "foods"
        private const val T_MEALS = "meal_entries"
        private const val T_EXERCISES = "exercises"
        private const val T_ROUTINES = "routines"
        private const val T_SESSIONS = "workout_sessions"
        private const val T_SETS = "workout_sets"
        private const val T_WEIGHT = "weight_entries"
        private const val T_STEPS = "step_entries"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $T_FOODS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                category TEXT NOT NULL,
                serving_label TEXT NOT NULL,
                serving_grams REAL NOT NULL,
                calories INTEGER NOT NULL,
                protein_g REAL NOT NULL,
                carbs_g REAL NOT NULL,
                fat_g REAL NOT NULL,
                is_custom INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $T_MEALS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date TEXT NOT NULL,
                meal_type TEXT NOT NULL,
                food_name TEXT NOT NULL,
                grams REAL NOT NULL,
                calories INTEGER NOT NULL,
                protein_g REAL NOT NULL,
                carbs_g REAL NOT NULL,
                fat_g REAL NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $T_EXERCISES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                muscle_group TEXT NOT NULL,
                equipment TEXT NOT NULL,
                is_custom INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $T_ROUTINES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                description TEXT NOT NULL,
                exercises_csv TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $T_SESSIONS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date TEXT NOT NULL,
                routine_name TEXT NOT NULL,
                duration_minutes INTEGER NOT NULL,
                total_volume_kg REAL NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $T_SETS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                session_id INTEGER NOT NULL,
                exercise_name TEXT NOT NULL,
                set_number INTEGER NOT NULL,
                weight_kg REAL NOT NULL,
                reps INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $T_WEIGHT (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                date TEXT NOT NULL UNIQUE,
                weight_kg REAL NOT NULL
            )
            """.trimIndent()
        )
        createStepsTable(db)

        db.beginTransaction()
        try {
            SeedData.foods.forEach { food ->
                db.insert(T_FOODS, null, foodValues(food, isCustom = false))
            }
            SeedData.exercises.forEach { ex ->
                db.insert(T_EXERCISES, null, ContentValues().apply {
                    put("name", ex.name)
                    put("muscle_group", ex.muscleGroup)
                    put("equipment", ex.equipment)
                    put("is_custom", 0)
                })
            }
            SeedData.starterRoutines.forEach { routine ->
                db.insert(T_ROUTINES, null, ContentValues().apply {
                    put("name", routine.name)
                    put("description", routine.description)
                    put("exercises_csv", routine.exerciseNames.joinToString("|"))
                })
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            createStepsTable(db)
            // Idempotently insert newly added seed foods (Indian food database) without touching user data
            val existingNames = mutableSetOf<String>()
            db.rawQuery("SELECT name FROM $T_FOODS", null).use { c ->
                while (c.moveToNext()) {
                    existingNames.add(c.getString(0).lowercase())
                }
            }
            db.beginTransaction()
            try {
                SeedData.foods.forEach { food ->
                    if (!existingNames.contains(food.name.lowercase())) {
                        db.insert(T_FOODS, null, foodValues(food, isCustom = false))
                    }
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }

    private fun createStepsTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $T_STEPS (
                date TEXT PRIMARY KEY,
                steps INTEGER NOT NULL,
                goal INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    private fun foodValues(food: FoodItem, isCustom: Boolean): ContentValues = ContentValues().apply {
        put("name", food.name.trim())
        put("category", food.category.trim().ifEmpty { "Custom" })
        put("serving_label", food.servingLabel.trim().ifEmpty { "${food.servingGrams.roundToInt()} g" })
        put("serving_grams", food.servingGrams.coerceAtLeast(1f))
        put("calories", food.calories.coerceAtLeast(0))
        put("protein_g", food.proteinG.coerceAtLeast(0f))
        put("carbs_g", food.carbsG.coerceAtLeast(0f))
        put("fat_g", food.fatG.coerceAtLeast(0f))
        put("is_custom", if (isCustom) 1 else 0)
    }

    @Synchronized
    fun getAllFoods(): List<FoodItem> {
        val result = mutableListOf<FoodItem>()
        readableDatabase.rawQuery(
            "SELECT id, name, category, serving_label, serving_grams, calories, protein_g, carbs_g, fat_g, is_custom FROM $T_FOODS ORDER BY is_custom DESC, name ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                result.add(
                    FoodItem(
                        id = c.getLong(0),
                        name = c.getString(1),
                        category = c.getString(2),
                        servingLabel = c.getString(3),
                        servingGrams = c.getFloat(4),
                        calories = c.getInt(5),
                        proteinG = c.getFloat(6),
                        carbsG = c.getFloat(7),
                        fatG = c.getFloat(8),
                        isCustom = c.getInt(9) == 1
                    )
                )
            }
        }
        return result
    }

    @Synchronized
    fun insertFood(food: FoodItem): Long {
        return writableDatabase.insert(T_FOODS, null, foodValues(food, food.isCustom))
    }

    @Synchronized
    fun deleteFood(id: Long) {
        writableDatabase.delete(T_FOODS, "id = ?", arrayOf(id.toString()))
    }

    @Synchronized
    fun getMealsForDate(date: String): List<MealEntry> {
        val result = mutableListOf<MealEntry>()
        readableDatabase.rawQuery(
            "SELECT id, date, meal_type, food_name, grams, calories, protein_g, carbs_g, fat_g FROM $T_MEALS WHERE date = ? ORDER BY id DESC",
            arrayOf(date)
        ).use { c ->
            while (c.moveToNext()) {
                val mealTypeStr = c.getString(2)
                val mealType = MealType.entries.firstOrNull { it.name == mealTypeStr } ?: MealType.SNACK
                result.add(
                    MealEntry(
                        id = c.getLong(0),
                        date = c.getString(1),
                        mealType = mealType,
                        foodName = c.getString(3),
                        grams = c.getFloat(4),
                        calories = c.getInt(5),
                        proteinG = c.getFloat(6),
                        carbsG = c.getFloat(7),
                        fatG = c.getFloat(8)
                    )
                )
            }
        }
        return result
    }

    @Synchronized
    fun getRecentDailySummaries(datesAsc: List<String>): List<DailyNutritionSummary> {
        if (datesAsc.isEmpty()) return emptyList()
        val placeholders = datesAsc.joinToString(",") { "?" }
        val map = mutableMapOf<String, DailyNutritionSummary>()
        readableDatabase.rawQuery(
            """
            SELECT date, SUM(calories), SUM(protein_g), SUM(carbs_g), SUM(fat_g)
            FROM $T_MEALS
            WHERE date IN ($placeholders)
            GROUP BY date
            """.trimIndent(),
            datesAsc.toTypedArray()
        ).use { c ->
            while (c.moveToNext()) {
                val d = c.getString(0)
                map[d] = DailyNutritionSummary(
                    date = d,
                    calories = c.getInt(1),
                    proteinG = c.getFloat(2),
                    carbsG = c.getFloat(3),
                    fatG = c.getFloat(4)
                )
            }
        }
        return datesAsc.map { d ->
            map[d] ?: DailyNutritionSummary(d, 0, 0f, 0f, 0f)
        }
    }

    @Synchronized
    fun getAllDatesWithMeals(): Set<String> {
        val result = mutableSetOf<String>()
        readableDatabase.rawQuery("SELECT DISTINCT date FROM $T_MEALS", null).use { c ->
            while (c.moveToNext()) {
                result.add(c.getString(0))
            }
        }
        return result
    }

    @Synchronized
    fun insertMealEntry(entry: MealEntry): Long {
        return writableDatabase.insert(T_MEALS, null, ContentValues().apply {
            put("date", entry.date)
            put("meal_type", entry.mealType.name)
            put("food_name", entry.foodName)
            put("grams", entry.grams)
            put("calories", entry.calories)
            put("protein_g", entry.proteinG)
            put("carbs_g", entry.carbsG)
            put("fat_g", entry.fatG)
        })
    }

    @Synchronized
    fun deleteMealEntry(id: Long) {
        writableDatabase.delete(T_MEALS, "id = ?", arrayOf(id.toString()))
    }

    @Synchronized
    fun getStepsForDate(date: String, defaultGoal: Int): StepEntry {
        readableDatabase.rawQuery(
            "SELECT steps, goal FROM $T_STEPS WHERE date = ?",
            arrayOf(date)
        ).use { c ->
            if (c.moveToFirst()) {
                return StepEntry(date = date, steps = c.getInt(0), goal = c.getInt(1))
            }
        }
        return StepEntry(date = date, steps = 0, goal = defaultGoal)
    }

    @Synchronized
    fun getStepEntries(datesAsc: List<String>, defaultGoal: Int): List<StepEntry> {
        if (datesAsc.isEmpty()) return emptyList()
        val placeholders = datesAsc.joinToString(",") { "?" }
        val map = mutableMapOf<String, StepEntry>()
        readableDatabase.rawQuery(
            "SELECT date, steps, goal FROM $T_STEPS WHERE date IN ($placeholders)",
            datesAsc.toTypedArray()
        ).use { c ->
            while (c.moveToNext()) {
                val d = c.getString(0)
                map[d] = StepEntry(date = d, steps = c.getInt(1), goal = c.getInt(2))
            }
        }
        return datesAsc.map { d -> map[d] ?: StepEntry(d, 0, defaultGoal) }
    }

    @Synchronized
    fun upsertSteps(date: String, steps: Int, goal: Int) {
        writableDatabase.insertWithOnConflict(
            T_STEPS,
            null,
            ContentValues().apply {
                put("date", date)
                put("steps", steps.coerceAtLeast(0))
                put("goal", goal.coerceAtLeast(1000))
            },
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    @Synchronized
    fun getAllExercises(): List<ExerciseItem> {
        val result = mutableListOf<ExerciseItem>()
        readableDatabase.rawQuery(
            "SELECT id, name, muscle_group, equipment, is_custom FROM $T_EXERCISES ORDER BY is_custom DESC, muscle_group ASC, name ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                result.add(
                    ExerciseItem(
                        id = c.getLong(0),
                        name = c.getString(1),
                        muscleGroup = c.getString(2),
                        equipment = c.getString(3),
                        isCustom = c.getInt(4) == 1
                    )
                )
            }
        }
        return result
    }

    @Synchronized
    fun insertExercise(exercise: ExerciseItem): Long {
        return writableDatabase.insert(T_EXERCISES, null, ContentValues().apply {
            put("name", exercise.name.trim())
            put("muscle_group", exercise.muscleGroup.trim().ifEmpty { "Other" })
            put("equipment", exercise.equipment.trim().ifEmpty { "Other" })
            put("is_custom", if (exercise.isCustom) 1 else 0)
        })
    }

    @Synchronized
    fun deleteExercise(id: Long) {
        writableDatabase.delete(T_EXERCISES, "id = ?", arrayOf(id.toString()))
    }

    @Synchronized
    fun getAllRoutines(): List<WorkoutRoutine> {
        val result = mutableListOf<WorkoutRoutine>()
        readableDatabase.rawQuery(
            "SELECT id, name, description, exercises_csv FROM $T_ROUTINES ORDER BY id ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val csv = c.getString(3)
                val list = if (csv.isBlank()) emptyList() else csv.split("|").filter { it.isNotBlank() }
                result.add(
                    WorkoutRoutine(
                        id = c.getLong(0),
                        name = c.getString(1),
                        description = c.getString(2),
                        exerciseNames = list
                    )
                )
            }
        }
        return result
    }

    @Synchronized
    fun insertRoutine(routine: WorkoutRoutine): Long {
        return writableDatabase.insert(T_ROUTINES, null, ContentValues().apply {
            put("name", routine.name.trim())
            put("description", routine.description.trim())
            put("exercises_csv", routine.exerciseNames.joinToString("|"))
        })
    }

    @Synchronized
    fun deleteRoutine(id: Long) {
        writableDatabase.delete(T_ROUTINES, "id = ?", arrayOf(id.toString()))
    }

    @Synchronized
    fun insertWorkoutSession(session: WorkoutSession): Long {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val sessionId = db.insert(T_SESSIONS, null, ContentValues().apply {
                put("date", session.date)
                put("routine_name", session.routineName)
                put("duration_minutes", session.durationMinutes)
                put("total_volume_kg", session.totalVolumeKg)
            })
            session.sets.forEach { set ->
                db.insert(T_SETS, null, ContentValues().apply {
                    put("session_id", sessionId)
                    put("exercise_name", set.exerciseName)
                    put("set_number", set.setNumber)
                    put("weight_kg", set.weightKg)
                    put("reps", set.reps)
                })
            }
            db.setTransactionSuccessful()
            return sessionId
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized
    fun deleteWorkoutSession(sessionId: Long) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete(T_SETS, "session_id = ?", arrayOf(sessionId.toString()))
            db.delete(T_SESSIONS, "id = ?", arrayOf(sessionId.toString()))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized
    fun getAllWorkoutSessions(): List<WorkoutSession> {
        val setsBySession = mutableMapOf<Long, MutableList<WorkoutSetLog>>()
        readableDatabase.rawQuery(
            "SELECT id, session_id, exercise_name, set_number, weight_kg, reps FROM $T_SETS ORDER BY set_number ASC, id ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val log = WorkoutSetLog(
                    id = c.getLong(0),
                    sessionId = c.getLong(1),
                    exerciseName = c.getString(2),
                    setNumber = c.getInt(3),
                    weightKg = c.getFloat(4),
                    reps = c.getInt(5)
                )
                setsBySession.getOrPut(log.sessionId) { mutableListOf() }.add(log)
            }
        }

        val sessions = mutableListOf<WorkoutSession>()
        readableDatabase.rawQuery(
            "SELECT id, date, routine_name, duration_minutes, total_volume_kg FROM $T_SESSIONS ORDER BY id DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                sessions.add(
                    WorkoutSession(
                        id = id,
                        date = c.getString(1),
                        routineName = c.getString(2),
                        durationMinutes = c.getInt(3),
                        totalVolumeKg = c.getFloat(4),
                        sets = setsBySession[id].orEmpty()
                    )
                )
            }
        }
        return sessions
    }

    @Synchronized
    fun getWeightEntries(): List<WeightEntry> {
        val result = mutableListOf<WeightEntry>()
        readableDatabase.rawQuery(
            "SELECT id, date, weight_kg FROM $T_WEIGHT ORDER BY date ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                result.add(
                    WeightEntry(
                        id = c.getLong(0),
                        date = c.getString(1),
                        weightKg = c.getFloat(2)
                    )
                )
            }
        }
        return result
    }

    @Synchronized
    fun upsertWeightEntry(date: String, weightKg: Float) {
        writableDatabase.insertWithOnConflict(
            T_WEIGHT,
            null,
            ContentValues().apply {
                put("date", date)
                put("weight_kg", weightKg)
            },
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    @Synchronized
    fun deleteWeightEntry(id: Long) {
        writableDatabase.delete(T_WEIGHT, "id = ?", arrayOf(id.toString()))
    }
}
