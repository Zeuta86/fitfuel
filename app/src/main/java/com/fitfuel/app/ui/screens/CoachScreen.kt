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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.remote.AiCoachClient
import com.fitfuel.app.data.remote.CoachChatMessage
import com.fitfuel.app.data.remote.CoachDailySnapshot
import com.fitfuel.app.data.rules.SkincareRuleEngine
import com.fitfuel.app.ui.components.FancyCoachBotIcon
import com.fitfuel.app.ui.components.MedicalDisclaimerBanner
import com.fitfuel.app.ui.components.ScreenBackHeader
import com.fitfuel.app.ui.components.TypingDotsIndicator
import com.fitfuel.app.ui.theme.CoastalTokens
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private val quickCoachPrompts = listOf(
    "Summarize my day",
    "What should I eat for protein?",
    "Check my skincare routine",
    "Gym progress recap",
    "Water & sleep check"
)

@Composable
fun CoachScreen(
    repository: FitFuelRepository,
    onBack: () -> Unit = {}
) {
    val entries by repository.mealEntries.collectAsState()
    val goals by repository.goals.collectAsState()
    val waterMl by repository.waterMlToday.collectAsState()
    val waterGoalMl by repository.waterGoalMl.collectAsState()
    val sleepHours by repository.sleepHoursToday.collectAsState()
    val steps by repository.todaySteps.collectAsState()
    val uiPrefs by repository.uiPrefs.collectAsState()
    val sessions by repository.sessions.collectAsState()
    val checkIns by repository.gymCheckInDates.collectAsState()
    val skinProducts by repository.skincareProducts.collectAsState()
    val skinRules by repository.skincareRules.collectAsState()
    val supplements by repository.supplements.collectAsState()
    val takenSupps by repository.takenSupplementsToday.collectAsState()
    val mealBowls = remember { repository.getIndianMealTemplates() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }
    var showMealCamera by remember { mutableStateOf(false) }
    var nextMsgId by remember { mutableLongStateOf(2L) }

    val messages = remember {
        mutableStateListOf(
            CoachChatMessage(
                id = 1L,
                isUser = false,
                text = "Hi! I'm your Health Buddy Coach. I read your real daily logs (meals, macros, steps, gym streak, water, sleep, skincare & supplements) — ask anything or tap the camera icon to scan a meal!",
                badge = if (AiCoachClient.isProxyConfigured) "AI + Offline Ready" else "Offline Smart Coach"
            )
        )
    }

    val snapshot = remember(
        entries, goals, waterMl, waterGoalMl, sleepHours, steps, uiPrefs,
        sessions, checkIns, skinProducts, skinRules, supplements, takenSupps
    ) {
        val conflicts = SkincareRuleEngine.detectConflicts(skinProducts, skinRules).second
        val totalGymDays = (sessions.map { it.date }.toSet() + checkIns).size
        CoachDailySnapshot(
            caloriesConsumed = entries.sumOf { it.calories },
            caloriesGoal = goals.calories,
            proteinConsumed = entries.sumOf { it.proteinG.toDouble() }.roundToInt(),
            proteinGoal = goals.proteinG,
            carbsConsumed = entries.sumOf { it.carbsG.toDouble() }.roundToInt(),
            fatConsumed = entries.sumOf { it.fatG.toDouble() }.roundToInt(),
            waterMl = waterMl,
            waterGoalMl = waterGoalMl,
            sleepHours = sleepHours,
            stepsToday = steps,
            stepGoal = uiPrefs.stepGoal,
            gymSessionsThisWeek = repository.workoutsThisWeekCount(),
            gymDaysTotal = totalGymDays,
            skincareCount = skinProducts.size,
            skincareConflicts = conflicts,
            supplementsTaken = supplements.count { takenSupps.contains(it.id) },
            supplementsTotal = supplements.size,
            mealBowls = mealBowls
        )
    }

    fun sendQuestion(raw: String) {
        val q = raw.trim()
        if (q.isEmpty() || isThinking) return
        inputText = ""
        messages.add(CoachChatMessage(nextMsgId++, isUser = true, text = q))
        isThinking = true
        scope.launch {
            val (ans, badge) = withContext(Dispatchers.IO) { AiCoachClient.askCoach(q, snapshot) }
            messages.add(CoachChatMessage(nextMsgId++, isUser = false, text = ans.replace("**", "").replace("*", ""), badge = badge))
            isThinking = false
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(modifier = Modifier.fillMaxSize().background(FitColors.bg).statusBarsPadding().navigationBarsPadding().imePadding()) {
        // Sky Blue Coach Header + Mascot Avatar + Back Button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CoastalTokens.SkyBlue)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.20f))
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("‹‹", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    FancyCoachBotIcon(size = 42.dp)
                    Column {
                        Text("Health Buddy AI", fontFamily = FitFonts.display, fontSize = 20.sp, color = Color.White)
                        Text(
                            if (AiCoachClient.isProxyConfigured) "● Online · Gemini + Offline" else "● Offline Smart Coach",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CoastalTokens.SunnyGlow
                        )
                    }
                }
            }
        }
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            MedicalDisclaimerBanner(text = "Wellness coaching only — not medical advice. Consult a doctor for health concerns.")
        }

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 290.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp,
                                    bottomStart = if (msg.isUser) 20.dp else 6.dp,
                                    bottomEnd = if (msg.isUser) 6.dp else 20.dp
                                )
                            )
                            .background(if (msg.isUser) FitColors.primary else FitColors.surface)
                            .border(
                                width = if (msg.isUser) 0.dp else 1.dp,
                                color = FitColors.border,
                                shape = RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp,
                                    bottomStart = if (msg.isUser) 20.dp else 6.dp,
                                    bottomEnd = if (msg.isUser) 6.dp else 20.dp
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = msg.text,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = if (msg.isUser) FitColors.onPrimary else FitColors.textPrimary
                        )
                        if (msg.badge.isNotBlank()) {
                            Text(
                                text = msg.badge,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = FitColors.primary
                            )
                        }
                    }
                }
            }
            if (isThinking) {
                item(key = "thinking") {
                    TypingDotsIndicator(modifier = Modifier.padding(start = 2.dp))
                }
            }
        }

        // Quick Prompt Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(quickCoachPrompts) { prompt ->
                FilterChip(
                    selected = false,
                    onClick = { sendQuestion(prompt) },
                    label = { Text(prompt, fontSize = 11.sp) }
                )
            }
        }

        // Input Bar + Camera Meal Scan Shortcut
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(FitColors.surface)
                .border(1.dp, FitColors.border)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CoastalTokens.SunnyYellow)
                    .clickable { showMealCamera = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = "Scan meal photo", tint = CoastalTokens.OceanBlue, modifier = Modifier.size(21.dp))
            }
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask Coach anything...", fontSize = 13.sp) },
                singleLine = true,
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = { sendQuestion(inputText) },
                enabled = inputText.isNotBlank() && !isThinking,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (inputText.isNotBlank()) FitColors.primary else FitColors.surfaceElevated)
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send",
                    tint = if (inputText.isNotBlank()) FitColors.onPrimary else FitColors.textMuted,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }

    if (showMealCamera) {
        MealCameraScannerDialog(
            repository = repository,
            onDismiss = { showMealCamera = false },
            onLogged = { summary ->
                showMealCamera = false
                messages.add(CoachChatMessage(nextMsgId++, isUser = false, text = summary, badge = "Meal Logged"))
            }
        )
    }
}
