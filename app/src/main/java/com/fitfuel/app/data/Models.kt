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
    val themePresetName: String = "INK_PARCHMENT",
    val stepGoal: Int = 8000,
    val displayName: String = ""
)

data class StepEntry(
    val date: String,         // yyyy-MM-dd
    val steps: Int,
    val goal: Int
)

data class FoodItem(
    val id: Long = 0,
    val name: String,
    val category: String,
    val servingLabel: String, // e.g., "100 g" or "1 large egg (50 g)"
    val servingGrams: Float,  // base unit weight in grams
    val calories: Int,        // per serving
    val proteinG: Float,      // per serving
    val carbsG: Float,        // per serving
    val fatG: Float,          // per serving
    val isCustom: Boolean = false
)

data class MealEntry(
    val id: Long = 0,
    val date: String,         // yyyy-MM-dd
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

data class ExerciseItem(
    val id: Long = 0,
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val isCustom: Boolean = false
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
    val date: String,         // yyyy-MM-dd
    val routineName: String,
    val durationMinutes: Int,
    val totalVolumeKg: Float,
    val sets: List<WorkoutSetLog> = emptyList()
)

data class WeightEntry(
    val id: Long = 0,
    val date: String,         // yyyy-MM-dd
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
