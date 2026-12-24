package com.fitfuel.app.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.MealType
import com.fitfuel.app.data.remote.AiCoachClient
import com.fitfuel.app.data.remote.MealPhotoItem
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * AI Camera Meal Calorie Tracker:
 * - Snap a photo with the camera or pick from Gallery (zero CAMERA permission headaches).
 * - Sends compressed JPEG to our free Cloudflare Worker (/analyze-meal → Gemini Vision).
 * - Every estimated calorie/macro item is editable before logging.
 * - Falls back seamlessly to offline meal description matched against our 130+ local food catalog.
 */
@Composable
fun MealCameraScannerDialog(
    repository: FitFuelRepository,
    onDismiss: () -> Unit,
    onLogged: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var noteHint by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }
    val detectedItems = remember { mutableStateListOf<MealPhotoItem>() }

    fun runPhotoAnalysis(bmp: Bitmap) {
        previewBitmap = bmp
        detectedItems.clear()
        isAnalyzing = true
        statusText = "Analyzing meal photo..."
        scope.launch {
            val base64 = withContext(Dispatchers.Default) { compressBitmapToBase64(bmp) }
            val result = withContext(Dispatchers.IO) { AiCoachClient.analyzeMealPhoto(base64, noteHint) }
            result.onSuccess { analysis ->
                detectedItems.clear()
                detectedItems.addAll(analysis.items)
                statusText = analysis.summary
            }.onFailure { err ->
                statusText = err.message ?: "Photo AI unavailable — describe your meal below instead!"
            }
            isAnalyzing = false
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) runPhotoAnalysis(bmp)
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                    }.getOrNull()
                }
                if (bmp != null) runPhotoAnalysis(bmp)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = FitColors.primary, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("AI Meal Photo Scan", fontFamily = FitFonts.display, fontSize = 22.sp, color = FitColors.textPrimary)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Snap your plate or pick a photo. AI estimates portions & macros — always review before logging.",
                    fontSize = 11.sp,
                    color = FitColors.textSecondary
                )

                // Meal slot selector
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    MealType.entries.forEach { mt ->
                        val active = selectedMealType == mt
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50.dp))
                                .background(if (active) FitColors.primaryDim else FitColors.surfaceElevated)
                                .clickable { selectedMealType = mt }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                mt.label.take(5),
                                fontSize = 10.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) FitColors.primary else FitColors.textSecondary
                            )
                        }
                    }
                }

                // Optional hint / offline description box
                OutlinedTextField(
                    value = noteHint,
                    onValueChange = { noteHint = it },
                    label = { Text("Optional hint or describe meal (e.g., 2 roti + dal)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Camera + Gallery Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { cameraLauncher.launch(null) },
                        enabled = !isAnalyzing,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Camera", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        enabled = !isAnalyzing,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = FitColors.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Gallery", fontSize = 12.sp, color = FitColors.textPrimary)
                    }
                }

                // Offline Instant Match Shortcut (works even without photo / proxy!)
                if (noteHint.isNotBlank()) {
                    TextButton(
                        onClick = {
                            isAnalyzing = true
                            scope.launch {
                                val (resolved, note) = repository.parseAndMatchMealText(noteHint)
                                detectedItems.clear()
                                resolved.forEach { r ->
                                    detectedItems.add(
                                        MealPhotoItem(
                                            name = r.matchedFood.name,
                                            portion = "${r.computedGrams.roundToInt()} g",
                                            grams = r.computedGrams,
                                            calories = r.computedCalories,
                                            proteinG = r.computedProteinG,
                                            carbsG = r.computedCarbsG,
                                            fatG = r.computedFatG
                                        )
                                    )
                                }
                                statusText = if (detectedItems.isEmpty()) "No local match found for \"$noteHint\"." else note
                                isAnalyzing = false
                            }
                        },
                        enabled = !isAnalyzing
                    ) {
                        Text("Match text from offline food library →", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FitColors.primary)
                    }
                }

                previewBitmap?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Captured meal",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, FitColors.border, RoundedCornerShape(16.dp))
                    )
                }

                statusText?.let {
                    Text(it, fontSize = 11.sp, color = FitColors.carbs, fontWeight = FontWeight.Medium)
                }

                if (detectedItems.isNotEmpty()) {
                    HorizontalDivider(color = FitColors.border)
                    val totalKcal = detectedItems.sumOf { it.calories }
                    Text("Estimated Items ($totalKcal kcal total)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = FitColors.textPrimary)
                    detectedItems.forEachIndexed { idx, item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(FitColors.surfaceElevated)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("${item.name} (${item.portion})", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = FitColors.textPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = item.calories.toString(),
                                    onValueChange = { v ->
                                        detectedItems[idx] = item.copy(calories = v.toIntOrNull() ?: 0)
                                    },
                                    label = { Text("kcal") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = item.proteinG.roundToInt().toString(),
                                    onValueChange = { v ->
                                        detectedItems[idx] = item.copy(proteinG = v.toFloatOrNull() ?: 0f)
                                    },
                                    label = { Text("P g") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (detectedItems.isNotEmpty()) {
                Button(
                    onClick = {
                        val total = detectedItems.sumOf { it.calories }
                        detectedItems.forEach { it ->
                            repository.logQuickEntry(
                                name = it.name,
                                mealType = selectedMealType,
                                calories = it.calories,
                                protein = it.proteinG,
                                carbs = it.carbsG,
                                fat = it.fatG
                            )
                        }
                        onLogged("Logged ${detectedItems.size} item(s) · $total kcal to ${selectedMealType.label}!")
                    },
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Log All", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = FitColors.textSecondary) }
        }
    )
}

private fun compressBitmapToBase64(bitmap: Bitmap): String {
    val maxSide = 512f
    val scale = maxSide / max(bitmap.width, bitmap.height).toFloat()
    val resized = if (scale < 1f) {
        Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).roundToInt(), (bitmap.height * scale).roundToInt(), true)
    } else {
        bitmap
    }
    val out = ByteArrayOutputStream()
    resized.compress(Bitmap.CompressFormat.JPEG, 78, out)
    return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
}
