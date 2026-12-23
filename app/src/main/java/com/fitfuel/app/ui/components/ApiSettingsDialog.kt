package com.fitfuel.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.core.ApiSettings
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts

@Composable
fun ApiSettingsDialog(
    current: ApiSettings,
    onDismiss: () -> Unit,
    onSave: (geminiKey: String, geminiModel: String, usdaKey: String, exerciseDbUrl: String) -> Unit
) {
    var geminiKey by remember { mutableStateOf(current.geminiApiKey) }
    var geminiModel by remember { mutableStateOf(current.geminiModel) }
    var usdaKey by remember { mutableStateOf(current.usdaApiKey) }
    var exerciseDbUrl by remember { mutableStateOf(current.exerciseDbBaseUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = {
            Text(
                "Free API Keys & Credits",
                fontFamily = FitFonts.display,
                fontSize = 23.sp,
                color = FitColors.textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Stored privately on this device. Leave any key blank to run offline with local SQLite and sample fixtures.",
                    fontSize = 11.sp,
                    color = FitColors.textSecondary
                )
                OutlinedTextField(
                    value = geminiKey,
                    onValueChange = { geminiKey = it },
                    label = { Text("GEMINI_API_KEY (AI Studio free tier)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = geminiModel,
                    onValueChange = { geminiModel = it },
                    label = { Text("GEMINI_MODEL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = usdaKey,
                    onValueChange = { usdaKey = it },
                    label = { Text("USDA_FDC_API_KEY (blank = DEMO_KEY)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = exerciseDbUrl,
                    onValueChange = { exerciseDbUrl = it },
                    label = { Text("EXERCISEDB_BASE_URL (optional self-host)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(color = FitColors.border)
                Text("Open Data Attribution", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = FitColors.textPrimary)
                Text(
                    "• USDA FoodData Central (public domain)\n" +
                        "• Open Food Facts & Open Beauty Facts (zero-key, ODbL)\n" +
                        "• RepDB Free Exercise Dataset (repdb.app)\n" +
                        "• MoveKit Open Exercise Database\n" +
                        "• Optional self-hosted ExerciseDB schema (AGPL-3.0)\n" +
                        "• NIH ODS Fact Sheets & DSLD (U.S. reference data)",
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = FitColors.textSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(geminiKey, geminiModel, usdaKey, exerciseDbUrl) },
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = FitColors.textSecondary) }
        }
    )
}
