package com.example.a216718_rimaniza_lab1

import android.annotation.SuppressLint
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.a216718_rimaniza_lab1.ui.theme.WellNestTheme


@SuppressLint("InlinedApi", "NewApi")
@Composable
internal fun StepCounterScreen(vm: WellnessViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val sensorManager = remember(context) { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val sensor = remember(sensorManager) { sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) }
    var permissionGranted by remember {
        mutableStateOf(Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionGranted = granted
    }
    // Sensor reading is captured only when screen is in foreground.
    DisposableEffect(sensorManager, sensor, permissionGranted) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_STEP_COUNTER) vm.onSensorSteps(event.values[0].toLong())
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        val registered = sensor != null && permissionGranted &&
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        onDispose {
            if (registered) sensorManager.unregisterListener(listener)
            vm.pauseTracking()
        }
    }
    var goalText by remember(vm.activity.stepGoal) { mutableStateOf(vm.activity.stepGoal.toString()) }
    var confirmGoal by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val steps = vm.activity.steps
    val goal = vm.activity.stepGoal
    val percent = vm.activity.stepProgress
    if (confirmGoal) {
        AlertDialog(onDismissRequest = { confirmGoal = false },
            title = { Text("Confirm step goal") },
            text = { Text("Save your daily step goal as $goalText steps?") },
            confirmButton = { TextButton(onClick = {
                goalText.toIntOrNull()?.let(vm::saveStepGoal)
                confirmGoal = false
            }) { Text("Confirm") } },
            dismissButton = { TextButton(onClick = { confirmGoal = false }) { Text("Cancel") } })
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Step Tracker", style = MaterialTheme.typography.headlineMedium)
        }
        Card(colors = CardDefaults.cardColors(containerColor = LightPink),
            shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("LIVE WALKING SESSION", style = MaterialTheme.typography.titleMedium, color = DarkPink)
                Spacer(Modifier.height(12.dp))
                Icon(Icons.AutoMirrored.Filled.DirectionsRun, "Walking", Modifier.size(76.dp), tint = DeepBlue)
                Text("$steps", fontSize = 60.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("steps recorded", color = Muted)
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxWidth())
                Text("$percent% of $goal-step goal", color = Muted)
                Spacer(Modifier.height(8.dp))
                Text("Estimated distance: ${"%.2f".format(steps * 0.7 / 1000.0)} km", color = Ink)
                Text("Estimate uses 0.70 m per step; not GPS distance.", fontSize = 11.sp, color = Muted)
            }
        }
        if (sensor == null) {
            Text("This phone does not have a step-counter sensor. Automatic tracking is unavailable.", color = MaterialTheme.colorScheme.error)
        } else if (!permissionGranted) {
            Text("Physical Activity permission is needed to count steps.")
            Button(onClick = { permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION) }) { Text("Allow Physical Activity") }
        } else {
            Text(if (vm.trackingActive) "Tracking: ON (keep this page open)" else "Tracking: PAUSED", color = DeepBlue)
            Button(onClick = { if (vm.trackingActive) vm.pauseTracking() else vm.startTracking() },
                modifier = Modifier.fillMaxWidth()) { Text(if (vm.trackingActive) "Pause Tracking" else "Start / Resume Tracking") }
            OutlinedButton(onClick = { vm.resetTracking() }, modifier = Modifier.fillMaxWidth()) { Text("Reset Session") }
        }
        Card(colors = CardDefaults.cardColors(containerColor = LightBlue), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Set Step Goal", style = MaterialTheme.typography.titleMedium)
                NumberField("Target steps", goalText) { goalText = it }
                if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
                Button(onClick = {
                    val value = goalText.toIntOrNull()
                    if (value == null || value <= 0) error = "Enter a goal greater than zero."
                    else { error = ""; confirmGoal = true }
                }, modifier = Modifier.fillMaxWidth()) { Text("Save Goal") }
            }
        }
        Text("Sensor steps are counted only during an active foreground session. Counts may update with a delay. The session resets if the app process is terminated; this is not a full-day pedometer.",
            fontSize = 12.sp, color = Muted)
    }
}

