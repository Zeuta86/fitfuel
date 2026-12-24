package com.fitfuel.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts

/**
 * Clean unified Wellness tab combining Skincare, Supplements, and Hydration/Meal Bowls
 * behind one calm single-line header — zero duplicate top navigation bars!
 */
@Composable
fun WellnessTabScreen(
    repository: FitFuelRepository,
    initialSection: Int = 0, // 0=Skin, 1=Supps, 2=Bowls
    skinCtaTrigger: Int = 0,
    suppsCtaTrigger: Int = 0
) {
    var selectedSection by rememberSaveable(initialSection) { mutableIntStateOf(initialSection) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FitColors.bg)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Wellness",
                fontFamily = FitFonts.display,
                fontSize = 26.sp,
                color = FitColors.textPrimary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50.dp))
                    .background(FitColors.surfaceElevated)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Skin", "Supps", "Bowls").forEachIndexed { idx, label ->
                    val active = selectedSection == idx
                    val bg by animateColorAsState(
                        targetValue = if (active) FitColors.surface else Color.Transparent,
                        animationSpec = tween(200),
                        label = "wellness_seg_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(bg)
                            .clickable(role = Role.Tab) { selectedSection = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (active) FitColors.textPrimary else FitColors.textSecondary
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (selectedSection) {
                0 -> SkincareScreen(repository = repository, ctaTrigger = skinCtaTrigger)
                1 -> SupplementsScreen(repository = repository, ctaTrigger = suppsCtaTrigger)
                else -> WellnessHubScreen(repository = repository, showHeader = false)
            }
        }
    }
}
