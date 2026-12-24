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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.NihOdsSheet
import com.fitfuel.app.data.SupplementEntry
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.remote.NihOdsClient
import com.fitfuel.app.ui.components.FitCard
import com.fitfuel.app.ui.components.MedicalDisclaimerBanner
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import kotlinx.coroutines.launch

private val popularSupplements = listOf(
    Triple("Vitamin D3", "2000", "IU"),
    Triple("Magnesium", "200", "mg"),
    Triple("Omega-3", "1000", "mg"),
    Triple("Creatine", "5", "g"),
    Triple("Vitamin B12", "500", "mcg"),
    Triple("Iron", "18", "mg"),
    Triple("Zinc", "15", "mg"),
    Triple("Multivitamin", "1", "tab")
)

@Composable
fun SupplementsScreen(
    repository: FitFuelRepository,
    ctaTrigger: Int = 0
) {
    val stack by repository.supplements.collectAsState()
    val takenIds by repository.takenSupplementsToday.collectAsState()
    val odsSheets by repository.nihOdsSheets.collectAsState()
    val qaLogs by repository.supplementQaLogs.collectAsState()
    val scope = rememberCoroutineScope()

    var showAddSupp by remember { mutableStateOf(false) }
    var viewingSheet by remember { mutableStateOf<NihOdsSheet?>(null) }
    var guideStatus by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }
    var question by remember { mutableStateOf("") }

    LaunchedEffect(ctaTrigger) {
        if (ctaTrigger > 0) showAddSupp = true
    }

    val takenCount = stack.count { takenIds.contains(it.id) }
    val grouped = remember(stack) {
        listOf("Morning", "With Meal", "Night").map { slot ->
            slot to stack.filter { it.timing.equals(slot, ignoreCase = true) }
        }.filter { it.second.isNotEmpty() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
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
                        text = "DAILY CHECKLIST",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = FitColors.primary
                    )
                    Text("Supplements", fontFamily = FitFonts.display, fontSize = 30.sp, color = FitColors.textPrimary)
                }
                Button(
                    onClick = { showAddSupp = true },
                    shape = RoundedCornerShape(50.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Calm 1-line notice
        item(key = "disclaimer") {
            MedicalDisclaimerBanner(text = "Not medical advice — talk to your doctor before starting or changing supplements.")
        }

        // Daily progress bar card
        if (stack.isNotEmpty()) {
            item(key = "progress_bar") {
                val frac = (takenCount.toFloat() / stack.size.coerceAtLeast(1)).coerceIn(0f, 1f)
                FitCard(backgroundColor = FitColors.cardTintSage, borderColor = FitColors.primary.copy(alpha = 0.25f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = if (takenCount == stack.size) "All done for today!" else "$takenCount of ${stack.size} taken today",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = FitColors.textPrimary
                            )
                            Text("${(frac * 100).toInt()}%", fontWeight = FontWeight.Bold, color = FitColors.primary, fontSize = 13.sp)
                        }
                        LinearProgressIndicator(
                            progress = { frac },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50.dp)),
                            color = FitColors.primary,
                            trackColor = FitColors.border.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }

        // Checklist grouped by Morning / With Meal / Night
        if (stack.isEmpty()) {
            item(key = "empty_stack") {
                FitCard {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Your daily checklist is empty", fontWeight = FontWeight.Bold, color = FitColors.textPrimary, fontSize = 15.sp)
                        Text("Tap + Add to pick common supplements like Vitamin D3, Magnesium, or Creatine.", color = FitColors.textSecondary, fontSize = 12.sp)
                    }
                }
            }
        } else {
            grouped.forEach { (slot, itemsInSlot) ->
                item(key = "slot_$slot") {
                    Text(
                        slot,
                        fontFamily = FitFonts.display,
                        fontSize = 20.sp,
                        color = FitColors.textPrimary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                items(itemsInSlot, key = { it.id }) { item ->
                    val isTaken = takenIds.contains(item.id)
                    FitCard(
                        backgroundColor = if (isTaken) FitColors.primaryDim else FitColors.surface,
                        borderColor = if (isTaken) FitColors.primary.copy(alpha = 0.35f) else FitColors.border,
                        cornerRadius = 20.dp,
                        contentPadding = 14.dp,
                        modifier = Modifier.clickable { repository.toggleSupplementTakenToday(item.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(if (isTaken) FitColors.primary else FitColors.surfaceElevated)
                                    .border(1.5.dp, if (isTaken) FitColors.primary else FitColors.border, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isTaken) {
                                    Icon(Icons.Rounded.Check, contentDescription = "Taken", tint = FitColors.onPrimary, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    item.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isTaken) FitColors.textSecondary else FitColors.textPrimary,
                                    textDecoration = if (isTaken) TextDecoration.LineThrough else TextDecoration.None
                                )
                                val dose = if (item.doseAmount > 0f) "${FitFuelRepository.formatWeight(item.doseAmount)} ${item.doseUnit}" else ""
                                val details = listOf(dose, item.form).filter { it.isNotBlank() }.joinToString(" · ")
                                if (details.isNotBlank()) {
                                    Text(details, fontSize = 11.sp, color = FitColors.textSecondary)
                                }
                            }
                            IconButton(onClick = { repository.deleteSupplement(item.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Remove", tint = FitColors.textMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Clean Learn & Ask card (hides XML/RAG/DSLD jargon)
        item(key = "learn_card") {
            FitCard(backgroundColor = FitColors.cardTintCool, borderColor = FitColors.protein.copy(alpha = 0.25f)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Quick Fact Sheets", fontFamily = FitFonts.display, fontSize = 20.sp, color = FitColors.textPrimary)
                    Text("Tap a topic to read its official NIH summary.", fontSize = 11.sp, color = FitColors.textSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(NihOdsClient.commonResources) { (key, label) ->
                            val cached = odsSheets.firstOrNull { it.resourceName == key }
                            FilterChip(
                                selected = cached != null,
                                onClick = {
                                    if (cached != null) {
                                        viewingSheet = cached
                                    } else {
                                        isBusy = true
                                        guideStatus = "Fetching $label..."
                                        scope.launch {
                                            when (val res = repository.fetchAndCacheNihOds(key)) {
                                                is ApiResult.Success -> {
                                                    viewingSheet = res.data
                                                    guideStatus = null
                                                }
                                                is ApiResult.Offline, is ApiResult.InvalidCode, is ApiResult.RateLimited, is ApiResult.Error -> {
                                                    val builtIn = repository.getBuiltInGuideForResource(key)
                                                    if (builtIn != null) {
                                                        viewingSheet = builtIn
                                                        guideStatus = null
                                                    } else {
                                                        guideStatus = "Connect to internet once to read $label."
                                                    }
                                                }
                                            }
                                            isBusy = false
                                        }
                                    }
                                },
                                label = { Text(label.substringBefore(" ("), fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FitColors.primaryDim,
                                    selectedLabelColor = FitColors.primary
                                )
                            )
                        }
                    }

                    guideStatus?.let { msg ->
                        Text(msg, fontSize = 11.sp, color = FitColors.protein)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = question,
                            onValueChange = { question = it },
                            placeholder = { Text("Ask a question (e.g., Vitamin D limit?)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (question.isBlank()) return@Button
                                isBusy = true
                                val q = question
                                question = ""
                                scope.launch {
                                    repository.askSupplementQuestion(q)
                                    isBusy = false
                                }
                            },
                            enabled = !isBusy && question.isNotBlank(),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = "Ask", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        items(qaLogs.take(6), key = { "qa_${it.id}" }) { log ->
            FitCard(cornerRadius = 18.dp, contentPadding = 14.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(log.question, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = FitColors.textPrimary, modifier = Modifier.weight(1f))
                        IconButton(onClick = { repository.deleteSupplementQa(log.id) }, modifier = Modifier.size(26.dp)) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete answer", tint = FitColors.textMuted, modifier = Modifier.size(15.dp))
                        }
                    }
                    Text(log.answer, fontSize = 12.sp, lineHeight = 17.sp, color = FitColors.textSecondary)
                }
            }
        }

        item(key = "pad") { Spacer(modifier = Modifier.height(6.dp)) }
    }

    if (showAddSupp) {
        SimpleAddSupplementDialog(
            repository = repository,
            onDismiss = { showAddSupp = false },
            onAdd = {
                repository.addSupplement(it)
                showAddSupp = false
            }
        )
    }

    viewingSheet?.let { sheet ->
        AlertDialog(
            onDismissRequest = { viewingSheet = null },
            containerColor = FitColors.surface,
            title = { Text(sheet.title, fontFamily = FitFonts.display, fontSize = 21.sp, color = FitColors.textPrimary) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(sheet.plainText, fontSize = 12.sp, lineHeight = 18.sp, color = FitColors.textSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { viewingSheet = null }) {
                    Text("Close", color = FitColors.primary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun SimpleAddSupplementDialog(
    repository: FitFuelRepository,
    onDismiss: () -> Unit,
    onAdd: (SupplementEntry) -> Unit
) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var form by remember { mutableStateOf("") }
    var dose by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("mg") }
    var timing by remember { mutableStateOf("Morning") }
    var showLabelSearch by remember { mutableStateOf(false) }
    var labelMsg by remember { mutableStateOf<String?>(null) }

    val dsldLabels by repository.dsldLabels.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("Add Supplement", fontFamily = FitFonts.display, fontSize = 23.sp, color = FitColors.textPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Quick pick:", fontSize = 11.sp, color = FitColors.textSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(popularSupplements) { (pName, pDose, pUnit) ->
                        FilterChip(
                            selected = name.equals(pName, ignoreCase = true),
                            onClick = {
                                name = pName
                                dose = pDose
                                unit = pUnit
                            },
                            label = { Text(pName, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FitColors.primaryDim,
                                selectedLabelColor = FitColors.primary
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Supplement name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dose,
                        onValueChange = { dose = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Amount") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                }
                OutlinedTextField(
                    value = form,
                    onValueChange = { form = it },
                    label = { Text("Form (optional, e.g., Glycinate)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("When do you take it?", fontSize = 11.sp, color = FitColors.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Morning", "With Meal", "Night").forEach { t ->
                        FilterChip(
                            selected = timing == t,
                            onClick = { timing = t },
                            label = { Text(t, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FitColors.primaryDim,
                                selectedLabelColor = FitColors.primary
                            )
                        )
                    }
                }
                TextButton(
                    onClick = { showLabelSearch = !showLabelSearch },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        if (showLabelSearch) "Hide product label lookup" else "Look up a product label (NIH U.S. ref)",
                        fontSize = 11.sp,
                        color = FitColors.protein
                    )
                }
                if (showLabelSearch) {
                    Button(
                        onClick = {
                            if (name.isBlank()) {
                                labelMsg = "Type a supplement name above first."
                                return@Button
                            }
                            labelMsg = "Searching..."
                            scope.launch {
                                labelMsg = when (val res = repository.searchAndCacheDsld(name)) {
                                    is ApiResult.Success -> "Found ${res.data.size} U.S. reference label(s) below."
                                    is ApiResult.InvalidCode -> res.message
                                    is ApiResult.Offline, is ApiResult.RateLimited, is ApiResult.Error -> "Could not reach NIH labels right now."
                                }
                            }
                        },
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FitColors.primaryDim, contentColor = FitColors.primary)
                    ) { Text("Search U.S. Labels", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    labelMsg?.let { Text(it, fontSize = 10.sp, color = FitColors.textSecondary) }
                    dsldLabels.take(3).forEach { l ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(FitColors.surfaceElevated)
                                .clickable {
                                    name = l.productName
                                    form = l.ingredientsSummary.take(40)
                                }
                                .padding(8.dp)
                        ) {
                            Text(l.productName, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FitColors.textPrimary)
                            Text("U.S. ref · ${l.ingredientsSummary}", fontSize = 10.sp, color = FitColors.textSecondary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAdd(
                        SupplementEntry(
                            name = name,
                            form = form,
                            doseAmount = dose.toFloatOrNull() ?: 0f,
                            doseUnit = unit,
                            timing = timing
                        )
                    )
                },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
            ) { Text("Save", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = FitColors.textSecondary) }
        }
    )
}
