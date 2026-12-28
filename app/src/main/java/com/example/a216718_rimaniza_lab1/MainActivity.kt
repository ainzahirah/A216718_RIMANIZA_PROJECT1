package com.example.a216718_rimaniza_lab1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.a216718_rimaniza_lab1.ui.theme.WellNestTheme

class MainActivity : ComponentActivity() {
    private val wellnessViewModel: WellnessViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WellNestAdaptiveTheme(wellnessViewModel.darkMode) {
                WellNestApp(wellnessViewModel)
            }
        }
    }
}

// Lecture 5: each screen has a unique route; Home is the fixed start destination.
object WellNestRoutes {
    const val REMINDERS = "reminders"
    const val HISTORY = "history"
    const val TIPS = "tips"
    const val HOME = "home"
    const val SUMMARY = "summary"
    const val PROFILE = "profile"
    const val STEPS = "steps"
    const val WATER_TRACKER = "water_tracker"
    const val SLEEP_TRACKER = "sleep_tracker"
    const val MOOD_TRACKER = "mood_tracker"
}

@Composable
fun WellNestApp(
    vm: WellnessViewModel
) {
    val wellness = vm.wellness
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route ?: WellNestRoutes.HOME

    ReminderMonitor(vm)
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            // Individual tracker pages show only their own interface and Back button.
            if (currentRoute !in listOf(WellNestRoutes.REMINDERS, WellNestRoutes.HISTORY, WellNestRoutes.TIPS, WellNestRoutes.WATER_TRACKER, WellNestRoutes.SLEEP_TRACKER, WellNestRoutes.MOOD_TRACKER, WellNestRoutes.STEPS)) {
            Surface(shadowElevation = 5.dp, color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    NavButton("Home", Icons.Default.Home, currentRoute == WellNestRoutes.HOME) {
                        navigateToTab(navController, WellNestRoutes.HOME)
                    }
                    NavButton("Summary", Icons.Default.Assessment, currentRoute == WellNestRoutes.SUMMARY) {
                        navigateToTab(navController, WellNestRoutes.SUMMARY)
                    }
                    NavButton("Profile", Icons.Default.Person, currentRoute == WellNestRoutes.PROFILE) {
                        navigateToTab(navController, WellNestRoutes.PROFILE)
                    }
                }
            }
            }
        }
    ) { padding ->
        // NavHost is the container; composable() defines each destination.
        NavHost(
            navController = navController,
            startDestination = WellNestRoutes.HOME,
            modifier = Modifier.padding(padding)
        ) {
            composable(WellNestRoutes.HOME) {
                HomeScreen(
                    data = wellness,
                    displayName = vm.profile.name,
                    openWater = { navController.navigate(WellNestRoutes.WATER_TRACKER) },
                    openSleep = { navController.navigate(WellNestRoutes.SLEEP_TRACKER) },
                    openMood = { navController.navigate(WellNestRoutes.MOOD_TRACKER) },
                    openProfile = { navigateToTab(navController, WellNestRoutes.PROFILE) },
                    openSteps = { navController.navigate(WellNestRoutes.STEPS) },
                    openReminders = { navController.navigate(WellNestRoutes.REMINDERS) },
                    openTips = { navController.navigate(WellNestRoutes.TIPS) }
                )
            }
            composable(WellNestRoutes.WATER_TRACKER) {
                WaterTrackerScreen(vm, onBack = { navController.popBackStack() })
            }
            composable(WellNestRoutes.SLEEP_TRACKER) {
                SleepTrackerScreen(vm, onBack = { navController.popBackStack() })
            }
            composable(WellNestRoutes.MOOD_TRACKER) {
                MoodTrackerScreen(vm, onBack = { navController.popBackStack() })
            }
            composable(WellNestRoutes.SUMMARY) {
                SummaryScreen(wellness, vm.waterRecords, onSaveHistory = vm::saveHistory, openHistory = { navController.navigate(WellNestRoutes.HISTORY) })
            }
            composable(WellNestRoutes.PROFILE) {
                ProfileScreen(vm, wellness, onBack = {
                    // Up behaves like Back; do not close the app.
                    if (!navController.popBackStack()) {
                        navigateToTab(navController, WellNestRoutes.HOME)
                    }
                })
            }
            composable(WellNestRoutes.REMINDERS) { ReminderScreen(vm) { navController.popBackStack() } }
            composable(WellNestRoutes.HISTORY) { HistoryScreen(vm) { navController.popBackStack() } }
            composable(WellNestRoutes.TIPS) { RecommendationsScreen(wellness) { navController.popBackStack() } }
            composable(WellNestRoutes.STEPS) {
                StepCounterScreen(vm, onBack = { navController.popBackStack() })
            }
        }
    }
}

// Bottom tabs: prevent duplicates and preserve their UI state.
private fun navigateToTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(WellNestRoutes.HOME) { saveState = false }
        launchSingleTop = true
        restoreState = false
    }
}

@Composable
private fun NavButton(label: String, icon: ImageVector, selected: Boolean, click: () -> Unit) {
    Column(
        modifier = Modifier.width(90.dp).clickable(onClick = click).padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = if (selected) MaterialTheme.colorScheme.primary else Muted)
        Text(
            label,
            fontSize = 12.sp,
            color = if (selected) MaterialTheme.colorScheme.primary else Muted,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
