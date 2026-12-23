package com.fitfuel.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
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
import com.fitfuel.app.ui.components.launchProductBarcodeScanner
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
    var mode by remember { mutableIntStateOf(0) } // 0 = Describe, 1 = Scan, 2 = Search
    var mealType by remember { mutableStateOf(MealType.LUNCH) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    var mealText by remember { mutableStateOf("2 roti, 1 katori dal tadka, 1 katori bhindi") }
    var parsedSuggestions by remember { mutableStateOf<List<ResolvedMealSuggestion>>(emptyList()) }

    var barcode by remember { mutableStateOf("") }
    var showManualCode by remember { mutableStateOf(false) }
    var offNameQuery by remember { mutableStateOf("") }
    var offSearchResults by remember { mutableStateOf<List<FoodItem>>(emptyList()) }
    var offResult by remember { mutableStateOf<FoodItem?>(null) }

    var usdaQuery by remember { mutableStateOf("") }
    var usdaResults by remember { mutableStateOf<List<FoodItem>>(emptyList()) }

    val lookupBarcode: (String) -> Unit = { code ->
        isBusy = true
        statusMsg = "Looking up product..."
        scope.launch {
            when (val res = repository.lookupOffBarcode(code)) {
                is ApiResult.Success -> {
                    offResult = res.data
                    statusMsg = null
                }
                is ApiResult.InvalidCode -> {
                    offResult = null
                    showManualCode = true
                    statusMsg = "Barcode not found — search by brand/name below or use Describe."
                }
                is ApiResult.Offline -> statusMsg = "You're offline — connect once to look up barcodes."
                is ApiResult.RateLimited -> statusMsg = "Busy right now — try again in a moment."
                is ApiResult.Error -> statusMsg = "Could not load product details — try again."
            }
            isBusy = false
        }
    }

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
                        is ApiResult.Success -> "Added ${imp.data} food(s) to your list."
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
                "Add Food Easily",
                fontFamily = FitFonts.display,
                fontSize = 23.sp,
                color = FitColors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Describe", "Scan", "Search").forEachIndexed { idx, label ->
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
                            label = { Text("Type what you ate") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                isBusy = true
                                scope.launch {
                                    val (items, _) = repository.parseAndMatchMealText(mealText)
                                    parsedSuggestions = items
                                    statusMsg = if (items.isEmpty()) "No matches found — try simpler dish names." else "${items.size} dish(es) matched!"
                                    isBusy = false
                                }
                            },
                            enabled = !isBusy && mealText.isNotBlank(),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                        ) {
                            Text(if (isBusy) "Finding..." else "Find Calories", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                        Button(
                            onClick = {
                                launchProductBarcodeScanner(
                                    context = context,
                                    onScanned = { scanned ->
                                        barcode = scanned
                                        lookupBarcode(scanned)
                                    },
                                    onError = { msg -> statusMsg = msg }
                                )
                            },
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isBusy) "Looking up..." else "Scan Barcode with Camera", fontWeight = FontWeight.Bold)
                        }

                        TextButton(
                            onClick = { showManualCode = !showManualCode },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                if (showManualCode) "Hide manual code input" else "Or type barcode number",
                                fontSize = 11.sp,
                                color = FitColors.textSecondary
                            )
                        }

                        if (showManualCode) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = barcode,
                                    onValueChange = { barcode = it.filter(Char::isDigit) },
                                    label = { Text("Barcode number") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { lookupBarcode(barcode) },
                                    enabled = !isBusy && barcode.isNotBlank(),
                                    shape = RoundedCornerShape(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                                ) {
                                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = offNameQuery,
                                    onValueChange = { offNameQuery = it },
                                    label = { Text("Or search packaged brand/name") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        isBusy = true
                                        scope.launch {
                                            when (val res = repository.searchOffByName(offNameQuery)) {
                                                is ApiResult.Success -> {
                                                    offSearchResults = res.data
                                                    statusMsg = "Found ${res.data.size} packaged product(s)."
                                                }
                                                is ApiResult.InvalidCode -> statusMsg = res.message
                                                is ApiResult.Offline -> statusMsg = res.message
                                                is ApiResult.RateLimited -> statusMsg = res.message
                                                is ApiResult.Error -> statusMsg = res.message
                                            }
                                            isBusy = false
                                        }
                                    },
                                    enabled = !isBusy && offNameQuery.isNotBlank(),
                                    shape = RoundedCornerShape(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primaryDim, contentColor = FitColors.primary)
                                ) {
                                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                            if (offSearchResults.isNotEmpty()) {
                                LazyColumn(
                                    modifier = Modifier.fillMaxWidth().heightIn(max = 130.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    items(offSearchResults) { f ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(FitColors.surfaceElevated)
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(f.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FitColors.textPrimary, maxLines = 1)
                                                Text("${f.calories} kcal/100g", fontSize = 10.sp, color = FitColors.textSecondary)
                                            }
                                            TextButton(onClick = {
                                                offResult = f
                                                offSearchResults = emptyList()
                                            }) { Text("Pick", fontSize = 11.sp, color = FitColors.primary, fontWeight = FontWeight.Bold) }
                                        }
                                    }
                                }
                            }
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
                                if (item.nutriscore.isNotBlank() || item.novaGroup > 0) {
                                    Text(
                                        "Nutri-Score: ${item.nutriscore.ifBlank { "—" }} · Processing: NOVA ${if (item.novaGroup > 0) item.novaGroup else "—"}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = FitColors.primary
                                    )
                                }
                                if (item.allergens.isNotBlank()) {
                                    Text("Allergens: ${item.allergens}", fontSize = 10.sp, color = FitColors.carbs)
                                }
                                Button(
                                    onClick = {
                                        repository.saveImportedFood(item)
                                        repository.logFood(item, mealType, 100f)
                                        statusMsg = "Logged 100g of ${item.name}!"
                                    },
                                    shape = RoundedCornerShape(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                                ) { Text("Log 100g", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }

                    else -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = usdaQuery,
                                onValueChange = { usdaQuery = it },
                                label = { Text("Search food database") },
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
                                                statusMsg = "Found ${res.data.size} foods."
                                            }
                                            is ApiResult.InvalidCode -> statusMsg = res.message
                                            is ApiResult.Offline -> statusMsg = "You're offline — try Describe or Import."
                                            is ApiResult.RateLimited -> statusMsg = "Search limit reached — try again shortly."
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
                        OutlinedButton(
                            onClick = { fileImportLauncher.launch(arrayOf("application/json", "text/csv", "text/*")) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(50.dp)
                        ) { Text("Import Food File (JSON / CSV)", fontSize = 10.sp) }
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
                                            statusMsg = "Saved ${item.name}!"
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
                        color = if (msg.contains("not found", true) || msg.contains("No ") || msg.contains("offline", true)) FitColors.danger else FitColors.primary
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
