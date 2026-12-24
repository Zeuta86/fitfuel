package com.fitfuel.app.data

enum class MealType(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snack")
}

data class DailyGoals(
    val calories: Int = 2200,
    val proteinG: Int = 150,
    val carbsG: Int = 230,
    val fatG: Int = 70
)

data class UiPreferences(
    val themePresetName: String = "COASTAL_SUNNY",
    val stepGoal: Int = 8000,
    val displayName: String = "",
    val avatarId: String = "wave_bot",
    val avatarPhotoPath: String = ""
)

data class StepEntry(
    val date: String,
    val steps: Int,
    val goal: Int
)

data class FoodItem(
    val id: Long = 0,
    val name: String,
    val category: String,
    val servingLabel: String,
    val servingGrams: Float,
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float,
    val isCustom: Boolean = false,
    val source: String = "seed",          // seed | indian_homemade | usda_fdc | off | custom
    val externalId: String = "",
    val katoriGrams: Float = 150f,
    val servingUnit: String = "g",        // g | katori | piece | ml
    val micronutrientsJson: String = "",
    val nutriscore: String = "",
    val novaGroup: Int = 0,
    val additives: String = "",
    val allergens: String = "",
    val barcode: String = ""
)

data class MealEntry(
    val id: Long = 0,
    val date: String,
    val mealType: MealType,
    val foodName: String,
    val grams: Float,
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float
)

data class DailyNutritionSummary(
    val date: String,
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float
)

data class ParsedMealIntent(
    val query: String,
    val amountValue: Float,
    val amountUnit: String                // katori | g | piece | ml
)

data class ResolvedMealSuggestion(
    val intent: ParsedMealIntent,
    val matchedFood: FoodItem,
    val computedGrams: Float,
    val computedCalories: Int,
    val computedProteinG: Float,
    val computedCarbsG: Float,
    val computedFatG: Float
)

data class ExerciseItem(
    val id: Long = 0,
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val isCustom: Boolean = false,
    val source: String = "seed",          // seed | repdb | movekit | exercisedb | custom
    val externalId: String = "",
    val secondaryMuscles: String = "",
    val aliases: String = "",
    val instructions: String = "",
    val imageRef: String = "",
    val mediaUrl: String = "",
    val attribution: String = ""
)

data class WorkoutRoutine(
    val id: Long = 0,
    val name: String,
    val description: String,
    val exerciseNames: List<String>
)

data class ActiveSet(
    val id: Long,
    val weightKg: String,
    val reps: String,
    val completed: Boolean = false,
    val previousBest: String? = null
)

data class ActiveExercise(
    val exerciseName: String,
    val muscleGroup: String,
    val sets: List<ActiveSet>
)

data class ActiveWorkout(
    val routineName: String,
    val startedAtMillis: Long,
    val exercises: List<ActiveExercise>
)

data class WorkoutSetLog(
    val id: Long = 0,
    val sessionId: Long = 0,
    val exerciseName: String,
    val setNumber: Int,
    val weightKg: Float,
    val reps: Int
)

data class WorkoutSession(
    val id: Long = 0,
    val date: String,
    val routineName: String,
    val durationMinutes: Int,
    val totalVolumeKg: Float,
    val sets: List<WorkoutSetLog> = emptyList()
)

data class WeightEntry(
    val id: Long = 0,
    val date: String,
    val weightKg: Float
)

data class ExercisePR(
    val exerciseName: String,
    val maxWeightKg: Float,
    val maxWeightReps: Int,
    val estimatedOneRmKg: Float,
    val bestDate: String
)

data class ExerciseHistoryPoint(
    val date: String,
    val topWeightKg: Float,
    val totalVolumeKg: Float
)

data class RestTimerState(
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 90,
    val isRunning: Boolean = false,
    val isVisible: Boolean = false
)

// --- Module 3: Skincare & Ingredient Analysis ---
data class SkincareRule(
    val id: String,
    val ingredientKey: String,
    val displayName: String,
    val synonyms: List<String>,
    val typicalRange: String,
    val irritationRisk: String,
    val conflicts: List<String>,
    val notes: String
)

data class SkincareProduct(
    val id: Long = 0,
    val barcode: String = "",
    val brand: String = "",
    val name: String,
    val inciRaw: String,
    val allergens: String = "",
    val labels: String = "",
    val source: String = "manual",        // obf | manual | ocr_paste
    val routineSlot: String = "PM",       // AM | PM | BOTH
    val matchedRuleIds: List<String> = emptyList()
)

data class SkincareConflict(
    val firstProduct: String,
    val firstActive: String,
    val secondProduct: String,
    val secondActive: String,
    val detail: String
)

data class SkincareAnalysisResult(
    val matchedRulesByProduct: Map<Long, List<SkincareRule>>,
    val conflicts: List<SkincareConflict>,
    val summaryText: String,
    val usedLlm: Boolean
)

// --- Module 4: Supplements & Health Facts ---
data class SupplementEntry(
    val id: Long = 0,
    val name: String,
    val form: String = "",
    val doseAmount: Float = 0f,
    val doseUnit: String = "mg",
    val timing: String = "Morning",
    val source: String = "manual",        // manual | dsld
    val dsldId: String = "",
    val isUsRef: Boolean = false,
    val notes: String = ""
)

data class NihOdsSheet(
    val resourceName: String,
    val title: String,
    val plainText: String,
    val sourceUrl: String,
    val fetchedAt: Long = System.currentTimeMillis()
)

data class DsldLabelRecord(
    val id: String,
    val productName: String,
    val brand: String,
    val servingSize: String,
    val ingredientsSummary: String,
    val statements: String,
    val isUsMarketed: Boolean = true
)

data class SupplementQaEntry(
    val id: Long = 0,
    val question: String,
    val answer: String,
    val citations: String,
    val usedLlm: Boolean = false
)

// --- Module 5 (v1.5.0): Hydration, Sleep & Indian Meal Bowls ---
data class IndianMealTemplate(
    val name: String,
    val mealType: String,
    val tag: String,
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float,
    val description: String
)
