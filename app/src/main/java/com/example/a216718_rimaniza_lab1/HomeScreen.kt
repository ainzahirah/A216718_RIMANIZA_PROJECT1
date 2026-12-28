package com.example.a216718_rimaniza_lab1

import android.os.Bundle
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


@Composable
internal fun HomeScreen(data: WellnessData, displayName: String, openWater: () -> Unit, openSleep: () -> Unit, openMood: () -> Unit, openProfile: () -> Unit, openSteps: () -> Unit, openReminders: () -> Unit, openTips: () -> Unit) {
    var expanded by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("WellNest • Project 1", style = MaterialTheme.typography.labelLarge, color = DarkPink)
                Text("Good Morning,", style = MaterialTheme.typography.bodyLarge, color = Muted)
                Text("$displayName ✨", style = MaterialTheme.typography.headlineMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(Modifier.size(48.dp).clip(CircleShape).background(Blue).clickable(onClick = openProfile), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, "Open profile", tint = Color(0xFF4E7898))
            }
        }
        Spacer(Modifier.height(22.dp))
        Text("Your Well-Being", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(10.dp))
        Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = DeepBlue), elevation = CardDefaults.cardElevation(4.dp)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("TODAY'S SCORE", color = Color.White, fontSize = 13.sp)
                Text("${data.wellnessScore}", color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.Bold)
                Text("Calculated from sleep, water and steps", color = Color.White, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Today's Wellness", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WellnessCard("Sleep", formatDuration(data.sleepMinutes), Icons.Default.Bedtime, R.drawable.sleep,
                "Sleep progress: ${data.sleepProgress}% of 8 hours.", expanded == "Sleep", { expanded = if (expanded == "Sleep") null else "Sleep" }, Modifier.weight(1f), expandedContent = {
                    Button(onClick = openSleep, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)) { Text("Update Sleep", fontSize = 11.sp) }
                })
            WellnessCard("Water", "${data.waterGlasses} / ${data.waterGoal}", Icons.Default.LocalDrink, R.drawable.water,
                "Water progress: ${data.waterProgress}% of your chosen daily goal.", expanded == "Water", { expanded = if (expanded == "Water") null else "Water" }, Modifier.weight(1f), expandedContent = {
                    Button(onClick = openWater, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)) {
                        Text("Update Water", fontSize = 11.sp)
                    }
                })
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WellnessCard("Activity", "${data.steps}", Icons.AutoMirrored.Filled.DirectionsRun, R.drawable.walking,
                "Step progress: ${data.stepProgress}% of your chosen goal.", expanded == "Activity", { expanded = if (expanded == "Activity") null else "Activity" }, Modifier.weight(1f), expandedContent = {
                    Button(onClick = openSteps, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)) {
                        Text("Open Live Step Counter", fontSize = 10.sp)
                    }
                })
            WellnessCard("Mood", data.mood, Icons.Default.Mood, R.drawable.mood,
                "Your recorded mood is ${data.mood}.", expanded == "Mood", { expanded = if (expanded == "Mood") null else "Mood" }, Modifier.weight(1f), expandedContent = {
                    Button(onClick = openMood, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)) {
                        Text("Update Mood", fontSize = 11.sp)
                    }
                })
        }
        Spacer(Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = LightPink), shape = MaterialTheme.shapes.medium) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("💗", fontSize = 26.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Daily Reminder", style = MaterialTheme.typography.titleMedium, color = DarkPink)
                    Text("Set your daily wellness reminders.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = openReminders,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("Manage Reminders", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Button(onClick = openTips, modifier = Modifier.fillMaxWidth()) { Text("Health Recommendations") }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun WellnessCard(
    title: String,
    value: String,
    icon: ImageVector,
    image: Int,
    description: String,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expandedContent: @Composable ColumnScope.() -> Unit = {}
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "Arrow rotation"
    )

    // Flat pastel colors: no shadows, with a subtle outline.
    val backgroundColor = if (LocalWellNestDark.current) MaterialTheme.colorScheme.surfaceVariant else when (title) {
        "Sleep" -> Color(0xFFF1EDFA)
        "Water" -> Color(0xFFEAF3FA)
        "Activity" -> Color(0xFFEAF5EF)
        "Mood" -> Color(0xFFFCE9F0)
        else -> MaterialTheme.colorScheme.surface
    }
    val accentColor = if (LocalWellNestDark.current) MaterialTheme.colorScheme.primary else when (title) {
        "Sleep" -> Color(0xFF8270B4)
        "Water" -> Color(0xFF4E7898)
        "Activity" -> Color(0xFF55866B)
        "Mood" -> DarkPink
        else -> DarkPink
    }

    Card(
        modifier = modifier
            .animateContentSize()
            .clickable(onClick = onClick),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.17f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(19.dp))
                }
                Image(
                    painter = painterResource(image),
                    contentDescription = "$title illustration",
                    modifier = Modifier.size(43.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Spacer(Modifier.height(13.dp))
            Text(title, style = MaterialTheme.typography.labelMedium, color = Muted, maxLines = 1)
            Spacer(Modifier.height(3.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(9.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (expanded) "Less info" else "More info",
                    fontSize = 10.sp,
                    color = accentColor
                )
                Spacer(Modifier.width(3.dp))
                Icon(
                    Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse $title" else "Open $title",
                    tint = accentColor,
                    modifier = Modifier.size(18.dp).rotate(rotation)
                )
            }
            if (expanded) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = accentColor.copy(alpha = 0.18f))
                Spacer(Modifier.height(9.dp))
                Text(description, style = MaterialTheme.typography.bodySmall, color = Muted)
                Spacer(Modifier.height(8.dp))
                expandedContent()
            }
        }
    }
}


