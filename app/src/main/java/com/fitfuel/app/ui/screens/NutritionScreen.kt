package com.fitfuel.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LunchDining
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.fitfuel.app.ui.components.FancyCalorieFlameIcon
import com.fitfuel.app.ui.components.FancyCapsulesIcon
import com.fitfuel.app.ui.components.FancyGoogleSmartSearchPill
import com.fitfuel.app.ui.components.FancyHeartStreakIcon
import com.fitfuel.app.ui.components.FancyKettlebellIcon
import com.fitfuel.app.ui.components.FancyMealBowlIcon
import com.fitfuel.app.ui.components.FancyPlusPebbleIcon
import com.fitfuel.app.ui.components.FancyRunningSneakerIcon
import com.fitfuel.app.ui.components.FancySerumDropperIcon
import com.fitfuel.app.ui.components.FancySunToastSticker
import com.fitfuel.app.ui.components.FancyTrainDumbbellIcon
import com.fitfuel.app.ui.components.FancyWaterDropIcon
import com.fitfuel.app.ui.theme.CoastalTokens
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.DailyGoals
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.FoodItem
import com.fitfuel.app.data.MealEntry
import com.fitfuel.app.data.MealType
import com.fitfuel.app.data.ResolvedMealSuggestion
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.ui.components.CalorieRing
import com.fitfuel.app.ui.components.FitCard
import com.fitfuel.app.ui.components.GradientHeroCard
import com.fitfuel.app.ui.components.MacroProgressBar
import com.fitfuel.app.ui.components.MacroSplitBar
import com.fitfuel.app.ui.components.QuickActionDockTile
import com.fitfuel.app.ui.components.StepRing
import com.fitfuel.app.ui.components.ThemeCustomizeDialog
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun NutritionScreen(
    repository: FitFuelRepository,
    onRequestStepPermission: () -> Unit,
    onOpenFitApp: () -> Unit,
    ctaTrigger: Int = 0,
    onOpenWellnessHub: () -> Unit = {},
    onOpenCoach: () -> Unit = {},
    onOpenQuickSearch: () -> Unit = {},
    onOpenVoiceSearch: () -> Unit = {},
    onOpenCameraScanner: () -> Unit = {},
    onOpenTrain: () -> Unit = {},
    onOpenSkincare: () -> Unit = {},
    onOpenSupps: () -> Unit = {},
    onShowUndoMealDelete: (MealEntry) -> Unit = {}
) {
    val selectedDate by repository.selectedDate.collectAsState()
    val goals by repository.goals.collectAsState()
    val uiPrefs by repository.uiPrefs.collectAsState()
    val entries by repository.mealEntries.collectAsState()
    val foods by repository.foods.collectAsState()
    val todaySteps by repository.todaySteps.collectAsState()
    val waterMl by repository.waterMlToday.collectAsState()
    val waterGoalMl by repository.waterGoalMl.collectAsState()
    val hasStepSensor by repository.hasStepSensor.collectAsState()
    val stepPermissionGranted by repository.stepPermissionGranted.collectAsState()
    val healthConnectConnected by repository.healthConnectConnected.collectAsState()
    val streakDays by repository.streakDays.collectAsState()
    val sessions by repository.sessions.collectAsState()
    val scope = rememberCoroutineScope()

    var showGoalsDialog by remember { mutableStateOf(false) }
    var showCustomizeDialog by remember { mutableStateOf(false) }
    var showStepEditDialog by remember { mutableStateOf(false) }
    var showSmartFoodTools by remember { mutableStateOf(false) }
    var showMealCamera by remember { mutableStateOf(false) }
    var mealPhotoNotice by remember { mutableStateOf<String?>(null) }
    var activeMealPicker by remember { mutableStateOf<MealType?>(null) }
    var inspectingMeal by remember { mutableStateOf<MealType?>(null) }

    LaunchedEffect(ctaTrigger) {
        if (ctaTrigger > 0) showSmartFoodTools = true
    }

    val totals = remember(entries) {
        var kcal = 0
        var p = 0.0
        var c = 0.0
        var f = 0.0
        entries.forEach {
            kcal += it.calories
            p += it.proteinG
            c += it.carbsG
            f += it.fatG
        }
        listOf(kcal, p, c, f)
    }
    val totalCalories = totals[0] as Int
    val totalProtein = (totals[1] as Double).toFloat()
    val totalCarbs = (totals[2] as Double).toFloat()
    val totalFat = (totals[3] as Double).toFloat()
    val mealItemsByType = remember(entries) { entries.groupBy { it.mealType } }
    val stepBurnKcal = remember(todaySteps) { repository.estimateStepCalories(todaySteps) }
    val stepDistKm = remember(todaySteps) { repository.estimateDistanceKm(todaySteps) }
    val weeklyWorkouts = remember(sessions) { repository.workoutsThisWeekCount() }

    val greeting = remember(uiPrefs.displayName) {
        val hour = LocalTime.now().hour
        val base = when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
        if (uiPrefs.displayName.isBlank()) base else "$base, ${uiPrefs.displayName}"
    }

    val isToday = selectedDate == repository.todayString()
    val displayDate = remember(selectedDate) {
        val parsed = LocalDate.parse(selectedDate, DateTimeFormatter.ISO_LOCAL_DATE)
        val today = LocalDate.now()
        when (parsed) {
            today -> "Today · ${parsed.format(DateTimeFormatter.ofPattern("MMM d", Locale.US))}"
            today.minusDays(1) -> "Yesterday · ${parsed.format(DateTimeFormatter.ofPattern("MMM d", Locale.US))}"
            else -> parsed.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(FitColors.bg).statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Minimal Instagram-style Top Header (+ left · Health Buddy centered · Heart Streak right)
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { showSmartFoodTools = true },
                    contentAlignment = Alignment.CenterStart
                ) {
                    FancyPlusPebbleIcon(size = 38.dp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Health Buddy",
                        fontFamily = FitFonts.display,
                        fontSize = 24.sp,
                        color = FitColors.textPrimary
                    )
                    Text(
                        text = greeting,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FitColors.textMuted
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { showGoalsDialog = true },
                    contentAlignment = Alignment.CenterEnd
                ) {
                    FancyHeartStreakIcon(size = 38.dp)
                }
            }
        }

        // Instagram-style Horizontal Story Rings Row with 3D Glossy Emblems
        item(key = "story_rings") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                item {
                    StoryRingItem("Calories", listOf(CoastalTokens.SunnyYellow, Color(0xFFFF8F00)), onClick = { showGoalsDialog = true }) {
                        FancyCalorieFlameIcon(size = 28.dp)
                    }
                }
                item {
                    StoryRingItem("Steps", listOf(CoastalTokens.SkyBlue, CoastalTokens.LightBlue), onClick = onOpenFitApp) {
                        FancyRunningSneakerIcon(size = 29.dp)
                    }
                }
                item {
                    StoryRingItem("Water", listOf(CoastalTokens.LightBlue, CoastalTokens.SkyBlue), onClick = { repository.addWaterMl(250) }) {
                        FancyWaterDropIcon(size = 27.dp)
                    }
                }
                item {
                    StoryRingItem("Gym", listOf(CoastalTokens.SkyBlue, CoastalTokens.SunnyYellow), onClick = onOpenTrain) {
                        FancyKettlebellIcon(size = 27.dp)
                    }
                }
                item {
                    StoryRingItem("Skin", listOf(CoastalTokens.SunnyYellow, CoastalTokens.LightBlue), onClick = onOpenSkincare) {
                        FancySerumDropperIcon(size = 27.dp)
                    }
                }
                item {
                    StoryRingItem("Supps", listOf(CoastalTokens.LightBlue, CoastalTokens.OceanBlue), onClick = onOpenSupps) {
                        FancyCapsulesIcon(size = 27.dp)
                    }
                }
            }
        }

        // Vibrant Sunny Yellow Hero Banner ("Fuel your day!") with Smiling Sun & Toast Sticker
        item(key = "hero_card") {
            val kcalLeft = (goals.calories - totalCalories).coerceAtLeast(0)
            val isOver = totalCalories > goals.calories
            val heroProgress = (totalCalories.toFloat() / goals.calories.coerceAtLeast(1)).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 12.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = CoastalTokens.SunnyYellow.copy(alpha = 0.45f),
                        spotColor = CoastalTokens.SunnyYellow.copy(alpha = 0.40f)
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFFFCF40), CoastalTokens.SunnyYellow)
                        )
                    )
                    .clickable { showGoalsDialog = true }
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Fuel your day!",
                            fontFamily = FitFonts.display,
                            fontSize = 24.sp,
                            color = CoastalTokens.OceanBlue
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                                androidx.compose.foundation.Canvas(modifier = Modifier.size(56.dp)) {
                                    drawArc(
                                        color = Color.White.copy(alpha = 0.45f),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                                            width = 7.dp.toPx(),
                                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                                        )
                                    )
                                    drawArc(
                                        color = if (isOver) Color(0xFFC94444) else CoastalTokens.SkyBlue,
                                        startAngle = -90f,
                                        sweepAngle = 360f * heroProgress,
                                        useCenter = false,
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                                            width = 7.dp.toPx(),
                                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                                        )
                                    )
                                }
                                Text(
                                    text = "${(heroProgress * 100).roundToInt()}%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CoastalTokens.OceanBlue
                                )
                            }
                            Column {
                                Text(
                                    text = if (isOver) "+${totalCalories - goals.calories} kcal over" else "$kcalLeft kcal left",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CoastalTokens.OceanBlue
                                )
                                Text(
                                    text = "P ${totalProtein.roundToInt()}g · C ${totalCarbs.roundToInt()}g · F ${totalFat.roundToInt()}g",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoastalTokens.OceanBlue.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                    FancySunToastSticker(size = 82.dp)
                }
            }
        }

        // Google-style Smart Search Pill (AI Sparkle, Voice Mic, Camera Lens)
        item(key = "google_search_pill") {
            FancyGoogleSmartSearchPill(
                placeholder = "Search Health Buddy…",
                onSearchClick = onOpenQuickSearch,
                onAiClick = onOpenCoach,
                onVoiceClick = onOpenVoiceSearch,
                onLensClick = onOpenCameraScanner
            )
        }

        // Quick Modules Row (3 lush 3D sticker tiles: Meals, Workouts, Skincare)
        item(key = "quick_modules") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quick Modules",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = FitColors.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickModuleStickerCard(
                        label = "Meals",
                        tint = CoastalTokens.SoftYellowTint,
                        onClick = { showSmartFoodTools = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        FancyMealBowlIcon(size = 44.dp)
                    }
                    QuickModuleStickerCard(
                        label = "Workouts",
                        tint = CoastalTokens.SoftBlueTint,
                        onClick = onOpenTrain,
                        modifier = Modifier.weight(1f)
                    ) {
                        FancyTrainDumbbellIcon(active = true, size = 44.dp)
                    }
                    QuickModuleStickerCard(
                        label = "Skincare",
                        tint = Color(0xFFE7F5FC),
                        onClick = onOpenSkincare,
                        modifier = Modifier.weight(1f)
                    ) {
                        FancySerumDropperIcon(size = 42.dp)
                    }
                }
            }
        }

        // Soft Pill Date Switcher
        item(key = "date_switcher") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50.dp))
                    .background(FitColors.surface)
                    .border(1.dp, FitColors.border, RoundedCornerShape(50.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { repository.shiftSelectedDate(-1) }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous day", tint = FitColors.textPrimary)
                }
                Text(
                    text = displayDate,
                    color = FitColors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { repository.selectToday() }
                )
                IconButton(
                    onClick = { repository.shiftSelectedDate(1) },
                    enabled = !isToday,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = "Next day",
                        tint = if (isToday) FitColors.textMuted else FitColors.textPrimary
                    )
                }
            }
        }

        // 2-Column Pinterest Bento Row: Steps Tile + Stacked Streak & Macro Split
        item(key = "bento_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left: Step Counter Aesthetic Tile
                BentoStepTile(
                    steps = todaySteps,
                    goal = uiPrefs.stepGoal,
                    distanceKm = stepDistKm,
                    burnKcal = stepBurnKcal,
                    hasSensor = hasStepSensor,
                    permissionGranted = stepPermissionGranted,
                    healthConnectConnected = healthConnectConnected,
                    onRequestPermission = onRequestStepPermission,
                    onAddSteps = { repository.addManualSteps(it) },
                    onEditClick = { showStepEditDialog = true },
                    onOpenFitApp = onOpenFitApp,
                    modifier = Modifier.weight(1.1f)
                )

                // Right: Streak + Macro Ratio Stacked Tiles
                Column(
                    modifier = Modifier.weight(0.9f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FitCard(
                        backgroundColor = FitColors.cardTintWarm,
                        borderColor = FitColors.carbs.copy(alpha = 0.25f),
                        cornerRadius = 24.dp,
                        contentPadding = 14.dp
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Streak", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = FitColors.textSecondary)
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = FitColors.carbs, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = "$streakDays days",
                                fontFamily = FitFonts.display,
                                fontSize = 24.sp,
                                color = FitColors.textPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = FitColors.protein, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("$weeklyWorkouts workouts / wk", fontSize = 10.sp, color = FitColors.textSecondary)
                            }
                        }
                    }

                    FitCard(
                        backgroundColor = FitColors.cardTintCool,
                        borderColor = FitColors.protein.copy(alpha = 0.22f),
                        cornerRadius = 24.dp,
                        contentPadding = 14.dp
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Macro Balance", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = FitColors.textSecondary)
                            MacroSplitBar(
                                proteinG = totalProtein,
                                carbsG = totalCarbs,
                                fatG = totalFat
                            )
                        }
                    }
                }
            }
        }

        // Lively Pinterest 3-Tile Quick-Action Dock (Photo Scan · Barcode · Coach)
        item(key = "smart_food_bar") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionDockTile(
                        icon = Icons.Rounded.CameraAlt,
                        label = "Photo Scan",
                        tint = FitColors.cardTintSage,
                        accent = FitColors.primary,
                        onClick = { showMealCamera = true },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionDockTile(
                        icon = Icons.Rounded.QrCodeScanner,
                        label = "Barcode",
                        tint = FitColors.cardTintCool,
                        accent = FitColors.protein,
                        onClick = { showSmartFoodTools = true },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionDockTile(
                        icon = Icons.Rounded.AutoAwesome,
                        label = "Ask Coach",
                        tint = FitColors.cardTintWarm,
                        accent = FitColors.carbs,
                        onClick = onOpenCoach,
                        modifier = Modifier.weight(1f)
                    )
                }
                mealPhotoNotice?.let { msg ->
                    Text(msg, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FitColors.primary)
                }
            }
        }

        // Compact Hydration & Indian Meal Bowls Shortcut Tile
        item(key = "wellness_shortcut") {
            FitCard(
                backgroundColor = FitColors.cardTintCool,
                borderColor = FitColors.protein.copy(alpha = 0.22f),
                cornerRadius = 20.dp,
                contentPadding = 13.dp,
                modifier = Modifier.clickable { onOpenWellnessHub() }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(FitColors.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = FitColors.protein, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Water, Sleep & Meal Bowls", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = FitColors.textPrimary)
                            Text("$waterMl / $waterGoalMl ml today · Tap for 10 Indian bowls", fontSize = 11.sp, color = FitColors.textSecondary)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(FitColors.surface)
                            .border(1.dp, FitColors.border, RoundedCornerShape(50.dp))
                            .clickable { repository.addWaterMl(250) }
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        Text("+250 ml", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FitColors.protein)
                    }
                }
            }
        }

        // Section Title for Meals Board
        item(key = "meals_heading") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "Today's Plate",
                    fontFamily = FitFonts.display,
                    fontSize = 22.sp,
                    color = FitColors.textPrimary
                )
                Text(
                    text = "${entries.size} items logged",
                    fontSize = 11.sp,
                    color = FitColors.textMuted
                )
            }
        }

        // 2-Column Pinterest Meal Cards (Breakfast + Lunch)
        item(key = "meals_row_1") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MealBentoTile(
                    mealType = MealType.BREAKFAST,
                    entries = mealItemsByType[MealType.BREAKFAST].orEmpty(),
                    onCardClick = { inspectingMeal = MealType.BREAKFAST },
                    onAddClick = { activeMealPicker = MealType.BREAKFAST },
                    modifier = Modifier.weight(1f)
                )
                MealBentoTile(
                    mealType = MealType.LUNCH,
                    entries = mealItemsByType[MealType.LUNCH].orEmpty(),
                    onCardClick = { inspectingMeal = MealType.LUNCH },
                    onAddClick = { activeMealPicker = MealType.LUNCH },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 2-Column Pinterest Meal Cards (Dinner + Snack)
        item(key = "meals_row_2") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MealBentoTile(
                    mealType = MealType.DINNER,
                    entries = mealItemsByType[MealType.DINNER].orEmpty(),
                    onCardClick = { inspectingMeal = MealType.DINNER },
                    onAddClick = { activeMealPicker = MealType.DINNER },
                    modifier = Modifier.weight(1f)
                )
                MealBentoTile(
                    mealType = MealType.SNACK,
                    entries = mealItemsByType[MealType.SNACK].orEmpty(),
                    onCardClick = { inspectingMeal = MealType.SNACK },
                    onAddClick = { activeMealPicker = MealType.SNACK },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(key = "bottom_pad") { Spacer(modifier = Modifier.height(6.dp)) }
    }

    if (showGoalsDialog) {
        EditGoalsDialog(
            current = goals,
            onDismiss = { showGoalsDialog = false },
            onSave = {
                repository.saveGoals(it)
                showGoalsDialog = false
            }
        )
    }

    if (showCustomizeDialog) {
        ThemeCustomizeDialog(
            current = uiPrefs,
            onDismiss = { showCustomizeDialog = false },
            onSave = { presetName, stepGoal, name ->
                repository.saveUiPrefs(
                    themePresetName = presetName,
                    stepGoal = stepGoal,
                    displayName = name
                )
                showCustomizeDialog = false
            }
        )
    }

    if (showStepEditDialog) {
        EditStepsDialog(
            currentSteps = todaySteps,
            onDismiss = { showStepEditDialog = false },
            onSave = {
                repository.setStepsForToday(it)
                showStepEditDialog = false
            }
        )
    }

    inspectingMeal?.let { mealType ->
        val mealEntries = mealItemsByType[mealType].orEmpty()
        MealDetailDialog(
            mealType = mealType,
            entries = mealEntries,
            onDismiss = { inspectingMeal = null },
            onAddMore = {
                inspectingMeal = null
                activeMealPicker = mealType
            },
            onDeleteEntry = { id ->
                entries.firstOrNull { it.id == id }?.let { removed ->
                    repository.deleteMealEntry(id)
                    onShowUndoMealDelete(removed)
                } ?: repository.deleteMealEntry(id)
            }
        )
    }

    if (showSmartFoodTools) {
        SmartFoodToolsDialog(
            repository = repository,
            scope = scope,
            onDismiss = { showSmartFoodTools = false }
        )
    }

    if (showMealCamera) {
        MealCameraScannerDialog(
            repository = repository,
            onDismiss = { showMealCamera = false },
            onLogged = { summary ->
                mealPhotoNotice = summary
                showMealCamera = false
            }
        )
    }

    activeMealPicker?.let { mealType ->
        AddFoodDialog(
            mealType = mealType,
            foods = foods,
            onDismiss = { activeMealPicker = null },
            onLogFood = { food, grams ->
                repository.logFood(food, mealType, grams)
                activeMealPicker = null
            },
            onQuickLog = { name, kcal, p, c, f ->
                repository.logQuickEntry(name, mealType, kcal, p, c, f)
                activeMealPicker = null
            }
        )
    }
}

@Composable
private fun BentoStepTile(
    steps: Int,
    goal: Int,
    distanceKm: Float,
    burnKcal: Int,
    hasSensor: Boolean,
    permissionGranted: Boolean,
    healthConnectConnected: Boolean,
    onRequestPermission: () -> Unit,
    onAddSteps: (Int) -> Unit,
    onEditClick: () -> Unit,
    onOpenFitApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    FitCard(
        modifier = modifier,
        backgroundColor = FitColors.cardTintSage,
        borderColor = FitColors.steps.copy(alpha = 0.25f),
        cornerRadius = 24.dp,
        contentPadding = 14.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Steps", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = FitColors.textSecondary)
                    Spacer(modifier = Modifier.width(6.dp))
                    val badge = when {
                        healthConnectConnected -> "FIT"
                        hasSensor && permissionGranted -> "LIVE"
                        !hasSensor -> "MANUAL"
                        else -> "OFF"
                    }
                    Text(
                        badge,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = FitColors.steps,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(FitColors.steps.copy(alpha = 0.16f))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                IconButton(onClick = onEditClick, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit steps", tint = FitColors.textSecondary, modifier = Modifier.size(14.dp))
                }
            }

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                StepRing(steps = steps, goal = goal, size = 74.dp)
            }

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$steps",
                    fontFamily = FitFonts.display,
                    fontSize = 24.sp,
                    color = FitColors.textPrimary
                )
                Text(
                    text = "of $goal · ${String.format(Locale.US, "%.1f", distanceKm)} km",
                    fontSize = 10.sp,
                    color = FitColors.textSecondary
                )
                Text(
                    text = "~$burnKcal kcal burned",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FitColors.steps
                )
            }

            if (hasSensor && !permissionGranted && !healthConnectConnected) {
                Button(
                    onClick = onRequestPermission,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.steps, contentColor = Color.White)
                ) {
                    Text("Enable Sensor", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50.dp))
                            .background(FitColors.surface)
                            .clickable { onAddSteps(500) }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+500", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FitColors.steps)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50.dp))
                            .background(FitColors.surface)
                            .clickable { onOpenFitApp() }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = FitColors.protein, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                if (healthConnectConnected) "Sync" else "Fit",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = FitColors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun mealVisuals(mealType: MealType): Triple<ImageVector, Color, Color> = when (mealType) {
    MealType.BREAKFAST -> Triple(Icons.Rounded.WbSunny, FitColors.carbs, FitColors.cardTintWarm)
    MealType.LUNCH -> Triple(Icons.Rounded.LunchDining, FitColors.primary, FitColors.cardTintSage)
    MealType.DINNER -> Triple(Icons.Rounded.NightsStay, FitColors.protein, FitColors.cardTintCool)
    MealType.SNACK -> Triple(Icons.Rounded.LocalCafe, FitColors.fat, FitColors.cardTintRose)
}

@Composable
private fun MealBentoTile(
    mealType: MealType,
    entries: List<MealEntry>,
    onCardClick: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, accent, tint) = mealVisuals(mealType)
    val totalKcal = entries.sumOf { it.calories }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(tint)
            .border(1.dp, accent.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
            .clickable { onCardClick() }
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(FitColors.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accent)
                        .clickable { onAddClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add to ${mealType.label}", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            Column {
                Text(
                    text = mealType.label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = FitColors.textPrimary
                )
                Text(
                    text = "$totalKcal kcal",
                    fontFamily = FitFonts.display,
                    fontSize = 22.sp,
                    color = if (totalKcal > 0) accent else FitColors.textMuted
                )
            }

            if (entries.isEmpty()) {
                Text(
                    text = "Tap + to add a meal",
                    fontSize = 11.sp,
                    color = FitColors.textMuted,
                    maxLines = 2
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    entries.take(2).forEach { entry ->
                        Text(
                            text = "• ${entry.foodName}",
                            fontSize = 11.sp,
                            color = FitColors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (entries.size > 2) {
                        Text(
                            text = "+${entries.size - 2} more (tap to view)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MealDetailDialog(
    mealType: MealType,
    entries: List<MealEntry>,
    onDismiss: () -> Unit,
    onAddMore: () -> Unit,
    onDeleteEntry: (Long) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = {
            Text(
                mealType.label,
                fontFamily = FitFonts.display,
                fontSize = 24.sp,
                color = FitColors.textPrimary
            )
        },
        text = {
            if (entries.isEmpty()) {
                Text("Nothing logged for ${mealType.label.lowercase()} yet.", color = FitColors.textSecondary, fontSize = 13.sp)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    entries.forEachIndexed { idx, entry ->
                        if (idx > 0) HorizontalDivider(color = FitColors.border)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.foodName, fontWeight = FontWeight.SemiBold, color = FitColors.textPrimary, fontSize = 13.sp)
                                val qty = if (entry.grams > 0f) "${entry.grams.roundToInt()} g · " else ""
                                Text(
                                    "${qty}P ${entry.proteinG.roundToInt()}g · C ${entry.carbsG.roundToInt()}g · F ${entry.fatG.roundToInt()}g",
                                    fontSize = 11.sp,
                                    color = FitColors.textSecondary
                                )
                            }
                            Text("${entry.calories}", fontWeight = FontWeight.Bold, color = FitColors.primary, fontSize = 13.sp)
                            IconButton(onClick = { onDeleteEntry(entry.id) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = FitColors.textMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAddMore,
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Food")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Done", color = FitColors.textSecondary) }
        }
    )
}

@Composable
private fun EditStepsDialog(
    currentSteps: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var text by remember { mutableStateOf(currentSteps.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("Set Today's Steps", fontFamily = FitFonts.display, fontSize = 22.sp, color = FitColors.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Sync from your watch / Google Fit or adjust today's step count manually.",
                    fontSize = 12.sp,
                    color = FitColors.textSecondary
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.filter(Char::isDigit) },
                    label = { Text("Steps") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(text.toIntOrNull() ?: currentSteps) },
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = FitColors.textSecondary) }
        }
    )
}

@Composable
private fun EditGoalsDialog(
    current: DailyGoals,
    onDismiss: () -> Unit,
    onSave: (DailyGoals) -> Unit
) {
    var calories by remember { mutableStateOf(current.calories.toString()) }
    var protein by remember { mutableStateOf(current.proteinG.toString()) }
    var carbs by remember { mutableStateOf(current.carbsG.toString()) }
    var fat by remember { mutableStateOf(current.fatG.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("Daily Macro Goals", fontFamily = FitFonts.display, fontSize = 22.sp, color = FitColors.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it.filter(Char::isDigit) },
                    label = { Text("Calories (kcal)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = protein,
                    onValueChange = { protein = it.filter(Char::isDigit) },
                    label = { Text("Protein (g)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = carbs,
                    onValueChange = { carbs = it.filter(Char::isDigit) },
                    label = { Text("Carbs (g)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fat,
                    onValueChange = { fat = it.filter(Char::isDigit) },
                    label = { Text("Fat (g)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        DailyGoals(
                            calories = calories.toIntOrNull() ?: current.calories,
                            proteinG = protein.toIntOrNull() ?: current.proteinG,
                            carbsG = carbs.toIntOrNull() ?: current.carbsG,
                            fatG = fat.toIntOrNull() ?: current.fatG
                        )
                    )
                },
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = FitColors.textSecondary) }
        }
    )
}

@Composable
private fun AddFoodDialog(
    mealType: MealType,
    foods: List<FoodItem>,
    onDismiss: () -> Unit,
    onLogFood: (FoodItem, Float) -> Unit,
    onQuickLog: (String, Int, Float, Float, Float) -> Unit
) {
    var quickMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var categoryChip by remember { mutableStateOf("All") }
    var selectedFood by remember { mutableStateOf<FoodItem?>(null) }
    var gramsText by remember { mutableStateOf("100") }

    var qName by remember { mutableStateOf("") }
    var qKcal by remember { mutableStateOf("") }
    var qProtein by remember { mutableStateOf("") }
    var qCarbs by remember { mutableStateOf("") }
    var qFat by remember { mutableStateOf("") }

    val quickCategories = listOf("All", "Homemade", "Indian", "USDA", "Packaged", "Protein", "Carbs", "Snack")

    val filteredFoods = remember(foods, searchQuery, categoryChip) {
        foods.filter { f ->
            val catOk = when (categoryChip) {
                "All" -> true
                "Homemade" -> f.source == "indian_homemade"
                "Indian" -> f.category.contains("Indian", ignoreCase = true)
                "USDA" -> f.source == "usda_fdc"
                "Packaged" -> f.source == "off"
                else -> f.category.contains(categoryChip, ignoreCase = true)
            }
            val qOk = searchQuery.isBlank() ||
                f.name.contains(searchQuery, ignoreCase = true) ||
                f.category.contains(searchQuery, ignoreCase = true)
            catOk && qOk
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = {
            Text(
                "Add to ${mealType.label}",
                fontFamily = FitFonts.display,
                fontSize = 23.sp,
                color = FitColors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !quickMode,
                        onClick = { quickMode = false },
                        label = { Text("Food List") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FitColors.primaryDim,
                            selectedLabelColor = FitColors.primary
                        )
                    )
                    FilterChip(
                        selected = quickMode,
                        onClick = { quickMode = true },
                        label = { Text("Quick Add") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FitColors.primaryDim,
                            selectedLabelColor = FitColors.primary
                        )
                    )
                }

                if (quickMode) {
                    OutlinedTextField(
                        value = qName,
                        onValueChange = { qName = it },
                        label = { Text("Meal / food name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = qKcal,
                        onValueChange = { qKcal = it.filter(Char::isDigit) },
                        label = { Text("Calories (kcal)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = qProtein,
                            onValueChange = { qProtein = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("P (g)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = qCarbs,
                            onValueChange = { qCarbs = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("C (g)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = qFat,
                            onValueChange = { qFat = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("F (g)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else if (selectedFood != null) {
                    val food = selectedFood!!
                    val grams = gramsText.toFloatOrNull() ?: food.servingGrams
                    val ratio = grams / food.servingGrams.coerceAtLeast(1f)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(FitColors.surfaceElevated)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(food.name, fontWeight = FontWeight.Bold, color = FitColors.textPrimary)
                        Text(
                            "Base: ${food.servingLabel} · ${food.calories} kcal",
                            fontSize = 12.sp,
                            color = FitColors.textSecondary
                        )
                        OutlinedTextField(
                            value = gramsText,
                            onValueChange = { gramsText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Amount (grams / ml)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "Logged: ${(food.calories * ratio).roundToInt()} kcal · " +
                                "P ${(food.proteinG * ratio).roundToInt()}g · " +
                                "C ${(food.carbsG * ratio).roundToInt()}g · " +
                                "F ${(food.fatG * ratio).roundToInt()}g",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FitColors.primary
                        )
                        if (food.source == "indian_homemade" && food.servingUnit == "katori") {
                            TextButton(onClick = { gramsText = FitFuelRepository.formatWeight(food.katoriGrams) }) {
                                Text("Set 1 katori (${food.katoriGrams.roundToInt()} g)", fontSize = 11.sp, color = FitColors.primary)
                            }
                        }
                        if (food.nutriscore.isNotBlank() || food.novaGroup > 0 || food.allergens.isNotBlank()) {
                            Text(
                                buildString {
                                    if (food.nutriscore.isNotBlank()) append("Nutri-Score ${food.nutriscore} ")
                                    if (food.novaGroup > 0) append("· NOVA ${food.novaGroup} ")
                                    if (food.allergens.isNotBlank()) append("· Allergens: ${food.allergens}")
                                    if (food.additives.isNotBlank()) append("· Additives: ${food.additives}")
                                }.trim(),
                                fontSize = 10.sp,
                                color = FitColors.carbs
                            )
                        }
                        TextButton(onClick = { selectedFood = null }) {
                            Text("Choose different food", color = FitColors.textSecondary, fontSize = 12.sp)
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search poha, paneer, dal...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(quickCategories) { chip ->
                            FilterChip(
                                selected = categoryChip == chip,
                                onClick = { categoryChip = chip },
                                label = { Text(chip, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FitColors.primaryDim,
                                    selectedLabelColor = FitColors.primary
                                )
                            )
                        }
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredFoods, key = { it.id }) { food ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(FitColors.surfaceElevated)
                                    .clickable {
                                        selectedFood = food
                                        gramsText = FitFuelRepository.formatWeight(food.servingGrams)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        food.name,
                                        color = FitColors.textPrimary,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${food.servingLabel} · P ${food.proteinG.roundToInt()}g C ${food.carbsG.roundToInt()}g F ${food.fatG.roundToInt()}g",
                                        color = FitColors.textSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                Text(
                                    "${food.calories}",
                                    color = FitColors.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (quickMode) {
                Button(
                    onClick = {
                        onQuickLog(
                            qName,
                            qKcal.toIntOrNull() ?: 0,
                            qProtein.toFloatOrNull() ?: 0f,
                            qCarbs.toFloatOrNull() ?: 0f,
                            qFat.toFloatOrNull() ?: 0f
                        )
                    },
                    enabled = (qKcal.toIntOrNull() ?: 0) > 0,
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                ) { Text("Log Meal") }
            } else if (selectedFood != null) {
                Button(
                    onClick = {
                        val g = gramsText.toFloatOrNull() ?: selectedFood!!.servingGrams
                        onLogFood(selectedFood!!, g)
                    },
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                ) { Text("Log Food") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = FitColors.textSecondary) }
        }
    )
}

@Composable
private fun StoryRingItem(
    label: String,
    ringColors: List<Color>,
    onClick: () -> Unit,
    emblem: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .shadow(4.dp, CircleShape, ambientColor = ringColors.first().copy(alpha = 0.28f))
                .clip(CircleShape)
                .background(Brush.linearGradient(ringColors))
                .padding(3.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            emblem()
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = FitColors.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun QuickModuleStickerCard(
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sticker: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(22.dp), ambientColor = CoastalTokens.OceanBlue.copy(alpha = 0.12f))
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .border(1.dp, CoastalTokens.LightBlue.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(tint),
            contentAlignment = Alignment.Center
        ) {
            sticker()
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = FitColors.textPrimary,
            maxLines = 1
        )
    }
}
