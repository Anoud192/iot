package com.iot.waterleak.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "aquaguard_settings")

data class AppSettings(
    val brokerHost: String,
    val brokerPort: Int,
    val topic: String,
    val threshold: Int,
    val demoMode: Boolean,
    val language: String
) {
    companion object {
        val Default = AppSettings(
            brokerHost = "broker.hivemq.com",
            brokerPort = 1883,
            topic = "aquaguard/leak/sensor1",
            threshold = 600,
            demoMode = true,
            language = "en"
        )
    }
}

class SettingsRepository(private val context: Context) {

    private object Keys {
        val Host = stringPreferencesKey("broker_host")
        val Port = intPreferencesKey("broker_port")
        val Topic = stringPreferencesKey("topic")
        val Threshold = intPreferencesKey("threshold")
        val Demo = booleanPreferencesKey("demo_mode")
        val Language = stringPreferencesKey("language")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            brokerHost = prefs[Keys.Host] ?: AppSettings.Default.brokerHost,
            brokerPort = prefs[Keys.Port] ?: AppSettings.Default.brokerPort,
            topic = prefs[Keys.Topic] ?: AppSettings.Default.topic,
            threshold = prefs[Keys.Threshold] ?: AppSettings.Default.threshold,
            demoMode = prefs[Keys.Demo] ?: AppSettings.Default.demoMode,
            language = prefs[Keys.Language] ?: AppSettings.Default.language
        )
    }

    suspend fun update(settings: AppSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.Host] = settings.brokerHost
            prefs[Keys.Port] = settings.brokerPort
            prefs[Keys.Topic] = settings.topic
            prefs[Keys.Threshold] = settings.threshold
            prefs[Keys.Demo] = settings.demoMode
            prefs[Keys.Language] = settings.language
        }
    }
}
