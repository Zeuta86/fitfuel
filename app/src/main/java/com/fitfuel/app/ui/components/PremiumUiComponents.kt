package com.fitfuel.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.AppTab
import com.fitfuel.app.data.ExerciseItem
import com.fitfuel.app.data.FoodItem
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts

/**
 * Visible >=48dp back header used on every secondary/overlay screen (iOS & Android friendly).
 */
@Composable
fun ScreenBackHeader(
    eyebrow: String,
    title: String,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(FitColors.surface)
                    .shadow(if (FitColors.isLight) 4.dp else 0.dp, CircleShape, ambientColor = Color(0x1828211A), spotColor = Color(0x1828211A))
                    .clickable(role = Role.Button, onClick = onBack)
                    .semantics { contentDescription = "Go back" },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    tint = FitColors.textPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = eyebrow,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = FitColors.primary
                )
                Text(
                    text = title,
                    fontFamily = FitFonts.display,
                    fontSize = 26.sp,
                    color = FitColors.textPrimary
                )
            }
        }
        trailing?.invoke()
    }
}

/**
 * Animated 3-dot pulsing typing indicator for AI Coach (instead of plain "Thinking...").
 */
@Composable
fun TypingDotsIndicator(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "typing_dots")
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(FitColors.surface)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { idx ->
            val alpha by transition.animateFloat(
                initialValue = 0.28f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(560, delayMillis = idx * 140, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$idx"
            )
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .alpha(alpha)
                    .clip(CircleShape)
                    .background(FitColors.primary)
            )
        }
    }
}

/**
 * Pulsing skeleton bar used while loading AI / lookup results.
 */
@Composable
fun ShimmerBar(
    widthFraction: Float = 1f,
    height: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "shimmer_a"
    )
    Box(
        modifier = modifier
            .fillMaxWidth(widthFraction)
            .height(height)
            .alpha(alpha)
            .clip(RoundedCornerShape(50.dp))
            .background(FitColors.surfaceElevated)
    )
}

/**
 * Animated rolling tabular counter so numbers transition smoothly without horizontal jiggle.
 */
@Composable
fun RollingCounterText(
    text: String,
    fontSize: TextUnit,
    color: Color = FitColors.textPrimary,
    useDisplayFont: Boolean = true,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (slideInVertically(tween(240)) { it / 3 } + fadeIn(tween(200))) togetherWith
                (slideOutVertically(tween(180)) { -it / 3 } + fadeOut(tween(150)))
        },
        label = "rolling_counter",
        modifier = modifier
    ) { value ->
        Text(
            text = value,
            style = TextStyle(
                fontFamily = if (useDisplayFont) FitFonts.display else FitFonts.body,
                fontWeight = if (useDisplayFont) FontWeight.Normal else FontWeight.Bold,
                fontSize = fontSize,
                color = color,
                fontFeatureSettings = "tnum"
            )
        )
    }
}

/**
 * Large, lively Pinterest-style Quick Action Dock tile (>=48dp touch area + haptic feedback).
 */
@Composable
fun QuickActionDockTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(tint)
            .shadow(if (FitColors.isLight) 4.dp else 0.dp, RoundedCornerShape(22.dp), ambientColor = Color(0x1428211A), spotColor = Color(0x1428211A))
            .clickable(role = Role.Button) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(FitColors.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = FitColors.textPrimary,
            maxLines = 1
        )
    }
}

/**
 * Confirmation prompt reserved for big/irreversible deletes (full workout sessions, routines, etc.).
 */
@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    confirmLabel: String = "Delete",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text(title, fontFamily = FitFonts.display, fontSize = 22.sp, color = FitColors.textPrimary) },
        text = { Text(message, fontSize = 13.sp, lineHeight = 19.sp, color = FitColors.textSecondary) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.danger, contentColor = Color.White)
            ) {
                Text(confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = FitColors.textSecondary) }
        }
    )
}

/**
 * Swipe-to-dismiss Quick Jump & Search sheet (mobile equivalent of Cmd+K).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickSearchBottomSheet(
    foods: List<FoodItem>,
    exercises: List<ExerciseItem>,
    onJumpTab: (AppTab) -> Unit,
    onOpenCoach: () -> Unit,
    onOpenWellness: () -> Unit,
    onOpenSync: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()

    data class JumpItem(val title: String, val subtitle: String, val icon: ImageVector, val tint: Color, val action: () -> Unit)

    val carbsColor = FitColors.carbs
    val proteinColor = FitColors.protein
    val primaryColor = FitColors.primary
    val fatColor = FitColors.fat
    val shortcuts = remember(carbsColor, proteinColor, primaryColor, fatColor) {
        listOf(
            JumpItem("Health Buddy Coach", "AI + offline assistant & photo scan", Icons.Rounded.AutoAwesome, carbsColor) { onOpenCoach() },
            JumpItem("Water, Sleep & Meal Bowls", "Hydration, sleep & 10 Indian bowls", Icons.Rounded.WaterDrop, proteinColor) { onOpenWellness() },
            JumpItem("Account & Sync", "Google Sign-In, cloud & local backup", Icons.Rounded.CloudSync, primaryColor) { onOpenSync() },
            JumpItem("Today (Food & Steps)", "Calories, macros & quick actions", Icons.Rounded.Restaurant, primaryColor) { onJumpTab(AppTab.FOOD) },
            JumpItem("Train & Gym Sessions", "Routines, heatmap & check-in", Icons.Rounded.FitnessCenter, fatColor) { onJumpTab(AppTab.WORKOUTS) }
        )
    }

    val matchedShortcuts = shortcuts.filter { q.isEmpty() || it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q) }
    val matchedFoods = if (q.length >= 2) foods.filter { it.name.lowercase().contains(q) || it.category.lowercase().contains(q) }.take(6) else emptyList()
    val matchedExercises = if (q.length >= 2) exercises.filter { it.name.lowercase().contains(q) || it.muscleGroup.lowercase().contains(q) }.take(6) else emptyList()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = FitColors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Quick Jump & Search", fontFamily = FitFonts.display, fontSize = 24.sp, color = FitColors.textPrimary)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search foods, exercises, or screens…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(matchedShortcuts) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(FitColors.surfaceElevated)
                            .clickable {
                                item.action()
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(FitColors.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(item.icon, contentDescription = null, tint = item.tint, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = FitColors.textPrimary)
                            Text(item.subtitle, fontSize = 11.sp, color = FitColors.textSecondary)
                        }
                    }
                }
                if (matchedFoods.isNotEmpty()) {
                    item { Text("FOODS (${matchedFoods.size})", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = FitColors.textMuted, modifier = Modifier.padding(top = 6.dp)) }
                    items(matchedFoods, key = { "qf_${it.id}" }) { f ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(FitColors.cardTintSage)
                                .clickable { onJumpTab(AppTab.FOOD); onDismiss() }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(f.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = FitColors.textPrimary, modifier = Modifier.weight(1f))
                            Text("${f.calories} kcal", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FitColors.primary)
                        }
                    }
                }
                if (matchedExercises.isNotEmpty()) {
                    item { Text("EXERCISES (${matchedExercises.size})", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = FitColors.textMuted, modifier = Modifier.padding(top = 6.dp)) }
                    items(matchedExercises, key = { "qe_${it.id}" }) { ex ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(FitColors.cardTintWarm)
                                .clickable { onJumpTab(AppTab.WORKOUTS); onDismiss() }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(ex.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = FitColors.textPrimary, modifier = Modifier.weight(1f))
                            Text(ex.muscleGroup, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FitColors.carbs)
                        }
                    }
                }
            }
        }
    }
}
