package com.fitfuel.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.fitfuel.app.data.FitFuelRepository
import com.fitfuel.app.ui.components.RestTimerBar
import com.fitfuel.app.ui.screens.LibraryScreen
import com.fitfuel.app.ui.screens.NutritionScreen
import com.fitfuel.app.ui.screens.ProgressScreen
import com.fitfuel.app.ui.screens.WorkoutsScreen
import com.fitfuel.app.ui.theme.AccentLime
import com.fitfuel.app.ui.theme.AccentLimeDim
import com.fitfuel.app.ui.theme.BgDark
import com.fitfuel.app.ui.theme.FitFuelTheme
import com.fitfuel.app.ui.theme.SurfaceDark
import com.fitfuel.app.ui.theme.TextSecondary
import kotlinx.coroutines.delay

enum class AppTab(val label: String, val icon: ImageVector) {
    NUTRITION("Nutrition", Icons.Rounded.Restaurant),
    WORKOUTS("Workouts", Icons.Rounded.FitnessCenter),
    PROGRESS("Progress", Icons.AutoMirrored.Rounded.ShowChart),
    LIBRARY("Library", Icons.Rounded.MenuBook)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = getRepository(applicationContext)
        setContent {
            FitFuelTheme {
                FitFuelApp(repository = repository)
            }
        }
    }

    companion object {
        @Volatile
        private var instance: FitFuelRepository? = null

        fun getRepository(context: android.content.Context): FitFuelRepository {
            return instance ?: synchronized(this) {
                instance ?: FitFuelRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}

@Composable
fun FitFuelApp(repository: FitFuelRepository) {
    var currentTab by rememberSaveable { mutableStateOf(AppTab.NUTRITION) }
    val restTimer by repository.restTimer.collectAsState()

    // Drive rest timer countdown regardless of active tab
    LaunchedEffect(restTimer.isRunning, restTimer.remainingSeconds) {
        if (restTimer.isRunning && restTimer.remainingSeconds > 0) {
            delay(1000L)
            repository.tickRestTimer()
        }
    }

    Scaffold(
        containerColor = BgDark,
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
                NavigationBar(containerColor = SurfaceDark) {
                    AppTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AccentLime,
                                selectedTextColor = AccentLime,
                                indicatorColor = AccentLimeDim,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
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
            when (currentTab) {
                AppTab.NUTRITION -> NutritionScreen(repository = repository)
                AppTab.WORKOUTS -> WorkoutsScreen(repository = repository)
                AppTab.PROGRESS -> ProgressScreen(repository = repository)
                AppTab.LIBRARY -> LibraryScreen(repository = repository)
            }
        }
    }
}
