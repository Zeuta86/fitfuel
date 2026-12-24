package com.fitfuel.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.fitfuel.app.data.core.JsonAssetLoader
import com.fitfuel.app.data.rules.SkincareRuleEngine
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

class FitFuelDatabase(private val appContext: Context) :
    SQLiteOpenHelper(appContext, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "fitfuel.db"
        private const val DB_VERSION = 4

        private const val T_FOODS = "foods"
        private const val T_FOOD_CACHE = "food_import_cache"
        private const val T_MEALS = "meal_entries"
        private const val T_EXERCISES = "exercises"
        private const val T_ROUTINES = "routines"
        private const val T_SESSIONS = "workout_sessions"
        private const val T_SETS = "workout_sets"
        private const val T_WEIGHT = "weight_entries"
        private const val T_STEPS = "step_entries"

        private const val T_SKINCARE_PRODUCTS = "skincare_products"
        private const val T_SKINCARE_RULES = "skincare_rules"
        private const val T_SUPP_STACK = "supplement_stack"
        private const val T_NIH_ODS = "nih_ods_cache"
        private const val T_DSLD = "dsld_labels"
        private const val T_SUPP_QA = "supplement_qa_logs"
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
                is_custom INTEGER NOT NULL DEFAULT 0,
                source TEXT NOT NULL DEFAULT 'seed',
                external_id TEXT NOT NULL DEFAULT '',
                katori_grams REAL NOT NULL DEFAULT 150,
                serving_unit TEXT NOT NULL DEFAULT 'g',
                micronutrients_json TEXT NOT NULL DEFAULT '',
                nutriscore TEXT NOT NULL DEFAULT '',
                nova_group INTEGER NOT NULL DEFAULT 0,
                additives TEXT NOT NULL DEFAULT '',
                allergens TEXT NOT NULL DEFAULT '',
                barcode TEXT NOT NULL DEFAULT ''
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
                is_custom INTEGER NOT NULL DEFAULT 0,
                source TEXT NOT NULL DEFAULT 'seed',
                external_id TEXT NOT NULL DEFAULT '',
                secondary_muscles TEXT NOT NULL DEFAULT '',
                aliases TEXT NOT NULL DEFAULT '',
                instructions TEXT NOT NULL DEFAULT '',
                image_ref TEXT NOT NULL DEFAULT '',
                media_url TEXT NOT NULL DEFAULT '',
                attribution TEXT NOT NULL DEFAULT ''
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
        createV3Tables(db)

        db.beginTransaction()
        try {
            SeedData.foods.forEach { food ->
                db.insert(T_FOODS, null, foodValues(food, isCustom = false))
            }
            seedHomemadeIndianFoods(db)
            seedSkincareRules(db)
            SeedData.exercises.forEach { ex ->
                db.insert(T_EXERCISES, null, exerciseValues(ex))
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
            seedMissingFoodsFromList(db, SeedData.foods)
        }
        if (oldVersion < 3) {
            ensureColumn(db, T_FOODS, "source", "TEXT NOT NULL DEFAULT 'seed'")
            ensureColumn(db, T_FOODS, "external_id", "TEXT NOT NULL DEFAULT ''")
            ensureColumn(db, T_FOODS, "katori_grams", "REAL NOT NULL DEFAULT 150")
            ensureColumn(db, T_FOODS, "serving_unit", "TEXT NOT NULL DEFAULT 'g'")
            ensureColumn(db, T_FOODS, "micronutrients_json", "TEXT NOT NULL DEFAULT ''")
            ensureColumn(db, T_FOODS, "nutriscore", "TEXT NOT NULL DEFAULT ''")
            ensureColumn(db, T_FOODS, "nova_group", "INTEGER NOT NULL DEFAULT 0")
            ensureColumn(db, T_FOODS, "additives", "TEXT NOT NULL DEFAULT ''")
            ensureColumn(db, T_FOODS, "allergens", "TEXT NOT NULL DEFAULT ''")
            ensureColumn(db, T_FOODS, "barcode", "TEXT NOT NULL DEFAULT ''")

            ensureColumn(db, T_EXERCISES, "source", "TEXT NOT NULL DEFAULT 'seed'")
            ensureColumn(db, T_EXERCISES, "external_id", "TEXT NOT NULL DEFAULT ''")
            ensureColumn(db, T_EXERCISES, "secondary_muscles", "TEXT NOT NULL DEFAULT ''")
            ensureColumn(db, T_EXERCISES, "aliases", "TEXT NOT NULL DEFAULT ''")
            ensureColumn(db, T_EXERCISES, "instructions", "TEXT NOT NULL DEFAULT ''")
            ensureColumn(db, T_EXERCISES, "image_ref", "TEXT NOT NULL DEFAULT ''")
            ensureColumn(db, T_EXERCISES, "media_url", "TEXT NOT NULL DEFAULT ''")
            ensureColumn(db, T_EXERCISES, "attribution", "TEXT NOT NULL DEFAULT ''")

            createV3Tables(db)
            db.beginTransaction()
            try {
                seedHomemadeIndianFoods(db)
                seedSkincareRules(db)
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
        if (oldVersion < 4) {
            db.beginTransaction()
            try {
                seedMissingFoodsFromList(db, SeedData.foods)
                seedHomemadeIndianFoods(db)
                seedMissingExercisesFromList(db, SeedData.exercises)
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }

    private fun seedMissingExercisesFromList(db: SQLiteDatabase, exercises: List<ExerciseItem>) {
        val existing = mutableSetOf<String>()
        db.rawQuery("SELECT name FROM $T_EXERCISES", null).use { c ->
            while (c.moveToNext()) existing.add(c.getString(0).lowercase())
        }
        exercises.forEach { ex ->
            if (!existing.contains(ex.name.lowercase())) {
                db.insert(T_EXERCISES, null, exerciseValues(ex))
                existing.add(ex.name.lowercase())
            }
        }
    }

    private fun ensureColumn(db: SQLiteDatabase, table: String, column: String, spec: String) {
        val existing = mutableSetOf<String>()
        db.rawQuery("PRAGMA table_info($table)", null).use { c ->
            while (c.moveToNext()) existing.add(c.getString(1).lowercase())
        }
        if (!existing.contains(column.lowercase())) {
            db.execSQL("ALTER TABLE $table ADD COLUMN $column $spec")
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

    private fun createV3Tables(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $T_FOOD_CACHE (
                barcode TEXT PRIMARY KEY,
                source TEXT NOT NULL,
                raw_json TEXT NOT NULL,
                fetched_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $T_SKINCARE_PRODUCTS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                barcode TEXT NOT NULL DEFAULT '',
                brand TEXT NOT NULL DEFAULT '',
                name TEXT NOT NULL,
                inci_raw TEXT NOT NULL,
                allergens TEXT NOT NULL DEFAULT '',
                labels TEXT NOT NULL DEFAULT '',
                source TEXT NOT NULL DEFAULT 'manual',
                routine_slot TEXT NOT NULL DEFAULT 'PM',
                matched_rules_csv TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $T_SKINCARE_RULES (
                id TEXT PRIMARY KEY,
                ingredient_key TEXT NOT NULL,
                display_name TEXT NOT NULL,
                synonyms_csv TEXT NOT NULL,
                typical_range TEXT NOT NULL,
                irritation_risk TEXT NOT NULL,
                conflicts_csv TEXT NOT NULL,
                notes TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $T_SUPP_STACK (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                form TEXT NOT NULL DEFAULT '',
                dose_amount REAL NOT NULL DEFAULT 0,
                dose_unit TEXT NOT NULL DEFAULT 'mg',
                timing TEXT NOT NULL DEFAULT 'Morning',
                source TEXT NOT NULL DEFAULT 'manual',
                dsld_id TEXT NOT NULL DEFAULT '',
                is_us_ref INTEGER NOT NULL DEFAULT 0,
                notes TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $T_NIH_ODS (
                resource_name TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                plain_text TEXT NOT NULL,
                source_url TEXT NOT NULL,
                fetched_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $T_DSLD (
                id TEXT PRIMARY KEY,
                product_name TEXT NOT NULL,
                brand TEXT NOT NULL,
                serving_size TEXT NOT NULL,
                ingredients_summary TEXT NOT NULL,
                statements TEXT NOT NULL,
                is_us_marketed INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $T_SUPP_QA (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                question TEXT NOT NULL,
                answer TEXT NOT NULL,
                citations TEXT NOT NULL,
                used_llm INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }

    private fun seedMissingFoodsFromList(db: SQLiteDatabase, foods: List<FoodItem>) {
        val existingNames = mutableSetOf<String>()
        db.rawQuery("SELECT name FROM $T_FOODS", null).use { c ->
            while (c.moveToNext()) existingNames.add(c.getString(0).lowercase())
        }
        foods.forEach { food ->
            if (!existingNames.contains(food.name.lowercase())) {
                db.insert(T_FOODS, null, foodValues(food, food.isCustom))
                existingNames.add(food.name.lowercase())
            }
        }
    }

    private fun seedHomemadeIndianFoods(db: SQLiteDatabase) {
        try {
            val raw = JsonAssetLoader.readAssetText(appContext, "data/indian_homemade_foods.json")
            val root = JSONObject(raw)
            val arr = root.optJSONArray("items") ?: JSONArray()
            val list = mutableListOf<FoodItem>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                list.add(
                    FoodItem(
                        name = o.optString("name"),
                        category = o.optString("category", "Indian Homemade"),
                        servingLabel = o.optString("serving_label", "1 katori"),
                        servingGrams = o.optDouble("serving_grams", 150.0).toFloat(),
                        calories = o.optInt("calories", 0),
                        proteinG = o.optDouble("protein_g", 0.0).toFloat(),
                        carbsG = o.optDouble("carbs_g", 0.0).toFloat(),
                        fatG = o.optDouble("fat_g", 0.0).toFloat(),
                        source = "indian_homemade",
                        katoriGrams = o.optDouble("katori_grams", 150.0).toFloat(),
                        servingUnit = o.optString("serving_unit", "katori")
                    )
                )
            }
            seedMissingFoodsFromList(db, list)
        } catch (_: Exception) {
            // Keep DB creation resilient if asset missing in edge cases
        }
    }

    private fun seedSkincareRules(db: SQLiteDatabase) {
        try {
            val raw = JsonAssetLoader.readAssetText(appContext, "data/skincare_actives_rules.json")
            val rules = SkincareRuleEngine.parseRulesAsset(raw)
            rules.forEach { r ->
                db.insertWithOnConflict(
                    T_SKINCARE_RULES,
                    null,
                    ContentValues().apply {
                        put("id", r.id)
                        put("ingredient_key", r.ingredientKey)
                        put("display_name", r.displayName)
                        put("synonyms_csv", r.synonyms.joinToString("|"))
                        put("typical_range", r.typicalRange)
                        put("irritation_risk", r.irritationRisk)
                        put("conflicts_csv", r.conflicts.joinToString("|"))
                        put("notes", r.notes)
                    },
                    SQLiteDatabase.CONFLICT_REPLACE
                )
            }
        } catch (_: Exception) {
            // Ignore gracefully
        }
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
        put("source", food.source.ifBlank { if (isCustom) "custom" else "seed" })
        put("external_id", food.externalId)
        put("katori_grams", food.katoriGrams.coerceAtLeast(1f))
        put("serving_unit", food.servingUnit.ifBlank { "g" })
        put("micronutrients_json", food.micronutrientsJson)
        put("nutriscore", food.nutriscore)
        put("nova_group", food.novaGroup)
        put("additives", food.additives)
        put("allergens", food.allergens)
        put("barcode", food.barcode)
    }

    private fun exerciseValues(ex: ExerciseItem): ContentValues = ContentValues().apply {
        put("name", ex.name.trim())
        put("muscle_group", ex.muscleGroup.trim().ifEmpty { "Other" })
        put("equipment", ex.equipment.trim().ifEmpty { "Other" })
        put("is_custom", if (ex.isCustom) 1 else 0)
        put("source", ex.source.ifBlank { if (ex.isCustom) "custom" else "seed" })
        put("external_id", ex.externalId)
        put("secondary_muscles", ex.secondaryMuscles)
        put("aliases", ex.aliases)
        put("instructions", ex.instructions)
        put("image_ref", ex.imageRef)
        put("media_url", ex.mediaUrl)
        put("attribution", ex.attribution)
    }

    @Synchronized
    fun getAllFoods(): List<FoodItem> {
        val result = mutableListOf<FoodItem>()
        readableDatabase.rawQuery(
            """
            SELECT id, name, category, serving_label, serving_grams, calories, protein_g, carbs_g, fat_g, is_custom,
                   source, external_id, katori_grams, serving_unit, micronutrients_json, nutriscore, nova_group, additives, allergens, barcode
            FROM $T_FOODS ORDER BY is_custom DESC, name ASC
            """.trimIndent(),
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
                        isCustom = c.getInt(9) == 1,
                        source = c.getString(10),
                        externalId = c.getString(11),
                        katoriGrams = c.getFloat(12),
                        servingUnit = c.getString(13),
                        micronutrientsJson = c.getString(14),
                        nutriscore = c.getString(15),
                        novaGroup = c.getInt(16),
                        additives = c.getString(17),
                        allergens = c.getString(18),
                        barcode = c.getString(19)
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
    fun upsertFoodsBulk(foods: List<FoodItem>): Int {
        val db = writableDatabase
        val existing = mutableSetOf<String>()
        db.rawQuery("SELECT name FROM $T_FOODS", null).use { c ->
            while (c.moveToNext()) existing.add(c.getString(0).lowercase())
        }
        var added = 0
        db.beginTransaction()
        try {
            foods.forEach { f ->
                val key = f.name.trim().lowercase()
                if (key.isNotEmpty() && !existing.contains(key)) {
                    db.insert(T_FOODS, null, foodValues(f, f.isCustom))
                    existing.add(key)
                    added++
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return added
    }

    @Synchronized
    fun deleteFood(id: Long) {
        writableDatabase.delete(T_FOODS, "id = ?", arrayOf(id.toString()))
    }

    @Synchronized
    fun cacheFoodBarcode(barcode: String, source: String, rawJson: String) {
        writableDatabase.insertWithOnConflict(
            T_FOOD_CACHE,
            null,
            ContentValues().apply {
                put("barcode", barcode)
                put("source", source)
                put("raw_json", rawJson)
                put("fetched_at", System.currentTimeMillis())
            },
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    @Synchronized
    fun getCachedFoodBarcode(barcode: String): String? {
        readableDatabase.rawQuery(
            "SELECT raw_json FROM $T_FOOD_CACHE WHERE barcode = ?",
            arrayOf(barcode)
        ).use { c ->
            return if (c.moveToFirst()) c.getString(0) else null
        }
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
            FROM $T_MEALS WHERE date IN ($placeholders) GROUP BY date
            """.trimIndent(),
            datesAsc.toTypedArray()
        ).use { c ->
            while (c.moveToNext()) {
                val d = c.getString(0)
                map[d] = DailyNutritionSummary(d, c.getInt(1), c.getFloat(2), c.getFloat(3), c.getFloat(4))
            }
        }
        return datesAsc.map { d -> map[d] ?: DailyNutritionSummary(d, 0, 0f, 0f, 0f) }
    }

    @Synchronized
    fun getAllDatesWithMeals(): Set<String> {
        val result = mutableSetOf<String>()
        readableDatabase.rawQuery("SELECT DISTINCT date FROM $T_MEALS", null).use { c ->
            while (c.moveToNext()) result.add(c.getString(0))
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
        readableDatabase.rawQuery("SELECT steps, goal FROM $T_STEPS WHERE date = ?", arrayOf(date)).use { c ->
            if (c.moveToFirst()) return StepEntry(date = date, steps = c.getInt(0), goal = c.getInt(1))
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
            """
            SELECT id, name, muscle_group, equipment, is_custom,
                   source, external_id, secondary_muscles, aliases, instructions, image_ref, media_url, attribution
            FROM $T_EXERCISES ORDER BY is_custom DESC, muscle_group ASC, name ASC
            """.trimIndent(),
            null
        ).use { c ->
            while (c.moveToNext()) {
                result.add(
                    ExerciseItem(
                        id = c.getLong(0),
                        name = c.getString(1),
                        muscleGroup = c.getString(2),
                        equipment = c.getString(3),
                        isCustom = c.getInt(4) == 1,
                        source = c.getString(5),
                        externalId = c.getString(6),
                        secondaryMuscles = c.getString(7),
                        aliases = c.getString(8),
                        instructions = c.getString(9),
                        imageRef = c.getString(10),
                        mediaUrl = c.getString(11),
                        attribution = c.getString(12)
                    )
                )
            }
        }
        return result
    }

    @Synchronized
    fun insertExercise(exercise: ExerciseItem): Long {
        return writableDatabase.insert(T_EXERCISES, null, exerciseValues(exercise))
    }

    @Synchronized
    fun upsertExercisesBulk(exercises: List<ExerciseItem>): Int {
        val db = writableDatabase
        val existing = mutableSetOf<String>()
        db.rawQuery("SELECT name FROM $T_EXERCISES", null).use { c ->
            while (c.moveToNext()) existing.add(c.getString(0).lowercase())
        }
        var added = 0
        db.beginTransaction()
        try {
            exercises.forEach { ex ->
                val key = ex.name.trim().lowercase()
                if (key.isNotEmpty() && !existing.contains(key)) {
                    db.insert(T_EXERCISES, null, exerciseValues(ex))
                    existing.add(key)
                    added++
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return added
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
                result.add(WorkoutRoutine(c.getLong(0), c.getString(1), c.getString(2), list))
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
                val log = WorkoutSetLog(c.getLong(0), c.getLong(1), c.getString(2), c.getInt(3), c.getFloat(4), c.getInt(5))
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
                sessions.add(WorkoutSession(id, c.getString(1), c.getString(2), c.getInt(3), c.getFloat(4), setsBySession[id].orEmpty()))
            }
        }
        return sessions
    }

    @Synchronized
    fun getWeightEntries(): List<WeightEntry> {
        val result = mutableListOf<WeightEntry>()
        readableDatabase.rawQuery("SELECT id, date, weight_kg FROM $T_WEIGHT ORDER BY date ASC", null).use { c ->
            while (c.moveToNext()) result.add(WeightEntry(c.getLong(0), c.getString(1), c.getFloat(2)))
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

    // --- Module 3: Skincare ---
    @Synchronized
    fun getAllSkincareRules(): List<SkincareRule> {
        val list = mutableListOf<SkincareRule>()
        readableDatabase.rawQuery(
            "SELECT id, ingredient_key, display_name, synonyms_csv, typical_range, irritation_risk, conflicts_csv, notes FROM $T_SKINCARE_RULES",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    SkincareRule(
                        id = c.getString(0),
                        ingredientKey = c.getString(1),
                        displayName = c.getString(2),
                        synonyms = c.getString(3).split("|").filter { it.isNotBlank() },
                        typicalRange = c.getString(4),
                        irritationRisk = c.getString(5),
                        conflicts = c.getString(6).split("|").filter { it.isNotBlank() },
                        notes = c.getString(7)
                    )
                )
            }
        }
        return list
    }

    @Synchronized
    fun getAllSkincareProducts(): List<SkincareProduct> {
        val list = mutableListOf<SkincareProduct>()
        readableDatabase.rawQuery(
            "SELECT id, barcode, brand, name, inci_raw, allergens, labels, source, routine_slot, matched_rules_csv FROM $T_SKINCARE_PRODUCTS ORDER BY id DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    SkincareProduct(
                        id = c.getLong(0),
                        barcode = c.getString(1),
                        brand = c.getString(2),
                        name = c.getString(3),
                        inciRaw = c.getString(4),
                        allergens = c.getString(5),
                        labels = c.getString(6),
                        source = c.getString(7),
                        routineSlot = c.getString(8),
                        matchedRuleIds = c.getString(9).split("|").filter { it.isNotBlank() }
                    )
                )
            }
        }
        return list
    }

    @Synchronized
    fun insertSkincareProduct(product: SkincareProduct): Long {
        return writableDatabase.insert(T_SKINCARE_PRODUCTS, null, ContentValues().apply {
            put("barcode", product.barcode)
            put("brand", product.brand.trim())
            put("name", product.name.trim())
            put("inci_raw", product.inciRaw.trim())
            put("allergens", product.allergens)
            put("labels", product.labels)
            put("source", product.source)
            put("routine_slot", product.routineSlot)
            put("matched_rules_csv", product.matchedRuleIds.joinToString("|"))
        })
    }

    @Synchronized
    fun updateSkincareSlot(id: Long, slot: String) {
        writableDatabase.update(
            T_SKINCARE_PRODUCTS,
            ContentValues().apply { put("routine_slot", slot) },
            "id = ?",
            arrayOf(id.toString())
        )
    }

    @Synchronized
    fun deleteSkincareProduct(id: Long) {
        writableDatabase.delete(T_SKINCARE_PRODUCTS, "id = ?", arrayOf(id.toString()))
    }

    // --- Module 4: Supplements, NIH ODS & DSLD ---
    @Synchronized
    fun getAllSupplements(): List<SupplementEntry> {
        val list = mutableListOf<SupplementEntry>()
        readableDatabase.rawQuery(
            "SELECT id, name, form, dose_amount, dose_unit, timing, source, dsld_id, is_us_ref, notes FROM $T_SUPP_STACK ORDER BY id DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    SupplementEntry(
                        id = c.getLong(0),
                        name = c.getString(1),
                        form = c.getString(2),
                        doseAmount = c.getFloat(3),
                        doseUnit = c.getString(4),
                        timing = c.getString(5),
                        source = c.getString(6),
                        dsldId = c.getString(7),
                        isUsRef = c.getInt(8) == 1,
                        notes = c.getString(9)
                    )
                )
            }
        }
        return list
    }

    @Synchronized
    fun insertSupplement(entry: SupplementEntry): Long {
        return writableDatabase.insert(T_SUPP_STACK, null, ContentValues().apply {
            put("name", entry.name.trim())
            put("form", entry.form.trim())
            put("dose_amount", entry.doseAmount.coerceAtLeast(0f))
            put("dose_unit", entry.doseUnit.trim().ifEmpty { "mg" })
            put("timing", entry.timing.trim().ifEmpty { "Morning" })
            put("source", entry.source)
            put("dsld_id", entry.dsldId)
            put("is_us_ref", if (entry.isUsRef) 1 else 0)
            put("notes", entry.notes.trim())
        })
    }

    @Synchronized
    fun deleteSupplement(id: Long) {
        writableDatabase.delete(T_SUPP_STACK, "id = ?", arrayOf(id.toString()))
    }

    @Synchronized
    fun upsertNihOdsSheet(sheet: NihOdsSheet) {
        writableDatabase.insertWithOnConflict(
            T_NIH_ODS,
            null,
            ContentValues().apply {
                put("resource_name", sheet.resourceName)
                put("title", sheet.title)
                put("plain_text", sheet.plainText)
                put("source_url", sheet.sourceUrl)
                put("fetched_at", sheet.fetchedAt)
            },
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    @Synchronized
    fun getAllNihOdsSheets(): List<NihOdsSheet> {
        val list = mutableListOf<NihOdsSheet>()
        readableDatabase.rawQuery(
            "SELECT resource_name, title, plain_text, source_url, fetched_at FROM $T_NIH_ODS ORDER BY fetched_at DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(NihOdsSheet(c.getString(0), c.getString(1), c.getString(2), c.getString(3), c.getLong(4)))
            }
        }
        return list
    }

    @Synchronized
    fun upsertDsldLabels(labels: List<DsldLabelRecord>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            labels.forEach { l ->
                db.insertWithOnConflict(
                    T_DSLD,
                    null,
                    ContentValues().apply {
                        put("id", l.id)
                        put("product_name", l.productName)
                        put("brand", l.brand)
                        put("serving_size", l.servingSize)
                        put("ingredients_summary", l.ingredientsSummary)
                        put("statements", l.statements)
                        put("is_us_marketed", if (l.isUsMarketed) 1 else 0)
                    },
                    SQLiteDatabase.CONFLICT_REPLACE
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    @Synchronized
    fun getAllDsldLabels(): List<DsldLabelRecord> {
        val list = mutableListOf<DsldLabelRecord>()
        readableDatabase.rawQuery(
            "SELECT id, product_name, brand, serving_size, ingredients_summary, statements, is_us_marketed FROM $T_DSLD ORDER BY product_name ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(DsldLabelRecord(c.getString(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4), c.getString(5), c.getInt(6) == 1))
            }
        }
        return list
    }

    @Synchronized
    fun insertSupplementQa(entry: SupplementQaEntry): Long {
        return writableDatabase.insert(T_SUPP_QA, null, ContentValues().apply {
            put("question", entry.question)
            put("answer", entry.answer)
            put("citations", entry.citations)
            put("used_llm", if (entry.usedLlm) 1 else 0)
        })
    }

    @Synchronized
    fun getSupplementQaLogs(): List<SupplementQaEntry> {
        val list = mutableListOf<SupplementQaEntry>()
        readableDatabase.rawQuery(
            "SELECT id, question, answer, citations, used_llm FROM $T_SUPP_QA ORDER BY id DESC LIMIT 12",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(SupplementQaEntry(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getInt(4) == 1))
            }
        }
        return list
    }

    @Synchronized
    fun deleteSupplementQa(id: Long) {
        writableDatabase.delete(T_SUPP_QA, "id = ?", arrayOf(id.toString()))
    }

    // --- v1.6.0: Full Backup & Cloud Sync Snapshot Helpers ---
    @Synchronized
    fun getAllMealEntries(): List<MealEntry> {
        val result = mutableListOf<MealEntry>()
        readableDatabase.rawQuery(
            "SELECT id, date, meal_type, food_name, grams, calories, protein_g, carbs_g, fat_g FROM $T_MEALS ORDER BY id ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val mealType = MealType.entries.firstOrNull { it.name == c.getString(2) } ?: MealType.SNACK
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
    fun getAllStepEntries(): List<StepEntry> {
        val result = mutableListOf<StepEntry>()
        readableDatabase.rawQuery(
            "SELECT date, steps, goal FROM $T_STEPS ORDER BY date ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                result.add(StepEntry(date = c.getString(0), steps = c.getInt(1), goal = c.getInt(2)))
            }
        }
        return result
    }

    @Synchronized
    fun replaceUserTablesFromSnapshot(
        meals: List<MealEntry>?,
        customFoods: List<FoodItem>?,
        customExercises: List<ExerciseItem>?,
        routines: List<WorkoutRoutine>?,
        sessions: List<WorkoutSession>?,
        weights: List<WeightEntry>?,
        steps: List<StepEntry>?,
        skincareProducts: List<SkincareProduct>?,
        supplements: List<SupplementEntry>?,
        qaLogs: List<SupplementQaEntry>?
    ) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            if (meals != null) {
                db.delete(T_MEALS, null, null)
                meals.forEach { entry ->
                    db.insert(T_MEALS, null, ContentValues().apply {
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
            }
            if (customFoods != null) {
                db.delete(T_FOODS, "is_custom = 1", null)
                customFoods.forEach { f -> db.insert(T_FOODS, null, foodValues(f, isCustom = true)) }
            }
            if (customExercises != null) {
                db.delete(T_EXERCISES, "is_custom = 1", null)
                customExercises.forEach { ex -> db.insert(T_EXERCISES, null, exerciseValues(ex.copy(isCustom = true))) }
            }
            if (routines != null) {
                db.delete(T_ROUTINES, null, null)
                routines.forEach { r ->
                    db.insert(T_ROUTINES, null, ContentValues().apply {
                        put("name", r.name)
                        put("description", r.description)
                        put("exercises_csv", r.exerciseNames.joinToString("|"))
                    })
                }
            }
            if (sessions != null) {
                db.delete(T_SETS, null, null)
                db.delete(T_SESSIONS, null, null)
                sessions.sortedBy { it.id }.forEach { s ->
                    val sid = db.insert(T_SESSIONS, null, ContentValues().apply {
                        put("date", s.date)
                        put("routine_name", s.routineName)
                        put("duration_minutes", s.durationMinutes)
                        put("total_volume_kg", s.totalVolumeKg)
                    })
                    s.sets.forEach { set ->
                        db.insert(T_SETS, null, ContentValues().apply {
                            put("session_id", sid)
                            put("exercise_name", set.exerciseName)
                            put("set_number", set.setNumber)
                            put("weight_kg", set.weightKg)
                            put("reps", set.reps)
                        })
                    }
                }
            }
            if (weights != null) {
                db.delete(T_WEIGHT, null, null)
                weights.forEach { w ->
                    db.insertWithOnConflict(
                        T_WEIGHT,
                        null,
                        ContentValues().apply {
                            put("date", w.date)
                            put("weight_kg", w.weightKg)
                        },
                        SQLiteDatabase.CONFLICT_REPLACE
                    )
                }
            }
            if (steps != null) {
                db.delete(T_STEPS, null, null)
                steps.forEach { st ->
                    db.insertWithOnConflict(
                        T_STEPS,
                        null,
                        ContentValues().apply {
                            put("date", st.date)
                            put("steps", st.steps.coerceAtLeast(0))
                            put("goal", st.goal.coerceAtLeast(1000))
                        },
                        SQLiteDatabase.CONFLICT_REPLACE
                    )
                }
            }
            if (skincareProducts != null) {
                db.delete(T_SKINCARE_PRODUCTS, null, null)
                skincareProducts.forEach { p ->
                    db.insert(T_SKINCARE_PRODUCTS, null, ContentValues().apply {
                        put("barcode", p.barcode)
                        put("brand", p.brand.trim())
                        put("name", p.name.trim())
                        put("inci_raw", p.inciRaw.trim())
                        put("allergens", p.allergens)
                        put("labels", p.labels)
                        put("source", p.source)
                        put("routine_slot", p.routineSlot)
                        put("matched_rules_csv", p.matchedRuleIds.joinToString("|"))
                    })
                }
            }
            if (supplements != null) {
                db.delete(T_SUPP_STACK, null, null)
                supplements.forEach { sup ->
                    db.insert(T_SUPP_STACK, null, ContentValues().apply {
                        put("name", sup.name.trim())
                        put("form", sup.form.trim())
                        put("dose_amount", sup.doseAmount.coerceAtLeast(0f))
                        put("dose_unit", sup.doseUnit.trim().ifEmpty { "mg" })
                        put("timing", sup.timing.trim().ifEmpty { "Morning" })
                        put("source", sup.source)
                        put("dsld_id", sup.dsldId)
                        put("is_us_ref", if (sup.isUsRef) 1 else 0)
                        put("notes", sup.notes.trim())
                    })
                }
            }
            if (qaLogs != null) {
                db.delete(T_SUPP_QA, null, null)
                qaLogs.reversed().forEach { qa ->
                    db.insert(T_SUPP_QA, null, ContentValues().apply {
                        put("question", qa.question)
                        put("answer", qa.answer)
                        put("citations", qa.citations)
                        put("used_llm", if (qa.usedLlm) 1 else 0)
                    })
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
