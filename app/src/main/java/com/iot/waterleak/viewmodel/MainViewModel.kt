package com.iot.waterleak.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.iot.waterleak.WaterLeakApp
import com.iot.waterleak.data.AppSettings
import com.iot.waterleak.data.LeakEvent
import com.iot.waterleak.data.Reading
import com.iot.waterleak.mqtt.ConnectionState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.random.Random

data class DashboardState(
    val moisture: Int = 0,
    val isLeak: Boolean = false,
    val lastUpdate: Long = 0L,
    val sensorId: String = "sensor-01"
)

class MainViewModel(private val app: WaterLeakApp) : ViewModel() {

    private val _dashboard = MutableStateFlow(DashboardState())
    val dashboard: StateFlow<DashboardState> = _dashboard.asStateFlow()

    val connection: StateFlow<ConnectionState> = app.mqtt.state

    val settings: StateFlow<AppSettings> = app.settings.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings.Default
    )

    val history: StateFlow<List<LeakEvent>> = app.database.leakEventDao().observeAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    /** Last 60 readings, oldest first, for the dashboard sparkline. */
    val recentReadings: StateFlow<List<Int>> = app.database.readingDao()
        .observeRecent(60)
        .map { rows -> rows.asReversed().map { it.moisture } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val readingCount: StateFlow<Int> = MutableStateFlow(0).also { flow ->
        viewModelScope.launch {
            while (true) {
                flow.value = app.database.readingDao().count()
                delay(5_000)
            }
        }
    }.asStateFlow()

    private var demoJob: Job? = null
    private var lastAlertAt: Long = 0L

    init {
        viewModelScope.launch {
            val current = app.settings.settingsFlow.first()
            startWithSettings(current)
        }
    }

    fun reconnect() {
        viewModelScope.launch {
            val current = app.settings.settingsFlow.first()
            startWithSettings(current)
        }
    }

    fun updateSettings(new: AppSettings) {
        viewModelScope.launch {
            app.settings.update(new)
            startWithSettings(new)
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            val current = app.settings.settingsFlow.first()
            app.settings.update(current.copy(language = code))
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            app.database.leakEventDao().clearAll()
            app.database.readingDao().clearAll()
        }
    }

    fun simulateLeak() {
        val current = settings.value
        val reading = (current.threshold + Random.nextInt(150, 400)).coerceAtMost(1023)
        handleReading(reading, current.threshold, sensorId = current.simulatedSensorId())
    }

    fun testNotification() {
        val current = settings.value
        app.notifier.showLeakAlert(current.threshold + 100)
    }

    fun adjustThreshold(newThreshold: Int) {
        viewModelScope.launch {
            val current = app.settings.settingsFlow.first()
            app.settings.update(current.copy(threshold = newThreshold.coerceIn(0, 1023)))
        }
    }

    private fun AppSettings.simulatedSensorId(): String =
        if (demoMode) "demo-sensor" else "sensor-01"

    private fun startWithSettings(s: AppSettings) {
        demoJob?.cancel()
        app.mqtt.disconnect()
        if (s.demoMode) {
            startDemoStream(s.threshold)
        } else {
            viewModelScope.launch {
                app.mqtt.connect(s.brokerHost, s.brokerPort, s.topic) { msg ->
                    handlePayload(msg.payload, s.threshold)
                }
            }
        }
    }

    private fun startDemoStream(threshold: Int) {
        demoJob = viewModelScope.launch {
            val baseline = 240
            while (true) {
                val noisy = baseline + Random.nextInt(-40, 40)
                val isLeakBurst = Random.nextInt(0, 100) < 5
                val reading = if (isLeakBurst) Random.nextInt(threshold, 1023) else noisy
                handleReading(reading, threshold, sensorId = "demo-sensor")
                delay(1200)
            }
        }
    }

    private fun handlePayload(payload: String, threshold: Int) {
        val trimmed = payload.trim()
        val (reading, sensorId) = try {
            val json = JSONObject(trimmed)
            val r = json.optInt("moisture", -1).takeIf { it >= 0 }
                ?: json.optInt("value", -1).takeIf { it >= 0 }
                ?: trimmed.toIntOrNull() ?: return
            val id = json.optString("sensorId", "sensor-01")
            r to id
        } catch (_: Throwable) {
            (trimmed.toIntOrNull() ?: return) to "sensor-01"
        }
        handleReading(reading, threshold, sensorId)
    }

    private fun handleReading(reading: Int, threshold: Int, sensorId: String) {
        val isLeak = reading >= threshold
        val now = System.currentTimeMillis()

        _dashboard.value = DashboardState(
            moisture = reading,
            isLeak = isLeak,
            lastUpdate = now,
            sensorId = sensorId
        )

        viewModelScope.launch {
            app.database.readingDao().insert(
                Reading(
                    timestamp = now,
                    sensorId = sensorId,
                    moisture = reading,
                    threshold = threshold,
                    isLeak = isLeak
                )
            )
            // Cap the local table so it doesn't grow forever.
            app.database.readingDao().trimToLast(2_000)
        }

        if (isLeak && now - lastAlertAt > MIN_ALERT_INTERVAL_MS) {
            lastAlertAt = now
            app.notifier.showLeakAlert(reading)
            val severity = severityFor(reading, threshold)
            viewModelScope.launch {
                app.database.leakEventDao().insert(
                    LeakEvent(
                        timestamp = now,
                        moistureLevel = reading,
                        severity = severity,
                        sensorId = sensorId
                    )
                )
            }
        }
    }

    private fun severityFor(reading: Int, threshold: Int): String {
        val excess = reading - threshold
        return when {
            excess > 250 -> "Critical"
            excess > 100 -> "High"
            else -> "Warning"
        }
    }

    override fun onCleared() {
        super.onCleared()
        app.mqtt.disconnect()
        demoJob?.cancel()
    }

    companion object {
        private const val MIN_ALERT_INTERVAL_MS = 30_000L
    }
}

class MainViewModelFactory(private val app: WaterLeakApp) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return MainViewModel(app) as T
    }
}
