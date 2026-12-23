package com.fitfuel.app.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.remote.CloudSyncStatus
import com.fitfuel.app.ui.components.FitCard
import com.fitfuel.app.ui.components.GradientHeroCard
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AccountSyncScreen(repository: FitFuelRepository) {
    val syncState by repository.cloudSyncState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isSignUpMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val json = repository.exportBackupJson()
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Could not open file")
                    }.isSuccess
                }
                Toast.makeText(
                    context,
                    if (ok) "Backup exported successfully!" else "Could not export backup.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                            ?: error("Could not read file")
                        repository.importBackupJson(text)
                    }.getOrDefault(false)
                }
                feedback = if (ok) "Backup restored! All records updated." else "Invalid backup file. Please pick a Health Buddy JSON backup."
            }
        }
    }

    val statusIcon = when (syncState.status) {
        CloudSyncStatus.SYNCED -> Icons.Rounded.CloudDone
        CloudSyncStatus.SYNCING -> Icons.Rounded.Sync
        CloudSyncStatus.OFFLINE_QUEUED -> Icons.Rounded.CloudQueue
        CloudSyncStatus.ERROR -> Icons.Rounded.CloudOff
        CloudSyncStatus.SIGNED_OUT, CloudSyncStatus.NOT_CONFIGURED -> Icons.Rounded.CloudOff
    }
    val statusColor = when (syncState.status) {
        CloudSyncStatus.SYNCED -> FitColors.primary
        CloudSyncStatus.SYNCING -> FitColors.protein
        CloudSyncStatus.OFFLINE_QUEUED -> FitColors.carbs
        CloudSyncStatus.ERROR -> FitColors.danger
        else -> FitColors.textSecondary
    }
    val statusHeadline = when (syncState.status) {
        CloudSyncStatus.SYNCED -> "Synced Online"
        CloudSyncStatus.SYNCING -> "Syncing…"
        CloudSyncStatus.OFFLINE_QUEUED -> "Offline · Queued"
        CloudSyncStatus.SIGNED_OUT -> "Offline Mode"
        CloudSyncStatus.NOT_CONFIGURED -> "Offline Mode"
        CloudSyncStatus.ERROR -> "Sync Needs Attention"
    }
    val lastSyncLabel = remember(syncState.lastSyncedAtMillis) {
        if (syncState.lastSyncedAtMillis <= 0L) "Not synced yet"
        else SimpleDateFormat("MMM d, h:mm a", Locale.US).format(Date(syncState.lastSyncedAtMillis))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            Column {
                Text(
                    text = "BACKUP & CLOUD",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = FitColors.primary
                )
                Text(
                    text = "Account & Sync",
                    fontFamily = FitFonts.display,
                    fontSize = 28.sp,
                    color = FitColors.textPrimary
                )
            }
        }

        // Status Hero Card
        item(key = "status_hero") {
            GradientHeroCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(statusColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(24.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(statusHeadline, fontFamily = FitFonts.display, fontSize = 22.sp, color = FitColors.textPrimary)
                        Text(
                            text = syncState.message ?: if (syncState.userEmail != null) "Last synced: $lastSyncLabel" else "All data stays safely on your phone.",
                            fontSize = 12.sp,
                            color = FitColors.textSecondary
                        )
                    }
                }
            }
        }

        // Firebase Sign-In / Connected Account Card
        item(key = "cloud_card") {
            FitCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Cloud Sync", fontFamily = FitFonts.display, fontSize = 20.sp, color = FitColors.textPrimary)

                    when {
                        !syncState.isConfigured -> {
                            Text(
                                "Firebase auto-sync is ready in this build — connect your Firebase config file once to turn on cloud sign-in. Until then, everything works 100% offline and you can use Local Backup below.",
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = FitColors.textSecondary
                            )
                        }

                        syncState.userEmail != null -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(FitColors.primaryDim)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Signed in", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = FitColors.primary)
                                    Text(syncState.userEmail.orEmpty(), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = FitColors.textPrimary)
                                    Text("Last synced: $lastSyncLabel", fontSize = 11.sp, color = FitColors.textSecondary)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = {
                                        busy = true
                                        feedback = null
                                        scope.launch {
                                            val ok = repository.syncNow()
                                            feedback = if (ok) "Records saved & queued to sync!" else "Could not sync right now."
                                            busy = false
                                        }
                                    },
                                    enabled = !busy,
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    shape = RoundedCornerShape(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                                ) {
                                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sync Now", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        busy = true
                                        feedback = null
                                        scope.launch {
                                            val ok = repository.pullFromCloud()
                                            feedback = if (ok) "Cloud backup restored!" else "No newer cloud backup found."
                                            busy = false
                                        }
                                    },
                                    enabled = !busy,
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    shape = RoundedCornerShape(50.dp)
                                ) {
                                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = FitColors.primary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Restore", fontSize = 12.sp, color = FitColors.textPrimary)
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    repository.signOutCloud()
                                    feedback = "Signed out. Local records are still on this phone."
                                },
                                modifier = Modifier.fillMaxWidth().height(42.dp),
                                shape = RoundedCornerShape(50.dp)
                            ) {
                                Icon(Icons.Rounded.Logout, contentDescription = null, tint = FitColors.textSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sign Out", fontSize = 12.sp, color = FitColors.textSecondary)
                            }
                        }

                        else -> {
                            Text(
                                "Sign in to automatically sync every meal, workout, gym visit, skincare step, supplement, and habit whenever you're online.",
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = FitColors.textSecondary
                            )

                            // 1-Tap Google Sign-In (GetSignInWithGoogleOption + automatic Firebase web fallback)
                            OutlinedButton(
                                onClick = {
                                    val activity = context.findHostActivity()
                                    if (activity == null) {
                                        feedback = "Could not open sign-in screen. Please try again."
                                        return@OutlinedButton
                                    }
                                    val webClientIdRes = context.resources.getIdentifier(
                                        "default_web_client_id",
                                        "string",
                                        context.packageName
                                    )
                                    val webClientId = if (webClientIdRes != 0) context.getString(webClientIdRes) else ""
                                    busy = true
                                    feedback = null
                                    scope.launch {
                                        try {
                                            if (webClientId.isNotBlank()) {
                                                val credentialManager = CredentialManager.create(activity)
                                                val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
                                                val request = GetCredentialRequest.Builder()
                                                    .addCredentialOption(signInOption)
                                                    .build()
                                                val response = credentialManager.getCredential(context = activity, request = request)
                                                val cred = response.credential
                                                if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                                    val tokenCred = GoogleIdTokenCredential.createFrom(cred.data)
                                                    val res = repository.signInWithGoogleCloud(tokenCred.idToken)
                                                    feedback = res.exceptionOrNull()?.message ?: "Signed in with Google! Syncing..."
                                                } else {
                                                    val res = repository.signInWithGoogleWebCloud(activity)
                                                    feedback = res.exceptionOrNull()?.message ?: "Signed in with Google! Syncing..."
                                                }
                                            } else {
                                                val res = repository.signInWithGoogleWebCloud(activity)
                                                feedback = res.exceptionOrNull()?.message ?: "Signed in with Google! Syncing..."
                                            }
                                        } catch (_: GetCredentialCancellationException) {
                                            feedback = null
                                        } catch (_: NoCredentialException) {
                                            val res = repository.signInWithGoogleWebCloud(activity)
                                            feedback = res.exceptionOrNull()?.message ?: "Signed in with Google! Syncing..."
                                        } catch (_: GetCredentialException) {
                                            val res = repository.signInWithGoogleWebCloud(activity)
                                            feedback = res.exceptionOrNull()?.message ?: "Signed in with Google! Syncing..."
                                        } catch (e: Exception) {
                                            feedback = e.localizedMessage ?: "Google Sign-In failed."
                                        } finally {
                                            busy = false
                                        }
                                    }
                                },
                                enabled = !busy,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(50.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(FitColors.primaryDim),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("G", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = FitColors.primary)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (busy) "Connecting..." else "Continue with Google",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = FitColors.textPrimary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HorizontalDivider(modifier = Modifier.weight(1f), color = FitColors.border)
                                Text("or with email", fontSize = 10.sp, color = FitColors.textMuted)
                                HorizontalDivider(modifier = Modifier.weight(1f), color = FitColors.border)
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(FitColors.surfaceElevated)
                                    .padding(4.dp)
                            ) {
                                listOf(false to "Sign In", true to "Create Account").forEach { (mode, lbl) ->
                                    val active = isSignUpMode == mode
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(50.dp))
                                            .background(if (active) FitColors.surface else Color.Transparent)
                                            .clickable { isSignUpMode = mode },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            lbl,
                                            fontSize = 12.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = if (active) FitColors.textPrimary else FitColors.textSecondary
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Password (6+ chars)") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    busy = true
                                    feedback = null
                                    scope.launch {
                                        val res = if (isSignUpMode) repository.signUpCloud(email, password)
                                        else repository.signInCloud(email, password)
                                        feedback = res.exceptionOrNull()?.message ?: if (isSignUpMode) "Account created & syncing!" else "Welcome back! Synced."
                                        busy = false
                                    }
                                },
                                enabled = !busy && email.contains("@") && password.length >= 6,
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                                shape = RoundedCornerShape(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = FitColors.primary, contentColor = FitColors.onPrimary)
                            ) {
                                Text(
                                    if (busy) "Please wait..." else if (isSignUpMode) "Create Account & Sync" else "Sign In & Sync",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    feedback?.let { msg ->
                        Text(msg, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = FitColors.primary)
                    }
                }
            }
        }

        // Always-Available Local Offline JSON Backup
        item(key = "local_backup") {
            FitCard(backgroundColor = FitColors.cardTintWarm, borderColor = FitColors.carbs.copy(alpha = 0.25f)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Local File Backup (Offline)", fontFamily = FitFonts.display, fontSize = 20.sp, color = FitColors.textPrimary)
                    Text(
                        "Save all your Health Buddy records as a single JSON file on your phone — restore anytime with zero internet.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = FitColors.textSecondary
                    )
                    HorizontalDivider(color = FitColors.border)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { exportLauncher.launch("health-buddy-backup.json") },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FitColors.primaryDim, contentColor = FitColors.primary)
                        ) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier.weight(1f).height(44.dp),
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = FitColors.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import", fontSize = 12.sp, color = FitColors.textPrimary)
                        }
                    }
                }
            }
        }

        item(key = "pad") { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

private fun Context.findHostActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
