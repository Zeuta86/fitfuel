package com.fitfuel.app.data

object SeedData {
    val foods: List<FoodItem> = listOf(
        // Proteins
        FoodItem(name = "Chicken Breast (Cooked)", category = "Protein", servingLabel = "100 g", servingGrams = 100f, calories = 165, proteinG = 31f, carbsG = 0f, fatG = 3.6f),
        FoodItem(name = "Whole Egg (Large)", category = "Protein", servingLabel = "1 egg (50 g)", servingGrams = 50f, calories = 72, proteinG = 6.3f, carbsG = 0.4f, fatG = 4.8f),
        FoodItem(name = "Egg Whites", category = "Protein", servingLabel = "100 g", servingGrams = 100f, calories = 52, proteinG = 11f, carbsG = 0.7f, fatG = 0.2f),
        FoodItem(name = "Whey Protein Powder", category = "Protein", servingLabel = "1 scoop (30 g)", servingGrams = 30f, calories = 120, proteinG = 24f, carbsG = 3f, fatG = 1.5f),
        FoodItem(name = "Greek Yogurt (Plain, 0%)", category = "Dairy", servingLabel = "100 g", servingGrams = 100f, calories = 59, proteinG = 10f, carbsG = 3.6f, fatG = 0.4f),
        FoodItem(name = "Paneer (Low Fat)", category = "Dairy", servingLabel = "100 g", servingGrams = 100f, calories = 210, proteinG = 20f, carbsG = 3f, fatG = 13f),
        FoodItem(name = "Salmon Fillet (Cooked)", category = "Protein", servingLabel = "100 g", servingGrams = 100f, calories = 208, proteinG = 20f, carbsG = 0f, fatG = 13f),
        FoodItem(name = "Tuna (Canned in Water)", category = "Protein", servingLabel = "100 g", servingGrams = 100f, calories = 116, proteinG = 26f, carbsG = 0f, fatG = 1f),
        FoodItem(name = "Lean Beef (90/10, Cooked)", category = "Protein", servingLabel = "100 g", servingGrams = 100f, calories = 217, proteinG = 26f, carbsG = 0f, fatG = 12f),
        FoodItem(name = "Tofu (Firm)", category = "Protein", servingLabel = "100 g", servingGrams = 100f, calories = 144, proteinG = 17f, carbsG = 3f, fatG = 8.7f),
        FoodItem(name = "Milk (Skimmed / Toned)", category = "Dairy", servingLabel = "250 ml", servingGrams = 250f, calories = 115, proteinG = 8f, carbsG = 12f, fatG = 3.8f),
        FoodItem(name = "Cottage Cheese", category = "Dairy", servingLabel = "100 g", servingGrams = 100f, calories = 98, proteinG = 11f, carbsG = 3.4f, fatG = 4.3f),

        // Carbs & Grains
        FoodItem(name = "White Rice (Cooked)", category = "Carbs", servingLabel = "100 g", servingGrams = 100f, calories = 130, proteinG = 2.7f, carbsG = 28f, fatG = 0.3f),
        FoodItem(name = "Brown Rice (Cooked)", category = "Carbs", servingLabel = "100 g", servingGrams = 100f, calories = 112, proteinG = 2.6f, carbsG = 23f, fatG = 0.9f),
        FoodItem(name = "Rolled Oats (Dry)", category = "Carbs", servingLabel = "50 g", servingGrams = 50f, calories = 195, proteinG = 6.8f, carbsG = 34f, fatG = 3.5f),
        FoodItem(name = "Whole Wheat Roti", category = "Carbs", servingLabel = "1 roti (40 g)", servingGrams = 40f, calories = 120, proteinG = 3.5f, carbsG = 23f, fatG = 1.5f),
        FoodItem(name = "Whole Wheat Bread", category = "Carbs", servingLabel = "1 slice (30 g)", servingGrams = 30f, calories = 80, proteinG = 3.5f, carbsG = 14f, fatG = 1f),
        FoodItem(name = "Sweet Potato (Boiled)", category = "Carbs", servingLabel = "100 g", servingGrams = 100f, calories = 86, proteinG = 1.6f, carbsG = 20f, fatG = 0.1f),
        FoodItem(name = "Potato (Boiled)", category = "Carbs", servingLabel = "100 g", servingGrams = 100f, calories = 87, proteinG = 1.9f, carbsG = 20f, fatG = 0.1f),
        FoodItem(name = "Pasta (Cooked)", category = "Carbs", servingLabel = "100 g", servingGrams = 100f, calories = 158, proteinG = 5.8f, carbsG = 31f, fatG = 0.9f),
        FoodItem(name = "Cooked Lentils / Dal", category = "Carbs", servingLabel = "100 g", servingGrams = 100f, calories = 116, proteinG = 9f, carbsG = 20f, fatG = 0.4f),
        FoodItem(name = "Chickpeas (Cooked)", category = "Carbs", servingLabel = "100 g", servingGrams = 100f, calories = 164, proteinG = 8.9f, carbsG = 27f, fatG = 2.6f),

        // Fruits & Veggies
        FoodItem(name = "Banana (Medium)", category = "Fruit", servingLabel = "1 banana (118 g)", servingGrams = 118f, calories = 105, proteinG = 1.3f, carbsG = 27f, fatG = 0.4f),
        FoodItem(name = "Apple (Medium)", category = "Fruit", servingLabel = "1 apple (182 g)", servingGrams = 182f, calories = 95, proteinG = 0.5f, carbsG = 25f, fatG = 0.3f),
        FoodItem(name = "Blueberries", category = "Fruit", servingLabel = "100 g", servingGrams = 100f, calories = 57, proteinG = 0.7f, carbsG = 14f, fatG = 0.3f),
        FoodItem(name = "Broccoli (Steamed)", category = "Vegetable", servingLabel = "100 g", servingGrams = 100f, calories = 35, proteinG = 2.4f, carbsG = 7f, fatG = 0.4f),
        FoodItem(name = "Spinach (Raw)", category = "Vegetable", servingLabel = "100 g", servingGrams = 100f, calories = 23, proteinG = 2.9f, carbsG = 3.6f, fatG = 0.4f),
        FoodItem(name = "Mixed Salad Vegetables", category = "Vegetable", servingLabel = "100 g", servingGrams = 100f, calories = 25, proteinG = 1.2f, carbsG = 5f, fatG = 0.2f),

        // Healthy Fats & Snacks
        FoodItem(name = "Peanut Butter", category = "Fats", servingLabel = "1 tbsp (16 g)", servingGrams = 16f, calories = 95, proteinG = 4f, carbsG = 3.2f, fatG = 8f),
        FoodItem(name = "Almonds", category = "Fats", servingLabel = "30 g", servingGrams = 30f, calories = 174, proteinG = 6.3f, carbsG = 6.5f, fatG = 15f),
        FoodItem(name = "Avocado", category = "Fats", servingLabel = "100 g", servingGrams = 100f, calories = 160, proteinG = 2f, carbsG = 8.5f, fatG = 15f),
        FoodItem(name = "Olive Oil", category = "Fats", servingLabel = "1 tbsp (14 g)", servingGrams = 14f, calories = 119, proteinG = 0f, carbsG = 0f, fatG = 13.5f),
        FoodItem(name = "Dark Chocolate (70%)", category = "Snack", servingLabel = "30 g", servingGrams = 30f, calories = 170, proteinG = 2.2f, carbsG = 14f, fatG = 12f),
        FoodItem(name = "Protein Bar (Avg)", category = "Snack", servingLabel = "1 bar (60 g)", servingGrams = 60f, calories = 220, proteinG = 20f, carbsG = 22f, fatG = 7f)
    )

    val exercises: List<ExerciseItem> = listOf(
        // Chest
        ExerciseItem(name = "Barbell Bench Press", muscleGroup = "Chest", equipment = "Barbell"),
        ExerciseItem(name = "Incline Dumbbell Press", muscleGroup = "Chest", equipment = "Dumbbell"),
        ExerciseItem(name = "Cable Chest Fly", muscleGroup = "Chest", equipment = "Cable"),
        ExerciseItem(name = "Push-Ups", muscleGroup = "Chest", equipment = "Bodyweight"),
        ExerciseItem(name = "Chest Dips", muscleGroup = "Chest", equipment = "Bodyweight"),

        // Back
        ExerciseItem(name = "Barbell Deadlift", muscleGroup = "Back", equipment = "Barbell"),
        ExerciseItem(name = "Pull-Ups", muscleGroup = "Back", equipment = "Bodyweight"),
        ExerciseItem(name = "Lat Pulldown", muscleGroup = "Back", equipment = "Cable"),
        ExerciseItem(name = "Barbell Bent-Over Row", muscleGroup = "Back", equipment = "Barbell"),
        ExerciseItem(name = "Seated Cable Row", muscleGroup = "Back", equipment = "Cable"),
        ExerciseItem(name = "Single-Arm Dumbbell Row", muscleGroup = "Back", equipment = "Dumbbell"),

        // Legs
        ExerciseItem(name = "Barbell Back Squat", muscleGroup = "Legs", equipment = "Barbell"),
        ExerciseItem(name = "Romanian Deadlift", muscleGroup = "Legs", equipment = "Barbell"),
        ExerciseItem(name = "Leg Press", muscleGroup = "Legs", equipment = "Machine"),
        ExerciseItem(name = "Bulgarian Split Squat", muscleGroup = "Legs", equipment = "Dumbbell"),
        ExerciseItem(name = "Leg Extension", muscleGroup = "Legs", equipment = "Machine"),
        ExerciseItem(name = "Seated Leg Curl", muscleGroup = "Legs", equipment = "Machine"),
        ExerciseItem(name = "Standing Calf Raise", muscleGroup = "Legs", equipment = "Machine"),

        // Shoulders
        ExerciseItem(name = "Overhead Barbell Press", muscleGroup = "Shoulders", equipment = "Barbell"),
        ExerciseItem(name = "Dumbbell Shoulder Press", muscleGroup = "Shoulders", equipment = "Dumbbell"),
        ExerciseItem(name = "Lateral Raise", muscleGroup = "Shoulders", equipment = "Dumbbell"),
        ExerciseItem(name = "Face Pull", muscleGroup = "Shoulders", equipment = "Cable"),
        ExerciseItem(name = "Rear Delt Fly", muscleGroup = "Shoulders", equipment = "Dumbbell"),

        // Arms
        ExerciseItem(name = "Barbell Bicep Curl", muscleGroup = "Arms", equipment = "Barbell"),
        ExerciseItem(name = "Incline Dumbbell Curl", muscleGroup = "Arms", equipment = "Dumbbell"),
        ExerciseItem(name = "Hammer Curl", muscleGroup = "Arms", equipment = "Dumbbell"),
        ExerciseItem(name = "Tricep Rope Pushdown", muscleGroup = "Arms", equipment = "Cable"),
        ExerciseItem(name = "Overhead Tricep Extension", muscleGroup = "Arms", equipment = "Cable"),

        // Core
        ExerciseItem(name = "Hanging Leg Raise", muscleGroup = "Core", equipment = "Bodyweight"),
        ExerciseItem(name = "Cable Crunch", muscleGroup = "Core", equipment = "Cable"),
        ExerciseItem(name = "Plank", muscleGroup = "Core", equipment = "Bodyweight")
    )

    val starterRoutines: List<WorkoutRoutine> = listOf(
        WorkoutRoutine(
            name = "Push Day",
            description = "Chest, shoulders & triceps",
            exerciseNames = listOf(
                "Barbell Bench Press",
                "Incline Dumbbell Press",
                "Overhead Barbell Press",
                "Lateral Raise",
                "Tricep Rope Pushdown"
            )
        ),
        WorkoutRoutine(
            name = "Pull Day",
            description = "Back, rear delts & biceps",
            exerciseNames = listOf(
                "Pull-Ups",
                "Barbell Bent-Over Row",
                "Seated Cable Row",
                "Face Pull",
                "Barbell Bicep Curl"
            )
        ),
        WorkoutRoutine(
            name = "Leg Day",
            description = "Quads, hamstrings, glutes & calves",
            exerciseNames = listOf(
                "Barbell Back Squat",
                "Romanian Deadlift",
                "Leg Press",
                "Seated Leg Curl",
                "Standing Calf Raise"
            )
        )
    )
}
