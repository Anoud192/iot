package com.iot.waterleak

import android.app.Application
import com.iot.waterleak.data.AppDatabase
import com.iot.waterleak.data.SettingsRepository
import com.iot.waterleak.mqtt.MqttClientWrapper
import com.iot.waterleak.notification.NotificationHelper

class WaterLeakApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val settings by lazy { SettingsRepository(this) }
    val mqtt by lazy { MqttClientWrapper() }
    val notifier by lazy { NotificationHelper(this) }

    override fun onCreate() {
        super.onCreate()
        notifier.createChannel()
    }
}
