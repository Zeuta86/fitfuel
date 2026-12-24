package com.fitfuel.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.IndianMealTemplate
import com.fitfuel.app.data.MealType
import com.fitfuel.app.ui.components.FitCard
import com.fitfuel.app.ui.components.GradientHeroCard
import com.fitfuel.app.ui.components.ScreenBackHeader
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Hydration, Sleep check-in, Daily Wellness Score & 1-Tap High-Protein Indian Meal Bowls.
 */
@Composable
fun WellnessHubScreen(
    repository: FitFuelRepository,
    onBack: () -> Unit = {},
    showHeader: Boolean = true
) {
    val waterMl by repository.waterMlToday.collectAsState()
    val waterGoalMl by repository.waterGoalMl.collectAsState()
    val sleepHours by repository.sleepHoursToday.collectAsState()
    val mealEntries by repository.mealEntries.collectAsState()
    val todaySteps by repository.todaySteps.collectAsState()
    val uiPrefs by repository.uiPrefs.collectAsState()
    val supplements by repository.supplements.collectAsState()
    val takenSupps by repository.takenSupplementsToday.collectAsState()
    val mealTemplates = remember { repository.getIndianMealTemplates() }
    var loggedNotice by remember { mutableStateOf<String?>(null) }

    val waterProgress by animateFloatAsState(
        targetValue = (waterMl.toFloat() / waterGoalMl.coerceAtLeast(500)).coerceIn(0f, 1f),
        animationSpec = tween(420),
        label = "water_prog"
    )

    val scoreBreakdown = remember(waterMl, waterGoalMl, sleepHours, mealEntries, todaySteps, uiPrefs, supplements, takenSupps) {
        var pts = 0
        if (mealEntries.isNotEmpty()) pts += 25
        if (waterMl >= waterGoalMl * 0.75f) pts += 25
        if (todaySteps >= uiPrefs.stepGoal * 0.5f) pts += 25
        if (sleepHours >= 7f || (supplements.isNotEmpty() && takenSupps.isNotEmpty())) pts += 25
        pts
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (showHeader) {
            item(key = "header") {
                ScreenBackHeader(
                    eyebrow = "DAILY HABITS & MEAL IDEAS",
                    title = "Hydration & Bowls",
                    onBack = onBack
                )
            }
        }

        // Daily Wellness Score Hero
        item(key = "score_hero") {
            GradientHeroCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("TODAY'S WELLNESS SCORE", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp, color = FitColors.primary)
                        Text(
                            text = when {
                                scoreBreakdown >= 75 -> "Thriving today!"
                                scoreBreakdown >= 50 -> "Solid momentum"
                                else -> "Small wins add up"
                            },
                            fontFamily = FitFonts.display,
                            fontSize = 24.sp,
                            color = FitColors.textPrimary
                        )
                        Text("Based on meals, water, steps & sleep/supplements.", fontSize = 11.sp, color = FitColors.textSecondary)
                    }
                    Text(
                        text = "$scoreBreakdown%",
                        fontFamily = FitFonts.display,
                        fontSize = 36.sp,
                        color = FitColors.primary
                    )
                }
            }
        }

        // Water Tracker Card
        item(key = "water_card") {
            FitCard(backgroundColor = FitColors.cardTintCool, borderColor = FitColors.protein.copy(alpha = 0.25f)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = FitColors.protein, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Water Intake", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = FitColors.textPrimary)
                                Text("$waterMl / $waterGoalMl ml", fontSize = 12.sp, color = FitColors.protein, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (waterMl >= waterGoalMl) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Goal hit", tint = FitColors.primary, modifier = Modifier.size(22.dp))
                        }
                    }
                    LinearProgressIndicator(
                        progress = { waterProgress },
                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(50.dp)),
                        color = FitColors.protein,
                        trackColor = FitColors.surface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(-250 to "-250 ml", 250 to "+250 ml", 500 to "+500 ml").forEach { (delta, lbl) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(if (delta > 0) FitColors.surface else FitColors.surfaceElevated)
                                    .border(1.dp, FitColors.border, RoundedCornerShape(50.dp))
                                    .clickable { repository.addWaterMl(delta) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    lbl,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (delta > 0) FitColors.protein else FitColors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sleep Check-in Card
        item(key = "sleep_card") {
            FitCard(backgroundColor = FitColors.cardTintWarm, borderColor = FitColors.carbs.copy(alpha = 0.25f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = FitColors.carbs, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Last Night's Sleep", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = FitColors.textPrimary)
                            Text("Target: 7–8.5 hrs for recovery", fontSize = 11.sp, color = FitColors.textSecondary)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = { repository.adjustSleepHours(-0.5f) },
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(50.dp)).background(FitColors.surface)
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Less sleep", tint = FitColors.textPrimary, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            String.format(Locale.US, "%.1fh", sleepHours),
                            fontFamily = FitFonts.display,
                            fontSize = 21.sp,
                            color = FitColors.textPrimary
                        )
                        IconButton(
                            onClick = { repository.adjustSleepHours(0.5f) },
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(50.dp)).background(FitColors.surface)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "More sleep", tint = FitColors.textPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        loggedNotice?.let { msg ->
            item(key = "logged_notice") {
                Text(msg, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FitColors.primary)
            }
        }

        // 1-Tap Indian Meal Bowls
        item(key = "meals_title") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = FitColors.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("1-Tap Indian Meal Bowls", fontFamily = FitFonts.display, fontSize = 22.sp, color = FitColors.textPrimary)
            }
        }

        items(mealTemplates, key = { it.name }) { bowl ->
            MealBowlCard(
                bowl = bowl,
                onLog = {
                    val mt = MealType.entries.firstOrNull { it.name == bowl.mealType } ?: MealType.LUNCH
                    repository.logQuickEntry(bowl.name, mt, bowl.calories, bowl.proteinG, bowl.carbsG, bowl.fatG)
                    loggedNotice = "Logged ${bowl.name} (${bowl.calories} kcal) to ${mt.label}!"
                }
            )
        }

        item(key = "pad") { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun MealBowlCard(
    bowl: IndianMealTemplate,
    onLog: () -> Unit
) {
    FitCard(cornerRadius = 20.dp, contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    bowl.tag.uppercase(Locale.US),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = FitColors.primary
                )
                Text(bowl.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = FitColors.textPrimary)
                Text(bowl.description, fontSize = 11.sp, color = FitColors.textSecondary)
                Text(
                    "${bowl.calories} kcal · P ${bowl.proteinG.roundToInt()}g · C ${bowl.carbsG.roundToInt()}g · F ${bowl.fatG.roundToInt()}g",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FitColors.carbs
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onLog,
                shape = RoundedCornerShape(50.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primaryDim, contentColor = FitColors.primary)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text("Log", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
