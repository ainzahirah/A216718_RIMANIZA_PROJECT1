package com.example.a216718_rimaniza_lab1

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class WellnessViewModel : ViewModel() {

    var sleep by mutableStateOf(SleepData())
        private set
    fun saveSleep(startMinutes: Int, endMinutes: Int) {
        if ((startMinutes in 0..1439) && (endMinutes in 0..1439) && (startMinutes != endMinutes)) {
            sleep = sleep.copy(sleepStartMinutes = startMinutes, wakeMinutes = endMinutes)
        }
    }

    var water by mutableStateOf(WaterData())
        private set
    fun addWater() {
        if (water.waterGlasses >= 1000) return
        water = water.copy(waterGlasses = water.waterGlasses + 1)
        waterRecords += WaterRecord(water.waterGlasses)
    }
    fun removeWater() { if (water.waterGlasses > 0) { water = water.copy(waterGlasses = water.waterGlasses - 1); waterRecords = waterRecords.dropLast(1) } }
    fun resetWater() { water = water.copy(waterGlasses = 0); waterRecords = emptyList() }
    fun saveWaterGoal(goal: Int) { if (goal > 0) water = water.copy(waterGoal = goal) }

    var activity by mutableStateOf(ActivityData())
        private set
    var trackingActive by mutableStateOf(value = false)
        private set
    private var previousReading: Long? = null
    fun startTracking() { trackingActive = true; previousReading = null }
    fun pauseTracking() { trackingActive = false; previousReading = null }
    fun resetTracking() { trackingActive = false; previousReading = null; activity = activity.copy(steps = 0) }
    fun onSensorSteps(cumulativeSteps: Long) {
        if (!trackingActive) { previousReading = null; return }
        val prior = previousReading
        previousReading = cumulativeSteps
        if (prior != null && cumulativeSteps >= prior) {
            val delta = (cumulativeSteps - prior).coerceAtMost(100000)
            activity = activity.copy(steps = (activity.steps.toLong() + delta).coerceAtMost(Int.MAX_VALUE.toLong()).toInt())
        }
    }
    fun saveStepGoal(goal: Int) { if (goal > 0) activity = activity.copy(stepGoal = goal) }

    var moodData by mutableStateOf(MoodData())
        private set
    fun saveMood(mood: String) { if (mood in listOf("Happy", "Okay", "Sad")) moodData = moodData.copy(mood = mood) }
    var profile by mutableStateOf(ProfileData())
        private set
    fun saveProfile(name: String, activityLevel: String, about: String) {
        if (name.isNotBlank()) profile = ProfileData(name, activityLevel, about)
    }

    var waterRecords by mutableStateOf<List<WaterRecord>>(emptyList())
        private set
    val wellness get() = WellnessData(sleep, water, activity, moodData)
    var darkMode by mutableStateOf(value = false)
        private set
    fun changeTheme(enabled: Boolean) { darkMode = enabled }

    var reminders by mutableStateOf(
        listOf(
            DailyReminder("Drink water", "09:00"),
            DailyReminder("Exercise", "17:00"),
            DailyReminder("Prepare for sleep", "22:00"),
        ),
    )
        private set
    fun saveReminder(index: Int, time: String, enabled: Boolean) {
        if (index !in reminders.indices || parseClock(time) == null) return
        reminders = reminders.mapIndexed { i, item ->
            if (i == index) item.copy(time = time, enabled = enabled) else item
        }
    }
    var history by mutableStateOf<List<WellnessHistory>>(emptyList())
        private set
    fun saveHistory() {
        history = listOf(WellnessHistory(System.currentTimeMillis(), wellness)) + history
    }
    fun clearHistory() { history = emptyList() }
}
