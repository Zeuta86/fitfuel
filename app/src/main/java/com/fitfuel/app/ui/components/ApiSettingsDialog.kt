package com.fitfuel.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts

@Composable
fun AboutCreditsDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FitColors.surface,
        title = {
            Text(
                "About & Data Credits",
                fontFamily = FitFonts.display,
                fontSize = 23.sp,
                color = FitColors.textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Health Buddy v3.1.0 is an offline-first wellness companion with the Coastal Sunny 3D icon design system, unified AI + Camera Coach, single floating pill navigation, custom profiles & avatars, Google Sign-In & cloud auto-sync. Your data stays privately on your device (and in your own account when signed in).",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = FitColors.textSecondary
                )
                HorizontalDivider(color = FitColors.border)
                Text(
                    "Open Data Sources",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = FitColors.textPrimary
                )
                Text(
                    "• USDA FoodData Central (public domain)\n" +
                        "• Open Food Facts & Open Beauty Facts (ODbL)\n" +
                        "• RepDB Free Exercise Dataset (repdb.app)\n" +
                        "• MoveKit Open Exercise Database\n" +
                        "• NIH Office of Dietary Supplements Fact Sheets\n" +
                        "• NIH Dietary Supplement Label Database (U.S. reference)",
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = FitColors.textSecondary
                )
                HorizontalDivider(color = FitColors.border)
                Text(
                    "Health Notice",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = FitColors.textPrimary
                )
                Text(
                    "Information shown in Health Buddy is for general wellness tracking and educational reference only, not medical advice. Consult a qualified doctor or dermatologist for medical concerns.",
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = FitColors.textMuted
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = FitColors.primary, fontWeight = FontWeight.Bold)
            }
        }
    )
}
