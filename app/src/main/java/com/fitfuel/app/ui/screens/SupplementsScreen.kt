package com.fitfuel.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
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
import com.fitfuel.app.data.SupplementEntry
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.remote.NihOdsClient
import com.fitfuel.app.ui.components.FitCard
import com.fitfuel.app.ui.components.MedicalDisclaimerBanner
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import kotlinx.coroutines.launch

@Composable
fun SupplementsScreen(repository: FitFuelRepository) {
    val stack by repository.supplements.collectAsState()
    val odsSheets by repository.nihOdsSheets.collectAsState()
    val dsldLabels by repository.dsldLabels.collectAsState()
    val qaLogs by repository.supplementQaLogs.collectAsState()
    val scope = rememberCoroutineScope()

    var showAddSupp by remember { mutableStateOf(false) }
    var dsldQuery by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }
    var question by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "NIH ODS + DSLD GROUNDED",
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
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item(key = "disclaimer") {
            MedicalDisclaimerBanner(
                text = "Educational reference only — never dosing or medical advice. Consult a qualified doctor before starting supplements, changing doses, or combining with prescriptions."
            )
        }

        // My Supplement Stack
        item(key = "stack_title") {
            Text("My Stack (${stack.size})", fontFamily = FitFonts.display, fontSize = 20.sp, color = FitColors.textPrimary)
        }
        if (stack.isEmpty()) {
            item(key = "stack_empty") {
                FitCard {
                    Text(
                        "No supplements logged yet. Tap '+ Add' or save a reference item from NIH DSLD below.",
                        color = FitColors.textSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(stack, key = { it.id }) { item ->
                FitCard(cornerRadius = 18.dp, contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = FitColors.textPrimary)
                                if (item.isUsRef) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "U.S. REF",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = FitColors.protein,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(FitColors.protein.copy(alpha = 0.14f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            val dose = if (item.doseAmount > 0f) "${FitFuelRepository.formatWeight(item.doseAmount)} ${item.doseUnit} · " else ""
                            Text(
                                "${dose}${item.timing}" + if (item.form.isNotBlank()) " · ${item.form}" else "",
                                fontSize = 11.sp,
                                color = FitColors.textSecondary
                            )
                        }
                        IconButton(onClick = { repository.deleteSupplement(item.id) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = FitColors.textMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // NIH ODS Fact Sheets Cache
        item(key = "ods_card") {
            FitCard(backgroundColor = FitColors.cardTintCool, borderColor = FitColors.protein.copy(alpha = 0.25f)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("NIH ODS Fact Sheets (${odsSheets.size} cached)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = FitColors.textPrimary)
                        TextButton(
                            onClick = {
                                val res = repository.loadNihOdsFixture()
                                statusMsg = if (res is ApiResult.Success) "Cached sample NIH ODS sheet: ${res.data.title}" else "Fixture error."
                            }
                        ) {
                            Text("Load Sample", fontSize = 11.sp, color = FitColors.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(NihOdsClient.commonResources) { (key, label) ->
                            FilterChip(
                                selected = odsSheets.any { it.resourceName == key },
                                onClick = {
                                    isBusy = true
                                    scope.launch {
                                        statusMsg = when (val res = repository.fetchAndCacheNihOds(key)) {
                                            is ApiResult.Success -> "Cached ${res.data.title}"
                                            is ApiResult.InvalidCode -> res.message
                                            is ApiResult.Offline -> res.message
                                            is ApiResult.RateLimited -> res.message
                                            is ApiResult.Error -> res.message
                                        }
                                        isBusy = false
                                    }
                                },
                                label = { Text(label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = FitColors.primaryDim,
                                    selectedLabelColor = FitColors.primary
                                )
                            )
                        }
                    }
                }
            }
        }

        // NIH DSLD Reference Lookup (U.S.-marketed reference data)
        item(key = "dsld_card") {
            FitCard(backgroundColor = FitColors.cardTintSage, borderColor = FitColors.steps.copy(alpha = 0.25f)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("NIH DSLD Labels (U.S.-marketed reference)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = FitColors.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = dsldQuery,
                            onValueChange = { dsldQuery = it },
                            placeholder = { Text("e.g., magnesium glycinate") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                isBusy = true
                                scope.launch {
                                    statusMsg = when (val res = repository.searchAndCacheDsld(dsldQuery)) {
                                        is ApiResult.Success -> "Cached ${res.data.size} U.S. DSLD reference label(s)."
                                        is ApiResult.InvalidCode -> res.message
                                        is ApiResult.Offline -> res.message
                                        is ApiResult.RateLimited -> res.message
                                        is ApiResult.Error -> res.message
                                    }
                                    isBusy = false
                                }
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search DSLD", modifier = Modifier.size(16.dp))
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            val res = repository.loadDsldFixture()
                            statusMsg = if (res is ApiResult.Success) "Loaded ${res.data.size} sample U.S. DSLD labels." else "Sample load failed."
                        },
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text("Load Sample DSLD Labels", fontSize = 11.sp, color = FitColors.textPrimary)
                    }
                    dsldLabels.take(4).forEach { l ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(FitColors.surface)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(l.productName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = FitColors.textPrimary)
                                Text("U.S. ref · Serving: ${l.servingSize} · ${l.ingredientsSummary}", fontSize = 10.sp, color = FitColors.textSecondary)
                            }
                            TextButton(
                                onClick = {
                                    repository.addSupplement(
                                        SupplementEntry(
                                            name = l.productName,
                                            form = l.ingredientsSummary.take(40),
                                            source = "dsld",
                                            dsldId = l.id,
                                            isUsRef = true,
                                            notes = l.statements
                                        )
                                    )
                                }
                            ) {
                                Text("+Stack", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FitColors.primary)
                            }
                        }
                    }
                }
            }
        }

        statusMsg?.let { msg ->
            item(key = "status") {
                Text(msg, fontSize = 11.sp, color = FitColors.primary, fontWeight = FontWeight.Medium)
            }
        }

        // Grounded Q&A (strictly from cached NIH ODS + DSLD + Stack)
        item(key = "qa_card") {
            FitCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Grounded Q&A", fontFamily = FitFonts.display, fontSize = 20.sp, color = FitColors.textPrimary)
                    Text(
                        "Answers strictly from cached NIH ODS sheets, DSLD labels, and your logged stack.",
                        fontSize = 11.sp,
                        color = FitColors.textSecondary
                    )
                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        placeholder = { Text("e.g., What is the adult Vitamin D RDA or interactions?") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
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
                        Text(if (isBusy) "Searching..." else "Ask from Cached Sources", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        items(qaLogs, key = { "qa_${it.id}" }) { log ->
            FitCard(cornerRadius = 18.dp, contentPadding = 14.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Q: ${log.question}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = FitColors.textPrimary)
                    Text(log.answer, fontSize = 12.sp, lineHeight = 17.sp, color = FitColors.textSecondary)
                    Text(
                        "${if (log.usedLlm) "Gemini RAG" else "Offline Cache Match"} · ${log.citations}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FitColors.primary
                    )
                }
            }
        }

        item(key = "pad") { Spacer(modifier = Modifier.height(6.dp)) }
    }

    if (showAddSupp) {
        AddSupplementDialog(
            onDismiss = { showAddSupp = false },
            onAdd = {
                repository.addSupplement(it)
                showAddSupp = false
            }
        )
    }
}

@Composable
private fun AddSupplementDialog(
    onDismiss: () -> Unit,
    onAdd: (SupplementEntry) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var form by remember { mutableStateOf("") }
    var dose by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("mg") }
    var timing by remember { mutableStateOf("Morning") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = { Text("Add Supplement", fontFamily = FitFonts.display, fontSize = 22.sp, color = FitColors.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name (e.g., Vitamin D3)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = form, onValueChange = { form = it }, label = { Text("Form (e.g., Cholecalciferol)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dose,
                        onValueChange = { dose = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Dose") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit") }, singleLine = true, modifier = Modifier.weight(1f))
                }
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
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = FitColors.textSecondary) }
        }
    )
}
