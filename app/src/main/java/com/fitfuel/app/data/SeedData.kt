package com.fitfuel.app.data

object SeedData {
    val foods: List<FoodItem> = listOf(
        // Proteins (existing v1.0)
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

        // Carbs & Grains (existing v1.0)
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

        // Fruits & Veggies (existing v1.0)
        FoodItem(name = "Banana (Medium)", category = "Fruit", servingLabel = "1 banana (118 g)", servingGrams = 118f, calories = 105, proteinG = 1.3f, carbsG = 27f, fatG = 0.4f),
        FoodItem(name = "Apple (Medium)", category = "Fruit", servingLabel = "1 apple (182 g)", servingGrams = 182f, calories = 95, proteinG = 0.5f, carbsG = 25f, fatG = 0.3f),
        FoodItem(name = "Blueberries", category = "Fruit", servingLabel = "100 g", servingGrams = 100f, calories = 57, proteinG = 0.7f, carbsG = 14f, fatG = 0.3f),
        FoodItem(name = "Broccoli (Steamed)", category = "Vegetable", servingLabel = "100 g", servingGrams = 100f, calories = 35, proteinG = 2.4f, carbsG = 7f, fatG = 0.4f),
        FoodItem(name = "Spinach (Raw)", category = "Vegetable", servingLabel = "100 g", servingGrams = 100f, calories = 23, proteinG = 2.9f, carbsG = 3.6f, fatG = 0.4f),
        FoodItem(name = "Mixed Salad Vegetables", category = "Vegetable", servingLabel = "100 g", servingGrams = 100f, calories = 25, proteinG = 1.2f, carbsG = 5f, fatG = 0.2f),

        // Healthy Fats & Snacks (existing v1.0)
        FoodItem(name = "Peanut Butter", category = "Fats", servingLabel = "1 tbsp (16 g)", servingGrams = 16f, calories = 95, proteinG = 4f, carbsG = 3.2f, fatG = 8f),
        FoodItem(name = "Almonds", category = "Fats", servingLabel = "30 g", servingGrams = 30f, calories = 174, proteinG = 6.3f, carbsG = 6.5f, fatG = 15f),
        FoodItem(name = "Avocado", category = "Fats", servingLabel = "100 g", servingGrams = 100f, calories = 160, proteinG = 2f, carbsG = 8.5f, fatG = 15f),
        FoodItem(name = "Olive Oil", category = "Fats", servingLabel = "1 tbsp (14 g)", servingGrams = 14f, calories = 119, proteinG = 0f, carbsG = 0f, fatG = 13.5f),
        FoodItem(name = "Dark Chocolate (70%)", category = "Snack", servingLabel = "30 g", servingGrams = 30f, calories = 170, proteinG = 2.2f, carbsG = 14f, fatG = 12f),
        FoodItem(name = "Protein Bar (Avg)", category = "Snack", servingLabel = "1 bar (60 g)", servingGrams = 60f, calories = 220, proteinG = 20f, carbsG = 22f, fatG = 7f),

        // --- Indian Breakfast (v1.1) ---
        FoodItem(name = "Poha (Kanda Poha)", category = "Indian Breakfast", servingLabel = "1 bowl (180 g)", servingGrams = 180f, calories = 250, proteinG = 5.5f, carbsG = 42f, fatG = 6.5f),
        FoodItem(name = "Upma (Rava)", category = "Indian Breakfast", servingLabel = "1 bowl (180 g)", servingGrams = 180f, calories = 230, proteinG = 6f, carbsG = 36f, fatG = 7f),
        FoodItem(name = "Idli (Steamed)", category = "Indian Breakfast", servingLabel = "2 idlis (120 g)", servingGrams = 120f, calories = 140, proteinG = 4f, carbsG = 28f, fatG = 0.8f),
        FoodItem(name = "Plain Dosa", category = "Indian Breakfast", servingLabel = "1 dosa (100 g)", servingGrams = 100f, calories = 168, proteinG = 3.9f, carbsG = 29f, fatG = 3.7f),
        FoodItem(name = "Masala Dosa", category = "Indian Breakfast", servingLabel = "1 dosa (180 g)", servingGrams = 180f, calories = 320, proteinG = 6.5f, carbsG = 48f, fatG = 11f),
        FoodItem(name = "Moong Dal Chilla", category = "Indian Breakfast", servingLabel = "1 chilla (100 g)", servingGrams = 100f, calories = 155, proteinG = 9.5f, carbsG = 21f, fatG = 3.5f),
        FoodItem(name = "Besan Chilla", category = "Indian Breakfast", servingLabel = "1 chilla (100 g)", servingGrams = 100f, calories = 175, proteinG = 8.2f, carbsG = 22f, fatG = 6f),
        FoodItem(name = "Aloo Paratha", category = "Indian Breakfast", servingLabel = "1 paratha (120 g)", servingGrams = 120f, calories = 300, proteinG = 6.5f, carbsG = 44f, fatG = 11f),
        FoodItem(name = "Paneer Paratha", category = "Indian Breakfast", servingLabel = "1 paratha (130 g)", servingGrams = 130f, calories = 340, proteinG = 13f, carbsG = 38f, fatG = 15f),
        FoodItem(name = "Sabudana Khichdi", category = "Indian Breakfast", servingLabel = "1 bowl (160 g)", servingGrams = 160f, calories = 310, proteinG = 4f, carbsG = 52f, fatG = 10f),
        FoodItem(name = "Medu Vada", category = "Indian Breakfast", servingLabel = "1 vada (60 g)", servingGrams = 60f, calories = 165, proteinG = 4.2f, carbsG = 18f, fatG = 8.5f),
        FoodItem(name = "Veg Uttapam", category = "Indian Breakfast", servingLabel = "1 uttapam (140 g)", servingGrams = 140f, calories = 220, proteinG = 6f, carbsG = 36f, fatG = 5.5f),

        // --- Indian Breads (v1.1) ---
        FoodItem(name = "Tandoori Roti (Plain)", category = "Indian Bread", servingLabel = "1 roti (55 g)", servingGrams = 55f, calories = 150, proteinG = 4.8f, carbsG = 29f, fatG = 1.5f),
        FoodItem(name = "Butter Naan", category = "Indian Bread", servingLabel = "1 naan (90 g)", servingGrams = 90f, calories = 270, proteinG = 7.5f, carbsG = 42f, fatG = 8f),
        FoodItem(name = "Garlic Naan", category = "Indian Bread", servingLabel = "1 naan (95 g)", servingGrams = 95f, calories = 285, proteinG = 8f, carbsG = 44f, fatG = 8.5f),
        FoodItem(name = "Bajra Roti", category = "Indian Bread", servingLabel = "1 roti (50 g)", servingGrams = 50f, calories = 135, proteinG = 4f, carbsG = 26f, fatG = 1.8f),
        FoodItem(name = "Jowar Roti", category = "Indian Bread", servingLabel = "1 roti (50 g)", servingGrams = 50f, calories = 128, proteinG = 3.8f, carbsG = 26f, fatG = 1.2f),

        // --- Indian Mains, Dals & High Protein (v1.1) ---
        FoodItem(name = "Jeera Rice", category = "Indian Mains", servingLabel = "1 bowl (150 g)", servingGrams = 150f, calories = 220, proteinG = 4f, carbsG = 40f, fatG = 4.8f),
        FoodItem(name = "Veg Pulao", category = "Indian Mains", servingLabel = "1 bowl (200 g)", servingGrams = 200f, calories = 270, proteinG = 5.5f, carbsG = 46f, fatG = 7f),
        FoodItem(name = "Chicken Biryani", category = "Indian Mains", servingLabel = "1 plate (250 g)", servingGrams = 250f, calories = 430, proteinG = 22f, carbsG = 52f, fatG = 15f),
        FoodItem(name = "Mutton Biryani", category = "Indian Mains", servingLabel = "1 plate (250 g)", servingGrams = 250f, calories = 490, proteinG = 21f, carbsG = 50f, fatG = 22f),
        FoodItem(name = "Moong Dal Khichdi", category = "Indian Mains", servingLabel = "1 bowl (220 g)", servingGrams = 220f, calories = 240, proteinG = 10f, carbsG = 39f, fatG = 4.8f),
        FoodItem(name = "Curd Rice", category = "Indian Mains", servingLabel = "1 bowl (200 g)", servingGrams = 200f, calories = 235, proteinG = 7f, carbsG = 36f, fatG = 6.5f),
        FoodItem(name = "Toor Dal Tadka", category = "Indian Mains", servingLabel = "1 katori (150 g)", servingGrams = 150f, calories = 180, proteinG = 9f, carbsG = 24f, fatG = 5.5f),
        FoodItem(name = "Rajma Masala", category = "Indian Mains", servingLabel = "1 katori (150 g)", servingGrams = 150f, calories = 210, proteinG = 10f, carbsG = 29f, fatG = 6f),
        FoodItem(name = "Chana Masala (Chole)", category = "Indian Mains", servingLabel = "1 katori (150 g)", servingGrams = 150f, calories = 225, proteinG = 9.5f, carbsG = 30f, fatG = 7.5f),
        FoodItem(name = "Dal Makhani", category = "Indian Mains", servingLabel = "1 katori (150 g)", servingGrams = 150f, calories = 260, proteinG = 8.5f, carbsG = 23f, fatG = 15f),
        FoodItem(name = "Palak Paneer", category = "Indian Mains", servingLabel = "1 katori (150 g)", servingGrams = 150f, calories = 235, proteinG = 12f, carbsG = 9f, fatG = 17f),
        FoodItem(name = "Paneer Bhurji", category = "Indian Mains", servingLabel = "1 bowl (150 g)", servingGrams = 150f, calories = 310, proteinG = 19f, carbsG = 7f, fatG = 23f),
        FoodItem(name = "Kadhai Paneer", category = "Indian Mains", servingLabel = "1 katori (150 g)", servingGrams = 150f, calories = 290, proteinG = 13f, carbsG = 11f, fatG = 21f),
        FoodItem(name = "Butter Chicken", category = "Indian Mains", servingLabel = "1 bowl (200 g)", servingGrams = 200f, calories = 340, proteinG = 24f, carbsG = 12f, fatG = 22f),
        FoodItem(name = "Chicken Tikka (Grilled)", category = "Indian Mains", servingLabel = "100 g", servingGrams = 100f, calories = 175, proteinG = 27f, carbsG = 2.5f, fatG = 6f),
        FoodItem(name = "Tandoori Chicken", category = "Indian Mains", servingLabel = "100 g", servingGrams = 100f, calories = 165, proteinG = 26f, carbsG = 2f, fatG = 5.5f),
        FoodItem(name = "Egg Bhurji (2 Eggs)", category = "Indian Mains", servingLabel = "1 serving (140 g)", servingGrams = 140f, calories = 225, proteinG = 14f, carbsG = 5.5f, fatG = 16f),
        FoodItem(name = "Fish Curry (Indian)", category = "Indian Mains", servingLabel = "1 bowl (180 g)", servingGrams = 180f, calories = 230, proteinG = 22f, carbsG = 6f, fatG = 13f),
        FoodItem(name = "Soya Chunks (Boiled)", category = "Indian Mains", servingLabel = "100 g", servingGrams = 100f, calories = 118, proteinG = 18f, carbsG = 11f, fatG = 0.5f),
        FoodItem(name = "Sprouts Chaat (Moong)", category = "Indian Mains", servingLabel = "1 bowl (150 g)", servingGrams = 150f, calories = 145, proteinG = 9.5f, carbsG = 22f, fatG = 1.5f),

        // --- Indian Snacks & Sides (v1.1) ---
        FoodItem(name = "Roasted Chana", category = "Indian Snack", servingLabel = "30 g", servingGrams = 30f, calories = 112, proteinG = 6.2f, carbsG = 18f, fatG = 1.8f),
        FoodItem(name = "Makhana (Roasted)", category = "Indian Snack", servingLabel = "30 g", servingGrams = 30f, calories = 105, proteinG = 2.9f, carbsG = 23f, fatG = 0.5f),
        FoodItem(name = "Samosa (Veg)", category = "Indian Snack", servingLabel = "1 samosa (80 g)", servingGrams = 80f, calories = 240, proteinG = 4f, carbsG = 28f, fatG = 12f),
        FoodItem(name = "Khaman Dhokla", category = "Indian Snack", servingLabel = "2 pcs (100 g)", servingGrams = 100f, calories = 160, proteinG = 6f, carbsG = 25f, fatG = 4f),
        FoodItem(name = "Bhel Puri", category = "Indian Snack", servingLabel = "1 plate (120 g)", servingGrams = 120f, calories = 210, proteinG = 4.5f, carbsG = 35f, fatG = 6f),
        FoodItem(name = "Dahi / Plain Curd", category = "Indian Snack", servingLabel = "1 katori (100 g)", servingGrams = 100f, calories = 62, proteinG = 3.5f, carbsG = 4.7f, fatG = 3.2f),
        FoodItem(name = "Cucumber Raita", category = "Indian Snack", servingLabel = "1 katori (100 g)", servingGrams = 100f, calories = 50, proteinG = 2.8f, carbsG = 4.5f, fatG = 2.4f),
        FoodItem(name = "Desi Ghee", category = "Indian Snack", servingLabel = "1 tsp (5 g)", servingGrams = 5f, calories = 45, proteinG = 0f, carbsG = 0f, fatG = 5f),
        FoodItem(name = "Jaggery (Gud)", category = "Indian Snack", servingLabel = "15 g", servingGrams = 15f, calories = 57, proteinG = 0.1f, carbsG = 14.5f, fatG = 0f),

        // --- Indian Drinks & Fruit (v1.1) ---
        FoodItem(name = "Sweet Lassi", category = "Indian Drink", servingLabel = "1 glass (250 ml)", servingGrams = 250f, calories = 220, proteinG = 7f, carbsG = 34f, fatG = 6f),
        FoodItem(name = "Buttermilk (Chaas)", category = "Indian Drink", servingLabel = "1 glass (250 ml)", servingGrams = 250f, calories = 55, proteinG = 3.5f, carbsG = 5.5f, fatG = 2f),
        FoodItem(name = "Masala Chai (Milk & Sugar)", category = "Indian Drink", servingLabel = "1 cup (150 ml)", servingGrams = 150f, calories = 90, proteinG = 2.8f, carbsG = 12f, fatG = 3.2f),
        FoodItem(name = "Filter Coffee (with Milk)", category = "Indian Drink", servingLabel = "1 cup (150 ml)", servingGrams = 150f, calories = 95, proteinG = 3.2f, carbsG = 11f, fatG = 3.8f),
        FoodItem(name = "Fresh Coconut Water", category = "Indian Drink", servingLabel = "1 glass (250 ml)", servingGrams = 250f, calories = 48, proteinG = 1.8f, carbsG = 9.5f, fatG = 0.5f),
        FoodItem(name = "Mango (Ripe)", category = "Fruit", servingLabel = "100 g", servingGrams = 100f, calories = 60, proteinG = 0.8f, carbsG = 15f, fatG = 0.4f),

        // --- Expanded Everyday Indian, Regional & Gym Foods (v1.8) ---
        FoodItem(name = "Thepla (Methi)", category = "Indian Bread", servingLabel = "1 thepla (45 g)", servingGrams = 45f, calories = 148, proteinG = 3.8f, carbsG = 21f, fatG = 5.4f),
        FoodItem(name = "Ragi Mudde / Malt", category = "Indian Breakfast", servingLabel = "1 bowl (200 g)", servingGrams = 200f, calories = 190, proteinG = 4.6f, carbsG = 39f, fatG = 1.4f),
        FoodItem(name = "Appam (Plain)", category = "Indian Breakfast", servingLabel = "1 appam (70 g)", servingGrams = 70f, calories = 120, proteinG = 2.2f, carbsG = 24f, fatG = 1.2f),
        FoodItem(name = "Puttu (Rice)", category = "Indian Breakfast", servingLabel = "1 cup (150 g)", servingGrams = 150f, calories = 225, proteinG = 4.2f, carbsG = 44f, fatG = 3.2f),
        FoodItem(name = "Pongal (Ven Pongal)", category = "Indian Breakfast", servingLabel = "1 bowl (200 g)", servingGrams = 200f, calories = 290, proteinG = 8.2f, carbsG = 41f, fatG = 10.5f),
        FoodItem(name = "Sambar (South Indian)", category = "Indian Mains", servingLabel = "1 katori (150 g)", servingGrams = 150f, calories = 115, proteinG = 4.8f, carbsG = 16f, fatG = 3.4f),
        FoodItem(name = "Rasam", category = "Indian Mains", servingLabel = "1 katori (150 ml)", servingGrams = 150f, calories = 45, proteinG = 1.6f, carbsG = 7.2f, fatG = 1.1f),
        FoodItem(name = "Kadhi Pakora", category = "Indian Mains", servingLabel = "1 katori (180 g)", servingGrams = 180f, calories = 215, proteinG = 6.8f, carbsG = 20f, fatG = 11.8f),
        FoodItem(name = "Black Chana Curry (Kala Chana)", category = "Indian Mains", servingLabel = "1 katori (150 g)", servingGrams = 150f, calories = 195, proteinG = 9.8f, carbsG = 27f, fatG = 5.0f),
        FoodItem(name = "Matar Paneer", category = "Indian Mains", servingLabel = "1 katori (150 g)", servingGrams = 150f, calories = 245, proteinG = 11.5f, carbsG = 15f, fatG = 15.5f),
        FoodItem(name = "Aloo Matar", category = "Indian Mains", servingLabel = "1 katori (150 g)", servingGrams = 150f, calories = 160, proteinG = 4.2f, carbsG = 24f, fatG = 5.2f),
        FoodItem(name = "Mixed Veg Sabzi", category = "Indian Mains", servingLabel = "1 katori (150 g)", servingGrams = 150f, calories = 135, proteinG = 3.6f, carbsG = 16f, fatG = 6.1f),
        FoodItem(name = "Bhature", category = "Indian Bread", servingLabel = "1 bhatura (80 g)", servingGrams = 80f, calories = 285, proteinG = 6.5f, carbsG = 38f, fatG = 12f),
        FoodItem(name = "Puri (Whole Wheat)", category = "Indian Bread", servingLabel = "1 puri (35 g)", servingGrams = 35f, calories = 130, proteinG = 2.6f, carbsG = 15f, fatG = 6.5f),
        FoodItem(name = "Missi Roti", category = "Indian Bread", servingLabel = "1 roti (50 g)", servingGrams = 50f, calories = 148, proteinG = 6.2f, carbsG = 23f, fatG = 3.5f),
        FoodItem(name = "Egg Curry (2 Eggs)", category = "Indian Mains", servingLabel = "1 bowl (200 g)", servingGrams = 200f, calories = 265, proteinG = 14.5f, carbsG = 9.5f, fatG = 18.5f),
        FoodItem(name = "Chicken Keema", category = "Indian Mains", servingLabel = "1 katori (150 g)", servingGrams = 150f, calories = 240, proteinG = 27f, carbsG = 6f, fatG = 11.5f),
        FoodItem(name = "Mutton Curry", category = "Indian Mains", servingLabel = "1 bowl (180 g)", servingGrams = 180f, calories = 320, proteinG = 24f, carbsG = 6.5f, fatG = 22f),
        FoodItem(name = "Prawn Masala", category = "Indian Mains", servingLabel = "150 g", servingGrams = 150f, calories = 185, proteinG = 24f, carbsG = 5.5f, fatG = 7.2f),
        FoodItem(name = "Pav Bhaji (2 Pav)", category = "Indian Snack", servingLabel = "1 plate (280 g)", servingGrams = 280f, calories = 430, proteinG = 10f, carbsG = 62f, fatG = 16f),
        FoodItem(name = "Pani Puri (6 pcs)", category = "Indian Snack", servingLabel = "6 pcs (150 g)", servingGrams = 150f, calories = 180, proteinG = 3.5f, carbsG = 31f, fatG = 4.5f),
        FoodItem(name = "Dahi Bhalla / Vada", category = "Indian Snack", servingLabel = "1 plate (160 g)", servingGrams = 160f, calories = 225, proteinG = 7.5f, carbsG = 30f, fatG = 8.2f),
        FoodItem(name = "Roasted Peanuts", category = "Indian Snack", servingLabel = "30 g", servingGrams = 30f, calories = 175, proteinG = 7.8f, carbsG = 6.2f, fatG = 14.8f),
        FoodItem(name = "Boiled Corn (Bhutta)", category = "Indian Snack", servingLabel = "1 cup (150 g)", servingGrams = 150f, calories = 144, proteinG = 5.1f, carbsG = 31f, fatG = 1.8f),
        FoodItem(name = "Chia Seeds", category = "Fats", servingLabel = "1 tbsp (12 g)", servingGrams = 12f, calories = 58, proteinG = 2.0f, carbsG = 5.0f, fatG = 3.7f),
        FoodItem(name = "Flaxseeds (Alsi)", category = "Fats", servingLabel = "1 tbsp (10 g)", servingGrams = 10f, calories = 55, proteinG = 1.9f, carbsG = 3.0f, fatG = 4.2f),
        FoodItem(name = "Walnuts", category = "Fats", servingLabel = "30 g", servingGrams = 30f, calories = 196, proteinG = 4.6f, carbsG = 4.1f, fatG = 19.6f),
        FoodItem(name = "Pumpkin Seeds", category = "Fats", servingLabel = "30 g", servingGrams = 30f, calories = 168, proteinG = 9.0f, carbsG = 3.2f, fatG = 14.7f),
        FoodItem(name = "Papaya", category = "Fruit", servingLabel = "150 g", servingGrams = 150f, calories = 65, proteinG = 0.7f, carbsG = 16.5f, fatG = 0.4f),
        FoodItem(name = "Watermelon", category = "Fruit", servingLabel = "200 g", servingGrams = 200f, calories = 60, proteinG = 1.2f, carbsG = 15f, fatG = 0.3f),
        FoodItem(name = "Guava (Amrood)", category = "Fruit", servingLabel = "1 medium (100 g)", servingGrams = 100f, calories = 68, proteinG = 2.6f, carbsG = 14f, fatG = 1.0f),
        FoodItem(name = "Pomegranate (Anar)", category = "Fruit", servingLabel = "100 g", servingGrams = 100f, calories = 83, proteinG = 1.7f, carbsG = 19f, fatG = 1.2f),
        FoodItem(name = "Orange", category = "Fruit", servingLabel = "1 medium (130 g)", servingGrams = 130f, calories = 62, proteinG = 1.2f, carbsG = 15.4f, fatG = 0.2f),
        FoodItem(name = "Dates (Khajoor)", category = "Fruit", servingLabel = "2 dates (48 g)", servingGrams = 48f, calories = 133, proteinG = 0.9f, carbsG = 36f, fatG = 0.1f),
        FoodItem(name = "Quinoa (Cooked)", category = "Carbs", servingLabel = "100 g", servingGrams = 100f, calories = 120, proteinG = 4.4f, carbsG = 21f, fatG = 1.9f),
        FoodItem(name = "Sourdough Bread", category = "Carbs", servingLabel = "1 slice (50 g)", servingGrams = 50f, calories = 130, proteinG = 4.8f, carbsG = 26f, fatG = 0.8f),
        FoodItem(name = "Turkey Breast (Cooked)", category = "Protein", servingLabel = "100 g", servingGrams = 100f, calories = 135, proteinG = 30f, carbsG = 0f, fatG = 1.5f),
        FoodItem(name = "Prawns / Shrimp (Cooked)", category = "Protein", servingLabel = "100 g", servingGrams = 100f, calories = 99, proteinG = 24f, carbsG = 0.2f, fatG = 0.3f),
        FoodItem(name = "Edamame (Boiled)", category = "Protein", servingLabel = "100 g", servingGrams = 100f, calories = 121, proteinG = 12f, carbsG = 8.9f, fatG = 5.2f),
        FoodItem(name = "Tempeh", category = "Protein", servingLabel = "100 g", servingGrams = 100f, calories = 192, proteinG = 20f, carbsG = 7.6f, fatG = 11f),
        FoodItem(name = "Plant Protein Powder", category = "Protein", servingLabel = "1 scoop (32 g)", servingGrams = 32f, calories = 120, proteinG = 22f, carbsG = 4f, fatG = 2f),
        FoodItem(name = "Black Coffee (Unsweetened)", category = "Indian Drink", servingLabel = "1 cup (200 ml)", servingGrams = 200f, calories = 4, proteinG = 0.2f, carbsG = 0f, fatG = 0f),
        FoodItem(name = "Green Tea (Unsweetened)", category = "Indian Drink", servingLabel = "1 cup (200 ml)", servingGrams = 200f, calories = 2, proteinG = 0f, carbsG = 0f, fatG = 0f),
        FoodItem(name = "Protein Lassi (Curd + Whey)", category = "Indian Drink", servingLabel = "1 glass (300 ml)", servingGrams = 300f, calories = 195, proteinG = 28f, carbsG = 10f, fatG = 4.5f)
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
        ExerciseItem(name = "Plank", muscleGroup = "Core", equipment = "Bodyweight"),

        // Expanded Gym, Bodyweight, Cardio & Mobility Library (v1.8)
        ExerciseItem(name = "Dumbbell Flat Bench Press", muscleGroup = "Chest", equipment = "Dumbbell"),
        ExerciseItem(name = "Decline Barbell Bench Press", muscleGroup = "Chest", equipment = "Barbell"),
        ExerciseItem(name = "Pec Deck Fly", muscleGroup = "Chest", equipment = "Machine"),
        ExerciseItem(name = "Incline Push-Ups", muscleGroup = "Chest", equipment = "Bodyweight"),
        ExerciseItem(name = "Machine Chest Press", muscleGroup = "Chest", equipment = "Machine"),

        ExerciseItem(name = "Chin-Ups", muscleGroup = "Back", equipment = "Bodyweight"),
        ExerciseItem(name = "T-Bar Row", muscleGroup = "Back", equipment = "Barbell"),
        ExerciseItem(name = "Chest-Supported Dumbbell Row", muscleGroup = "Back", equipment = "Dumbbell"),
        ExerciseItem(name = "Straight-Arm Pulldown", muscleGroup = "Back", equipment = "Cable"),
        ExerciseItem(name = "Hyperextension (Back Extension)", muscleGroup = "Back", equipment = "Bodyweight"),
        ExerciseItem(name = "Inverted Row", muscleGroup = "Back", equipment = "Bodyweight"),

        ExerciseItem(name = "Front Squat", muscleGroup = "Legs", equipment = "Barbell"),
        ExerciseItem(name = "Goblet Squat", muscleGroup = "Legs", equipment = "Dumbbell"),
        ExerciseItem(name = "Walking Lunges", muscleGroup = "Legs", equipment = "Dumbbell"),
        ExerciseItem(name = "Barbell Hip Thrust", muscleGroup = "Legs", equipment = "Barbell"),
        ExerciseItem(name = "Hack Squat", muscleGroup = "Legs", equipment = "Machine"),
        ExerciseItem(name = "Lying Leg Curl", muscleGroup = "Legs", equipment = "Machine"),
        ExerciseItem(name = "Seated Calf Raise", muscleGroup = "Legs", equipment = "Machine"),
        ExerciseItem(name = "Glute Bridge", muscleGroup = "Legs", equipment = "Bodyweight"),

        ExerciseItem(name = "Arnold Press", muscleGroup = "Shoulders", equipment = "Dumbbell"),
        ExerciseItem(name = "Cable Lateral Raise", muscleGroup = "Shoulders", equipment = "Cable"),
        ExerciseItem(name = "Upright Row", muscleGroup = "Shoulders", equipment = "Barbell"),
        ExerciseItem(name = "Machine Shoulder Press", muscleGroup = "Shoulders", equipment = "Machine"),
        ExerciseItem(name = "Dumbbell Shrugs", muscleGroup = "Shoulders", equipment = "Dumbbell"),

        ExerciseItem(name = "Preacher Curl", muscleGroup = "Arms", equipment = "Machine"),
        ExerciseItem(name = "EZ-Bar Bicep Curl", muscleGroup = "Arms", equipment = "Barbell"),
        ExerciseItem(name = "Cable Bicep Curl", muscleGroup = "Arms", equipment = "Cable"),
        ExerciseItem(name = "Skullcrushers", muscleGroup = "Arms", equipment = "Barbell"),
        ExerciseItem(name = "Close-Grip Bench Press", muscleGroup = "Arms", equipment = "Barbell"),
        ExerciseItem(name = "Diamond Push-Ups", muscleGroup = "Arms", equipment = "Bodyweight"),

        ExerciseItem(name = "Ab Wheel Rollout", muscleGroup = "Core", equipment = "Bodyweight"),
        ExerciseItem(name = "Side Plank", muscleGroup = "Core", equipment = "Bodyweight"),
        ExerciseItem(name = "Russian Twist", muscleGroup = "Core", equipment = "Bodyweight"),
        ExerciseItem(name = "Dead Bug", muscleGroup = "Core", equipment = "Bodyweight"),
        ExerciseItem(name = "Incline Treadmill Walk", muscleGroup = "Cardio", equipment = "Machine"),
        ExerciseItem(name = "Stationary Cycling", muscleGroup = "Cardio", equipment = "Machine"),
        ExerciseItem(name = "Jump Rope", muscleGroup = "Cardio", equipment = "Bodyweight"),
        ExerciseItem(name = "Surya Namaskar (Sun Salutation)", muscleGroup = "Mobility", equipment = "Bodyweight")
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
