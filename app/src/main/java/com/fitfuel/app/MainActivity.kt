package com.fitfuel.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.health.connect.client.PermissionController
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.HealthConnectStatus
import com.fitfuel.app.data.HealthConnectStepsManager
import com.fitfuel.app.data.StepCounterManager
import com.fitfuel.app.ui.components.ApiSettingsDialog
import com.fitfuel.app.ui.components.RestTimerBar
import com.fitfuel.app.ui.screens.NutritionScreen
import com.fitfuel.app.ui.screens.ProgressScreen
import com.fitfuel.app.ui.screens.SkincareScreen
import com.fitfuel.app.ui.screens.SupplementsScreen
import com.fitfuel.app.ui.screens.WorkoutsScreen
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFuelTheme
import com.fitfuel.app.ui.theme.FitFuelThemePreset
import kotlinx.coroutines.delay

enum class AppTab(val label: String, val icon: ImageVector) {
    FOOD("Food", Icons.Rounded.Restaurant),
    WORKOUTS("Workouts", Icons.Rounded.FitnessCenter),
    SKINCARE("Skincare", Icons.Rounded.FaceRetouchingNatural),
    SUPPS("Supps", Icons.Rounded.Medication),
    PROGRESS("Progress", Icons.AutoMirrored.Rounded.ShowChart)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = getRepository(applicationContext)
        setContent {
            val uiPrefs by repository.uiPrefs.collectAsState()
            val preset = FitFuelThemePreset.fromName(uiPrefs.themePresetName)
            FitFuelTheme(preset = preset) {
                FitFuelApp(repository = repository)
            }
        }
    }

    companion object {
        @Volatile
        private var instance: FitFuelRepository? = null

        fun getRepository(context: Context): FitFuelRepository {
            return instance ?: synchronized(this) {
                instance ?: FitFuelRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}

private fun hasActivityRecognitionPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

private fun openGoogleFitOrHealthConnect(context: Context) {
    val pm = context.packageManager
    val fitIntent = pm.getLaunchIntentForPackage("com.google.android.apps.fitness")
    if (fitIntent != null) {
        context.startActivity(fitIntent)
        return
    }
    val hcIntent = Intent("android.health.connect.action.HEALTH_HOME_SETTINGS")
    if (hcIntent.resolveActivity(pm) != null) {
        context.startActivity(hcIntent)
        return
    }
    Toast.makeText(
        context,
        "Google Fit / Health Connect not found. Built-in phone pedometer is active!",
        Toast.LENGTH_SHORT
    ).show()
}

@Composable
fun FitFuelApp(repository: FitFuelRepository) {
    var currentTab by rememberSaveable { mutableStateOf(AppTab.FOOD) }
    var showApiSettings by remember { mutableStateOf(false) }
    val apiSettings by repository.apiSettings.collectAsState()
    val restTimer by repository.restTimer.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val isLight = FitColors.isLight

    // Sync status & navigation bar icon brightness only when light/dark mode actually changes
    LaunchedEffect(isLight) {
        val window = (view.context as? ComponentActivity)?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = isLight
        controller.isAppearanceLightNavigationBars = isLight
    }

    val stepManager = remember(context) {
        StepCounterManager(context) { rawSteps ->
            repository.recordSensorSteps(rawSteps)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        repository.setStepSensorState(stepManager.hasStepSensor, granted)
        if (granted && stepManager.hasStepSensor) {
            stepManager.start()
        }
    }

    val healthConnectLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { grantedPermissions ->
        if (grantedPermissions.containsAll(HealthConnectStepsManager.readStepsPermissions)) {
            scope.launch {
                repository.syncHealthConnectSteps()
            }
        } else {
            Toast.makeText(context, "Allow Steps access in Health Connect to sync Google Fit.", Toast.LENGTH_SHORT).show()
        }
    }

    val syncOrConnectGoogleFit = {
        when (HealthConnectStepsManager.status(context)) {
            HealthConnectStatus.AVAILABLE -> {
                scope.launch {
                    if (HealthConnectStepsManager.hasPermission(context)) {
                        val ok = repository.syncHealthConnectSteps()
                        if (ok) Toast.makeText(context, "Steps synced from Google Fit / Health Connect!", Toast.LENGTH_SHORT).show()
                    } else {
                        healthConnectLauncher.launch(HealthConnectStepsManager.readStepsPermissions)
                    }
                }
            }
            HealthConnectStatus.UPDATE_REQUIRED -> {
                Toast.makeText(context, "Please update Health Connect from Play Store to sync Google Fit.", Toast.LENGTH_LONG).show()
                openGoogleFitOrHealthConnect(context)
            }
            HealthConnectStatus.UNAVAILABLE -> {
                openGoogleFitOrHealthConnect(context)
            }
        }
    }

    // Start/stop hardware step counter & auto-sync Health Connect on resume
    DisposableEffect(lifecycleOwner, stepManager) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    val granted = hasActivityRecognitionPermission(context)
                    repository.setStepSensorState(stepManager.hasStepSensor, granted)
                    if (granted && stepManager.hasStepSensor) {
                        stepManager.start()
                    }
                    repository.refreshSteps()
                    scope.launch {
                        if (HealthConnectStepsManager.hasPermission(context)) {
                            repository.syncHealthConnectSteps()
                        } else {
                            repository.setHealthConnectConnected(false)
                        }
                    }
                }
                Lifecycle.Event.ON_PAUSE -> {
                    stepManager.stop()
                    repository.flushPendingSteps()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stepManager.stop()
        }
    }

    // Drive rest timer countdown regardless of active tab
    LaunchedEffect(restTimer.isRunning, restTimer.remainingSeconds) {
        if (restTimer.isRunning && restTimer.remainingSeconds > 0) {
            delay(1000L)
            repository.tickRestTimer()
        }
    }

    val requestStepPermission = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
        }
    }

    Scaffold(
        containerColor = FitColors.bg,
        bottomBar = {
            Column {
                if (restTimer.isVisible) {
                    RestTimerBar(
                        state = restTimer,
                        onTogglePause = { repository.toggleRestTimerPause() },
                        onAddSeconds = { repository.adjustRestTimer(it) },
                        onReset = { repository.resetRestTimer() },
                        onDismiss = { repository.dismissRestTimer() }
                    )
                }
                Box(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(FitColors.surface)
                        .border(1.dp, FitColors.border, RoundedCornerShape(28.dp))
                ) {
                    NavigationBar(containerColor = Color.Transparent, tonalElevation = 0.dp) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = FitColors.primary,
                                    selectedTextColor = FitColors.primary,
                                    indicatorColor = FitColors.primaryDim,
                                    unselectedIconColor = FitColors.textMuted,
                                    unselectedTextColor = FitColors.textMuted
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = currentTab,
                animationSpec = tween(durationMillis = 220),
                label = "tab_crossfade"
            ) { tab ->
                when (tab) {
                    AppTab.FOOD -> NutritionScreen(
                        repository = repository,
                        onRequestStepPermission = requestStepPermission,
                        onOpenFitApp = { syncOrConnectGoogleFit() },
                        onOpenApiSettings = { showApiSettings = true }
                    )
                    AppTab.WORKOUTS -> WorkoutsScreen(
                        repository = repository,
                        onOpenApiSettings = { showApiSettings = true }
                    )
                    AppTab.SKINCARE -> SkincareScreen(repository = repository)
                    AppTab.SUPPS -> SupplementsScreen(repository = repository)
                    AppTab.PROGRESS -> ProgressScreen(repository = repository)
                }
            }
        }
    }

    if (showApiSettings) {
        ApiSettingsDialog(
            current = apiSettings,
            onDismiss = { showApiSettings = false },
            onSave = { gKey, gModel, uKey, edbUrl ->
                repository.saveApiSettings(gKey, gModel, uKey, edbUrl)
                showApiSettings = false
            }
        )
    }
}
