package com.fitfuel.app.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.remote.AiCoachClient
import com.fitfuel.app.data.remote.CoachChatMessage
import com.fitfuel.app.data.remote.CoachDailySnapshot
import com.fitfuel.app.data.rules.SkincareRuleEngine
import com.fitfuel.app.ui.components.FancyCoachBotIcon
import com.fitfuel.app.ui.components.FancyLensFrameIcon
import com.fitfuel.app.ui.components.FancyMealBowlIcon
import com.fitfuel.app.ui.components.FancyVoiceMicIcon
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
    "Protein dinner ideas",
    "Check my skin routine",
    "Gym recap"
)

/**
 * Unified Health Buddy AI Hub (opened from the center elevated AI + Camera Orb):
 * - Clean Sky Blue header with crisp back arrow, bot avatar & "Active now"
 * - Unified "Chat | Scan Meal" pill switcher so AI chat & camera scanning live together
 * - Subtle tiled Health Buddy icon doodle wallpaper behind chat bubbles
 * - Zero technical jargon or sloppy banners
 */
@Composable
fun CoachScreen(
    repository: FitFuelRepository,
    initialMode: Int = 0, // 0 = Chat, 1 = Scan Meal
    onOpenVoiceSearch: () -> Unit = {},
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

    var mode by remember { mutableIntStateOf(initialMode) }
    var inputText by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }
    var showMealCamera by remember { mutableStateOf(false) }
    var showBarcodeTools by remember { mutableStateOf(false) }
    var nextMsgId by remember { mutableLongStateOf(2L) }

    val messages = remember {
        mutableStateListOf(
            CoachChatMessage(
                id = 1L,
                isUser = false,
                text = "Hey! Ask me about your meals, workouts, or skincare — or snap a photo below.",
                badge = ""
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
        mode = 0
        inputText = ""
        messages.add(CoachChatMessage(nextMsgId++, isUser = true, text = q))
        isThinking = true
        scope.launch {
            val (ans, _) = withContext(Dispatchers.IO) { AiCoachClient.askCoach(q, snapshot) }
            messages.add(
                CoachChatMessage(
                    id = nextMsgId++,
                    isUser = false,
                    text = ans.replace("**", "").replace("*", ""),
                    badge = ""
                )
            )
            isThinking = false
        }
    }

    LaunchedEffect(messages.size, mode) {
        if (mode == 0 && messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FitColors.bg)
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Clean Sky Blue Header with unified Chat | Scan Meal switcher
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, ambientColor = CoastalTokens.OceanBlue.copy(alpha = 0.25f))
                .background(
                    Brush.linearGradient(
                        listOf(CoastalTokens.SkyBlue, Color(0xFF1B5FA3))
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                            .clickable(role = Role.Button, onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    FancyCoachBotIcon(size = 40.dp)
                    Column {
                        Text(
                            text = "Health Buddy AI",
                            fontFamily = FitFonts.body,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = Color.White
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF5CE698))
                            )
                            Text(
                                text = "Active now",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFDDF0FA)
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable(role = Role.Button) { mode = if (mode == 0) 1 else 0 },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (mode == 0) Icons.Rounded.CameraAlt else Icons.Rounded.AutoAwesome,
                        contentDescription = if (mode == 0) "Switch to scan" else "Switch to chat",
                        tint = CoastalTokens.SunnyYellow,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Unified Mode Segment: Chat | Scan Meal
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50.dp))
                    .background(CoastalTokens.OceanBlue.copy(alpha = 0.28f))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("✦  Chat", "◉  Scan Meal").forEachIndexed { idx, label ->
                    val active = mode == idx
                    val pillBg by animateColorAsState(
                        targetValue = if (active) Color.White else Color.Transparent,
                        animationSpec = tween(200),
                        label = "ai_mode_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(pillBg)
                            .clickable(role = Role.Tab) { mode = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) CoastalTokens.OceanBlue else Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        }

        if (mode == 0) {
            // Chat Area with Subtle Tiled Health Buddy Icon Doodle Wallpaper
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .drawBehind { drawCoachIconWallpaper() }
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Calm 1-line translucent wellness notice
                    item(key = "wellness_notice") {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Wellness guidance only · Not medical advice",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = FitColors.textSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(Color.White.copy(alpha = 0.82f))
                                    .border(1.dp, Color.White, RoundedCornerShape(50.dp))
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    items(messages, key = { it.id }) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 290.dp)
                                    .shadow(
                                        elevation = if (msg.isUser) 6.dp else 5.dp,
                                        shape = RoundedCornerShape(
                                            topStart = 20.dp,
                                            topEnd = 20.dp,
                                            bottomStart = if (msg.isUser) 20.dp else 6.dp,
                                            bottomEnd = if (msg.isUser) 6.dp else 20.dp
                                        ),
                                        ambientColor = CoastalTokens.OceanBlue.copy(alpha = 0.14f)
                                    )
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 20.dp,
                                            topEnd = 20.dp,
                                            bottomStart = if (msg.isUser) 20.dp else 6.dp,
                                            bottomEnd = if (msg.isUser) 6.dp else 20.dp
                                        )
                                    )
                                    .background(
                                        if (msg.isUser) CoastalTokens.SkyBlue else Color.White.copy(alpha = 0.96f)
                                    )
                                    .border(
                                        width = if (msg.isUser) 0.dp else 1.dp,
                                        color = CoastalTokens.LightBlue.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(
                                            topStart = 20.dp,
                                            topEnd = 20.dp,
                                            bottomStart = if (msg.isUser) 20.dp else 6.dp,
                                            bottomEnd = if (msg.isUser) 6.dp else 20.dp
                                        )
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp,
                                    color = if (msg.isUser) Color.White else CoastalTokens.OceanBlue
                                )
                            }
                        }
                    }
                    if (isThinking) {
                        item(key = "thinking") {
                            TypingDotsIndicator(modifier = Modifier.padding(start = 2.dp))
                        }
                    }
                }
            }

            // Soft Quick Prompt Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.85f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickCoachPrompts) { prompt ->
                    val highlight = prompt == "Summarize my day"
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (highlight) CoastalTokens.SoftYellowTint else Color.White)
                            .border(
                                1.dp,
                                if (highlight) CoastalTokens.SunnyYellow.copy(alpha = 0.55f) else FitColors.border,
                                RoundedCornerShape(50.dp)
                            )
                            .clickable { sendQuestion(prompt) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = prompt,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = CoastalTokens.OceanBlue
                        )
                    }
                }
            }

            // Clean Rounded Composer Bar: Sunny Camera + Pill Input (w/ Mic) + Send
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .border(1.dp, FitColors.border.copy(alpha = 0.6f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .shadow(6.dp, CircleShape, ambientColor = CoastalTokens.SunnyYellow.copy(alpha = 0.45f))
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFFFFD863), CoastalTokens.SunnyYellow)))
                        .clickable { showMealCamera = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.CameraAlt,
                        contentDescription = "Scan meal photo",
                        tint = CoastalTokens.OceanBlue,
                        modifier = Modifier.size(21.dp)
                    )
                }
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask Health Buddy…", fontSize = 13.sp, color = FitColors.textMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(50.dp),
                    trailingIcon = {
                        IconButton(onClick = onOpenVoiceSearch) {
                            Icon(Icons.Rounded.Mic, contentDescription = "Voice input", tint = CoastalTokens.SkyBlue, modifier = Modifier.size(20.dp))
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color(0xFFF1F7FC),
                        focusedContainerColor = Color(0xFFF1F7FC),
                        unfocusedBorderColor = Color(0xFFDCECF6),
                        focusedBorderColor = CoastalTokens.SkyBlue
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { sendQuestion(inputText) },
                    enabled = inputText.isNotBlank() && !isThinking,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(if (inputText.isNotBlank()) CoastalTokens.SkyBlue else FitColors.surfaceElevated)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        tint = if (inputText.isNotBlank()) Color.White else FitColors.textMuted,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        } else {
            // Unified Scan Meal Hub right inside Health Buddy AI
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .drawBehind { drawCoachIconWallpaper() }
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(10.dp, RoundedCornerShape(28.dp), ambientColor = CoastalTokens.OceanBlue.copy(alpha = 0.14f))
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White)
                        .border(1.dp, CoastalTokens.LightBlue.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(CoastalTokens.SoftYellowTint),
                        contentAlignment = Alignment.Center
                    ) {
                        FancyMealBowlIcon(size = 64.dp)
                    }
                    Text(
                        text = "Snap & Track Meals",
                        fontFamily = FitFonts.display,
                        fontSize = 24.sp,
                        color = CoastalTokens.OceanBlue,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Take a photo of your plate to estimate calories & macros, or scan a packaged barcode.",
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = FitColors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { showMealCamera = true },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoastalTokens.SkyBlue, contentColor = Color.White)
                    ) {
                        FancyLensFrameIcon(size = 22.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Camera Meal Scan", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showBarcodeTools = true },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = CoastalTokens.SkyBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Scan Barcode / Search Food", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CoastalTokens.OceanBlue)
                    }
                }

                // Quick Voice Tip Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(CoastalTokens.SoftBlueTint)
                        .border(1.dp, Color.White, RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenVoiceSearch)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FancyVoiceMicIcon(size = 34.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Prefer speaking?", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CoastalTokens.OceanBlue)
                        Text("Tap to search foods or workouts by voice", fontSize = 11.sp, color = FitColors.textSecondary)
                    }
                }
            }
        }
    }

    if (showMealCamera) {
        MealCameraScannerDialog(
            repository = repository,
            onDismiss = { showMealCamera = false },
            onLogged = { summary ->
                showMealCamera = false
                mode = 0
                messages.add(CoachChatMessage(nextMsgId++, isUser = false, text = summary, badge = ""))
            }
        )
    }

    if (showBarcodeTools) {
        SmartFoodToolsDialog(
            repository = repository,
            scope = scope,
            onDismiss = { showBarcodeTools = false }
        )
    }
}

/**
 * Draws a subtle, repeating diagonal Coastal doodle wallpaper using Health Buddy's own
 * icons (dumbbell, water drop, sparkle, flame, bowl, capsule, heart) in soft low-opacity tints.
 */
private fun DrawScope.drawCoachIconWallpaper() {
    // Base airy canvas + soft sunlit radial glow washes
    drawRect(color = Color(0xFFEAF5FC))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(CoastalTokens.SunnyYellow.copy(alpha = 0.14f), Color.Transparent),
            center = Offset(size.width * 0.16f, size.height * 0.14f),
            radius = size.width * 0.55f
        ),
        radius = size.width * 0.55f,
        center = Offset(size.width * 0.16f, size.height * 0.14f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(CoastalTokens.LightBlue.copy(alpha = 0.34f), Color.Transparent),
            center = Offset(size.width * 0.88f, size.height * 0.82f),
            radius = size.width * 0.62f
        ),
        radius = size.width * 0.62f,
        center = Offset(size.width * 0.88f, size.height * 0.82f)
    )

    val tile = 108.dp.toPx()
    val cols = (size.width / tile).toInt() + 2
    val rows = (size.height / tile).toInt() + 2
    val blueStroke = CoastalTokens.SkyBlue.copy(alpha = 0.13f)
    val yellowFill = CoastalTokens.SunnyYellow.copy(alpha = 0.17f)
    val skyFill = CoastalTokens.LightBlue.copy(alpha = 0.24f)

    for (r in 0..rows) {
        for (c in 0..cols) {
            val ox = c * tile + if (r % 2 == 1) tile * 0.45f else 0f
            val oy = r * tile
            val kind = (r * 3 + c * 5) % 6
            when (kind) {
                0 -> rotate(-18f, Offset(ox + 22f, oy + 22f)) {
                    // Mini Dumbbell
                    drawRoundRect(blueStroke, Offset(ox + 6f, oy + 14f), Size(8f, 18f), CornerRadius(3f, 3f), style = Stroke(2.2f))
                    drawRoundRect(blueStroke, Offset(ox + 32f, oy + 14f), Size(8f, 18f), CornerRadius(3f, 3f), style = Stroke(2.2f))
                    drawLine(blueStroke, Offset(ox + 14f, oy + 23f), Offset(ox + 32f, oy + 23f), strokeWidth = 2.6f, cap = StrokeCap.Round)
                }
                1 -> {
                    // Mini Water Drop
                    val p = Path().apply {
                        moveTo(ox + 22f, oy + 6f)
                        cubicTo(ox + 36f, oy + 24f, ox + 34f, oy + 38f, ox + 22f, oy + 38f)
                        cubicTo(ox + 10f, oy + 38f, ox + 8f, oy + 24f, ox + 22f, oy + 6f)
                        close()
                    }
                    drawPath(p, skyFill)
                    drawPath(p, blueStroke, style = Stroke(2.2f))
                }
                2 -> {
                    // Mini AI Sparkle
                    val p = Path().apply {
                        val cx = ox + 22f; val cy = oy + 22f; val rad = 14f; val inn = 4.5f
                        moveTo(cx, cy - rad)
                        quadraticTo(cx + inn, cy - inn, cx + rad, cy)
                        quadraticTo(cx + inn, cy + inn, cx, cy + rad)
                        quadraticTo(cx - inn, cy + inn, cx - rad, cy)
                        quadraticTo(cx - inn, cy - inn, cx, cy - rad)
                        close()
                    }
                    drawPath(p, yellowFill)
                }
                3 -> {
                    // Mini Flame
                    val p = Path().apply {
                        moveTo(ox + 22f, oy + 7f)
                        cubicTo(ox + 36f, oy + 22f, ox + 34f, oy + 37f, ox + 22f, oy + 37f)
                        cubicTo(ox + 10f, oy + 37f, ox + 8f, oy + 22f, ox + 22f, oy + 7f)
                        close()
                    }
                    drawPath(p, yellowFill)
                    drawPath(p, CoastalTokens.SunnyYellow.copy(alpha = 0.24f), style = Stroke(2f))
                }
                4 -> rotate(24f, Offset(ox + 22f, oy + 22f)) {
                    // Mini Capsule
                    drawRoundRect(skyFill, Offset(ox + 8f, oy + 15f), Size(28f, 14f), CornerRadius(7f, 7f))
                    drawRoundRect(blueStroke, Offset(ox + 8f, oy + 15f), Size(28f, 14f), CornerRadius(7f, 7f), style = Stroke(2f))
                    drawLine(blueStroke, Offset(ox + 22f, oy + 15f), Offset(ox + 22f, oy + 29f), strokeWidth = 2f)
                }
                else -> {
                    // Mini Heart
                    val p = Path().apply {
                        moveTo(ox + 22f, oy + 34f)
                        cubicTo(ox + 7f, oy + 24f, ox + 6f, oy + 10f, ox + 15f, oy + 10f)
                        cubicTo(ox + 19f, oy + 10f, ox + 22f, oy + 15f, ox + 22f, oy + 15f)
                        cubicTo(ox + 22f, oy + 15f, ox + 25f, oy + 10f, ox + 29f, oy + 10f)
                        cubicTo(ox + 38f, oy + 10f, ox + 37f, oy + 24f, ox + 22f, oy + 34f)
                        close()
                    }
                    drawPath(p, blueStroke, style = Stroke(2.2f))
                }
            }
        }
    }
}
