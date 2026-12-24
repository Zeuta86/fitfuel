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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.WorkoutSession
import com.fitfuel.app.ui.components.ConfirmDeleteDialog
import com.fitfuel.app.ui.components.FitCard
import com.fitfuel.app.ui.components.GradientHeroCard
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun GymSessionsTabContent(
    repository: FitFuelRepository,
    sessions: List<WorkoutSession>,
    checkInDates: Set<String>,
    subTabHeader: @Composable () -> Unit
) {
    val today = remember { LocalDate.now() }
    val isoFmt = remember { DateTimeFormatter.ISO_LOCAL_DATE }
    val todayStr = remember(today) { today.format(isoFmt) }

    var displayedMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var pendingDeleteSession by remember { mutableStateOf<WorkoutSession?>(null) }

    val loggedSessionDates = remember(sessions) { sessions.map { it.date }.toSet() }
    val allGymDates = remember(loggedSessionDates, checkInDates) { loggedSessionDates + checkInDates }
    val isCheckedInToday = allGymDates.contains(todayStr)
    val isQuickCheckInTodayOnly = checkInDates.contains(todayStr) && !loggedSessionDates.contains(todayStr)

    val monthPrefix = remember(displayedMonth) { displayedMonth.format(DateTimeFormatter.ofPattern("yyyy-MM", Locale.US)) }
    val monthSessionsCount = remember(allGymDates, monthPrefix) { allGymDates.count { it.startsWith(monthPrefix) } }

    val currentMonthPrefix = remember(today) { YearMonth.from(today).format(DateTimeFormatter.ofPattern("yyyy-MM", Locale.US)) }
    val thisMonthCount = remember(allGymDates, currentMonthPrefix) { allGymDates.count { it.startsWith(currentMonthPrefix) } }
    val thisWeekCount = remember(allGymDates, today) {
        val cutoff = today.minusDays(6).format(isoFmt)
        allGymDates.count { it >= cutoff }
    }

    val (currentStreak, bestStreak) = remember(allGymDates, today) {
        computeGymStreaks(allGymDates, today, isoFmt)
    }

    val monthLabel = remember(displayedMonth) {
        displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US))
    }

    val quickOnlyHistory = remember(checkInDates, loggedSessionDates) {
        checkInDates.filterNot { loggedSessionDates.contains(it) }.sortedDescending().take(10)
    }

    val isCurrentMonth = displayedMonth == YearMonth.from(today)

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "subtab_header") { subTabHeader() }

        // 1-Tap Quick Gym Visit Check-in Hero Card
        item(key = "checkin_hero") {
            GradientHeroCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GYM ATTENDANCE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                color = FitColors.primary
                            )
                            Text(
                                text = if (isCheckedInToday) "Session counted today!" else "Did you hit the gym?",
                                fontFamily = FitFonts.display,
                                fontSize = 23.sp,
                                color = FitColors.textPrimary
                            )
                            Text(
                                text = when {
                                    loggedSessionDates.contains(todayStr) -> "Logged workout already counts as today's visit."
                                    isQuickCheckInTodayOnly -> "Checked in with 1 tap. Tap undo if needed."
                                    else -> "Count today's visit in 1 tap — no sets required."
                                },
                                fontSize = 12.sp,
                                color = FitColors.textSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(if (isCheckedInToday) FitColors.primary else FitColors.surfaceElevated)
                                .border(1.5.dp, if (isCheckedInToday) FitColors.primary else FitColors.border, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${allGymDates.size}",
                                fontFamily = FitFonts.display,
                                fontSize = 22.sp,
                                color = if (isCheckedInToday) FitColors.onPrimary else FitColors.textPrimary
                            )
                        }
                    }

                    if (isQuickCheckInTodayOnly) {
                        OutlinedButton(
                            onClick = { repository.toggleGymCheckIn(todayStr) },
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = FitColors.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Checked In Today (Tap to Undo)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = FitColors.primary)
                        }
                    } else if (!loggedSessionDates.contains(todayStr)) {
                        Button(
                            onClick = { repository.toggleGymCheckIn(todayStr) },
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FitColors.primary,
                                contentColor = FitColors.onPrimary
                            )
                        ) {
                            Icon(Icons.Rounded.FitnessCenter, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Check in Gym Visit", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // 2x2 Bento Stats Grid: This Month, This Week, Gym Streak, Best Streak
        item(key = "stats_row_1") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SessionStatTile(
                    title = "This Month",
                    value = "$thisMonthCount",
                    subtitle = "gym days",
                    tint = FitColors.cardTintSage,
                    accent = FitColors.primary,
                    modifier = Modifier.weight(1f)
                )
                SessionStatTile(
                    title = "Last 7 Days",
                    value = "$thisWeekCount",
                    subtitle = "sessions",
                    tint = FitColors.cardTintCool,
                    accent = FitColors.protein,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(key = "stats_row_2") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FitCard(
                    backgroundColor = FitColors.cardTintWarm,
                    borderColor = FitColors.carbs.copy(alpha = 0.25f),
                    cornerRadius = 22.dp,
                    contentPadding = 14.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Gym Streak", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = FitColors.textSecondary)
                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = FitColors.carbs, modifier = Modifier.size(16.dp))
                        }
                        Text("$currentStreak d", fontFamily = FitFonts.display, fontSize = 26.sp, color = FitColors.textPrimary)
                        Text("consecutive days", fontSize = 10.sp, color = FitColors.textSecondary)
                    }
                }
                FitCard(
                    backgroundColor = FitColors.cardTintRose,
                    borderColor = FitColors.fat.copy(alpha = 0.25f),
                    cornerRadius = 22.dp,
                    contentPadding = 14.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Best Streak", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = FitColors.textSecondary)
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = FitColors.fat, modifier = Modifier.size(16.dp))
                        }
                        Text("$bestStreak d", fontFamily = FitFonts.display, fontSize = 26.sp, color = FitColors.textPrimary)
                        Text("all-time record", fontSize = 10.sp, color = FitColors.textSecondary)
                    }
                }
            }
        }

        // Interactive Monthly Calendar Heatmap
        item(key = "calendar_heatmap") {
            FitCard(cornerRadius = 24.dp, contentPadding = 14.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { displayedMonth = displayedMonth.minusMonths(1) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous month", tint = FitColors.textPrimary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(monthLabel, fontFamily = FitFonts.display, fontSize = 19.sp, color = FitColors.textPrimary)
                            Text(
                                "$monthSessionsCount visit${if (monthSessionsCount == 1) "" else "s"} · Tap a day to toggle",
                                fontSize = 10.sp,
                                color = FitColors.textSecondary
                            )
                        }
                        IconButton(
                            onClick = { displayedMonth = displayedMonth.plusMonths(1) },
                            enabled = !isCurrentMonth,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Rounded.ChevronRight,
                                contentDescription = "Next month",
                                tint = if (isCurrentMonth) FitColors.textMuted else FitColors.textPrimary
                            )
                        }
                    }

                    // Weekday headers (Mon - Sun)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                            Text(
                                text = d,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = FitColors.textMuted
                            )
                        }
                    }

                    // Day cells grid
                    val firstDayOffset = displayedMonth.atDay(1).dayOfWeek.value - 1 // Mon=0..Sun=6
                    val daysInMonth = displayedMonth.lengthOfMonth()
                    val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7
                    val rows = totalCells / 7

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (c in 0..6) {
                                    val idx = r * 7 + c
                                    val dayNum = idx - firstDayOffset + 1
                                    if (dayNum < 1 || dayNum > daysInMonth) {
                                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                    } else {
                                        val date = displayedMonth.atDay(dayNum)
                                        val dateStr = date.format(isoFmt)
                                        val isFuture = date.isAfter(today)
                                        val isTodayCell = date == today
                                        val hasWorkout = loggedSessionDates.contains(dateStr)
                                        val hasCheckIn = checkInDates.contains(dateStr)

                                        val bgTarget = when {
                                            hasWorkout -> FitColors.primary
                                            hasCheckIn -> FitColors.primary.copy(alpha = 0.65f)
                                            isFuture -> Color.Transparent
                                            else -> FitColors.surfaceElevated
                                        }
                                        val bg by animateColorAsState(bgTarget, tween(180), label = "cal_$dateStr")
                                        val txtColor = when {
                                            hasWorkout || hasCheckIn -> FitColors.onPrimary
                                            isFuture -> FitColors.textMuted.copy(alpha = 0.45f)
                                            else -> FitColors.textPrimary
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(bg)
                                                .border(
                                                    width = if (isTodayCell) 1.5.dp else 0.dp,
                                                    color = if (isTodayCell) FitColors.textPrimary else Color.Transparent,
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable(
                                                    enabled = !isFuture && !hasWorkout,
                                                    role = Role.Button
                                                ) {
                                                    repository.toggleGymCheckIn(dateStr)
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$dayNum",
                                                fontSize = 11.sp,
                                                fontWeight = if (hasWorkout || hasCheckIn || isTodayCell) FontWeight.Bold else FontWeight.Medium,
                                                color = txtColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Legend
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalendarLegendDot(color = FitColors.primary, label = "Workout logged")
                        CalendarLegendDot(color = FitColors.primary.copy(alpha = 0.65f), label = "Quick check-in")
                        CalendarLegendDot(color = FitColors.surfaceElevated, label = "Rest day")
                    }
                }
            }
        }

        // Quick Check-in Dates List
        if (quickOnlyHistory.isNotEmpty()) {
            item(key = "quick_visits_title") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Quick Check-ins", fontFamily = FitFonts.display, fontSize = 20.sp, color = FitColors.textPrimary)
                    Text("${checkInDates.size} total", fontSize = 11.sp, color = FitColors.textMuted)
                }
            }
            items(quickOnlyHistory, key = { "checkin_$it" }) { dateStr ->
                val pretty = remember(dateStr) {
                    runCatching {
                        LocalDate.parse(dateStr, isoFmt).format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US))
                    }.getOrDefault(dateStr)
                }
                FitCard(cornerRadius = 18.dp, contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = FitColors.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Gym Visit", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = FitColors.textPrimary)
                                Text(pretty, fontSize = 11.sp, color = FitColors.textSecondary)
                            }
                        }
                        IconButton(onClick = { repository.toggleGymCheckIn(dateStr) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Remove check-in", tint = FitColors.textMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Logged Full Workout Sessions
        item(key = "logged_sessions_title") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Logged Workouts", fontFamily = FitFonts.display, fontSize = 20.sp, color = FitColors.textPrimary)
                Text("${sessions.size} total", fontSize = 11.sp, color = FitColors.textMuted)
            }
        }

        if (sessions.isEmpty()) {
            item(key = "no_logged_workouts") {
                FitCard(backgroundColor = FitColors.cardTintWarm) {
                    Text(
                        "Switch to Routines to log sets & weights, or use the 1-tap check-in above to count visits.",
                        fontSize = 12.sp,
                        color = FitColors.textSecondary
                    )
                }
            }
        } else {
            items(sessions.take(20), key = { "sess_${it.id}" }) { session ->
                SessionHistoryCard(
                    session = session,
                    onDelete = { pendingDeleteSession = session }
                )
            }
        }

        item(key = "sessions_bottom_pad") { Spacer(modifier = Modifier.height(8.dp)) }
    }

    pendingDeleteSession?.let { s ->
        ConfirmDeleteDialog(
            title = "Delete Workout Session?",
            message = "This removes \"${s.routineName}\" (${s.date}) and all of its logged sets.",
            confirmLabel = "Delete",
            onConfirm = {
                repository.deleteSession(s.id)
                pendingDeleteSession = null
            },
            onDismiss = { pendingDeleteSession = null }
        )
    }
}

@Composable
private fun SessionStatTile(
    title: String,
    value: String,
    subtitle: String,
    tint: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    FitCard(
        backgroundColor = tint,
        borderColor = accent.copy(alpha = 0.25f),
        cornerRadius = 22.dp,
        contentPadding = 14.dp,
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = FitColors.textSecondary)
            Text(value, fontFamily = FitFonts.display, fontSize = 28.sp, color = accent)
            Text(subtitle, fontSize = 10.sp, color = FitColors.textSecondary)
        }
    }
}

@Composable
private fun CalendarLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(color))
        Spacer(modifier = Modifier.width(5.dp))
        Text(label, fontSize = 10.sp, color = FitColors.textSecondary)
    }
}

private fun computeGymStreaks(
    allDates: Set<String>,
    today: LocalDate,
    isoFmt: DateTimeFormatter
): Pair<Int, Int> {
    if (allDates.isEmpty()) return 0 to 0

    // Current consecutive streak (allow starting from today or yesterday)
    var cur = 0
    var cursor = today
    if (!allDates.contains(cursor.format(isoFmt))) cursor = cursor.minusDays(1)
    while (allDates.contains(cursor.format(isoFmt))) {
        cur++
        cursor = cursor.minusDays(1)
    }

    // Best streak ever
    val sorted = allDates.mapNotNull { runCatching { LocalDate.parse(it, isoFmt) }.getOrNull() }.sorted()
    var best = 0
    var run = 0
    var prev: LocalDate? = null
    sorted.forEach { d ->
        run = if (prev != null && prev!!.plusDays(1) == d) run + 1 else 1
        if (run > best) best = run
        prev = d
    }
    return cur to best
}
