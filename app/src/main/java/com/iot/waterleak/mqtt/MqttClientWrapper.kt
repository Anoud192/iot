package com.iot.waterleak.mqtt

import com.hivemq.client.mqtt.MqttClient
import com.hivemq.client.mqtt.datatypes.MqttQos
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.nio.charset.StandardCharsets
import java.util.UUID
import java.util.concurrent.CompletableFuture

enum class ConnectionState { Disconnected, Connecting, Connected, Failed }

data class MqttMessage(val topic: String, val payload: String, val receivedAt: Long)

class MqttClientWrapper {

    private var client: Mqtt3AsyncClient? = null

    private val _state = MutableStateFlow(ConnectionState.Disconnected)
    val state: StateFlow<ConnectionState> = _state

    suspend fun connect(
        host: String,
        port: Int,
        topic: String,
        onMessage: (MqttMessage) -> Unit
    ) {
        disconnect()
        _state.value = ConnectionState.Connecting

        val newClient = MqttClient.builder()
            .useMqttVersion3()
            .identifier("aquaguard-android-" + UUID.randomUUID())
            .serverHost(host)
            .serverPort(port)
            .automaticReconnectWithDefaultConfig()
            .buildAsync()

        client = newClient

        try {
            newClient.connectWith()
                .cleanSession(true)
                .keepAlive(30)
                .send()
                .await()

            newClient.subscribeWith()
                .topicFilter(topic)
                .qos(MqttQos.AT_LEAST_ONCE)
                .callback { publish ->
                    val payload = publish.payload
                        .map { StandardCharsets.UTF_8.decode(it).toString() }
                        .orElse("")
                    onMessage(
                        MqttMessage(
                            topic = publish.topic.toString(),
                            payload = payload,
                            receivedAt = System.currentTimeMillis()
                        )
                    )
                }
                .send()
                .await()

            _state.value = ConnectionState.Connected
        } catch (t: Throwable) {
            _state.value = ConnectionState.Failed
        }
    }

    fun disconnect() {
        try {
            client?.disconnect()
        } catch (_: Throwable) { /* ignore */ }
        client = null
        _state.value = ConnectionState.Disconnected
    }

    private suspend fun <T> CompletableFuture<T>.await(): T =
        suspendCancellableCoroutine { cont ->
            whenComplete { result, throwable ->
                if (throwable != null) cont.resumeWith(Result.failure(throwable))
                else cont.resumeWith(Result.success(result))
            }
            cont.invokeOnCancellation { cancel(true) }
        }
}
