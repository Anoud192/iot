package com.iot.waterleak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iot.waterleak.R
import com.iot.waterleak.mqtt.ConnectionState
import com.iot.waterleak.ui.components.InfoChip
import com.iot.waterleak.ui.components.MoistureGauge
import com.iot.waterleak.ui.components.MoistureSparkline
import com.iot.waterleak.ui.components.StatusCard
import com.iot.waterleak.ui.theme.AquaBlue
import com.iot.waterleak.ui.theme.DeepOcean
import com.iot.waterleak.ui.theme.LeakRed
import com.iot.waterleak.ui.theme.SafeGreen
import com.iot.waterleak.viewmodel.DashboardState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    state: DashboardState,
    connection: ConnectionState,
    threshold: Int,
    demoMode: Boolean,
    recentReadings: List<Int>,
    storedRows: Int,
    onReconnect: () -> Unit,
    onSimulateLeak: () -> Unit,
    onTestNotification: () -> Unit,
    onThresholdChange: (Int) -> Unit
) {
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
    ) {
        DashboardHeader(
            connection = connection,
            demoMode = demoMode,
            storedRows = storedRows
        )

        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(16.dp))

            StatusCard(
                isLeak = state.isLeak,
                statusText = stringResource(
                    if (state.isLeak) R.string.status_leak else R.string.status_safe
                ),
                subtitle = stringResource(
                    if (state.isLeak) R.string.status_leak_sub else R.string.status_safe_sub
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                MoistureGauge(
                    value = state.moisture,
                    threshold = threshold,
                    isLeak = state.isLeak
                )
            }

            Text(
                text = stringResource(R.string.moisture_label),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoChip(
                    label = stringResource(R.string.threshold),
                    value = threshold.toString(),
                    modifier = Modifier.weight(1f)
                )
                InfoChip(
                    label = stringResource(R.string.sensor),
                    value = state.sensorId,
                    accent = AquaBlue,
                    modifier = Modifier.weight(1f)
                )
                InfoChip(
                    label = stringResource(R.string.updated),
                    value = if (state.lastUpdate == 0L) "—" else formatTime(state.lastUpdate),
                    accent = DeepOcean,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            ThresholdSlider(threshold = threshold, onChange = onThresholdChange)

            Spacer(modifier = Modifier.height(20.dp))

            RecentReadingsCard(readings = recentReadings, threshold = threshold)

            Spacer(modifier = Modifier.height(20.dp))

            ActionRow(
                onReconnect = onReconnect,
                onSimulate = onSimulateLeak,
                onTestNotification = onTestNotification
            )

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun DashboardHeader(
    connection: ConnectionState,
    demoMode: Boolean,
    storedRows: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(colors = listOf(DeepOcean, AquaBlue)))
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column {
            Text(
                text = stringResource(R.string.app_name),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp
            )
            Text(
                text = stringResource(R.string.app_subtitle),
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillTag(
                    text = when (connection) {
                        ConnectionState.Connected -> stringResource(R.string.connection_connected)
                        ConnectionState.Connecting -> stringResource(R.string.connection_connecting)
                        ConnectionState.Failed -> stringResource(R.string.connection_failed)
                        ConnectionState.Disconnected ->
                            if (demoMode) stringResource(R.string.connection_demo)
                            else stringResource(R.string.connection_offline)
                    },
                    background = when (connection) {
                        ConnectionState.Connected -> SafeGreen
                        ConnectionState.Failed -> LeakRed
                        else -> Color.White.copy(alpha = 0.25f)
                    }
                )
                PillTag(
                    text = stringResource(R.string.local_db_count, storedRows),
                    background = Color.White.copy(alpha = 0.25f)
                )
            }
        }
    }
}

@Composable
private fun ThresholdSlider(threshold: Int, onChange: (Int) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.threshold),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = threshold.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepOcean,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = threshold.toFloat(),
                onValueChange = { onChange(it.toInt()) },
                valueRange = 0f..1023f,
                steps = 0,
                colors = SliderDefaults.colors(
                    thumbColor = DeepOcean,
                    activeTrackColor = AquaBlue
                )
            )
        }
    }
}

@Composable
private fun RecentReadingsCard(readings: List<Int>, threshold: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Storage, contentDescription = null, tint = DeepOcean)
                Spacer(modifier = Modifier.height(0.dp))
                Text(
                    text = "  " + stringResource(R.string.recent_readings),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            MoistureSparkline(readings = readings, threshold = threshold)
        }
    }
}

@Composable
private fun ActionRow(
    onReconnect: () -> Unit,
    onSimulate: () -> Unit,
    onTestNotification: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = onSimulate,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LeakRed)
        ) {
            Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = Color.White)
            Text(
                "  " + stringResource(R.string.action_simulate_leak),
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onTestNotification,
                modifier = Modifier.weight(1f).height(46.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null)
                Text("  " + stringResource(R.string.action_test_notification), fontSize = 13.sp)
            }
            OutlinedButton(
                onClick = onReconnect,
                modifier = Modifier.weight(1f).height(46.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Text("  " + stringResource(R.string.action_refresh), fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun PillTag(text: String, background: Color) {
    Box(
        modifier = Modifier
            .background(background, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text = text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

private fun formatTime(ts: Long): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(ts))
