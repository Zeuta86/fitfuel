package com.fitfuel.app.ui.components

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.ui.theme.CoastalTokens
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import kotlinx.coroutines.launch
import java.io.File

data class PreloadedAvatarOption(
    val id: String,
    val label: String
)

val PreloadedAvatars = listOf(
    PreloadedAvatarOption("wave_bot", "Wave"),
    PreloadedAvatarOption("sun_buddy", "Sunny"),
    PreloadedAvatarOption("sky_panda", "Panda"),
    PreloadedAvatarOption("matcha_cat", "Kitty"),
    PreloadedAvatarOption("gym_champ", "Lifter"),
    PreloadedAvatarOption("glow_star", "Star"),
    PreloadedAvatarOption("bolt_runner", "Spark"),
    PreloadedAvatarOption("initial", "Initial")
)

/**
 * Renders the user's chosen profile picture everywhere (Profile Hub, Bottom Nav, Edit Sheet):
 * - Uploaded gallery photo (persisted locally in filesDir/profile_avatar.jpg)
 * - Or any of 8 charming preloaded Coastal illustrated avatars
 * - Or a bold monogram initial using the first letter of their chosen name
 */
@Composable
fun UserAvatarView(
    displayName: String,
    avatarId: String,
    avatarPhotoPath: String,
    size: Dp,
    modifier: Modifier = Modifier,
    ringColors: List<Color> = listOf(CoastalTokens.SunnyYellow, CoastalTokens.LightBlue, CoastalTokens.SkyBlue),
    ringWidth: Dp = 2.5.dp
) {
    val photoBitmap = remember(avatarPhotoPath, avatarId) {
        if (avatarId == "photo" && avatarPhotoPath.isNotBlank()) {
            val f = File(avatarPhotoPath)
            if (f.exists()) runCatching { BitmapFactory.decodeFile(f.absolutePath) }.getOrNull() else null
        } else null
    }
    val initial = displayName.ifBlank { "H" }.take(1).uppercase()

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(ringColors))
            .padding(ringWidth)
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        if (photoBitmap != null) {
            Image(
                bitmap = photoBitmap.asImageBitmap(),
                contentDescription = "Profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape)
            )
        } else {
            PreloadedAvatarGraphic(
                avatarId = avatarId,
                initial = initial,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun PreloadedAvatarGraphic(
    avatarId: String,
    initial: String,
    modifier: Modifier = Modifier
) {
    when (avatarId) {
        "initial", "photo" -> {
            Box(
                modifier = modifier.background(
                    Brush.verticalGradient(listOf(CoastalTokens.SkyBlue, CoastalTokens.OceanBlue))
                ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
        }
        "wave_bot" -> Canvas(modifier = modifier.background(Brush.verticalGradient(listOf(Color(0xFFD6F1FF), Color(0xFF8ECAE6))))) {
            val w = size.width; val h = size.height
            val drop = Path().apply {
                moveTo(w * 0.50f, h * 0.14f)
                cubicTo(w * 0.78f, h * 0.42f, w * 0.84f, h * 0.62f, w * 0.76f, h * 0.78f)
                cubicTo(w * 0.68f, h * 0.90f, w * 0.32f, h * 0.90f, w * 0.24f, h * 0.78f)
                cubicTo(w * 0.16f, h * 0.62f, w * 0.22f, h * 0.42f, w * 0.50f, h * 0.14f)
                close()
            }
            drawPath(drop, Brush.radialGradient(listOf(Color.White, CoastalTokens.SkyBlue), center = Offset(w * 0.38f, h * 0.36f)))
            drawRoundRect(CoastalTokens.OceanBlue, Offset(w * 0.28f, h * 0.52f), Size(w * 0.44f, h * 0.22f), CornerRadius(w * 0.11f, w * 0.11f))
            drawCircle(CoastalTokens.LightBlue, w * 0.048f, Offset(w * 0.41f, h * 0.62f))
            drawCircle(CoastalTokens.LightBlue, w * 0.048f, Offset(w * 0.59f, h * 0.62f))
            drawArc(CoastalTokens.SunnyYellow, 15f, 150f, false, Offset(w * 0.44f, h * 0.64f), Size(w * 0.12f, h * 0.06f), style = Stroke(w * 0.028f, cap = StrokeCap.Round))
        }
        "sun_buddy" -> Canvas(modifier = modifier.background(Brush.verticalGradient(listOf(Color(0xFFFFF3C4), Color(0xFFFFD86B))))) {
            val w = size.width; val h = size.height
            for (i in 0 until 8) {
                rotate(i * 45f, Offset(w * 0.5f, h * 0.5f)) {
                    drawRoundRect(Color(0xFFFFC125), Offset(w * 0.46f, h * 0.10f), Size(w * 0.08f, h * 0.14f), CornerRadius(w * 0.04f, w * 0.04f))
                }
            }
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFEE96), CoastalTokens.SunnyYellow), center = Offset(w * 0.4f, h * 0.38f)), w * 0.27f, Offset(w * 0.5f, h * 0.5f))
            drawCircle(CoastalTokens.OceanBlue, w * 0.042f, Offset(w * 0.41f, h * 0.46f))
            drawCircle(CoastalTokens.OceanBlue, w * 0.042f, Offset(w * 0.59f, h * 0.46f))
            drawCircle(Color(0xFFFF8F6B).copy(alpha = 0.55f), w * 0.045f, Offset(w * 0.34f, h * 0.56f))
            drawCircle(Color(0xFFFF8F6B).copy(alpha = 0.55f), w * 0.045f, Offset(w * 0.66f, h * 0.56f))
            drawArc(CoastalTokens.OceanBlue, 15f, 150f, false, Offset(w * 0.41f, h * 0.52f), Size(w * 0.18f, h * 0.12f), style = Stroke(w * 0.036f, cap = StrokeCap.Round))
        }
        "sky_panda" -> Canvas(modifier = modifier.background(Brush.verticalGradient(listOf(Color(0xFFDDF1FC), Color(0xFF8ECAE6))))) {
            val w = size.width; val h = size.height
            drawCircle(CoastalTokens.OceanBlue, w * 0.14f, Offset(w * 0.26f, h * 0.26f))
            drawCircle(CoastalTokens.OceanBlue, w * 0.14f, Offset(w * 0.74f, h * 0.26f))
            drawCircle(Color.White, w * 0.34f, Offset(w * 0.50f, h * 0.54f))
            drawOval(CoastalTokens.OceanBlue, Offset(w * 0.28f, h * 0.42f), Size(w * 0.16f, h * 0.18f))
            drawOval(CoastalTokens.OceanBlue, Offset(w * 0.56f, h * 0.42f), Size(w * 0.16f, h * 0.18f))
            drawCircle(Color.White, w * 0.032f, Offset(w * 0.37f, h * 0.49f))
            drawCircle(Color.White, w * 0.032f, Offset(w * 0.63f, h * 0.49f))
            drawOval(CoastalTokens.OceanBlue, Offset(w * 0.45f, h * 0.58f), Size(w * 0.10f, h * 0.07f))
            drawArc(CoastalTokens.OceanBlue, 15f, 150f, false, Offset(w * 0.43f, h * 0.64f), Size(w * 0.14f, h * 0.08f), style = Stroke(w * 0.028f, cap = StrokeCap.Round))
        }
        "matcha_cat" -> Canvas(modifier = modifier.background(Brush.verticalGradient(listOf(Color(0xFFFFF4D2), Color(0xFFFFDC97))))) {
            val w = size.width; val h = size.height
            val lEar = Path().apply { moveTo(w * 0.22f, h * 0.46f); lineTo(w * 0.26f, h * 0.18f); lineTo(w * 0.46f, h * 0.34f); close() }
            val rEar = Path().apply { moveTo(w * 0.78f, h * 0.46f); lineTo(w * 0.74f, h * 0.18f); lineTo(w * 0.54f, h * 0.34f); close() }
            drawPath(lEar, Color(0xFF4F8CC9)); drawPath(rEar, Color(0xFF4F8CC9))
            drawCircle(Color.White, w * 0.33f, Offset(w * 0.50f, h * 0.56f))
            drawCircle(CoastalTokens.OceanBlue, w * 0.042f, Offset(w * 0.39f, h * 0.52f))
            drawCircle(CoastalTokens.OceanBlue, w * 0.042f, Offset(w * 0.61f, h * 0.52f))
            drawCircle(CoastalTokens.SunnyYellow, w * 0.045f, Offset(w * 0.50f, h * 0.60f))
            drawLine(CoastalTokens.LightBlue, Offset(w * 0.18f, h * 0.56f), Offset(w * 0.31f, h * 0.59f), w * 0.028f, StrokeCap.Round)
            drawLine(CoastalTokens.LightBlue, Offset(w * 0.69f, h * 0.59f), Offset(w * 0.82f, h * 0.56f), w * 0.028f, StrokeCap.Round)
        }
        "gym_champ" -> Canvas(modifier = modifier.background(Brush.verticalGradient(listOf(Color(0xFF2571BC), Color(0xFF003060))))) {
            val w = size.width; val h = size.height
            rotate(-24f) {
                drawRoundRect(CoastalTokens.SunnyYellow, Offset(w * 0.24f, h * 0.44f), Size(w * 0.52f, h * 0.12f), CornerRadius(w * 0.06f, w * 0.06f))
                drawRoundRect(Color.White, Offset(w * 0.12f, h * 0.28f), Size(w * 0.13f, h * 0.44f), CornerRadius(w * 0.05f, w * 0.05f))
                drawRoundRect(CoastalTokens.LightBlue, Offset(w * 0.23f, h * 0.22f), Size(w * 0.11f, h * 0.56f), CornerRadius(w * 0.05f, w * 0.05f))
                drawRoundRect(CoastalTokens.LightBlue, Offset(w * 0.66f, h * 0.22f), Size(w * 0.11f, h * 0.56f), CornerRadius(w * 0.05f, w * 0.05f))
                drawRoundRect(Color.White, Offset(w * 0.75f, h * 0.28f), Size(w * 0.13f, h * 0.44f), CornerRadius(w * 0.05f, w * 0.05f))
            }
        }
        "glow_star" -> Canvas(modifier = modifier.background(Brush.verticalGradient(listOf(Color(0xFF1F63AC), Color(0xFF8ECAE6))))) {
            val w = size.width; val h = size.height
            fun sparkle(cx: Float, cy: Float, r: Float): Path = Path().apply {
                val i = r * 0.32f
                moveTo(cx, cy - r)
                quadraticTo(cx + i * 0.5f, cy - i * 0.5f, cx + r, cy)
                quadraticTo(cx + i * 0.5f, cy + i * 0.5f, cx, cy + r)
                quadraticTo(cx - i * 0.5f, cy + i * 0.5f, cx - r, cy)
                quadraticTo(cx - i * 0.5f, cy - i * 0.5f, cx, cy - r)
                close()
            }
            drawPath(sparkle(w * 0.46f, h * 0.52f, w * 0.34f), Brush.verticalGradient(listOf(Color(0xFFFFE57F), CoastalTokens.SunnyYellow)))
            drawPath(sparkle(w * 0.74f, h * 0.28f, w * 0.16f), Color.White)
            drawCircle(CoastalTokens.OceanBlue, w * 0.032f, Offset(w * 0.40f, h * 0.50f))
            drawCircle(CoastalTokens.OceanBlue, w * 0.032f, Offset(w * 0.52f, h * 0.50f))
        }
        else -> Canvas(modifier = modifier.background(Brush.verticalGradient(listOf(Color(0xFFFFE382), Color(0xFFFFB703))))) {
            val w = size.width; val h = size.height
            val bolt = Path().apply {
                moveTo(w * 0.56f, h * 0.14f)
                lineTo(w * 0.26f, h * 0.56f)
                lineTo(w * 0.48f, h * 0.56f)
                lineTo(w * 0.42f, h * 0.86f)
                lineTo(w * 0.74f, h * 0.44f)
                lineTo(w * 0.52f, h * 0.44f)
                close()
            }
            drawPath(bolt, Brush.verticalGradient(listOf(CoastalTokens.SkyBlue, CoastalTokens.OceanBlue)))
        }
    }
}

/**
 * Swipe-to-dismiss Profile Editor Bottom Sheet:
 * - Pick your own Display Name
 * - Upload a custom photo from Gallery OR pick from 8 preloaded Coastal Avatars
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileSheet(
    repository: FitFuelRepository,
    currentName: String,
    currentAvatarId: String,
    currentPhotoPath: String,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var nameText by remember { mutableStateOf(currentName) }
    var selectedAvatarId by remember { mutableStateOf(currentAvatarId) }
    var photoPath by remember { mutableStateOf(currentPhotoPath) }
    var busyPhoto by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            busyPhoto = true
            errorMsg = null
            scope.launch {
                val ok = repository.saveAvatarPhotoFromUri(uri)
                if (ok) {
                    photoPath = repository.uiPrefs.value.avatarPhotoPath
                    selectedAvatarId = "photo"
                } else {
                    errorMsg = "Could not load that photo — try another image."
                }
                busyPhoto = false
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = FitColors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Edit Profile",
                fontFamily = FitFonts.display,
                fontSize = 24.sp,
                color = FitColors.textPrimary
            )

            // Live Avatar Preview
            UserAvatarView(
                displayName = nameText.ifBlank { currentName },
                avatarId = selectedAvatarId,
                avatarPhotoPath = photoPath,
                size = 92.dp,
                ringWidth = 4.dp,
                modifier = Modifier.shadow(10.dp, CircleShape, ambientColor = CoastalTokens.SunnyYellow.copy(alpha = 0.4f))
            )

            // Photo Upload / Clear buttons
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    enabled = !busyPhoto,
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp), tint = CoastalTokens.SkyBlue)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (busyPhoto) "Loading…" else "Upload Photo", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CoastalTokens.OceanBlue)
                }
                if (photoPath.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            repository.saveUiPrefs(avatarId = "wave_bot", clearAvatarPhoto = true)
                            photoPath = ""
                            selectedAvatarId = "wave_bot"
                        },
                        shape = RoundedCornerShape(50.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp), tint = FitColors.danger)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Remove", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FitColors.danger)
                    }
                }
            }

            errorMsg?.let { msg ->
                Text(msg, fontSize = 11.sp, color = FitColors.danger, fontWeight = FontWeight.SemiBold)
            }

            // Display Name field
            OutlinedTextField(
                value = nameText,
                onValueChange = { nameText = it.take(24) },
                label = { Text("Your name") },
                placeholder = { Text("e.g., Arjun") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Preloaded Avatar Picker Grid (4 x 2)
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Or pick a preloaded avatar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = FitColors.textSecondary
                )
                PreloadedAvatars.chunked(4).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        row.forEach { option ->
                            val isSelected = selectedAvatarId == option.id
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) CoastalTokens.SoftBlueTint else Color.Transparent)
                                    .clickable(role = Role.Button) { selectedAvatarId = option.id }
                                    .padding(vertical = 8.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    UserAvatarView(
                                        displayName = nameText.ifBlank { currentName },
                                        avatarId = option.id,
                                        avatarPhotoPath = "",
                                        size = 50.dp,
                                        ringColors = if (isSelected) listOf(CoastalTokens.SunnyYellow, CoastalTokens.SkyBlue)
                                        else listOf(FitColors.border, FitColors.border),
                                        ringWidth = if (isSelected) 3.dp else 1.5.dp
                                    )
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(CoastalTokens.SkyBlue)
                                                .border(1.5.dp, Color.White, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                        }
                                    }
                                }
                                Text(
                                    text = option.label,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) CoastalTokens.SkyBlue else FitColors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    repository.saveUiPrefs(
                        displayName = nameText,
                        avatarId = selectedAvatarId
                    )
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CoastalTokens.SkyBlue, contentColor = Color.White)
            ) {
                Text("Save Profile", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Clean Settings Sheet opened from the Profile gear button (replaces the removed side drawer & Menu button).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    syncSubtitle: String,
    onEditProfile: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenQuickSearch: () -> Unit,
    onOpenAccountSync: () -> Unit,
    onOpenAbout: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Settings",
                fontFamily = FitFonts.display,
                fontSize = 24.sp,
                color = FitColors.textPrimary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
            SettingsSheetRow(Icons.Rounded.Edit, "Edit Name & Avatar", "Upload a photo or pick a preloaded avatar", CoastalTokens.SoftYellowTint, CoastalTokens.SunnyYellow) {
                onDismiss(); onEditProfile()
            }
            SettingsSheetRow(Icons.Rounded.Palette, "Theme & Step Goal", "Switch color palettes & daily step target", CoastalTokens.SoftBlueTint, CoastalTokens.SkyBlue) {
                onDismiss(); onOpenTheme()
            }
            SettingsSheetRow(Icons.Rounded.CloudSync, "Account & Cloud Sync", syncSubtitle, CoastalTokens.SoftBlueTint, CoastalTokens.SkyBlue) {
                onDismiss(); onOpenAccountSync()
            }
            SettingsSheetRow(Icons.Rounded.Search, "Quick Search", "Jump to foods, exercises or screens", FitColors.surfaceElevated, FitColors.textSecondary) {
                onDismiss(); onOpenQuickSearch()
            }
            SettingsSheetRow(Icons.Rounded.Info, "About & Credits", "Health Buddy v3.1.0 · Data sources", FitColors.surfaceElevated, FitColors.textSecondary) {
                onDismiss(); onOpenAbout()
            }
        }
    }
}

@Composable
private fun SettingsSheetRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(FitColors.bg.copy(alpha = 0.65f))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(tint),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = FitColors.textPrimary)
            Text(subtitle, fontSize = 11.sp, color = FitColors.textSecondary)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = FitColors.textMuted)
    }
}
