package com.example.a216718_rimaniza_lab1

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun ReminderMonitor(vm: WellnessViewModel) {
    val owner = LocalContext.current as? LifecycleOwner
    var active by remember(owner) { mutableStateOf(owner?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) ?: true) }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, _ -> active = owner?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) ?: true }
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }
    var pending by remember { mutableStateOf<List<String>>(emptyList()) }
    val delivered = remember { mutableSetOf<String>() }
    LaunchedEffect(vm.reminders, active) {
        if (!active) return@LaunchedEffect
        while (true) {
            val now = Date()
            val day = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now)
            val time = SimpleDateFormat("HH:mm", Locale.US).format(now)
            vm.reminders.filter { it.enabled && it.time == time }.forEach {
                if (delivered.add("$day:${it.title}:${it.time}")) pending = pending + it.title
            }
            delay(1000)
        }
    }
    if (active && pending.isNotEmpty()) AlertDialog(
        onDismissRequest = { pending = pending.drop(1) },
        title = { Text("WellNest Reminder") },
        text = { Text("Time to ${pending.first().lowercase()}!") },
        confirmButton = { TextButton(onClick = { pending = pending.drop(1) }) { Text("OK") } }
    )
}

@Composable
internal fun ReminderScreen(vm: WellnessViewModel, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TrackerHeader("Daily Reminders", onBack)
        Text("Set a time in 24-hour format (HH:mm). Reminders appear while WellNest is open in the foreground.")
        vm.reminders.forEachIndexed { index, item ->
            var time by remember(item) { mutableStateOf(item.time) }
            var enabled by remember(item) { mutableStateOf(item.enabled) }
            var message by remember { mutableStateOf("") }
            TrackerCard(item.title, LightPink) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Enable reminder", Modifier.weight(1f))
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                OutlinedTextField(time, { time = it; message = "" }, label = { Text("Time (HH:mm)") }, singleLine = true)
                Button(onClick = {
                    val minutes = parseClock(time)
                    if (minutes == null) message = "Enter a valid time, e.g. 09:30."
                    else { vm.saveReminder(index, formatClock(minutes), enabled); message = "Reminder saved." }
                }) { Text("Save Reminder") }
                if (message.isNotEmpty()) Text(message)
            }
        }
    }
}

@Composable
internal fun HistoryScreen(vm: WellnessViewModel, onBack: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Clear history?") }, text = { Text("All saved snapshots will be removed.") }, confirmButton = { TextButton(onClick = { vm.clearHistory(); confirm = false }) { Text("Clear") } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } })
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TrackerHeader("Wellness History", onBack)
        Text("Saved snapshots for this app session. Save a new snapshot from Summary whenever you want to record your progress.")
        if (vm.history.isEmpty()) Text("No snapshots yet.")
        vm.history.forEach { record ->
            val data = record.data
            TrackerCard(SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault()).format(Date(record.timestamp)), LightBlue) {
                Text("Wellness score: ${data.wellnessScore}/100")
                Text("Water: ${data.waterGlasses}/${data.waterGoal} glasses")
                Text("Sleep: ${formatDuration(data.sleepMinutes)}")
                Text("Activity: ${data.steps}/${data.stepGoal} steps")
                Text("Mood: ${data.mood}")
            }
        }
        if (vm.history.isNotEmpty()) OutlinedButton(onClick = { confirm = true }) { Text("Clear History") }
    }
}

@Composable
internal fun RecommendationsScreen(data: WellnessData, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TrackerHeader("Health Recommendations", onBack)
        Text("General wellness suggestions based on your current records and personal goals. Not medical advice.")
        TrackerCard("Water", LightBlue) {
            Text(if (data.waterGlasses < data.waterGoal) "You are below your recorded water goal. Consider taking regular water breaks if appropriate for you." else "You reached your recorded water goal. Keep following your personal hydration needs.")
        }
        TrackerCard("Sleep", LightPink) {
            Text(if (data.sleepMinutes < 480) "Your recorded sleep is below the app's eight-hour reference. Consider a consistent bedtime and a relaxing evening routine." else "Your recorded sleep meets the app's reference. Keep a regular sleep routine that works for you.")
        }
        TrackerCard("Physical Activity", LightBlue) {
            Text(if (data.steps < data.stepGoal) "You are below your step goal. Consider a short walk or gentle movement if suitable for you." else "You reached your step goal. Remember to rest when needed.")
        }
        TrackerCard("Mood", LightPink) {
            Text(when (data.mood) { "Sad" -> "Consider taking a break or talking to someone you trust."; "Okay" -> "Try an enjoyable activity or take a moment to relax."; else -> "Make time for activities that support your well-being." })
        }
    }
}
