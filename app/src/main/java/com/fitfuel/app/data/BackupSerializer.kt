package com.fitfuel.app.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Serializes every user-tracked Health Buddy record into 4 compact JSON sections
 * (`profile`, `nutrition`, `fitness`, `wellness`) so Firestore stays well below its
 * 1 MB document limit, and wraps them cleanly for local .json Export/Import backups.
 */
object BackupSerializer {
    const val SCHEMA_VERSION = 1

    data class ProfileData(
        val goals: DailyGoals,
        val uiPrefs: UiPreferences,
        val waterGoalMl: Int,
        val dailyPrefs: Map<String, String>
    )

    data class NutritionData(
        val meals: List<MealEntry>,
        val customFoods: List<FoodItem>
    )

    data class FitnessData(
        val customExercises: List<ExerciseItem>,
        val routines: List<WorkoutRoutine>,
        val sessions: List<WorkoutSession>,
        val weights: List<WeightEntry>,
        val steps: List<StepEntry>,
        val gymCheckInDates: Set<String>
    )

    data class WellnessData(
        val skincareProducts: List<SkincareProduct>,
        val supplements: List<SupplementEntry>,
        val qaLogs: List<SupplementQaEntry>
    )

    fun encodeSections(
        profile: ProfileData,
        nutrition: NutritionData,
        fitness: FitnessData,
        wellness: WellnessData
    ): Map<String, String> = mapOf(
        "profile" to encodeProfile(profile).toString(),
        "nutrition" to encodeNutrition(nutrition).toString(),
        "fitness" to encodeFitness(fitness).toString(),
        "wellness" to encodeWellness(wellness).toString()
    )

    fun encodeFullBackup(
        updatedAtMillis: Long,
        sections: Map<String, String>
    ): String {
        val root = JSONObject()
        root.put("app", "Health Buddy")
        root.put("schema_version", SCHEMA_VERSION)
        root.put("updated_at", updatedAtMillis)
        val secObj = JSONObject()
        sections.forEach { (k, v) -> secObj.put(k, JSONObject(v)) }
        root.put("sections", secObj)
        return root.toString(2)
    }

    fun decodeFullBackup(rawJson: String): Pair<Long, Map<String, String>>? = runCatching {
        val root = JSONObject(rawJson)
        val updatedAt = root.optLong("updated_at", System.currentTimeMillis())
        val secObj = root.optJSONObject("sections") ?: return@runCatching null
        val map = mutableMapOf<String, String>()
        listOf("profile", "nutrition", "fitness", "wellness").forEach { key ->
            secObj.optJSONObject(key)?.let { map[key] = it.toString() }
        }
        updatedAt to map
    }.getOrNull()

    private fun encodeProfile(p: ProfileData): JSONObject = JSONObject().apply {
        put("goal_calories", p.goals.calories)
        put("goal_protein", p.goals.proteinG)
        put("goal_carbs", p.goals.carbsG)
        put("goal_fat", p.goals.fatG)
        put("theme_preset", p.uiPrefs.themePresetName)
        put("step_goal", p.uiPrefs.stepGoal)
        put("display_name", p.uiPrefs.displayName)
        put("avatar_id", p.uiPrefs.avatarId)
        put("water_goal_ml", p.waterGoalMl)
        val dp = JSONObject()
        p.dailyPrefs.forEach { (k, v) -> dp.put(k, v) }
        put("daily_prefs", dp)
    }

    fun decodeProfile(json: String): ProfileData? = runCatching {
        val o = JSONObject(json)
        val dp = mutableMapOf<String, String>()
        o.optJSONObject("daily_prefs")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                dp[k] = obj.optString(k)
            }
        }
        ProfileData(
            goals = DailyGoals(
                calories = o.optInt("goal_calories", 2200),
                proteinG = o.optInt("goal_protein", 150),
                carbsG = o.optInt("goal_carbs", 230),
                fatG = o.optInt("goal_fat", 70)
            ),
            uiPrefs = UiPreferences(
                themePresetName = o.optString("theme_preset", "COASTAL_SUNNY"),
                stepGoal = o.optInt("step_goal", 8000),
                displayName = o.optString("display_name", ""),
                avatarId = o.optString("avatar_id", "wave_bot")
            ),
            waterGoalMl = o.optInt("water_goal_ml", 2500),
            dailyPrefs = dp
        )
    }.getOrNull()

    private fun encodeNutrition(n: NutritionData): JSONObject = JSONObject().apply {
        put("meals", JSONArray().apply {
            n.meals.forEach { m ->
                put(JSONObject().apply {
                    put("date", m.date)
                    put("meal_type", m.mealType.name)
                    put("food_name", m.foodName)
                    put("grams", m.grams.toDouble())
                    put("calories", m.calories)
                    put("protein_g", m.proteinG.toDouble())
                    put("carbs_g", m.carbsG.toDouble())
                    put("fat_g", m.fatG.toDouble())
                })
            }
        })
        put("custom_foods", JSONArray().apply {
            n.customFoods.forEach { f ->
                put(JSONObject().apply {
                    put("name", f.name)
                    put("category", f.category)
                    put("serving_label", f.servingLabel)
                    put("serving_grams", f.servingGrams.toDouble())
                    put("calories", f.calories)
                    put("protein_g", f.proteinG.toDouble())
                    put("carbs_g", f.carbsG.toDouble())
                    put("fat_g", f.fatG.toDouble())
                    put("source", f.source)
                    put("katori_grams", f.katoriGrams.toDouble())
                    put("serving_unit", f.servingUnit)
                    put("barcode", f.barcode)
                })
            }
        })
    }

    fun decodeNutrition(json: String): NutritionData? = runCatching {
        val o = JSONObject(json)
        val meals = mutableListOf<MealEntry>()
        o.optJSONArray("meals")?.let { arr ->
            for (i in 0 until arr.length()) {
                val m = arr.optJSONObject(i) ?: continue
                val mt = MealType.entries.firstOrNull { it.name == m.optString("meal_type") } ?: MealType.SNACK
                meals.add(
                    MealEntry(
                        date = m.optString("date"),
                        mealType = mt,
                        foodName = m.optString("food_name"),
                        grams = m.optDouble("grams", 0.0).toFloat(),
                        calories = m.optInt("calories", 0),
                        proteinG = m.optDouble("protein_g", 0.0).toFloat(),
                        carbsG = m.optDouble("carbs_g", 0.0).toFloat(),
                        fatG = m.optDouble("fat_g", 0.0).toFloat()
                    )
                )
            }
        }
        val foods = mutableListOf<FoodItem>()
        o.optJSONArray("custom_foods")?.let { arr ->
            for (i in 0 until arr.length()) {
                val f = arr.optJSONObject(i) ?: continue
                foods.add(
                    FoodItem(
                        name = f.optString("name"),
                        category = f.optString("category", "Custom"),
                        servingLabel = f.optString("serving_label", "100 g"),
                        servingGrams = f.optDouble("serving_grams", 100.0).toFloat(),
                        calories = f.optInt("calories", 0),
                        proteinG = f.optDouble("protein_g", 0.0).toFloat(),
                        carbsG = f.optDouble("carbs_g", 0.0).toFloat(),
                        fatG = f.optDouble("fat_g", 0.0).toFloat(),
                        isCustom = true,
                        source = f.optString("source", "custom"),
                        katoriGrams = f.optDouble("katori_grams", 150.0).toFloat(),
                        servingUnit = f.optString("serving_unit", "g"),
                        barcode = f.optString("barcode")
                    )
                )
            }
        }
        NutritionData(meals = meals, customFoods = foods)
    }.getOrNull()

    private fun encodeFitness(fit: FitnessData): JSONObject = JSONObject().apply {
        put("custom_exercises", JSONArray().apply {
            fit.customExercises.forEach { ex ->
                put(JSONObject().apply {
                    put("name", ex.name)
                    put("muscle_group", ex.muscleGroup)
                    put("equipment", ex.equipment)
                })
            }
        })
        put("routines", JSONArray().apply {
            fit.routines.forEach { r ->
                put(JSONObject().apply {
                    put("name", r.name)
                    put("description", r.description)
                    put("exercises", JSONArray(r.exerciseNames))
                })
            }
        })
        put("sessions", JSONArray().apply {
            fit.sessions.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("date", s.date)
                    put("routine_name", s.routineName)
                    put("duration_minutes", s.durationMinutes)
                    put("total_volume_kg", s.totalVolumeKg.toDouble())
                    put("sets", JSONArray().apply {
                        s.sets.forEach { st ->
                            put(JSONObject().apply {
                                put("exercise_name", st.exerciseName)
                                put("set_number", st.setNumber)
                                put("weight_kg", st.weightKg.toDouble())
                                put("reps", st.reps)
                            })
                        }
                    })
                })
            }
        })
        put("weights", JSONArray().apply {
            fit.weights.forEach { w ->
                put(JSONObject().apply {
                    put("date", w.date)
                    put("weight_kg", w.weightKg.toDouble())
                })
            }
        })
        put("steps", JSONArray().apply {
            fit.steps.forEach { st ->
                put(JSONObject().apply {
                    put("date", st.date)
                    put("steps", st.steps)
                    put("goal", st.goal)
                })
            }
        })
        put("gym_check_ins", JSONArray(fit.gymCheckInDates.sorted()))
    }

    fun decodeFitness(json: String): FitnessData? = runCatching {
        val o = JSONObject(json)
        val exList = mutableListOf<ExerciseItem>()
        o.optJSONArray("custom_exercises")?.let { arr ->
            for (i in 0 until arr.length()) {
                val e = arr.optJSONObject(i) ?: continue
                exList.add(ExerciseItem(name = e.optString("name"), muscleGroup = e.optString("muscle_group", "Other"), equipment = e.optString("equipment", "Other"), isCustom = true, source = "custom"))
            }
        }
        val routines = mutableListOf<WorkoutRoutine>()
        o.optJSONArray("routines")?.let { arr ->
            for (i in 0 until arr.length()) {
                val r = arr.optJSONObject(i) ?: continue
                val names = mutableListOf<String>()
                r.optJSONArray("exercises")?.let { ea -> for (j in 0 until ea.length()) names.add(ea.optString(j)) }
                routines.add(WorkoutRoutine(name = r.optString("name"), description = r.optString("description"), exerciseNames = names))
            }
        }
        val sessions = mutableListOf<WorkoutSession>()
        o.optJSONArray("sessions")?.let { arr ->
            for (i in 0 until arr.length()) {
                val s = arr.optJSONObject(i) ?: continue
                val sets = mutableListOf<WorkoutSetLog>()
                s.optJSONArray("sets")?.let { sa ->
                    for (j in 0 until sa.length()) {
                        val st = sa.optJSONObject(j) ?: continue
                        sets.add(
                            WorkoutSetLog(
                                exerciseName = st.optString("exercise_name"),
                                setNumber = st.optInt("set_number", j + 1),
                                weightKg = st.optDouble("weight_kg", 0.0).toFloat(),
                                reps = st.optInt("reps", 0)
                            )
                        )
                    }
                }
                sessions.add(
                    WorkoutSession(
                        id = s.optLong("id", i.toLong()),
                        date = s.optString("date"),
                        routineName = s.optString("routine_name"),
                        durationMinutes = s.optInt("duration_minutes", 30),
                        totalVolumeKg = s.optDouble("total_volume_kg", 0.0).toFloat(),
                        sets = sets
                    )
                )
            }
        }
        val weights = mutableListOf<WeightEntry>()
        o.optJSONArray("weights")?.let { arr ->
            for (i in 0 until arr.length()) {
                val w = arr.optJSONObject(i) ?: continue
                weights.add(WeightEntry(date = w.optString("date"), weightKg = w.optDouble("weight_kg", 0.0).toFloat()))
            }
        }
        val steps = mutableListOf<StepEntry>()
        o.optJSONArray("steps")?.let { arr ->
            for (i in 0 until arr.length()) {
                val st = arr.optJSONObject(i) ?: continue
                steps.add(StepEntry(date = st.optString("date"), steps = st.optInt("steps", 0), goal = st.optInt("goal", 8000)))
            }
        }
        val checkIns = mutableSetOf<String>()
        o.optJSONArray("gym_check_ins")?.let { arr ->
            for (i in 0 until arr.length()) {
                val d = arr.optString(i).trim()
                if (d.isNotEmpty()) checkIns.add(d)
            }
        }
        FitnessData(exList, routines, sessions, weights, steps, checkIns)
    }.getOrNull()

    private fun encodeWellness(w: WellnessData): JSONObject = JSONObject().apply {
        put("skincare_products", JSONArray().apply {
            w.skincareProducts.forEach { p ->
                put(JSONObject().apply {
                    put("barcode", p.barcode)
                    put("brand", p.brand)
                    put("name", p.name)
                    put("inci_raw", p.inciRaw)
                    put("allergens", p.allergens)
                    put("labels", p.labels)
                    put("source", p.source)
                    put("routine_slot", p.routineSlot)
                    put("matched_rule_ids", JSONArray(p.matchedRuleIds))
                })
            }
        })
        put("supplements", JSONArray().apply {
            w.supplements.forEach { s ->
                put(JSONObject().apply {
                    put("name", s.name)
                    put("form", s.form)
                    put("dose_amount", s.doseAmount.toDouble())
                    put("dose_unit", s.doseUnit)
                    put("timing", s.timing)
                    put("source", s.source)
                    put("dsld_id", s.dsldId)
                    put("is_us_ref", s.isUsRef)
                    put("notes", s.notes)
                })
            }
        })
        put("qa_logs", JSONArray().apply {
            w.qaLogs.forEach { q ->
                put(JSONObject().apply {
                    put("question", q.question)
                    put("answer", q.answer)
                    put("citations", q.citations)
                    put("used_llm", q.usedLlm)
                })
            }
        })
    }

    fun decodeWellness(json: String): WellnessData? = runCatching {
        val o = JSONObject(json)
        val products = mutableListOf<SkincareProduct>()
        o.optJSONArray("skincare_products")?.let { arr ->
            for (i in 0 until arr.length()) {
                val p = arr.optJSONObject(i) ?: continue
                val ruleIds = mutableListOf<String>()
                p.optJSONArray("matched_rule_ids")?.let { ra -> for (j in 0 until ra.length()) ruleIds.add(ra.optString(j)) }
                products.add(
                    SkincareProduct(
                        barcode = p.optString("barcode"),
                        brand = p.optString("brand"),
                        name = p.optString("name"),
                        inciRaw = p.optString("inci_raw"),
                        allergens = p.optString("allergens"),
                        labels = p.optString("labels"),
                        source = p.optString("source", "manual"),
                        routineSlot = p.optString("routine_slot", "PM"),
                        matchedRuleIds = ruleIds
                    )
                )
            }
        }
        val supps = mutableListOf<SupplementEntry>()
        o.optJSONArray("supplements")?.let { arr ->
            for (i in 0 until arr.length()) {
                val s = arr.optJSONObject(i) ?: continue
                supps.add(
                    SupplementEntry(
                        name = s.optString("name"),
                        form = s.optString("form"),
                        doseAmount = s.optDouble("dose_amount", 0.0).toFloat(),
                        doseUnit = s.optString("dose_unit", "mg"),
                        timing = s.optString("timing", "Morning"),
                        source = s.optString("source", "manual"),
                        dsldId = s.optString("dsld_id"),
                        isUsRef = s.optBoolean("is_us_ref", false),
                        notes = s.optString("notes")
                    )
                )
            }
        }
        val qaLogs = mutableListOf<SupplementQaEntry>()
        o.optJSONArray("qa_logs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val q = arr.optJSONObject(i) ?: continue
                qaLogs.add(
                    SupplementQaEntry(
                        question = q.optString("question"),
                        answer = q.optString("answer"),
                        citations = q.optString("citations"),
                        usedLlm = q.optBoolean("used_llm", false)
                    )
                )
            }
        }
        WellnessData(products, supps, qaLogs)
    }.getOrNull()
}
