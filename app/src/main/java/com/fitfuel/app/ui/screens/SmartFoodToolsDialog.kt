package com.fitfuel.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.FoodItem
import com.fitfuel.app.data.MealType
import com.fitfuel.app.data.ResolvedMealSuggestion
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.core.JsonAssetLoader
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SmartFoodToolsDialog(
    repository: FitFuelRepository,
    scope: CoroutineScope,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var mode by remember { mutableIntStateOf(0) } // 0 = Smart Meal, 1 = OFF Barcode, 2 = USDA FDC
    var mealType by remember { mutableStateOf(MealType.LUNCH) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    // Smart Meal state
    var mealText by remember { mutableStateOf("2 roti, 1 katori dal tadka, 1 katori bhindi") }
    var parsedSuggestions by remember { mutableStateOf<List<ResolvedMealSuggestion>>(emptyList()) }

    // OFF Barcode state
    var barcode by remember { mutableStateOf("") }
    var offResult by remember { mutableStateOf<FoodItem?>(null) }

    // USDA state
    var usdaQuery by remember { mutableStateOf("") }
    var usdaResults by remember { mutableStateOf<List<FoodItem>>(emptyList()) }

    val fileImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isBusy = true
        scope.launch {
            when (val fileRes = JsonAssetLoader.readUriText(context, uri)) {
                is ApiResult.Success -> {
                    val isCsv = fileRes.data.trimStart().firstOrNull() !in listOf('{', '[')
                    statusMsg = when (val imp = repository.importFoodsText(fileRes.data, isCsv = isCsv)) {
                        is ApiResult.Success -> "Imported ${imp.data} new food(s) into SQLite!"
                        is ApiResult.InvalidCode -> imp.message
                        is ApiResult.Offline -> imp.message
                        is ApiResult.RateLimited -> imp.message
                        is ApiResult.Error -> imp.message
                    }
                }
                is ApiResult.InvalidCode -> statusMsg = fileRes.message
                is ApiResult.Offline -> statusMsg = fileRes.message
                is ApiResult.RateLimited -> statusMsg = fileRes.message
                is ApiResult.Error -> statusMsg = fileRes.message
            }
            isBusy = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = {
            Text(
                "Smart Food Lookup",
                fontFamily = FitFonts.display,
                fontSize = 23.sp,
                color = FitColors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Meal AI", "Barcode", "USDA").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = mode == idx,
                            onClick = {
                                mode = idx
                                statusMsg = null
                            },
                            label = { Text(label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FitColors.primaryDim,
                                selectedLabelColor = FitColors.primary
                            )
                        )
                    }
                }

                when (mode) {
                    0 -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            MealType.entries.forEach { mt ->
                                FilterChip(
                                    selected = mealType == mt,
                                    onClick = { mealType = mt },
                                    label = { Text(mt.label.take(5), fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = FitColors.primaryDim,
                                        selectedLabelColor = FitColors.primary
                                    )
                                )
                            }
                        }
                        OutlinedTextField(
                            value = mealText,
                            onValueChange = { mealText = it },
                            label = { Text("Describe meal (katori / piece / g)") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                isBusy = true
                                scope.launch {
                                    val (items, note) = repository.parseAndMatchMealText(mealText)
                                    parsedSuggestions = items
                                    statusMsg = if (items.isEmpty()) "No local matches found — try simpler dish names." else "$note (${items.size} matched)"
                                    isBusy = false
                                }
                            },
                            enabled = !isBusy && mealText.isNotBlank(),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                        ) {
                            Text(if (isBusy) "Matching..." else "Parse & Match Locally", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 170.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(parsedSuggestions) { s ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(FitColors.surfaceElevated)
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(s.matchedFood.name, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = FitColors.textPrimary)
                                        Text(
                                            "${s.computedGrams.roundToInt()}g · P ${s.computedProteinG.roundToInt()}g C ${s.computedCarbsG.roundToInt()}g F ${s.computedFatG.roundToInt()}g",
                                            fontSize = 10.sp,
                                            color = FitColors.textSecondary
                                        )
                                    }
                                    Text("${s.computedCalories} kcal", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = FitColors.primary)
                                }
                            }
                        }
                    }

                    1 -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = barcode,
                                onValueChange = { barcode = it.filter(Char::isDigit) },
                                label = { Text("OFF barcode") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    isBusy = true
                                    scope.launch {
                                        when (val res = repository.lookupOffBarcode(barcode)) {
                                            is ApiResult.Success -> {
                                                offResult = res.data
                                                statusMsg = if (res.fromCache) "Loaded from offline cache." else "Found on Open Food Facts."
                                            }
                                            is ApiResult.InvalidCode -> {
                                                offResult = null
                                                statusMsg = res.message
                                            }
                                            is ApiResult.Offline -> statusMsg = res.message
                                            is ApiResult.RateLimited -> statusMsg = res.message
                                            is ApiResult.Error -> statusMsg = res.message
                                        }
                                        isBusy = false
                                    }
                                },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    when (val r = repository.loadOffFixture(valid = true)) {
                                        is ApiResult.Success -> {
                                            offResult = r.data
                                            statusMsg = "Loaded sample Indian OFF product."
                                        }
                                        else -> Unit
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(50.dp)
                            ) { Text("Sample Valid", fontSize = 10.sp) }
                            OutlinedButton(
                                onClick = {
                                    val r = repository.loadOffFixture(valid = false)
                                    offResult = null
                                    if (r is ApiResult.InvalidCode) statusMsg = r.message
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(50.dp)
                            ) { Text("Test status:0", fontSize = 10.sp, color = FitColors.danger) }
                        }
                        offResult?.let { item ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(FitColors.surfaceElevated)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = FitColors.textPrimary)
                                Text(
                                    "${item.calories} kcal / 100g · P ${item.proteinG.roundToInt()}g C ${item.carbsG.roundToInt()}g F ${item.fatG.roundToInt()}g",
                                    fontSize = 11.sp,
                                    color = FitColors.textSecondary
                                )
                                Text(
                                    "Nutri-Score: ${item.nutriscore.ifBlank { "N/A" }} · NOVA: ${if (item.novaGroup > 0) item.novaGroup else "N/A"}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = FitColors.primary
                                )
                                if (item.allergens.isNotBlank()) {
                                    Text("Allergens: ${item.allergens}", fontSize = 10.sp, color = FitColors.carbs)
                                }
                                if (item.additives.isNotBlank()) {
                                    Text("Additives: ${item.additives}", fontSize = 10.sp, color = FitColors.textSecondary)
                                }
                                Button(
                                    onClick = {
                                        repository.saveImportedFood(item)
                                        repository.logFood(item, mealType, 100f)
                                        statusMsg = "Saved & logged 100g of ${item.name}!"
                                    },
                                    shape = RoundedCornerShape(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                                ) { Text("Save & Log 100g", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }

                    else -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = usdaQuery,
                                onValueChange = { usdaQuery = it },
                                label = { Text("USDA FDC search") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    isBusy = true
                                    scope.launch {
                                        when (val res = repository.searchUsdaFoods(usdaQuery)) {
                                            is ApiResult.Success -> {
                                                usdaResults = res.data
                                                statusMsg = "Found ${res.data.size} USDA FDC items."
                                            }
                                            is ApiResult.InvalidCode -> statusMsg = res.message
                                            is ApiResult.Offline -> statusMsg = res.message
                                            is ApiResult.RateLimited -> statusMsg = res.message
                                            is ApiResult.Error -> statusMsg = res.message
                                        }
                                        isBusy = false
                                    }
                                },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    when (val r = repository.loadUsdaFixture()) {
                                        is ApiResult.Success -> {
                                            usdaResults = r.data
                                            statusMsg = "Loaded ${r.data.size} sample USDA FDC foods."
                                        }
                                        else -> Unit
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(50.dp)
                            ) { Text("Load Sample", fontSize = 10.sp) }
                            OutlinedButton(
                                onClick = { fileImportLauncher.launch(arrayOf("application/json", "text/csv", "text/*")) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(50.dp)
                            ) { Text("Import JSON/CSV", fontSize = 10.sp) }
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 170.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(usdaResults) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(FitColors.surfaceElevated)
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = FitColors.textPrimary, maxLines = 2)
                                        Text("${item.calories} kcal · P ${item.proteinG.roundToInt()}g C ${item.carbsG.roundToInt()}g F ${item.fatG.roundToInt()}g", fontSize = 10.sp, color = FitColors.textSecondary)
                                    }
                                    TextButton(
                                        onClick = {
                                            repository.saveImportedFood(item)
                                            statusMsg = "Saved ${item.name} to local DB."
                                        }
                                    ) { Text("Save", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FitColors.primary) }
                                }
                            }
                        }
                    }
                }

                statusMsg?.let { msg ->
                    Text(
                        msg,
                        fontSize = 11.sp,
                        color = if (msg.contains("invalid", true) || msg.contains("status") || msg.contains("No ")) FitColors.danger else FitColors.primary
                    )
                }
            }
        },
        confirmButton = {
            if (mode == 0 && parsedSuggestions.isNotEmpty()) {
                Button(
                    onClick = {
                        parsedSuggestions.forEach { s ->
                            repository.logFood(s.matchedFood, mealType, s.computedGrams)
                        }
                        onDismiss()
                    },
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                ) { Text("Log All (${parsedSuggestions.sumOf { it.computedCalories }} kcal)") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = FitColors.textSecondary) }
        }
    )
}
