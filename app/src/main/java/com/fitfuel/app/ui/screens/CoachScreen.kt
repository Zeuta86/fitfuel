package com.fitfuel.app.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.remote.AiCoachClient
import com.fitfuel.app.data.remote.CoachChatMessage
import com.fitfuel.app.data.remote.CoachDailySnapshot
import com.fitfuel.app.data.rules.SkincareRuleEngine
import com.fitfuel.app.ui.components.CoastalVoiceOrb
import com.fitfuel.app.ui.components.FancyAiSparkleIcon
import com.fitfuel.app.ui.components.FancyCalorieFlameIcon
import com.fitfuel.app.ui.components.FancyCameraIcon
import com.fitfuel.app.ui.components.FancyChatBubbleIcon
import com.fitfuel.app.ui.components.FancyGlowStarsIcon
import com.fitfuel.app.ui.components.FancyLensFrameIcon
import com.fitfuel.app.ui.components.FancyMealBowlIcon
import com.fitfuel.app.ui.components.FancyTrophyIcon
import com.fitfuel.app.ui.components.FancyVoiceMicIcon
import com.fitfuel.app.ui.components.FancyWaveHandIcon
import com.fitfuel.app.ui.components.FancyWaveformIcon
import com.fitfuel.app.ui.components.MascotBuddyVoice
import com.fitfuel.app.ui.components.TypingDotsIndicator
import com.fitfuel.app.ui.components.UserAvatarView
import com.fitfuel.app.ui.components.VoiceOrbState
import com.fitfuel.app.ui.theme.CoastalTokens
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val quickCoachPrompts = listOf(
    "Summarize my day",
    "Protein dinner ideas",
    "Check my skin routine",
    "Gym recap"
)

/**
 * Health Buddy AI v3.2.0 — Live Animated Orb + Real 3D Icons + Voice & Smart Chat:
 *   screenMode = 0: AI Home Hub ("Hey, Name" + 2x2 3D bento cards + giant animated orb)
 *   screenMode = 1: Live Voice Mode (SpeechRecognizer + TextToSpeech + morphing liquid orb)
 *   screenMode = 2: Smart Chat (doodle wallpaper + mini orb + Copy / Like / Dislike / Speak)
 *   screenMode = 3: Scan Meal Hub (Camera Photo Scan + Barcode lookup)
 */
@Composable
fun CoachScreen(
    repository: FitFuelRepository,
    initialMode: Int = 0, // 0=Home (mapped cleanly), 1=Scan Meal shortcut
    onOpenVoiceSearch: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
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
    val syncState by repository.cloudSyncState.collectAsState()
    val mealBowls = remember { repository.getIndianMealTemplates() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val displayName = uiPrefs.displayName.ifBlank {
        syncState.userEmail?.substringBefore("@")?.replaceFirstChar { it.uppercase() } ?: "Buddy"
    }

    // Map legacy initialMode=1 straight to Scan Meal Hub (3), default to AI Home (0)
    var screenMode by remember { mutableIntStateOf(if (initialMode == 1) 3 else 0) }
    var inputText by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }
    var showMealCamera by remember { mutableStateOf(false) }
    var showBarcodeTools by remember { mutableStateOf(false) }
    var nextMsgId by remember { mutableLongStateOf(2L) }
    var autoSpeak by remember { mutableStateOf(true) }
    var orbState by remember { mutableStateOf(VoiceOrbState.IDLE) }
    var voiceCaption by remember { mutableStateOf("Tap the orb and ask me anything about your meals, workouts, or skin.") }

    val messageVotes = remember { mutableStateMapOf<Long, Int>() } // 1=up, -1=down
    val messageTimes = remember { mutableStateMapOf<Long, String>() }
    val streamedTexts = remember { mutableStateMapOf<Long, String>() }
    var activeStreamId by remember { mutableStateOf<Long?>(null) }
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.US) }

    val messages = remember {
        mutableStateListOf(
            CoachChatMessage(
                id = 1L,
                isUser = false,
                text = "Hey $displayName! Ask me about your meals, workouts, or skincare — or tap the camera button to scan a plate.",
                badge = ""
            )
        ).also { messageTimes[1L] = timeFmt.format(Date()) }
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

    // Built-in free offline Android TextToSpeech
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                ttsReady = true
            }
        }
        engine
    }

    DisposableEffect(tts) {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                orbState = VoiceOrbState.SPEAKING
            }
            override fun onDone(utteranceId: String?) {
                if (orbState == VoiceOrbState.SPEAKING) orbState = VoiceOrbState.IDLE
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                if (orbState == VoiceOrbState.SPEAKING) orbState = VoiceOrbState.IDLE
            }
        })
        onDispose {
            runCatching { tts?.stop(); tts?.shutdown() }
        }
    }

    fun speakText(text: String) {
        if (!ttsReady) return
        val clean = text.replace("**", "").replace("*", "").take(500)
        tts?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "hb_${System.currentTimeMillis()}")
    }

    fun sendQuestion(raw: String, openChatAfter: Boolean = false, speakReply: Boolean = false) {
        val q = raw.trim()
        if (q.isEmpty() || isThinking) return
        if (openChatAfter) screenMode = 2
        inputText = ""
        val userId = nextMsgId++
        messages.add(CoachChatMessage(userId, isUser = true, text = q))
        messageTimes[userId] = timeFmt.format(Date())
        isThinking = true
        orbState = VoiceOrbState.THINKING
        if (screenMode == 1) voiceCaption = "Checking your daily logs…"

        scope.launch {
            val startedAt = System.currentTimeMillis()
            val (ans, _) = withContext(Dispatchers.IO) { AiCoachClient.askCoach(q, snapshot) }
            val cleanAns = ans.replace("**", "").replace("*", "").trim()
            // Calm minimum breath so instant replies never snap harshly onto screen
            val elapsed = System.currentTimeMillis() - startedAt
            if (elapsed < 520L) delay(520L - elapsed)

            val botId = nextMsgId++
            isThinking = false
            activeStreamId = botId
            streamedTexts[botId] = ""
            messages.add(CoachChatMessage(id = botId, isUser = false, text = cleanAns, badge = ""))
            messageTimes[botId] = timeFmt.format(Date())

            if (speakReply && autoSpeak && ttsReady) {
                orbState = VoiceOrbState.SPEAKING
                speakText(cleanAns)
            } else if (screenMode != 1) {
                orbState = VoiceOrbState.IDLE
            }

            // Smooth word-by-word reveal (~34ms/word, capped at ~2.4s total)
            val words = cleanAns.split(Regex("(?<=\\s+)"))
            val stepDelayMs = if (words.isNotEmpty()) {
                (2400L / words.size).coerceIn(18L, 42L)
            } else 28L
            val sb = StringBuilder()
            words.forEachIndexed { idx, token ->
                sb.append(token)
                val soFar = sb.toString()
                streamedTexts[botId] = soFar
                if (screenMode == 1) {
                    voiceCaption = soFar.take(220)
                }
                if (screenMode == 2 && (idx % 4 == 0 || idx == words.lastIndex)) {
                    listState.animateScrollToItem(messages.lastIndex)
                }
                delay(stepDelayMs)
            }
            streamedTexts[botId] = cleanAns
            if (activeStreamId == botId) activeStreamId = null
            if (!speakReply || !autoSpeak || !ttsReady) orbState = VoiceOrbState.IDLE
        }
    }

    // Inline Android SpeechRecognizer for live Voice Orb screen
    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        } else null
    }
    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                orbState = VoiceOrbState.LISTENING
                voiceCaption = "Speak naturally — I'm listening…"
            }
            override fun onBeginningOfSpeech() { orbState = VoiceOrbState.LISTENING }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { orbState = VoiceOrbState.THINKING }
            override fun onError(error: Int) {
                if (orbState == VoiceOrbState.LISTENING) orbState = VoiceOrbState.IDLE
                voiceCaption = "Didn't catch that — tap the orb to try again."
            }
            override fun onResults(results: Bundle?) {
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim()
                if (!spoken.isNullOrEmpty()) {
                    voiceCaption = "“$spoken”"
                    sendQuestion(spoken, openChatAfter = false, speakReply = true)
                } else {
                    orbState = VoiceOrbState.IDLE
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) voiceCaption = "“$partial…”"
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            runCatching { speechRecognizer?.destroy() }
        }
    }

    val startListeningNow: () -> Unit = {
        runCatching { tts?.stop() }
        if (speechRecognizer != null) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            }
            orbState = VoiceOrbState.LISTENING
            voiceCaption = "I'm listening…"
            runCatching { speechRecognizer.startListening(intent) }.onFailure {
                orbState = VoiceOrbState.IDLE
                onOpenVoiceSearch()
            }
        } else {
            onOpenVoiceSearch()
        }
    }

    val audioPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startListeningNow()
        else onOpenVoiceSearch()
    }

    val toggleVoiceOrb: () -> Unit = {
        when (orbState) {
            VoiceOrbState.LISTENING -> {
                runCatching { speechRecognizer?.stopListening() }
                orbState = VoiceOrbState.IDLE
            }
            VoiceOrbState.SPEAKING -> {
                runCatching { tts?.stop() }
                orbState = VoiceOrbState.IDLE
            }
            VoiceOrbState.THINKING -> Unit
            VoiceOrbState.IDLE -> {
                val hasPerm = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPerm) startListeningNow()
                else audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    LaunchedEffect(messages.size, screenMode) {
        if (screenMode == 2 && messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color.White, Color(0xFFF1F8FD), Color(0xFFDCF0FA))
                )
            )
            .navigationBarsPadding()
            .imePadding()
    ) {
        when (screenMode) {
            // ==================== SCREEN 0: AI HOME HUB ====================
            0 -> Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                // Soft living orb glowing gently behind lower half
                CoastalVoiceOrb(
                    state = VoiceOrbState.IDLE,
                    size = 248.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = (-54).dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Row: Avatar + Scan Meal Pill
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
                                    .background(Color.White.copy(alpha = 0.85f))
                                    .border(1.dp, FitColors.border, CircleShape)
                                    .clickable(onClick = onBack),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CoastalTokens.OceanBlue, modifier = Modifier.size(20.dp))
                            }
                            UserAvatarView(
                                displayName = displayName,
                                avatarId = uiPrefs.avatarId,
                                avatarPhotoPath = uiPrefs.avatarPhotoPath,
                                size = 40.dp,
                                ringWidth = 2.dp
                            )
                        }
                        Row(
                            modifier = Modifier
                                .shadow(6.dp, RoundedCornerShape(50.dp), ambientColor = CoastalTokens.OceanBlue.copy(alpha = 0.12f))
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color.White)
                                .border(1.dp, CoastalTokens.LightBlue.copy(alpha = 0.5f), RoundedCornerShape(50.dp))
                                .clickable { screenMode = 3 }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FancyLensFrameIcon(size = 18.dp)
                            Text("Scan Meal", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CoastalTokens.OceanBlue)
                        }
                    }

                    // Greeting Headline with real 3D Waving Hand
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Hey, $displayName",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = FitColors.textSecondary
                            )
                            FancyWaveHandIcon(size = 22.dp)
                        }
                        Text(
                            text = "How can I help you\ntoday?",
                            fontFamily = FitFonts.body,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 27.sp,
                            lineHeight = 33.sp,
                            color = CoastalTokens.OceanBlue
                        )
                    }

                    // Floating Mini-Orb Ask Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .shadow(10.dp, RoundedCornerShape(50.dp), ambientColor = CoastalTokens.SkyBlue.copy(alpha = 0.18f))
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color.White)
                            .border(1.dp, Color.White, RoundedCornerShape(50.dp))
                            .clickable { screenMode = 2 }
                            .padding(start = 8.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CoastalVoiceOrb(state = VoiceOrbState.IDLE, size = 38.dp, showRings = false)
                        Text(
                            text = "Ask me anything…",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = FitColors.textMuted,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(CoastalTokens.SkyBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Open chat", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    // 2x2 Frosted Glass Bento Cards with REAL 3D WebP Icons (zero emoji!)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AiBentoCard(
                                title = "Summarize Day",
                                subtitle = "Calories, steps &\nwater recap",
                                iconTint = CoastalTokens.SoftYellowTint,
                                onClick = { sendQuestion("Summarize my day", openChatAfter = true) },
                                modifier = Modifier.weight(1f)
                            ) { FancyCalorieFlameIcon(size = 28.dp) }
                            AiBentoCard(
                                title = "Scan a Meal",
                                subtitle = "Photo or barcode\nmacros",
                                iconTint = CoastalTokens.SoftBlueTint,
                                onClick = { screenMode = 3 },
                                modifier = Modifier.weight(1f)
                            ) { FancyCameraIcon(size = 28.dp) }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AiBentoCard(
                                title = "Skin Check",
                                subtitle = "Active ingredient\nclashes",
                                iconTint = Color(0xFFE7F5FC),
                                onClick = { sendQuestion("Check my skincare routine", openChatAfter = true) },
                                modifier = Modifier.weight(1f)
                            ) { FancyGlowStarsIcon(size = 28.dp) }
                            AiBentoCard(
                                title = "Gym Recap",
                                subtitle = "Streaks, PRs &\nvolume",
                                iconTint = CoastalTokens.SoftYellowTint,
                                onClick = { sendQuestion("Gym recap", openChatAfter = true) },
                                modifier = Modifier.weight(1f)
                            ) { FancyTrophyIcon(size = 28.dp) }
                        }
                    }
                }

                // Bottom 3-Button Glass Dock: Chat | Voice Orb | Scan
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    GlassCircleButton(onClick = { screenMode = 2 }) {
                        FancyChatBubbleIcon(size = 28.dp)
                    }
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .shadow(16.dp, CircleShape, ambientColor = CoastalTokens.SkyBlue, spotColor = CoastalTokens.SunnyYellow)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(CoastalTokens.SunnyYellow, CoastalTokens.SkyBlue)))
                            .border(3.dp, Color.White, CircleShape)
                            .clickable(role = Role.Button) {
                                screenMode = 1
                                toggleVoiceOrb()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        FancyAiSparkleIcon(active = true, size = 34.dp)
                    }
                    GlassCircleButton(onClick = { screenMode = 3 }) {
                        FancyLensFrameIcon(size = 26.dp)
                    }
                }
            }

            // ==================== SCREEN 1: LIVE ANIMATED VOICE MODE ====================
            1 -> Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        GlassSmallButton(onClick = {
                            runCatching { speechRecognizer?.stopListening(); tts?.stop() }
                            orbState = VoiceOrbState.IDLE
                            screenMode = 0
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CoastalTokens.OceanBlue, modifier = Modifier.size(18.dp))
                        }
                        Text("Voice Chat", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CoastalTokens.OceanBlue)
                        GlassSmallButton(onClick = { autoSpeak = !autoSpeak; if (!autoSpeak) runCatching { tts?.stop() } }) {
                            Icon(
                                imageVector = if (autoSpeak) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = "Toggle voice reply",
                                tint = CoastalTokens.SkyBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    MascotBuddyVoice(size = 74.dp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when (orbState) {
                            VoiceOrbState.LISTENING -> "I'm Listening…"
                            VoiceOrbState.THINKING -> "Thinking…"
                            VoiceOrbState.SPEAKING -> "Speaking…"
                            VoiceOrbState.IDLE -> "Tap to Talk"
                        },
                        fontFamily = FitFonts.body,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = CoastalTokens.OceanBlue
                    )

                    Spacer(modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier.clickable(role = Role.Button, onClick = toggleVoiceOrb),
                        contentAlignment = Alignment.Center
                    ) {
                        CoastalVoiceOrb(state = orbState, size = 248.dp)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = voiceCaption,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = CoastalTokens.OceanBlue.copy(alpha = 0.86f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                    Spacer(modifier = Modifier.weight(1.3f))
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    GlassCircleButton(onClick = {
                        runCatching { speechRecognizer?.stopListening(); tts?.stop() }
                        orbState = VoiceOrbState.IDLE
                        screenMode = 2
                    }) { FancyChatBubbleIcon(size = 28.dp) }

                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .shadow(16.dp, CircleShape, ambientColor = CoastalTokens.SkyBlue, spotColor = CoastalTokens.SunnyYellow)
                            .clip(CircleShape)
                            .background(
                                if (orbState == VoiceOrbState.LISTENING) {
                                    Brush.linearGradient(listOf(CoastalTokens.SunnyYellow, Color(0xFFFF8F00)))
                                } else {
                                    Brush.linearGradient(listOf(CoastalTokens.SunnyYellow, CoastalTokens.SkyBlue))
                                }
                            )
                            .border(3.dp, Color.White, CircleShape)
                            .clickable(role = Role.Button, onClick = toggleVoiceOrb),
                        contentAlignment = Alignment.Center
                    ) {
                        FancyVoiceMicIcon(size = 34.dp)
                    }

                    GlassCircleButton(onClick = {
                        runCatching { speechRecognizer?.stopListening(); tts?.stop() }
                        orbState = VoiceOrbState.IDLE
                        screenMode = 0
                    }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = CoastalTokens.OceanBlue, modifier = Modifier.size(22.dp))
                    }
                }
            }

            // ==================== SCREEN 2: SMART CHAT WITH DOODLE WALLPAPER ====================
            2 -> Column(modifier = Modifier.fillMaxSize()) {
                // Clean airy Smart Chat header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.94f))
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    GlassSmallButton(onClick = { screenMode = 0 }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CoastalTokens.OceanBlue, modifier = Modifier.size(18.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CoastalVoiceOrb(state = if (isThinking) VoiceOrbState.THINKING else VoiceOrbState.IDLE, size = 28.dp, showRings = false)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Smart Chat", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = CoastalTokens.OceanBlue)
                            Text("Active now", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF28995C))
                        }
                    }
                    GlassSmallButton(onClick = {
                        messages.clear()
                        val id = nextMsgId++
                        messages.add(CoachChatMessage(id, isUser = false, text = "Fresh start! How can I help today?", badge = ""))
                        messageTimes[id] = timeFmt.format(Date())
                    }) {
                        Icon(Icons.Rounded.Add, contentDescription = "New chat", tint = CoastalTokens.OceanBlue, modifier = Modifier.size(20.dp))
                    }
                }
                HorizontalDivider(color = FitColors.border.copy(alpha = 0.55f))

                // Messages over subtle Coastal Icon Doodle Wallpaper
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "wellness_notice") {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Wellness guidance only · Not medical advice",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = FitColors.textSecondary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(Color.White.copy(alpha = 0.85f))
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }

                        items(messages, key = { it.id }) { msg ->
                            val ts = messageTimes[msg.id].orEmpty()
                            val isStreaming = activeStreamId == msg.id
                            val visibleText = if (isStreaming) streamedTexts[msg.id].orEmpty() else msg.text
                            val revealAlpha = remember(msg.id) { Animatable(0f) }
                            val revealShift = remember(msg.id) { Animatable(22f) }
                            val revealScale = remember(msg.id) { Animatable(0.95f) }
                            LaunchedEffect(msg.id) {
                                launch { revealAlpha.animateTo(1f, tween(300, easing = FastOutSlowInEasing)) }
                                launch { revealShift.animateTo(0f, spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)) }
                                launch { revealScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)) }
                            }
                            val actionAlpha by animateFloatAsState(
                                targetValue = if (isStreaming) 0f else 1f,
                                animationSpec = tween(320),
                                label = "action_fade_${msg.id}"
                            )
                            val entryModifier = Modifier.graphicsLayer {
                                alpha = revealAlpha.value
                                translationY = revealShift.value
                                scaleX = revealScale.value
                                scaleY = revealScale.value
                            }
                            if (msg.isUser) {
                                Row(modifier = entryModifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    Column(
                                        modifier = Modifier
                                            .widthIn(max = 278.dp)
                                            .shadow(6.dp, RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp), ambientColor = CoastalTokens.SkyBlue.copy(alpha = 0.25f))
                                            .clip(RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp))
                                            .background(Brush.linearGradient(listOf(CoastalTokens.SkyBlue, Color(0xFF1B5FA3))))
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text(msg.text, fontSize = 13.5.sp, lineHeight = 19.sp, color = Color.White)
                                        if (ts.isNotEmpty()) {
                                            Text("$ts  ✓✓", fontSize = 9.sp, color = Color.White.copy(alpha = 0.78f))
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = entryModifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    CoastalVoiceOrb(
                                        state = if (isStreaming) VoiceOrbState.SPEAKING else VoiceOrbState.IDLE,
                                        size = 30.dp,
                                        showRings = false,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                    Column(
                                        modifier = Modifier
                                            .widthIn(max = 278.dp)
                                            .shadow(6.dp, RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp), ambientColor = CoastalTokens.OceanBlue.copy(alpha = 0.12f))
                                            .clip(RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp))
                                            .background(Color.White.copy(alpha = 0.96f))
                                            .border(1.dp, CoastalTokens.LightBlue.copy(alpha = 0.4f), RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp))
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = if (isStreaming) "$visibleText ●" else visibleText,
                                            fontSize = 13.5.sp,
                                            lineHeight = 19.5.sp,
                                            color = CoastalTokens.OceanBlue
                                        )
                                        // Action row gently fades in once streaming completes
                                        if (actionAlpha > 0.02f) {
                                            Row(
                                                modifier = Modifier.alpha(actionAlpha),
                                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Rounded.ContentCopy,
                                                    contentDescription = "Copy reply",
                                                    tint = FitColors.textMuted,
                                                    modifier = Modifier.size(16.dp).clickable {
                                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                        cm.setPrimaryClip(ClipData.newPlainText("Health Buddy AI", msg.text))
                                                        Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                                                    }
                                                )
                                                val vote = messageVotes[msg.id] ?: 0
                                                Icon(
                                                    Icons.Rounded.ThumbUp,
                                                    contentDescription = "Helpful",
                                                    tint = if (vote == 1) CoastalTokens.SkyBlue else FitColors.textMuted,
                                                    modifier = Modifier.size(16.dp).clickable { messageVotes[msg.id] = if (vote == 1) 0 else 1 }
                                                )
                                                Icon(
                                                    Icons.Rounded.ThumbDown,
                                                    contentDescription = "Not helpful",
                                                    tint = if (vote == -1) CoastalTokens.SunnyYellow else FitColors.textMuted,
                                                    modifier = Modifier.size(16.dp).clickable { messageVotes[msg.id] = if (vote == -1) 0 else -1 }
                                                )
                                                Icon(
                                                    Icons.AutoMirrored.Rounded.VolumeUp,
                                                    contentDescription = "Read aloud",
                                                    tint = CoastalTokens.SkyBlue,
                                                    modifier = Modifier.size(17.dp).clickable { speakText(msg.text) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (isThinking) {
                            item(key = "thinking") {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CoastalVoiceOrb(state = VoiceOrbState.THINKING, size = 28.dp, showRings = false)
                                    TypingDotsIndicator()
                                }
                            }
                        }
                    }
                }

                // Quick Prompt Chips
                LazyRow(
                    modifier = Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.85f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickCoachPrompts) { prompt ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(if (prompt == "Summarize my day") CoastalTokens.SoftYellowTint else Color.White)
                                .border(1.dp, FitColors.border, RoundedCornerShape(50.dp))
                                .clickable { sendQuestion(prompt) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(prompt, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = CoastalTokens.OceanBlue)
                        }
                    }
                }

                // Floating Pill Composer: + (Scan) | Ask me anything... | Animated Waveform <-> Send
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(CoastalTokens.SoftBlueTint)
                            .clickable { showMealCamera = true },
                        contentAlignment = Alignment.Center
                    ) {
                        FancyCameraIcon(size = 26.dp)
                    }
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Ask me anything…", fontSize = 13.sp, color = FitColors.textMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(50.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = Color(0xFFF3F8FC),
                            focusedContainerColor = Color(0xFFF3F8FC),
                            unfocusedBorderColor = Color(0xFFDCECF6),
                            focusedBorderColor = CoastalTokens.SkyBlue
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    if (inputText.isNotBlank()) {
                        IconButton(
                            onClick = { sendQuestion(inputText) },
                            enabled = !isThinking,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(CoastalTokens.SkyBlue)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(19.dp))
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .shadow(6.dp, CircleShape, ambientColor = CoastalTokens.SkyBlue.copy(alpha = 0.35f))
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.5.dp, CoastalTokens.LightBlue, CircleShape)
                                .clickable(role = Role.Button) {
                                    screenMode = 1
                                    toggleVoiceOrb()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            FancyWaveformIcon(size = 28.dp)
                        }
                    }
                }
            }

            // ==================== SCREEN 3: UNIFIED SCAN MEAL HUB ====================
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind { drawCoachIconWallpaper() }
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    GlassSmallButton(onClick = { screenMode = 0 }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CoastalTokens.OceanBlue, modifier = Modifier.size(18.dp))
                    }
                    Text("Scan Meal", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = CoastalTokens.OceanBlue)
                    GlassSmallButton(onClick = { screenMode = 2 }) {
                        FancyChatBubbleIcon(size = 22.dp)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(28.dp), ambientColor = CoastalTokens.OceanBlue.copy(alpha = 0.14f))
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White)
                        .border(1.dp, CoastalTokens.LightBlue.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier.size(96.dp).clip(RoundedCornerShape(28.dp)).background(CoastalTokens.SoftYellowTint),
                        contentAlignment = Alignment.Center
                    ) {
                        FancyMealBowlIcon(size = 72.dp)
                    }
                    Text(
                        text = "Snap & Track Meals",
                        fontFamily = FitFonts.display,
                        fontSize = 24.sp,
                        color = CoastalTokens.OceanBlue
                    )
                    Text(
                        text = "Take a photo of your plate for quick calorie & macro estimates, or scan a packaged barcode.",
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
            }
        }
    }

    if (showMealCamera) {
        MealCameraScannerDialog(
            repository = repository,
            onDismiss = { showMealCamera = false },
            onLogged = { summary ->
                showMealCamera = false
                screenMode = 2
                val id = nextMsgId++
                messages.add(CoachChatMessage(id, isUser = false, text = summary, badge = ""))
                messageTimes[id] = timeFmt.format(Date())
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

@Composable
private fun AiBentoCard(
    title: String,
    subtitle: String,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = CoastalTokens.OceanBlue.copy(alpha = 0.09f))
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.90f))
            .border(1.dp, Color.White, RoundedCornerShape(22.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconTint),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Text(title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = CoastalTokens.OceanBlue)
        Text(subtitle, fontSize = 11.sp, lineHeight = 15.sp, color = FitColors.textSecondary)
    }
}

@Composable
private fun GlassCircleButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .shadow(10.dp, CircleShape, ambientColor = CoastalTokens.OceanBlue.copy(alpha = 0.14f))
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.92f))
            .border(1.dp, Color.White, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun GlassSmallButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.88f))
            .border(1.dp, FitColors.border.copy(alpha = 0.6f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/** Subtle repeating diagonal Coastal icon doodle wallpaper behind chat messages. */
private fun DrawScope.drawCoachIconWallpaper() {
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
            when ((r * 3 + c * 5) % 6) {
                0 -> rotate(-18f, Offset(ox + 22f, oy + 22f)) {
                    drawRoundRect(blueStroke, Offset(ox + 6f, oy + 14f), Size(8f, 18f), CornerRadius(3f, 3f), style = Stroke(2.2f))
                    drawRoundRect(blueStroke, Offset(ox + 32f, oy + 14f), Size(8f, 18f), CornerRadius(3f, 3f), style = Stroke(2.2f))
                    drawLine(blueStroke, Offset(ox + 14f, oy + 23f), Offset(ox + 32f, oy + 23f), strokeWidth = 2.6f, cap = StrokeCap.Round)
                }
                1 -> {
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
                    drawRoundRect(skyFill, Offset(ox + 8f, oy + 15f), Size(28f, 14f), CornerRadius(7f, 7f))
                    drawRoundRect(blueStroke, Offset(ox + 8f, oy + 15f), Size(28f, 14f), CornerRadius(7f, 7f), style = Stroke(2f))
                    drawLine(blueStroke, Offset(ox + 22f, oy + 15f), Offset(ox + 22f, oy + 29f), strokeWidth = 2f)
                }
                else -> {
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
