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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.ui.Alignment
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.rememberDrawerState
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.fitfuel.app.ui.components.FitFuelDrawerContent
import com.fitfuel.app.ui.components.FitFuelStickyNavbar
import com.fitfuel.app.ui.components.FloatingPillBottomNav
import com.fitfuel.app.ui.components.QuickSearchBottomSheet
import com.fitfuel.app.ui.components.RestTimerBar
import com.fitfuel.app.ui.components.ThemeCustomizeDialog
import com.fitfuel.app.ui.screens.AccountSyncScreen
import com.fitfuel.app.ui.screens.CoachScreen
import com.fitfuel.app.ui.screens.MealCameraScannerDialog
import com.fitfuel.app.ui.screens.NutritionScreen
import com.fitfuel.app.ui.screens.ProfileHubScreen
import com.fitfuel.app.ui.screens.ProgressScreen
import com.fitfuel.app.ui.screens.SkincareScreen
import com.fitfuel.app.ui.screens.SupplementsScreen
import com.fitfuel.app.ui.screens.WelcomeSignInScreen
import com.fitfuel.app.ui.screens.WellnessHubScreen
import com.fitfuel.app.ui.screens.WorkoutsScreen
import com.fitfuel.app.ui.theme.FitColors
import com.fitfuel.app.ui.theme.FitFuelTheme
import com.fitfuel.app.ui.theme.FitFuelThemePreset
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AppTab(val label: String, val icon: ImageVector) {
    FOOD("Today", Icons.Rounded.Restaurant),
    WORKOUTS("Train", Icons.Rounded.FitnessCenter),
    SKINCARE("Skin", Icons.Rounded.FaceRetouchingNatural),
    SUPPS("Supps", Icons.Rounded.Medication),
    PROGRESS("Trends", Icons.AutoMirrored.Rounded.ShowChart),
    PROFILE("Profile", Icons.Rounded.Person)
}

private data class NavDestination(
    val tab: AppTab,
    val overlay: Int // 0 = tab, 1 = wellness hub, 2 = account & sync, 3 = coach
) {
    val sortOrder: Int get() = when (overlay) {
        1 -> 5
        2 -> 6
        3 -> 7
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
    var showWellnessHub by rememberSaveable { mutableStateOf(false) }
    var showAccountSync by rememberSaveable { mutableStateOf(false) }
    var showCoach by rememberSaveable { mutableStateOf(false) }
    var showQuickSearch by remember { mutableStateOf(false) }
    var showGlobalMealCamera by remember { mutableStateOf(false) }
    var showAboutCredits by remember { mutableStateOf(false) }
    var showThemePicker by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val allFoods by repository.foods.collectAsState()
    val allExercises by repository.exercises.collectAsState()

    // Trigger counters so the single context-aware CTA in the sticky navbar drives each screen
    var foodCtaTrigger by remember { mutableIntStateOf(0) }
    var workoutCtaTrigger by remember { mutableIntStateOf(0) }
    var skinCtaTrigger by remember { mutableIntStateOf(0) }
    var suppsCtaTrigger by remember { mutableIntStateOf(0) }
    var progressCtaTrigger by remember { mutableIntStateOf(0) }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val uiPrefs by repository.uiPrefs.collectAsState()
    val restTimer by repository.restTimer.collectAsState()
    val waterMlToday by repository.waterMlToday.collectAsState()
    val waterGoalMl by repository.waterGoalMl.collectAsState()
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

    val (ctaLabel, ctaIcon) = when {
        showWellnessHub || showAccountSync || showCoach -> "Today" to Icons.Rounded.Home
        currentTab == AppTab.FOOD -> "Meal" to Icons.Rounded.Add
        currentTab == AppTab.WORKOUTS -> "Start" to Icons.Rounded.PlayArrow
        currentTab == AppTab.SKINCARE -> "Scan" to Icons.Rounded.CameraAlt
        currentTab == AppTab.SUPPS -> "Add" to Icons.Rounded.Add
        else -> "Log" to Icons.Rounded.Add
    }

    if (showWelcomeScreen) {
        WelcomeSignInScreen(
            repository = repository,
            isCloudConfigured = syncState.isConfigured,
            onContinue = { repository.completeOnboarding() }
        )
        return
    }

    // Predictive back gesture & system back support across overlays and tabs
    BackHandler(enabled = drawerState.isOpen || showCoach || showWellnessHub || showAccountSync || currentTab != AppTab.FOOD) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            showCoach -> showCoach = false
            showWellnessHub -> showWellnessHub = false
            showAccountSync -> showAccountSync = false
            currentTab != AppTab.FOOD -> currentTab = AppTab.FOOD
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = Color.Transparent) {
                FitFuelDrawerContent(
                    currentTab = currentTab,
                    isWellnessHubOpen = showWellnessHub,
                    isAccountSyncOpen = showAccountSync,
                    isCoachOpen = showCoach,
                    syncSubtitle = syncSubtitle,
                    waterMlToday = waterMlToday,
                    waterGoalMl = waterGoalMl,
                    onSelectTab = { tab ->
                        showWellnessHub = false
                        showAccountSync = false
                        showCoach = false
                        currentTab = tab
                        scope.launch { drawerState.close() }
                    },
                    onOpenWellnessHub = {
                        showAccountSync = false
                        showCoach = false
                        showWellnessHub = true
                        scope.launch { drawerState.close() }
                    },
                    onOpenCoach = {
                        showAccountSync = false
                        showWellnessHub = false
                        showCoach = true
                        scope.launch { drawerState.close() }
                    },
                    onOpenQuickSearch = {
                        scope.launch { drawerState.close() }
                        showQuickSearch = true
                    },
                    onOpenAccountSync = {
                        showWellnessHub = false
                        showCoach = false
                        showAccountSync = true
                        scope.launch { drawerState.close() }
                    },
                    onOpenThemePicker = {
                        scope.launch { drawerState.close() }
                        showThemePicker = true
                    },
                    onOpenAboutCredits = {
                        scope.launch { drawerState.close() }
                        showAboutCredits = true
                    },
                    onCloseDrawer = { scope.launch { drawerState.close() } }
                )
            }
        }
    ) {
        Scaffold(
            containerColor = FitColors.bg,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 86.dp)
                )
            },
            topBar = {
                val isEdgeToEdgeTab = !showWellnessHub && !showAccountSync && !showCoach &&
                    (currentTab == AppTab.FOOD || currentTab == AppTab.PROFILE)
                if (!isEdgeToEdgeTab && !showCoach) {
                    FitFuelStickyNavbar(
                        currentTab = currentTab,
                        primaryCtaLabel = ctaLabel,
                        primaryCtaIcon = ctaIcon,
                        isDrawerOpen = drawerState.isOpen,
                        onLogoClick = {
                            showWellnessHub = false
                            showAccountSync = false
                            showCoach = false
                            currentTab = AppTab.FOOD
                        },
                        onSelectTab = { tab ->
                            showWellnessHub = false
                            showAccountSync = false
                            showCoach = false
                            currentTab = tab
                        },
                        onPrimaryCtaClick = {
                            when {
                                showWellnessHub || showAccountSync || showCoach -> {
                                    showWellnessHub = false
                                    showAccountSync = false
                                    showCoach = false
                                    currentTab = AppTab.FOOD
                                }
                                currentTab == AppTab.FOOD -> foodCtaTrigger++
                                currentTab == AppTab.WORKOUTS -> workoutCtaTrigger++
                                currentTab == AppTab.SKINCARE -> skinCtaTrigger++
                                currentTab == AppTab.SUPPS -> suppsCtaTrigger++
                                currentTab == AppTab.PROGRESS -> progressCtaTrigger++
                                currentTab == AppTab.PROFILE -> showThemePicker = true
                            }
                        },
                        onMenuClick = {
                            scope.launch {
                                if (drawerState.isOpen) drawerState.close() else drawerState.open()
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            val showFloatingNav = !showCoach && !showAccountSync && !showWellnessHub
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val currentOverlay = when {
                    showCoach -> 3
                    showAccountSync -> 2
                    showWellnessHub -> 1
                    else -> 0
                }
                AnimatedContent(
                    targetState = NavDestination(currentTab, currentOverlay),
                    transitionSpec = {
                        val forward = targetState.sortOrder >= initialState.sortOrder
                        val slideIn = slideInHorizontally(animationSpec = tween(260)) { fullW ->
                            if (forward) fullW / 6 else -fullW / 6
                        } + fadeIn(animationSpec = tween(240))
                        val slideOut = slideOutHorizontally(animationSpec = tween(220)) { fullW ->
                            if (forward) -fullW / 8 else fullW / 8
                        } + fadeOut(animationSpec = tween(180))
                        slideIn togetherWith slideOut
                    },
                    label = "nav_transition"
                ) { dest ->
                    when (dest.overlay) {
                        1 -> WellnessHubScreen(repository = repository, onBack = { showWellnessHub = false })
                        2 -> AccountSyncScreen(repository = repository, onBack = { showAccountSync = false })
                        3 -> CoachScreen(repository = repository, onBack = { showCoach = false })
                        else -> when (dest.tab) {
                            AppTab.FOOD -> NutritionScreen(
                                repository = repository,
                                onRequestStepPermission = requestStepPermission,
                                onOpenFitApp = { syncOrConnectGoogleFit() },
                                ctaTrigger = foodCtaTrigger,
                                onOpenWellnessHub = { showWellnessHub = true },
                                onOpenCoach = { showCoach = true },
                                onOpenQuickSearch = { showQuickSearch = true },
                                onOpenVoiceSearch = launchVoiceSearch,
                                onOpenCameraScanner = { showGlobalMealCamera = true },
                                onOpenTrain = { currentTab = AppTab.WORKOUTS },
                                onOpenSkincare = { currentTab = AppTab.SKINCARE },
                                onOpenSupps = { currentTab = AppTab.SUPPS },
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
                            AppTab.WORKOUTS -> WorkoutsScreen(
                                repository = repository,
                                ctaTrigger = workoutCtaTrigger
                            )
                            AppTab.SKINCARE -> SkincareScreen(
                                repository = repository,
                                ctaTrigger = skinCtaTrigger
                            )
                            AppTab.SUPPS -> SupplementsScreen(
                                repository = repository,
                                ctaTrigger = suppsCtaTrigger
                            )
                            AppTab.PROGRESS -> ProgressScreen(
                                repository = repository,
                                ctaTrigger = progressCtaTrigger
                            )
                            AppTab.PROFILE -> ProfileHubScreen(
                                repository = repository,
                                onOpenMenu = { scope.launch { drawerState.open() } },
                                onOpenSettings = { showThemePicker = true },
                                onOpenQuickSearch = { showQuickSearch = true },
                                onOpenVoiceSearch = launchVoiceSearch,
                                onOpenCameraScanner = { showGlobalMealCamera = true },
                                onOpenCoach = { showCoach = true },
                                onOpenSkincare = { currentTab = AppTab.SKINCARE },
                                onOpenSupps = { currentTab = AppTab.SUPPS },
                                onOpenTrends = { currentTab = AppTab.PROGRESS },
                                onOpenWorkouts = { currentTab = AppTab.WORKOUTS },
                                onOpenWellnessHub = { showWellnessHub = true },
                                onOpenAccountSync = { showAccountSync = true }
                            )
                        }
                    }
                }

                // Bottom Overlay: Rest Timer (if active) + Instagram-style Floating Pill Bottom Nav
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
                            AppTab.PROFILE -> 4
                            else -> 4
                        }
                        val avatarInitial = uiPrefs.displayName
                            .ifBlank { syncState.userEmail?.substringBefore("@") ?: "H" }
                            .take(1)
                            .uppercase()
                        FloatingPillBottomNav(
                            activeSlot = activeSlot,
                            userInitial = avatarInitial,
                            onSelectHome = { currentTab = AppTab.FOOD },
                            onSelectTrain = { currentTab = AppTab.WORKOUTS },
                            onSelectCamera = { showGlobalMealCamera = true },
                            onSelectCoach = { showCoach = true },
                            onSelectProfile = { currentTab = AppTab.PROFILE }
                        )
                    }
                }
            }
        }
    }

    if (showGlobalMealCamera) {
        MealCameraScannerDialog(
            repository = repository,
            onDismiss = { showGlobalMealCamera = false },
            onLogged = { summary ->
                showGlobalMealCamera = false
                Toast.makeText(context, summary, Toast.LENGTH_LONG).show()
            }
        )
    }

    if (showQuickSearch) {
        QuickSearchBottomSheet(
            foods = allFoods,
            exercises = allExercises,
            onJumpTab = { tab ->
                showWellnessHub = false
                showAccountSync = false
                showCoach = false
                currentTab = tab
            },
            onOpenCoach = {
                showWellnessHub = false
                showAccountSync = false
                showCoach = true
            },
            onOpenWellness = {
                showCoach = false
                showAccountSync = false
                showWellnessHub = true
            },
            onOpenSync = {
                showCoach = false
                showWellnessHub = false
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
}
