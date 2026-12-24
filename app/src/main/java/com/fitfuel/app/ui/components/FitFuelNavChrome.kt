package com.fitfuel.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.AppTab
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts

/**
 * Sticky editorial top navbar inspired by clean accessible web navigation:
 * - Left wordmark ("Health Buddy") always returns home (Today / Food)
 * - Right: one context-aware primary CTA + quiet labeled Menu toggle (>=48.dp tap targets)
 * - Beneath: 5 journey links with bold active weight + spring-animated sliding accent underline
 */
@Composable
fun FitFuelStickyNavbar(
    currentTab: AppTab,
    primaryCtaLabel: String,
    primaryCtaIcon: ImageVector,
    isDrawerOpen: Boolean,
    onLogoClick: () -> Unit,
    onSelectTab: (AppTab) -> Unit,
    onPrimaryCtaClick: () -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(FitColors.surface)
            .statusBarsPadding()
    ) {
        // Row 1: Wordmark + Primary Action CTA + Labeled Menu toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Brand Wordmark linking home
            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onLogoClick)
                    .semantics { contentDescription = "Health Buddy home" }
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(FitColors.primary)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Health Buddy",
                    fontFamily = FitFonts.display,
                    fontSize = 20.sp,
                    color = FitColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
            }

            // Right: Single Accent Primary CTA + Quiet Secondary Menu Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Single primary CTA reserved for the accent color
                Row(
                    modifier = Modifier
                        .height(38.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(FitColors.primary)
                        .clickable(role = Role.Button, onClick = onPrimaryCtaClick)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = primaryCtaIcon,
                        contentDescription = null,
                        tint = FitColors.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = primaryCtaLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = FitColors.onPrimary,
                        maxLines = 1
                    )
                }

                // Quiet labeled Menu toggle (>=48dp touch height)
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClick = onMenuClick)
                        .semantics {
                            contentDescription = if (isDrawerOpen) "Close navigation menu" else "Open navigation menu"
                        }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isDrawerOpen) Icons.Rounded.Close else Icons.Rounded.Menu,
                        contentDescription = null,
                        tint = FitColors.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Menu",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FitColors.textPrimary
                    )
                }
            }
        }

        // Row 2: 5 Journey Links with Spring-Animated Accent Underline Indicator
        val tabs = AppTab.entries
        val selectedIndex = tabs.indexOf(currentTab).coerceAtLeast(0)
        val haptic = LocalHapticFeedback.current

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            val itemWidth = maxWidth / tabs.size.toFloat()
            val indicatorOffset by animateDpAsState(
                targetValue = itemWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "nav_underline_offset"
            )

            Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                tabs.forEach { tab ->
                    val isActive = tab == currentTab
                    val labelColor by animateColorAsState(
                        targetValue = if (isActive) FitColors.primary else FitColors.textSecondary,
                        animationSpec = tween(220),
                        label = "nav_label_${tab.name}"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(role = Role.Tab) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectTab(tab)
                            }
                            .semantics {
                                selected = isActive
                                contentDescription = "${tab.label} section"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            fontSize = 12.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Sliding accent underline bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = indicatorOffset + (itemWidth * 0.2f))
                    .width(itemWidth * 0.6f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    .background(FitColors.primary)
            )
        }

        // Crisp hairline bottom border separating sticky nav from scrolling content
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(FitColors.border)
        )
    }
}

/**
 * Accessible side drawer opened from the labeled "Menu" toggle (>=48dp touch targets).
 */
@Composable
fun FitFuelDrawerContent(
    currentTab: AppTab,
    isWellnessHubOpen: Boolean,
    isAccountSyncOpen: Boolean,
    isCoachOpen: Boolean,
    syncSubtitle: String,
    waterMlToday: Int,
    waterGoalMl: Int,
    onSelectTab: (AppTab) -> Unit,
    onOpenWellnessHub: () -> Unit,
    onOpenCoach: () -> Unit,
    onOpenQuickSearch: () -> Unit,
    onOpenAccountSync: () -> Unit,
    onOpenThemePicker: () -> Unit,
    onOpenAboutCredits: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(300.dp)
            .fillMaxHeight()
            .background(FitColors.surface)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Health Buddy",
                    fontFamily = FitFonts.display,
                    fontSize = 26.sp,
                    color = FitColors.textPrimary
                )
                Text(
                    text = "Daily Wellness Companion",
                    fontSize = 11.sp,
                    color = FitColors.textSecondary
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onCloseDrawer)
                    .semantics { contentDescription = "Close menu" },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = null, tint = FitColors.textPrimary)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = FitColors.border)
        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "SECTIONS",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            color = FitColors.textMuted,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )

        AppTab.entries.forEach { tab ->
            val active = !isWellnessHubOpen && !isAccountSyncOpen && !isCoachOpen && currentTab == tab
            DrawerNavItem(
                icon = tab.icon,
                label = tab.label,
                subtitle = when (tab) {
                    AppTab.FOOD -> "Calories, macros & barcode scan"
                    AppTab.WORKOUTS -> "Routines, sets & rest timer"
                    AppTab.SKINCARE -> "AM/PM checklist & clash checks"
                    AppTab.SUPPS -> "Daily pills & quick guides"
                    AppTab.PROGRESS -> "Weight, steps & records"
                },
                active = active,
                onClick = { onSelectTab(tab) }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = FitColors.border)
        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "MORE TOOLS",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            color = FitColors.textMuted,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )

        DrawerNavItem(
            icon = Icons.Rounded.Search,
            label = "Quick Jump & Search",
            subtitle = "Find foods, exercises or screens fast",
            active = false,
            onClick = onOpenQuickSearch
        )
        DrawerNavItem(
            icon = Icons.Rounded.AutoAwesome,
            label = "Health Buddy Coach",
            subtitle = "AI + offline assistant & meal photo scan",
            active = isCoachOpen,
            onClick = onOpenCoach
        )
        DrawerNavItem(
            icon = Icons.Rounded.WaterDrop,
            label = "Hydration & Meal Bowls",
            subtitle = "$waterMlToday / $waterGoalMl ml today · Sleep & Indian meals",
            active = isWellnessHubOpen,
            onClick = onOpenWellnessHub
        )
        DrawerNavItem(
            icon = Icons.Rounded.CloudSync,
            label = "Account & Sync",
            subtitle = syncSubtitle,
            active = isAccountSyncOpen,
            onClick = onOpenAccountSync
        )
        DrawerNavItem(
            icon = Icons.Rounded.Palette,
            label = "Theme & Appearance",
            subtitle = "Switch palettes, name & step goal",
            active = false,
            onClick = onOpenThemePicker
        )
        DrawerNavItem(
            icon = Icons.Rounded.Info,
            label = "About & Data Credits",
            subtitle = "Version info & open data sources",
            active = false,
            onClick = onOpenAboutCredits
        )

        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "Health Buddy v2.0.0 · Offline + Cloud",
            fontSize = 10.sp,
            color = FitColors.textMuted,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun DrawerNavItem(
    icon: ImageVector,
    label: String,
    subtitle: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) FitColors.primaryDim else FitColors.surface)
            .border(
                width = if (active) 1.dp else 0.dp,
                color = if (active) FitColors.primary.copy(alpha = 0.25f) else FitColors.surface,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (active) FitColors.primary else FitColors.surfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) FitColors.onPrimary else FitColors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                color = if (active) FitColors.primary else FitColors.textPrimary,
                maxLines = 1
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = FitColors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
