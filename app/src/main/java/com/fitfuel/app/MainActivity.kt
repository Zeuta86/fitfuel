package com.fitfuel.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.data.HealthConnectStatus
import com.fitfuel.app.data.HealthConnectStepsManager
import com.fitfuel.app.data.StepCounterManager
import com.fitfuel.app.data.remote.CloudSyncStatus
import com.fitfuel.app.ui.components.AboutCreditsDialog
import com.fitfuel.app.ui.components.EditProfileSheet
import com.fitfuel.app.ui.components.FloatingPillBottomNav
import com.fitfuel.app.ui.components.HealthBuddySplashOverlay
import com.fitfuel.app.ui.components.QuickSearchBottomSheet
import com.fitfuel.app.ui.components.RestTimerBar
import com.fitfuel.app.ui.components.SettingsSheet
import com.fitfuel.app.ui.components.ThemeCustomizeDialog
import com.fitfuel.app.ui.screens.AccountSyncScreen
import com.fitfuel.app.ui.screens.CoachScreen
import com.fitfuel.app.ui.screens.NutritionScreen
import com.fitfuel.app.ui.screens.ProfileHubScreen
import com.fitfuel.app.ui.screens.ProgressScreen
import com.fitfuel.app.ui.screens.WelcomeSignInScreen
import com.fitfuel.app.ui.screens.WellnessTabScreen
import com.fitfuel.app.ui.screens.WorkoutsScreen
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFuelTheme
import com.fitfuel.app.ui.theme.FitFuelThemePreset
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AppTab(val label: String, val icon: ImageVector) {
    FOOD("Today", Icons.Rounded.Restaurant),
    WORKOUTS("Train", Icons.Rounded.FitnessCenter),
    SKINCARE("Wellness", Icons.Rounded.FaceRetouchingNatural),
    SUPPS("Supps", Icons.Rounded.Medication),
    PROGRESS("Trends", Icons.AutoMirrored.Rounded.ShowChart),
    PROFILE("Profile", Icons.Rounded.Person)
}

private data class NavDestination(
    val tab: AppTab,
    val overlay: Int // 0 = tab, 1 = account & sync, 2 = unified AI + Camera hub, 3 = trends
) {
    val sortOrder: Int
        get() = when (overlay) {
            1 -> 6
            2 -> 7
            3 -> 8
            else -> tab.ordinal
        }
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
    var wellnessSection by rememberSaveable { mutableIntStateOf(0) } // 0=Skin, 1=Supps, 2=Bowls
    var showAccountSync by rememberSaveable { mutableStateOf(false) }
    var showCoach by rememberSaveable { mutableStateOf(false) }
    var coachInitialMode by rememberSaveable { mutableIntStateOf(0) } // 0=Chat, 1=Scan Meal
    var showTrendsOverlay by rememberSaveable { mutableStateOf(false) }

    var showQuickSearch by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showAboutCredits by remember { mutableStateOf(false) }
    var showThemePicker by remember { mutableStateOf(false) }
    var showSplash by rememberSaveable { mutableStateOf(true) }

    val snackbarHostState = remember { SnackbarHostState() }
    val allFoods by repository.foods.collectAsState()
    val allExercises by repository.exercises.collectAsState()

    val uiPrefs by repository.uiPrefs.collectAsState()
    val restTimer by repository.restTimer.collectAsState()
    val syncState by repository.cloudSyncState.collectAsState()
    val hasCompletedOnboarding by repository.hasCompletedOnboarding.collectAsState()
    val showWelcomeScreen = !hasCompletedOnboarding && syncState.userEmail == null

    val syncSubtitle = when (syncState.status) {
        CloudSyncStatus.SYNCED -> "Synced · ${syncState.userEmail.orEmpty()}"
        CloudSyncStatus.SYNCING -> "Syncing records…"
        CloudSyncStatus.OFFLINE_QUEUED -> "Offline · auto-syncs on reconnect"
        CloudSyncStatus.SIGNED_OUT -> "Sign in for cloud auto-sync & backup"
        CloudSyncStatus.NOT_CONFIGURED -> "Offline backup · Firebase ready"
        CloudSyncStatus.ERROR -> "Tap to check sync status"
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val isLight = FitColors.isLight

    val voiceSearchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val spoken = matches?.firstOrNull()?.trim()
        if (!spoken.isNullOrEmpty()) {
            Toast.makeText(context, "Heard: \"$spoken\"", Toast.LENGTH_SHORT).show()
            showQuickSearch = true
        }
    }
    val launchVoiceSearch: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Search foods, workouts or ask Coach…")
        }
        runCatching { voiceSearchLauncher.launch(intent) }.onFailure {
            showQuickSearch = true
        }
        Unit
    }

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

    if (showWelcomeScreen) {
        Box(modifier = Modifier.fillMaxSize()) {
            WelcomeSignInScreen(
                repository = repository,
                isCloudConfigured = syncState.isConfigured,
                onContinue = { repository.completeOnboarding() }
            )
            HealthBuddySplashOverlay(visible = showSplash, onFinished = { showSplash = false })
        }
        return
    }

    // Predictive back gesture & system back across overlays and tabs (zero side drawer)
    BackHandler(enabled = showCoach || showAccountSync || showTrendsOverlay || currentTab != AppTab.FOOD) {
        when {
            showCoach -> showCoach = false
            showAccountSync -> showAccountSync = false
            showTrendsOverlay -> showTrendsOverlay = false
            currentTab != AppTab.FOOD -> currentTab = AppTab.FOOD
        }
    }

    val openWellness: (Int) -> Unit = { sec ->
        wellnessSection = sec
        showCoach = false
        showAccountSync = false
        showTrendsOverlay = false
        currentTab = AppTab.SKINCARE
    }

    val openAiHub: (Int) -> Unit = { mode ->
        coachInitialMode = mode
        showAccountSync = false
        showTrendsOverlay = false
        showCoach = true
    }

    val displayName = uiPrefs.displayName.ifBlank {
        syncState.userEmail?.substringBefore("@")?.replaceFirstChar { it.uppercase() } ?: "Health Buddy"
    }

    Scaffold(
        containerColor = FitColors.bg,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 86.dp)
            )
        }
    ) { innerPadding ->
        val showFloatingNav = !showCoach && !showAccountSync && !showTrendsOverlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            val currentOverlay = when {
                showTrendsOverlay -> 3
                showCoach -> 2
                showAccountSync -> 1
                else -> 0
            }
            AnimatedContent(
                targetState = NavDestination(currentTab, currentOverlay),
                transitionSpec = {
                    val forward = targetState.sortOrder >= initialState.sortOrder
                    val slideIn = slideInHorizontally(animationSpec = tween(250)) { fullW ->
                        if (forward) fullW / 7 else -fullW / 7
                    } + fadeIn(animationSpec = tween(220))
                    val slideOut = slideOutHorizontally(animationSpec = tween(200)) { fullW ->
                        if (forward) -fullW / 9 else fullW / 9
                    } + fadeOut(animationSpec = tween(170))
                    slideIn togetherWith slideOut
                },
                label = "nav_transition"
            ) { dest ->
                when (dest.overlay) {
                    1 -> AccountSyncScreen(repository = repository, onBack = { showAccountSync = false })
                    2 -> CoachScreen(
                        repository = repository,
                        initialMode = coachInitialMode,
                        onOpenVoiceSearch = launchVoiceSearch,
                        onBack = { showCoach = false }
                    )
                    3 -> ProgressScreen(repository = repository, onBack = { showTrendsOverlay = false })
                    else -> when (dest.tab) {
                        AppTab.FOOD -> NutritionScreen(
                            repository = repository,
                            onRequestStepPermission = requestStepPermission,
                            onOpenFitApp = { syncOrConnectGoogleFit() },
                            onOpenWellnessHub = { openWellness(2) },
                            onOpenCoach = { openAiHub(0) },
                            onOpenQuickSearch = { showQuickSearch = true },
                            onOpenVoiceSearch = launchVoiceSearch,
                            onOpenCameraScanner = { openAiHub(1) },
                            onOpenTrain = { currentTab = AppTab.WORKOUTS },
                            onOpenSkincare = { openWellness(0) },
                            onOpenSupps = { openWellness(1) },
                            onShowUndoMealDelete = { deletedMeal ->
                                scope.launch {
                                    val res = snackbarHostState.showSnackbar(
                                        message = "Removed ${deletedMeal.foodName}",
                                        actionLabel = "Undo",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (res == SnackbarResult.ActionPerformed) {
                                        repository.restoreMealEntry(deletedMeal)
                                    }
                                }
                            }
                        )
                        AppTab.WORKOUTS -> WorkoutsScreen(repository = repository)
                        AppTab.SKINCARE, AppTab.SUPPS -> WellnessTabScreen(
                            repository = repository,
                            initialSection = wellnessSection
                        )
                        AppTab.PROGRESS -> ProgressScreen(repository = repository)
                        AppTab.PROFILE -> ProfileHubScreen(
                            repository = repository,
                            onEditProfile = { showEditProfile = true },
                            onOpenSettings = { showSettingsSheet = true },
                            onOpenQuickSearch = { showQuickSearch = true },
                            onOpenVoiceSearch = launchVoiceSearch,
                            onOpenCameraScanner = { openAiHub(1) },
                            onOpenCoach = { openAiHub(0) },
                            onOpenSkincare = { openWellness(0) },
                            onOpenSupps = { openWellness(1) },
                            onOpenTrends = { showTrendsOverlay = true },
                            onOpenWorkouts = { currentTab = AppTab.WORKOUTS },
                            onOpenWellnessHub = { openWellness(2) },
                            onOpenAccountSync = { showAccountSync = true }
                        )
                    }
                }
            }

            // Single Unified Floating Pill Bottom Navigation Dock (zero top navbar!)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            ) {
                if (restTimer.isVisible) {
                    RestTimerBar(
                        state = restTimer,
                        onTogglePause = { repository.toggleRestTimerPause() },
                        onAddSeconds = { repository.adjustRestTimer(it) },
                        onReset = { repository.resetRestTimer() },
                        onDismiss = { repository.dismissRestTimer() }
                    )
                }
                if (showFloatingNav) {
                    val activeSlot = when (currentTab) {
                        AppTab.FOOD -> 0
                        AppTab.WORKOUTS -> 1
                        AppTab.SKINCARE, AppTab.SUPPS -> 3
                        AppTab.PROFILE -> 4
                        else -> 4
                    }
                    FloatingPillBottomNav(
                        activeSlot = activeSlot,
                        displayName = displayName,
                        avatarId = uiPrefs.avatarId,
                        avatarPhotoPath = uiPrefs.avatarPhotoPath,
                        onSelectHome = { currentTab = AppTab.FOOD },
                        onSelectTrain = { currentTab = AppTab.WORKOUTS },
                        onSelectAiHub = { openAiHub(0) },
                        onSelectWellness = { openWellness(wellnessSection) },
                        onSelectProfile = { currentTab = AppTab.PROFILE }
                    )
                }
            }
        }
    }

    if (showEditProfile) {
        EditProfileSheet(
            repository = repository,
            currentName = uiPrefs.displayName,
            currentAvatarId = uiPrefs.avatarId,
            currentPhotoPath = uiPrefs.avatarPhotoPath,
            onDismiss = { showEditProfile = false }
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            syncSubtitle = syncSubtitle,
            onEditProfile = { showEditProfile = true },
            onOpenTheme = { showThemePicker = true },
            onOpenQuickSearch = { showQuickSearch = true },
            onOpenAccountSync = { showAccountSync = true },
            onOpenAbout = { showAboutCredits = true },
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showQuickSearch) {
        QuickSearchBottomSheet(
            foods = allFoods,
            exercises = allExercises,
            onJumpTab = { tab ->
                showAccountSync = false
                showCoach = false
                showTrendsOverlay = false
                if (tab == AppTab.SKINCARE) openWellness(0)
                else if (tab == AppTab.SUPPS) openWellness(1)
                else if (tab == AppTab.PROGRESS) showTrendsOverlay = true
                else currentTab = tab
            },
            onOpenCoach = { openAiHub(0) },
            onOpenWellness = { openWellness(2) },
            onOpenSync = {
                showCoach = false
                showTrendsOverlay = false
                showAccountSync = true
            },
            onDismiss = { showQuickSearch = false }
        )
    }

    if (showThemePicker) {
        ThemeCustomizeDialog(
            current = uiPrefs,
            onDismiss = { showThemePicker = false },
            onSave = { presetName, stepGoal, name ->
                repository.saveUiPrefs(
                    themePresetName = presetName,
                    stepGoal = stepGoal,
                    displayName = name
                )
                showThemePicker = false
            }
        )
    }

    if (showAboutCredits) {
        AboutCreditsDialog(onDismiss = { showAboutCredits = false })
    }

    HealthBuddySplashOverlay(visible = showSplash, onFinished = { showSplash = false })
}
