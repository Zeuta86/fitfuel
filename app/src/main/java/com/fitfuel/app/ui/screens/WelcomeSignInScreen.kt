package com.fitfuel.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.ui.components.performGoogleSignIn
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFonts
import kotlinx.coroutines.launch

/**
 * Editorial first-launch Welcome & Sign-In screen matching Health Buddy's calm palette.
 * Lets users sign in with Google or Email/Password, or continue offline anytime.
 */
@Composable
fun WelcomeSignInScreen(
    repository: FitFuelRepository,
    isCloudConfigured: Boolean,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var visible by remember { mutableStateOf(false) }
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { visible = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(FitColors.heroGlowStart, FitColors.bg, FitColors.bg)
                )
            )
    ) {
        // Subtle soft botanical backdrop circles
        Box(
            modifier = Modifier
                .size(260.dp)
                .offset(x = (-70).dp, y = (-50).dp)
                .clip(CircleShape)
                .background(FitColors.primaryDim.copy(alpha = 0.7f))
        )
        Box(
            modifier = Modifier
                .size(190.dp)
                .align(Alignment.TopEnd)
                .offset(x = 60.dp, y = 40.dp)
                .clip(CircleShape)
                .background(FitColors.cardTintWarm.copy(alpha = 0.85f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { -28 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Brand Emblem
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(FitColors.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = "Health Buddy",
                            tint = FitColors.onPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Health Buddy",
                        fontFamily = FitFonts.display,
                        fontSize = 36.sp,
                        color = FitColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your calm daily space for meals, gym sessions,\nskincare & supplements.",
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = FitColors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    // Compact 3-pill feature preview
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WelcomeFeaturePill(
                            icon = Icons.Rounded.Restaurant,
                            label = "Meals & Steps",
                            tint = FitColors.cardTintSage,
                            accent = FitColors.primary,
                            modifier = Modifier.weight(1f)
                        )
                        WelcomeFeaturePill(
                            icon = Icons.Rounded.FitnessCenter,
                            label = "Gym Streaks",
                            tint = FitColors.cardTintCool,
                            accent = FitColors.protein,
                            modifier = Modifier.weight(1f)
                        )
                        WelcomeFeaturePill(
                            icon = Icons.Rounded.FaceRetouchingNatural,
                            label = "Skin & Supps",
                            tint = FitColors.cardTintWarm,
                            accent = FitColors.carbs,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(520, delayMillis = 100)) + slideInVertically(tween(480, delayMillis = 100)) { 36 }
            ) {
                // Main Sign-In Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(FitColors.surface)
                        .border(1.dp, FitColors.border, RoundedCornerShape(28.dp))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isSignUp) "Create your account" else "Welcome back",
                            fontFamily = FitFonts.display,
                            fontSize = 24.sp,
                            color = FitColors.textPrimary
                        )
                        Text(
                            text = "Sign in to back up & auto-sync your records across devices.",
                            fontSize = 12.sp,
                            color = FitColors.textSecondary
                        )
                    }

                    if (isCloudConfigured) {
                        // Primary 1-Tap Google Sign-In
                        Button(
                            onClick = {
                                busy = true
                                errorMsg = null
                                scope.launch {
                                    val res = performGoogleSignIn(context, repository)
                                    res.onSuccess { signedIn ->
                                        if (signedIn) onContinue()
                                    }.onFailure { err ->
                                        errorMsg = err.localizedMessage ?: "Google Sign-In failed."
                                    }
                                    busy = false
                                }
                            },
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FitColors.primary,
                                contentColor = FitColors.onPrimary
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(FitColors.onPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("G", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = FitColors.primary)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (busy) "Connecting..." else "Continue with Google",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f), color = FitColors.border)
                            Text("or with email", fontSize = 11.sp, color = FitColors.textMuted)
                            HorizontalDivider(modifier = Modifier.weight(1f), color = FitColors.border)
                        }

                        // Sign In / Create Account Switch
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50.dp))
                                .background(FitColors.surfaceElevated)
                                .padding(4.dp)
                        ) {
                            listOf(false to "Sign In", true to "Create Account").forEach { (mode, lbl) ->
                                val active = isSignUp == mode
                                val bg by animateColorAsState(if (active) FitColors.surface else Color.Transparent, tween(200), label = "w_mode_$mode")
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(bg)
                                        .clickable { isSignUp = mode },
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

                        val emailErr = email.isNotBlank() && !email.contains("@")
                        val passErr = password.isNotBlank() && password.length < 6
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email") },
                            isError = emailErr,
                            supportingText = if (emailErr) {{ Text("Enter a valid email address") }} else null,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password (6+ chars)") },
                            isError = passErr,
                            supportingText = if (passErr) {{ Text("Must be at least 6 characters") }} else null,
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedButton(
                            onClick = {
                                busy = true
                                errorMsg = null
                                scope.launch {
                                    val res = if (isSignUp) repository.signUpCloud(email, password)
                                    else repository.signInCloud(email, password)
                                    if (res.isSuccess) {
                                        onContinue()
                                    } else {
                                        errorMsg = res.exceptionOrNull()?.message ?: "Could not sign in."
                                    }
                                    busy = false
                                }
                            },
                            enabled = !busy && email.contains("@") && password.length >= 6,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = if (busy) "Please wait..." else if (isSignUp) "Create Account" else "Sign In",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (email.contains("@") && password.length >= 6) FitColors.primary else FitColors.textMuted
                            )
                        }
                    } else {
                        Button(
                            onClick = onContinue,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FitColors.primary,
                                contentColor = FitColors.onPrimary
                            )
                        ) {
                            Text("Get Started", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }

                    errorMsg?.let { msg ->
                        Text(
                            text = msg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = FitColors.danger,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (isCloudConfigured) {
                TextButton(
                    onClick = onContinue,
                    enabled = !busy
                ) {
                    Text(
                        text = "Continue offline for now",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FitColors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Works offline anytime · Auto-syncs when connected",
                fontSize = 11.sp,
                color = FitColors.textMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WelcomeFeaturePill(
    icon: ImageVector,
    label: String,
    tint: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(tint)
            .border(1.dp, accent.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = FitColors.textPrimary, maxLines = 1)
    }
}
