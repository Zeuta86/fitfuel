package com.fitfuel.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.R
import com.fitfuel.app.ui.theme.CoastalTokens
import com.fitfuel.app.ui.theme.FitColors

/**
 * Health Buddy's 30-icon real 3D glossy / soft-clay WebP sprite family (256x256 RGBA).
 * Every icon renders with crisp anti-aliased depth, smooth spring bounce, and zero emoji slop.
 */

@Composable
private fun Sprite3D(
    resId: Int,
    contentDescription: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    active: Boolean = true,
    inactiveAlpha: Float = 0.62f,
    animateScale: Boolean = false
) {
    val scale by animateFloatAsState(
        targetValue = if (!animateScale) 1f else if (active) 1.09f else 0.94f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "sprite_scale"
    )
    Image(
        painter = painterResource(resId),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .scale(scale)
            .alpha(if (active) 1f else inactiveAlpha)
    )
}

@Composable
fun FancyHomeIcon(active: Boolean, modifier: Modifier = Modifier, size: Dp = 28.dp) =
    Sprite3D(R.drawable.ic_3d_home, "Home", size, modifier, active = active, animateScale = true)

@Composable
fun FancyTrainDumbbellIcon(active: Boolean, modifier: Modifier = Modifier, size: Dp = 28.dp) =
    Sprite3D(R.drawable.ic_3d_dumbbell, "Train", size, modifier, active = active, animateScale = true)

@Composable
fun FancyAiSparkleIcon(active: Boolean, modifier: Modifier = Modifier, size: Dp = 28.dp) =
    Sprite3D(R.drawable.ic_3d_ai_sparkle, "AI Coach", size, modifier, active = active, animateScale = true)

@Composable
fun FancyCameraIcon(modifier: Modifier = Modifier, size: Dp = 28.dp) =
    Sprite3D(R.drawable.ic_3d_camera, "Camera", size, modifier)

@Composable
fun FancyChatBubbleIcon(modifier: Modifier = Modifier, size: Dp = 28.dp) =
    Sprite3D(R.drawable.ic_3d_chat_bubble, "Chat", size, modifier)

@Composable
fun FancyCameraOrbIcon(modifier: Modifier = Modifier, size: Dp = 52.dp) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(10.dp, CircleShape, ambientColor = CoastalTokens.SunnyYellow, spotColor = CoastalTokens.SunnyYellow.copy(alpha = 0.65f))
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color(0xFFFFE07D), CoastalTokens.SunnyYellow)))
            .border(2.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Sprite3D(R.drawable.ic_3d_camera, "Scan", size * 0.72f)
    }
}

@Composable
fun FancyProfileAvatarIcon(
    initial: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    if (active) Brush.linearGradient(listOf(CoastalTokens.SunnyYellow, CoastalTokens.SkyBlue))
                    else Brush.linearGradient(listOf(CoastalTokens.LightBlue, Color(0xFFB5D8EE)))
                )
                .padding(2.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(CoastalTokens.SkyBlue, CoastalTokens.OceanBlue))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial.ifBlank { "H" }.take(1).uppercase(),
                color = Color.White,
                fontSize = (size.value * 0.44f).sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        if (active) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(CoastalTokens.SunnyYellow)
                    .border(1.5.dp, Color.White, CircleShape)
            )
        }
    }
}

@Composable
fun FancyPlusPebbleIcon(modifier: Modifier = Modifier, size: Dp = 38.dp) =
    Sprite3D(R.drawable.ic_3d_plus_pebble, "Quick log", size, modifier)

@Composable
fun FancySettingsGearIcon(modifier: Modifier = Modifier, size: Dp = 34.dp) =
    Sprite3D(R.drawable.ic_3d_settings_gear, "Settings", size, modifier)

@Composable
fun FancyHeartStreakIcon(modifier: Modifier = Modifier, size: Dp = 38.dp) =
    Sprite3D(R.drawable.ic_3d_heart_streak, "Goals & Streak", size, modifier)

@Composable
fun FancyCalorieFlameIcon(modifier: Modifier = Modifier, size: Dp = 32.dp) =
    Sprite3D(R.drawable.ic_3d_flame, "Calories", size, modifier)

@Composable
fun FancyWaterDropIcon(modifier: Modifier = Modifier, size: Dp = 32.dp, active: Boolean = true) =
    Sprite3D(R.drawable.ic_3d_wellness_drop, "Wellness", size, modifier, active = active, animateScale = true)

@Composable
fun FancyRunningSneakerIcon(modifier: Modifier = Modifier, size: Dp = 32.dp) =
    Sprite3D(R.drawable.ic_3d_sneaker, "Steps", size, modifier)

@Composable
fun FancyKettlebellIcon(modifier: Modifier = Modifier, size: Dp = 32.dp) =
    Sprite3D(R.drawable.ic_3d_kettlebell, "Gym", size, modifier)

@Composable
fun FancySerumDropperIcon(modifier: Modifier = Modifier, size: Dp = 32.dp) =
    Sprite3D(R.drawable.ic_3d_serum, "Skincare", size, modifier)

@Composable
fun FancyCapsulesIcon(modifier: Modifier = Modifier, size: Dp = 32.dp) =
    Sprite3D(R.drawable.ic_3d_capsules, "Supplements", size, modifier)

@Composable
fun FancyMealBowlIcon(modifier: Modifier = Modifier, size: Dp = 46.dp) =
    Sprite3D(R.drawable.ic_3d_meal_bowl, "Indian meal bowl", size, modifier)

@Composable
fun FancySunToastSticker(modifier: Modifier = Modifier, size: Dp = 76.dp) =
    Sprite3D(R.drawable.ic_3d_sun_toast, "Sunny morning meal", size, modifier)

@Composable
fun FancyCoachBotIcon(modifier: Modifier = Modifier, size: Dp = 56.dp) =
    Sprite3D(R.drawable.ic_3d_coach_bot, "Health Buddy AI bot", size, modifier)

@Composable
fun FancyCreamJarIcon(modifier: Modifier = Modifier, size: Dp = 46.dp) =
    Sprite3D(R.drawable.ic_3d_cream_jar, "Skincare jar", size, modifier)

@Composable
fun FancyTrendsBarsIcon(modifier: Modifier = Modifier, size: Dp = 46.dp) =
    Sprite3D(R.drawable.ic_3d_trends_rocket, "Weekly trends", size, modifier)

@Composable
fun FancySearchSparkleIcon(modifier: Modifier = Modifier, size: Dp = 26.dp) =
    Sprite3D(R.drawable.ic_3d_search_sparkle, "AI search", size, modifier)

@Composable
fun FancyGlowStarsIcon(modifier: Modifier = Modifier, size: Dp = 32.dp) =
    Sprite3D(R.drawable.ic_3d_glow_stars, "Glow stars", size, modifier)

@Composable
fun FancyTrophyIcon(modifier: Modifier = Modifier, size: Dp = 32.dp) =
    Sprite3D(R.drawable.ic_3d_trophy, "Trophy", size, modifier)

@Composable
fun FancyWaveformIcon(modifier: Modifier = Modifier, size: Dp = 28.dp) =
    Sprite3D(R.drawable.ic_3d_waveform, "Voice chat", size, modifier)

@Composable
fun FancyWaveHandIcon(modifier: Modifier = Modifier, size: Dp = 24.dp) =
    Sprite3D(R.drawable.ic_3d_wave_hand, "Hello", size, modifier)

@Composable
fun FancyVoiceMicIcon(modifier: Modifier = Modifier, size: Dp = 26.dp) =
    Sprite3D(R.drawable.ic_3d_search_mic, "Voice search", size, modifier)

@Composable
fun FancyLensFrameIcon(modifier: Modifier = Modifier, size: Dp = 26.dp) =
    Sprite3D(R.drawable.ic_3d_search_lens, "Camera lens scanner", size, modifier)

@Composable
fun MascotBuddyWelcome(modifier: Modifier = Modifier, size: Dp = 112.dp) =
    Sprite3D(R.drawable.mascot_buddy_welcome, "Buddy waving hello", size, modifier)

@Composable
fun MascotBuddyVoice(modifier: Modifier = Modifier, size: Dp = 64.dp) =
    Sprite3D(R.drawable.mascot_buddy_voice, "Buddy listening", size, modifier)

@Composable
fun MascotBuddyWorkout(modifier: Modifier = Modifier, size: Dp = 64.dp) =
    Sprite3D(R.drawable.mascot_buddy_workout, "Buddy lifting dumbbells", size, modifier)

@Composable
fun MascotBuddyMeal(modifier: Modifier = Modifier, size: Dp = 54.dp) =
    Sprite3D(R.drawable.mascot_buddy_meal, "Buddy holding meal bowl", size, modifier)

@Composable
fun HealthBuddyRibbonLogo(modifier: Modifier = Modifier, size: Dp = 44.dp) =
    Sprite3D(R.drawable.logo_hb_ribbon, "Health Buddy logo", size, modifier)

@Composable
fun FancyEnamelBadge(
    resId: Int,
    contentDescription: String,
    unlocked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    val greyFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    Image(
        painter = painterResource(resId),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        colorFilter = if (unlocked) null else greyFilter,
        modifier = modifier
            .size(size)
            .alpha(if (unlocked) 1f else 0.34f)
    )
}

/**
 * Google-style floating smart search pill powered by real 3D glossy WebP icons:
 * - Clean placeholder text on the left
 * - 3 bespoke 3D action icons on the right: AI Sparkle Magnifier, Voice Mic, Camera Lens
 */
@Composable
fun FancyGoogleSmartSearchPill(
    placeholder: String = "Search Health Buddy…",
    onSearchClick: () -> Unit,
    onAiClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onLensClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(50.dp),
                ambientColor = CoastalTokens.OceanBlue.copy(alpha = 0.14f),
                spotColor = CoastalTokens.SkyBlue.copy(alpha = 0.18f)
            )
            .clip(RoundedCornerShape(50.dp))
            .background(Color.White)
            .border(1.dp, CoastalTokens.LightBlue.copy(alpha = 0.45f), RoundedCornerShape(50.dp))
            .clickable(role = Role.Button, onClick = onSearchClick)
            .padding(start = 18.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = placeholder,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = FitColors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onAiClick)
                    .semantics { contentDescription = "AI Sparkle search" },
                contentAlignment = Alignment.Center
            ) {
                FancySearchSparkleIcon(size = 25.dp)
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onVoiceClick)
                    .semantics { contentDescription = "Voice search" },
                contentAlignment = Alignment.Center
            ) {
                FancyVoiceMicIcon(size = 26.dp)
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onLensClick)
                    .semantics { contentDescription = "Scan meal or barcode" },
                contentAlignment = Alignment.Center
            ) {
                FancyLensFrameIcon(size = 25.dp)
            }
        }
    }
}
