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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.R
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.remote.CloudSyncStatus
import com.fitfuel.app.ui.components.FancyCapsulesIcon
import com.fitfuel.app.ui.components.FancyEnamelBadge
import com.fitfuel.app.ui.components.FancyGoogleSmartSearchPill
import com.fitfuel.app.ui.components.FancySerumDropperIcon
import com.fitfuel.app.ui.components.FancyTrainDumbbellIcon
import com.fitfuel.app.ui.components.FancyTrendsBarsIcon
import com.fitfuel.app.ui.components.FitCard
import com.fitfuel.app.ui.theme.CoastalTokens
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Instagram + Pinterest + Tutorly inspired Profile Hub:
 * - Minimal top bar with Menu (☰) drawer & Settings gear
 * - Circular avatar ringed in Sunny Yellow #FFB703 + streak & level
 * - Google-style Smart Search Pill (AI Sparkle, Voice Mic, Camera Lens)
 * - Daily Progress glossy bar with star marker
 * - Pinterest-style 2-up board cards (Skincare & Supps, Weekly Trends)
 * - Collectible 3D enamel Reward Medals (real transparent WebP sprites!)
 * - Mini monthly workout calendar lit up in Sunny Yellow & Sky Blue
 * - Upcoming Workout card + Account & Sync shortcut
 */
@Composable
fun ProfileHubScreen(
    repository: FitFuelRepository,
    onOpenMenu: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQuickSearch: () -> Unit,
    onOpenVoiceSearch: () -> Unit,
    onOpenCameraScanner: () -> Unit,
    onOpenCoach: () -> Unit,
    onOpenSkincare: () -> Unit,
    onOpenSupps: () -> Unit,
    onOpenTrends: () -> Unit,
    onOpenWorkouts: () -> Unit,
    onOpenWellnessHub: () -> Unit,
    onOpenAccountSync: () -> Unit
) {
    val uiPrefs by repository.uiPrefs.collectAsState()
    val entries by repository.mealEntries.collectAsState()
    val goals by repository.goals.collectAsState()
    val todaySteps by repository.todaySteps.collectAsState()
    val waterMl by repository.waterMlToday.collectAsState()
    val waterGoalMl by repository.waterGoalMl.collectAsState()
    val streakDays by repository.streakDays.collectAsState()
    val sessions by repository.sessions.collectAsState()
    val routines by repository.routines.collectAsState()
    val checkInDates by repository.gymCheckInDates.collectAsState()
    val syncState by repository.cloudSyncState.collectAsState()

    val displayName = uiPrefs.displayName.ifBlank {
        syncState.userEmail?.substringBefore("@")?.replaceFirstChar { it.uppercase() } ?: "Health Buddy"
    }
    val avatarInitial = displayName.take(1).uppercase()

    val today = remember { LocalDate.now() }
    val currentMonth = remember(today) { YearMonth.from(today) }
    val isoFmt = remember { DateTimeFormatter.ISO_LOCAL_DATE }
    val allGymDates = remember(sessions, checkInDates) {
        sessions.map { it.date }.toSet() + checkInDates
    }

    val proteinG = entries.sumOf { it.proteinG.toDouble() }.roundToInt()
    val dailyProgress = remember(entries, goals, todaySteps, uiPrefs.stepGoal, waterMl, waterGoalMl) {
        var score = 0f
        if (entries.isNotEmpty()) score += 0.30f
        score += 0.25f * (waterMl.toFloat() / waterGoalMl.coerceAtLeast(500)).coerceIn(0f, 1f)
        score += 0.25f * (todaySteps.toFloat() / uiPrefs.stepGoal.coerceAtLeast(1000)).coerceIn(0f, 1f)
        score += 0.20f * (proteinG.toFloat() / goals.proteinG.coerceAtLeast(30)).coerceIn(0f, 1f)
        score.coerceIn(0.05f, 1f)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = dailyProgress,
        animationSpec = tween(550),
        label = "profile_progress"
    )
    val level = (1 + (allGymDates.size + streakDays) / 4).coerceAtLeast(1)
    val nextRoutine = routines.firstOrNull()

    // Real medal unlock states driven by live user stats
    val badgeStreakUnlocked = streakDays >= 3 || allGymDates.size >= 3
    val badgeStepsUnlocked = todaySteps >= uiPrefs.stepGoal.coerceAtLeast(5000)
    val badgeProteinUnlocked = proteinG >= (goals.proteinG * 0.8f).roundToInt()
    val badgeHydrationUnlocked = waterMl >= (waterGoalMl * 0.8f).roundToInt()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(FitColors.bg)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Minimal Instagram-style Profile Top Header (Title + Menu + Settings)
        item(key = "profile_topbar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Profile",
                    fontFamily = FitFonts.display,
                    fontSize = 24.sp,
                    color = FitColors.textPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(FitColors.surfaceElevated)
                            .border(1.dp, FitColors.border, CircleShape)
                            .clickable(role = Role.Button, onClick = onOpenMenu)
                            .semantics { contentDescription = "Open menu" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Menu, contentDescription = null, tint = FitColors.textPrimary, modifier = Modifier.size(22.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(CoastalTokens.SoftYellowTint)
                            .border(1.dp, CoastalTokens.SunnyYellow.copy(alpha = 0.5f), CircleShape)
                            .clickable(role = Role.Button, onClick = onOpenSettings)
                            .semantics { contentDescription = "Theme & settings" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = CoastalTokens.SunnyYellow, modifier = Modifier.size(21.dp))
                    }
                }
            }
        }

        // Avatar + Name + Streak/Level row
        item(key = "profile_identity") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(82.dp)
                            .shadow(10.dp, CircleShape, ambientColor = CoastalTokens.SunnyYellow.copy(alpha = 0.45f))
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(CoastalTokens.SunnyYellow, CoastalTokens.LightBlue, CoastalTokens.SkyBlue)))
                            .padding(3.5.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(CoastalTokens.SkyBlue, CoastalTokens.OceanBlue))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = avatarInitial,
                            fontFamily = FitFonts.display,
                            fontSize = 34.sp,
                            color = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-2).dp, y = (-2).dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(CoastalTokens.SunnyYellow)
                            .border(2.dp, Color.White, RoundedCornerShape(50.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text("L$level", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = CoastalTokens.OceanBlue)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = displayName,
                        fontFamily = FitFonts.display,
                        fontSize = 24.sp,
                        color = FitColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$streakDays-day streak · ${allGymDates.size} gym days · Level $level",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FitColors.textSecondary
                    )
                    Row(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(
                                if (syncState.status == CloudSyncStatus.SYNCED) CoastalTokens.SoftBlueTint
                                else FitColors.surfaceElevated
                            )
                            .clickable(onClick = onOpenAccountSync)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (syncState.status == CloudSyncStatus.SYNCED) Icons.Rounded.CloudDone else Icons.Rounded.CloudQueue,
                            contentDescription = null,
                            tint = FitColors.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = when (syncState.status) {
                                CloudSyncStatus.SYNCED -> "Cloud Synced"
                                CloudSyncStatus.SYNCING -> "Syncing…"
                                CloudSyncStatus.OFFLINE_QUEUED -> "Offline · Queued"
                                else -> "Sign in to sync"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = FitColors.primary
                        )
                    }
                }
            }
        }

        // Google-style Smart Search Pill inside Profile
        item(key = "profile_search") {
            FancyGoogleSmartSearchPill(
                placeholder = "Search meals, logs, routines…",
                onSearchClick = onOpenQuickSearch,
                onAiClick = onOpenCoach,
                onVoiceClick = onOpenVoiceSearch,
                onLensClick = onOpenCameraScanner
            )
        }

        // Daily Progress Card with glossy bar + Sunny Yellow star marker
        item(key = "daily_progress") {
            FitCard(cornerRadius = 24.dp, contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Daily Progress", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = FitColors.textPrimary)
                        Text(
                            text = "${(animatedProgress * 100).roundToInt()}%",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FitColors.primary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(FitColors.surfaceElevated)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .height(14.dp)
                                .clip(RoundedCornerShape(50.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(CoastalTokens.SkyBlue, CoastalTokens.LightBlue)
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 3.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CoastalTokens.SunnyYellow)
                        )
                    }
                    Text(
                        text = "${todaySteps} steps · $waterMl / $waterGoalMl ml water · ${proteinG}g protein",
                        fontSize = 11.sp,
                        color = FitColors.textSecondary
                    )
                }
            }
        }

        // Two side-by-side Pinterest-style Board Cards
        item(key = "profile_boards") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Skincare & Supps Board
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = CoastalTokens.SkyBlue.copy(alpha = 0.14f))
                        .clip(RoundedCornerShape(24.dp))
                        .background(CoastalTokens.SoftBlueTint)
                        .border(1.dp, Color.White, RoundedCornerShape(24.dp))
                        .clickable(role = Role.Button, onClick = onOpenSkincare)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy((-6).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FancySerumDropperIcon(size = 42.dp)
                        FancyCapsulesIcon(size = 38.dp)
                    }
                    Text("Skincare", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = FitColors.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color.White)
                                .clickable(onClick = onOpenSupps)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Supps", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CoastalTokens.SkyBlue)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(CoastalTokens.SkyBlue)
                                .clickable(onClick = onOpenWellnessHub)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Bowls", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                // Weekly Trends Board
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .shadow(8.dp, RoundedCornerShape(24.dp), ambientColor = CoastalTokens.SunnyYellow.copy(alpha = 0.18f))
                        .clip(RoundedCornerShape(24.dp))
                        .background(CoastalTokens.SoftYellowTint)
                        .border(1.dp, Color.White, RoundedCornerShape(24.dp))
                        .clickable(role = Role.Button, onClick = onOpenTrends)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FancyTrendsBarsIcon(size = 44.dp)
                    Text("Weekly Trends", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = FitColors.textPrimary)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color.White)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("View charts", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CoastalTokens.OceanBlue)
                    }
                }
            }
        }

        // Collectible 3D Enamel Reward Badges (real transparent WebP artwork!)
        item(key = "rewards_badges") {
            FitCard(cornerRadius = 26.dp, contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Rewards & Badges", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FitColors.textPrimary)
                        val unlockedCount = listOf(badgeStreakUnlocked, badgeStepsUnlocked, badgeProteinUnlocked, badgeHydrationUnlocked).count { it }
                        Text("$unlockedCount / 4 unlocked", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FitColors.primary)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        RewardBadgeItem(R.drawable.ic_3d_badge_streak, "Streak", badgeStreakUnlocked)
                        RewardBadgeItem(R.drawable.ic_3d_badge_steps, "Steps", badgeStepsUnlocked)
                        RewardBadgeItem(R.drawable.ic_3d_badge_protein, "Protein", badgeProteinUnlocked)
                        RewardBadgeItem(R.drawable.ic_3d_badge_hydration, "Hydration", badgeHydrationUnlocked)
                    }
                }
            }
        }

        // Mini Coastal Workout Calendar (fixed Thursday "T"!)
        item(key = "mini_calendar") {
            val firstDay = currentMonth.atDay(1)
            val daysInMonth = currentMonth.lengthOfMonth()
            val leadingBlanks = firstDay.dayOfWeek.value % 7 // Sun=0..Sat=6
            val monthTitle = currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US))

            FitCard(cornerRadius = 26.dp, contentPadding = 0.dp) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CoastalTokens.SkyBlue)
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(monthTitle, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        val monthHits = allGymDates.count {
                            it.startsWith(currentMonth.format(DateTimeFormatter.ofPattern("yyyy-MM", Locale.US)))
                        }
                        Text("$monthHits active days", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFDFF0FA))
                    }
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                                Text(
                                    text = d,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FitColors.textMuted
                                )
                            }
                        }
                        val totalCells = leadingBlanks + daysInMonth
                        val rows = (totalCells + 6) / 7
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (c in 0 until 7) {
                                    val cellIdx = r * 7 + c
                                    val dayNum = cellIdx - leadingBlanks + 1
                                    if (dayNum < 1 || dayNum > daysInMonth) {
                                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                    } else {
                                        val dateStr = currentMonth.atDay(dayNum).format(isoFmt)
                                        val isActive = allGymDates.contains(dateStr)
                                        val isToday = dayNum == today.dayOfMonth
                                        val cellBg = when {
                                            isActive && dayNum % 2 == 0 -> CoastalTokens.SunnyYellow
                                            isActive -> CoastalTokens.SkyBlue
                                            isToday -> CoastalTokens.SoftBlueTint
                                            else -> FitColors.surfaceElevated.copy(alpha = 0.45f)
                                        }
                                        val cellText = when {
                                            isActive && dayNum % 2 == 0 -> CoastalTokens.OceanBlue
                                            isActive -> Color.White
                                            isToday -> CoastalTokens.SkyBlue
                                            else -> FitColors.textPrimary
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(cellBg)
                                                .border(
                                                    width = if (isToday) 1.5.dp else 0.dp,
                                                    color = if (isToday) CoastalTokens.SkyBlue else Color.Transparent,
                                                    shape = RoundedCornerShape(10.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$dayNum",
                                                fontSize = 11.sp,
                                                fontWeight = if (isActive || isToday) FontWeight.Bold else FontWeight.Medium,
                                                color = cellText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Upcoming Workout Card
        item(key = "upcoming_workout") {
            FitCard(cornerRadius = 26.dp, contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenWorkouts),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CoastalTokens.SoftBlueTint)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${today.dayOfMonth}",
                                    fontFamily = FitFonts.display,
                                    fontSize = 24.sp,
                                    color = CoastalTokens.SkyBlue
                                )
                                Text(
                                    text = today.format(DateTimeFormatter.ofPattern("MMM", Locale.US)),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CoastalTokens.OceanBlue
                                )
                            }
                            Column {
                                Text("Upcoming Workout", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = FitColors.textMuted)
                                Text(
                                    text = nextRoutine?.name ?: "Quick Gym Check-In",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FitColors.textPrimary
                                )
                            }
                        }
                        FancyTrainDumbbellIcon(active = true, size = 38.dp)
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = FitColors.textMuted)
                    }
                    Button(
                        onClick = onOpenWorkouts,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CoastalTokens.SkyBlue, contentColor = Color.White)
                    ) {
                        Text("Start Workout", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardBadgeItem(resId: Int, label: String, unlocked: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FancyEnamelBadge(resId = resId, contentDescription = label, unlocked = unlocked, size = 60.dp)
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (unlocked) FitColors.textPrimary else FitColors.textMuted
        )
    }
}
