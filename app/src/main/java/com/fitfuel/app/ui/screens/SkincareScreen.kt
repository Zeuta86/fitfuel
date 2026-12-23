package com.fitfuel.app.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.SkincareAnalysisResult
import com.fitfuel.app.data.SkincareProduct
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.rules.SkincareRuleEngine
import com.fitfuel.app.ui.components.FitCard
import com.fitfuel.app.ui.components.MedicalDisclaimerBanner
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import kotlinx.coroutines.launch

@Composable
fun SkincareScreen(repository: FitFuelRepository) {
    val products by repository.skincareProducts.collectAsState()
    val rules by repository.skincareRules.collectAsState()
    val scope = rememberCoroutineScope()

    var barcodeInput by remember { mutableStateOf("") }
    var lookupStatus by remember { mutableStateOf<String?>(null) }
    var isLookingUp by remember { mutableStateOf(false) }
    var pendingDraft by remember { mutableStateOf<SkincareProduct?>(null) }
    var showInciDialog by remember { mutableStateOf(false) }
    var analysisResult by remember { mutableStateOf<SkincareAnalysisResult?>(null) }
    var isAnalyzing by remember { mutableStateOf(false) }

    val conflictsLive = remember(products, rules) { SkincareRuleEngine.detectConflicts(products, rules).second }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Column {
                Text(
                    text = "OPEN BEAUTY FACTS + RULES",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = FitColors.primary
                )
                Text("Skincare", fontFamily = FitFonts.display, fontSize = 30.sp, color = FitColors.textPrimary)
            }
        }

        item(key = "disclaimer") {
            MedicalDisclaimerBanner(
                text = "Non-diagnostic reference only. Active rules highlight common irritation/pairing cautions — consult a dermatologist for skin conditions, prescriptions, or severe reactions."
            )
        }

        // Open Beauty Facts Barcode Lookup + Invalid/Offline Fallback
        item(key = "obf_lookup") {
            FitCard(backgroundColor = FitColors.cardTintRose, borderColor = FitColors.fat.copy(alpha = 0.25f)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Barcode Lookup (Open Beauty Facts)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = FitColors.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = barcodeInput,
                            onValueChange = { barcodeInput = it.filter(Char::isDigit) },
                            placeholder = { Text("Enter 8–14 digit barcode") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                isLookingUp = true
                                lookupStatus = null
                                scope.launch {
                                    when (val res = repository.lookupObfBarcode(barcodeInput)) {
                                        is ApiResult.Success -> {
                                            pendingDraft = res.data
                                            showInciDialog = true
                                            lookupStatus = "Found on Open Beauty Facts — review and save."
                                        }
                                        is ApiResult.InvalidCode -> {
                                            lookupStatus = res.message
                                            pendingDraft = SkincareProduct(barcode = barcodeInput, name = "", inciRaw = "", source = "ocr_paste")
                                        }
                                        is ApiResult.Offline -> lookupStatus = res.message
                                        is ApiResult.RateLimited -> lookupStatus = res.message
                                        is ApiResult.Error -> lookupStatus = res.message
                                    }
                                    isLookingUp = false
                                }
                            },
                            enabled = !isLookingUp,
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = "Lookup", modifier = Modifier.size(16.dp))
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                when (val res = repository.loadObfFixture(valid = true)) {
                                    is ApiResult.Success -> {
                                        pendingDraft = res.data
                                        showInciDialog = true
                                        lookupStatus = "Loaded sample valid OBF product."
                                    }
                                    else -> Unit
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text("Sample Valid", fontSize = 11.sp, color = FitColors.textPrimary)
                        }
                        OutlinedButton(
                            onClick = {
                                val res = repository.loadObfFixture(valid = false)
                                if (res is ApiResult.InvalidCode) {
                                    lookupStatus = res.message
                                    pendingDraft = SkincareProduct(name = "", inciRaw = "", source = "ocr_paste")
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text("Test status:0", fontSize = 11.sp, color = FitColors.danger)
                        }
                        Button(
                            onClick = {
                                pendingDraft = null
                                showInciDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FitColors.primaryDim, contentColor = FitColors.primary)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Paste INCI", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    lookupStatus?.let { msg ->
                        Text(
                            msg,
                            fontSize = 11.sp,
                            color = if (msg.contains("Found") || msg.contains("Loaded")) FitColors.primary else FitColors.danger
                        )
                    }
                }
            }
        }

        // Conflict Status & Check Routine Button
        item(key = "check_card") {
            FitCard(
                backgroundColor = if (conflictsLive.isEmpty()) FitColors.cardTintSage else FitColors.cardTintWarm,
                borderColor = (if (conflictsLive.isEmpty()) FitColors.primary else FitColors.danger).copy(alpha = 0.28f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (conflictsLive.isEmpty()) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = if (conflictsLive.isEmpty()) FitColors.primary else FitColors.danger,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (conflictsLive.isEmpty()) "No Pairing Conflicts" else "${conflictsLive.size} Pairing Caution(s)",
                                fontWeight = FontWeight.Bold,
                                color = FitColors.textPrimary,
                                fontSize = 14.sp
                            )
                        }
                        Button(
                            onClick = {
                                isAnalyzing = true
                                scope.launch {
                                    analysisResult = repository.analyzeSkincareRoutine()
                                    isAnalyzing = false
                                }
                            },
                            enabled = !isAnalyzing,
                            shape = RoundedCornerShape(50.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                        ) {
                            Text(if (isAnalyzing) "Checking..." else "Check Routine", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    conflictsLive.forEach { c ->
                        Text(
                            "• ${c.firstProduct} [${c.firstActive}] × ${c.secondProduct} [${c.secondActive}]",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FitColors.danger
                        )
                    }

                    analysisResult?.let { res ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(FitColors.surface)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                if (res.usedLlm) "Rule-grounded Gemini summary" else "Deterministic local rule summary",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = FitColors.primary
                            )
                            Text(res.summaryText, fontSize = 12.sp, lineHeight = 16.sp, color = FitColors.textPrimary)
                        }
                    }
                }
            }
        }

        item(key = "shelf_title") {
            Text(
                "Your Shelf (${products.size})",
                fontFamily = FitFonts.display,
                fontSize = 22.sp,
                color = FitColors.textPrimary
            )
        }

        if (products.isEmpty()) {
            item(key = "empty_shelf") {
                FitCard {
                    Text(
                        "Add products via Open Beauty Facts barcode lookup, or tap 'Paste INCI' for label / OCR text.",
                        color = FitColors.textSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(products, key = { it.id }) { product ->
                val matched = remember(product.inciRaw, rules) { SkincareRuleEngine.matchRules(product.inciRaw, rules) }
                FitCard {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (product.brand.isNotBlank()) "${product.brand} · ${product.name}" else product.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = FitColors.textPrimary
                                )
                                Text(
                                    "Source: ${product.source.uppercase()}" + if (product.labels.isNotBlank()) " · ${product.labels}" else "",
                                    fontSize = 10.sp,
                                    color = FitColors.textMuted
                                )
                            }
                            IconButton(onClick = { repository.deleteSkincareProduct(product.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = FitColors.textMuted, modifier = Modifier.size(16.dp))
                            }
                        }

                        // Slot selector pills
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("AM", "PM", "BOTH").forEach { slot ->
                                val active = product.routineSlot == slot
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(if (active) FitColors.primary else FitColors.surfaceElevated)
                                        .clickable { repository.updateSkincareSlot(product.id, slot) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        slot,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) FitColors.onPrimary else FitColors.textSecondary
                                    )
                                }
                            }
                        }

                        if (matched.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(matched, key = { it.id }) { rule ->
                                    val riskColor = if (rule.irritationRisk.contains("High", true)) FitColors.danger else FitColors.primary
                                    Text(
                                        "${rule.ingredientKey.replace('_', ' ')} (${rule.irritationRisk})",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = riskColor,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(riskColor.copy(alpha = 0.14f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            product.inciRaw,
                            fontSize = 11.sp,
                            color = FitColors.textSecondary,
                            maxLines = 3
                        )
                    }
                }
            }
        }

        // Local Curated Actives Rule Reference
        item(key = "rules_title") {
            Text(
                "Active Rules Reference (${rules.size})",
                fontFamily = FitFonts.display,
                fontSize = 20.sp,
                color = FitColors.textPrimary
            )
        }
        items(rules, key = { "rule_${it.id}" }) { rule ->
            FitCard(cornerRadius = 18.dp, contentPadding = 12.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("${rule.displayName} · ${rule.typicalRange}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = FitColors.textPrimary)
                    Text("Risk: ${rule.irritationRisk}" + if (rule.conflicts.isNotEmpty()) " · Avoid stacking: ${rule.conflicts.joinToString(", ")}" else "", fontSize = 11.sp, color = FitColors.carbs)
                    Text(rule.notes, fontSize = 11.sp, color = FitColors.textSecondary)
                }
            }
        }

        item(key = "pad") { Spacer(modifier = Modifier.height(6.dp)) }
    }

    if (showInciDialog) {
        AddSkincareProductDialog(
            initial = pendingDraft,
            onDismiss = { showInciDialog = false },
            onSave = {
                repository.saveSkincareProduct(it)
                showInciDialog = false
                pendingDraft = null
            }
        )
    }
}

@Composable
private fun AddSkincareProductDialog(
    initial: SkincareProduct?,
    onDismiss: () -> Unit,
    onSave: (SkincareProduct) -> Unit
) {
    var brand by remember { mutableStateOf(initial?.brand.orEmpty()) }
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var inci by remember { mutableStateOf(initial?.inciRaw.orEmpty()) }
    var slot by remember { mutableStateOf(initial?.routineSlot ?: "PM") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = {
            Text("Add Skincare Product", fontFamily = FitFonts.display, fontSize = 22.sp, color = FitColors.textPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Brand (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("AM", "PM", "BOTH").forEach { s ->
                        FilterChip(
                            selected = slot == s,
                            onClick = { slot = s },
                            label = { Text(s, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FitColors.primaryDim,
                                selectedLabelColor = FitColors.primary
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = inci,
                    onValueChange = { inci = it },
                    label = { Text("Paste INCI ingredients / label OCR text") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        SkincareProduct(
                            barcode = initial?.barcode.orEmpty(),
                            brand = brand,
                            name = name,
                            inciRaw = inci,
                            allergens = initial?.allergens.orEmpty(),
                            labels = initial?.labels.orEmpty(),
                            source = initial?.source ?: "manual",
                            routineSlot = slot
                        )
                    )
                },
                enabled = name.isNotBlank() && inci.isNotBlank(),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
            ) { Text("Save Product") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = FitColors.textSecondary) }
        }
    )
}
