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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.SkincareAnalysisResult
import com.fitfuel.app.data.SkincareProduct
import com.fitfuel.app.data.SkincareRule
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.rules.SkincareRuleEngine
import com.fitfuel.app.ui.components.FitCard
import com.fitfuel.app.ui.components.MedicalDisclaimerBanner
import com.fitfuel.app.ui.components.launchProductBarcodeScanner
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import kotlinx.coroutines.launch

@Composable
fun SkincareScreen(repository: FitFuelRepository) {
    val products by repository.skincareProducts.collectAsState()
    val rules by repository.skincareRules.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedSlotTab by remember { mutableIntStateOf(0) } // 0 = Morning, 1 = Night
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }
    var pendingDraft by remember { mutableStateOf<SkincareProduct?>(null) }
    var analysisResult by remember { mutableStateOf<SkincareAnalysisResult?>(null) }
    var isChecking by remember { mutableStateOf(false) }

    val conflictsLive = remember(products, rules) { SkincareRuleEngine.detectConflicts(products, rules).second }
    val slotKey = if (selectedSlotTab == 0) "AM" else "PM"
    val visibleProducts = remember(products, slotKey) {
        products.filter { it.routineSlot == slotKey || it.routineSlot == "BOTH" }
    }

    val startCameraScan = {
        statusMessage = null
        launchProductBarcodeScanner(
            context = context,
            onScanned = { barcode ->
                isScanning = true
                statusMessage = "Looking up barcode $barcode..."
                scope.launch {
                    when (val res = repository.lookupObfBarcode(barcode)) {
                        is ApiResult.Success -> {
                            pendingDraft = res.data.copy(routineSlot = slotKey)
                            showAddDialog = true
                            statusMessage = null
                        }
                        is ApiResult.InvalidCode -> {
                            pendingDraft = SkincareProduct(
                                barcode = barcode,
                                name = "",
                                inciRaw = "",
                                source = "manual",
                                routineSlot = slotKey
                            )
                            showAddDialog = true
                            statusMessage = "Product not found online — add its name and ingredients manually."
                        }
                        is ApiResult.Offline, is ApiResult.RateLimited, is ApiResult.Error -> {
                            statusMessage = "Could not look up that product right now — tap 'Type / Paste' to add it."
                        }
                    }
                    isScanning = false
                }
            },
            onError = { msg -> statusMessage = msg }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Simple clean header
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "MY ROUTINE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = FitColors.primary
                    )
                    Text("Skincare", fontFamily = FitFonts.display, fontSize = 30.sp, color = FitColors.textPrimary)
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(FitColors.surface)
                        .border(1.dp, FitColors.border, CircleShape)
                        .clickable { showGuideDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = "Ingredient guide", tint = FitColors.textSecondary, modifier = Modifier.size(19.dp))
                }
            }
        }

        // Calm 1-line notice
        item(key = "disclaimer") {
            MedicalDisclaimerBanner(text = "Not medical advice — see a dermatologist for skin concerns or reactions.")
        }

        // Friendly Routine Health Card
        item(key = "status_card") {
            val isHealthy = conflictsLive.isEmpty()
            FitCard(
                backgroundColor = if (products.isEmpty()) FitColors.surface else if (isHealthy) FitColors.cardTintSage else FitColors.cardTintRose,
                borderColor = (if (products.isEmpty()) FitColors.border else if (isHealthy) FitColors.primary else FitColors.danger).copy(alpha = 0.35f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (isHealthy) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = if (products.isEmpty()) FitColors.textMuted else if (isHealthy) FitColors.primary else FitColors.danger,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = when {
                                        products.isEmpty() -> "Ready to check your routine"
                                        isHealthy -> "Your routine looks gentle"
                                        else -> "${conflictsLive.size} ingredient heads-up${if (conflictsLive.size > 1) "s" else ""}"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = FitColors.textPrimary
                                )
                                Text(
                                    text = when {
                                        products.isEmpty() -> "Scan or add your morning & night products."
                                        isHealthy -> "No harsh active clashes found."
                                        else -> "Some actives can irritate when used together."
                                    },
                                    fontSize = 12.sp,
                                    color = FitColors.textSecondary
                                )
                            }
                        }
                        if (products.isNotEmpty()) {
                            TextButton(
                                onClick = {
                                    isChecking = true
                                    scope.launch {
                                        analysisResult = repository.analyzeSkincareRoutine()
                                        isChecking = false
                                    }
                                },
                                enabled = !isChecking
                            ) {
                                Text(
                                    if (isChecking) "..." else "Details",
                                    color = FitColors.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    conflictsLive.forEach { c ->
                        Text(
                            "• ${c.firstProduct} + ${c.secondProduct}: try alternating nights instead of layering together.",
                            fontSize = 12.sp,
                            color = FitColors.danger,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    analysisResult?.let { res ->
                        HorizontalDivider(color = FitColors.border)
                        Text(res.summaryText, fontSize = 12.sp, lineHeight = 17.sp, color = FitColors.textPrimary)
                        TextButton(onClick = { analysisResult = null }, contentPadding = PaddingValues(0.dp)) {
                            Text("Hide details", fontSize = 11.sp, color = FitColors.textMuted)
                        }
                    }
                }
            }
        }

        // Clear Add Product Actions (Real Camera Scan + Easy Type/Paste)
        item(key = "add_actions") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = startCameraScan,
                    enabled = !isScanning,
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isScanning) "Scanning..." else "Scan Barcode", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = {
                        pendingDraft = SkincareProduct(name = "", inciRaw = "", source = "manual", routineSlot = slotKey)
                        showAddDialog = true
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = FitColors.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Type / Paste", color = FitColors.textPrimary, fontSize = 13.sp)
                }
            }
        }

        statusMessage?.let { msg ->
            item(key = "status_msg") {
                Text(msg, fontSize = 12.sp, color = FitColors.carbs, fontWeight = FontWeight.Medium)
            }
        }

        // Morning / Night Segmented Switch
        item(key = "slot_switch") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50.dp))
                    .background(FitColors.surfaceElevated)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    Triple(0, "Morning (AM)", Icons.Rounded.WbSunny),
                    Triple(1, "Night (PM)", Icons.Rounded.NightsStay)
                ).forEach { (idx, label, icon) ->
                    val active = selectedSlotTab == idx
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (active) FitColors.surface else Color.Transparent)
                            .clickable { selectedSlotTab = idx }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = if (active) FitColors.primary else FitColors.textMuted,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            label,
                            fontSize = 13.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) FitColors.textPrimary else FitColors.textSecondary
                        )
                    }
                }
            }
        }

        if (visibleProducts.isEmpty()) {
            item(key = "empty_slot") {
                FitCard {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Text(
                            "No ${if (selectedSlotTab == 0) "morning" else "night"} products yet",
                            fontWeight = FontWeight.Bold,
                            color = FitColors.textPrimary,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Tap Scan Barcode or Type / Paste above to add one.",
                            color = FitColors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            items(visibleProducts, key = { it.id }) { product ->
                val matched = remember(product.inciRaw, rules) { SkincareRuleEngine.matchRules(product.inciRaw, rules) }
                FitCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = FitColors.textPrimary
                                )
                                if (product.brand.isNotBlank()) {
                                    Text(product.brand, fontSize = 12.sp, color = FitColors.textSecondary)
                                }
                            }
                            IconButton(onClick = { repository.deleteSkincareProduct(product.id) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove product", tint = FitColors.textMuted, modifier = Modifier.size(17.dp))
                            }
                        }

                        if (matched.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(matched, key = { it.id }) { rule ->
                                    val isStrong = rule.irritationRisk.contains("High", true)
                                    val tintColor = if (isStrong) FitColors.danger else FitColors.primary
                                    Text(
                                        rule.ingredientKey.replace('_', ' ').replaceFirstChar { it.uppercase() },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = tintColor,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(tintColor.copy(alpha = 0.13f))
                                            .padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Use:", fontSize = 11.sp, color = FitColors.textMuted)
                            listOf("AM" to "Morning", "PM" to "Night", "BOTH" to "Both").forEach { (code, lbl) ->
                                val active = product.routineSlot == code
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(if (active) FitColors.primaryDim else FitColors.surfaceElevated)
                                        .clickable { repository.updateSkincareSlot(product.id, code) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        lbl,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) FitColors.primary else FitColors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "pad") { Spacer(modifier = Modifier.height(6.dp)) }
    }

    if (showAddDialog) {
        AddSkincareProductDialog(
            initial = pendingDraft,
            onDismiss = {
                showAddDialog = false
                pendingDraft = null
            },
            onSave = {
                repository.saveSkincareProduct(it)
                showAddDialog = false
                pendingDraft = null
                statusMessage = null
            }
        )
    }

    if (showGuideDialog) {
        IngredientGuideDialog(
            rules = rules,
            onDismiss = { showGuideDialog = false }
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
    var ingredients by remember { mutableStateOf(initial?.inciRaw.orEmpty()) }
    var slot by remember { mutableStateOf(initial?.routineSlot ?: "PM") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("Add Product", fontFamily = FitFonts.display, fontSize = 23.sp, color = FitColors.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product name (e.g., Retinol Serum)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Brand (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("When do you use it?", fontSize = 11.sp, color = FitColors.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("AM" to "Morning", "PM" to "Night", "BOTH" to "Both").forEach { (code, lbl) ->
                        FilterChip(
                            selected = slot == code,
                            onClick = { slot = code },
                            label = { Text(lbl, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FitColors.primaryDim,
                                selectedLabelColor = FitColors.primary
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = ingredients,
                    onValueChange = { ingredients = it },
                    label = { Text("Ingredients (paste from bottle or website)") },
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
                            inciRaw = ingredients,
                            allergens = initial?.allergens.orEmpty(),
                            labels = initial?.labels.orEmpty(),
                            source = initial?.source ?: "manual",
                            routineSlot = slot
                        )
                    )
                },
                enabled = name.isNotBlank() && ingredients.isNotBlank(),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = FitColors.textSecondary) }
        }
    )
}

@Composable
private fun IngredientGuideDialog(
    rules: List<SkincareRule>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("Ingredient Guide", fontFamily = FitFonts.display, fontSize = 23.sp, color = FitColors.textPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rules.forEachIndexed { idx, r ->
                    if (idx > 0) HorizontalDivider(color = FitColors.border)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(r.displayName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = FitColors.textPrimary)
                        Text("Irritation risk: ${r.irritationRisk} · Typical: ${r.typicalRange}", fontSize = 11.sp, color = FitColors.carbs)
                        Text(r.notes, fontSize = 11.sp, color = FitColors.textSecondary)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done", color = FitColors.primary, fontWeight = FontWeight.Bold) }
        }
    )
}
