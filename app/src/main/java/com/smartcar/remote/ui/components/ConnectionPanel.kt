package com.smartcar.remote.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.smartcar.remote.data.model.ConnectionState
import com.smartcar.remote.data.model.SavedConnection
import com.smartcar.remote.ui.theme.ButtonBackground
import com.smartcar.remote.ui.theme.ButtonBorder
import com.smartcar.remote.ui.theme.ConnectedGreen
import com.smartcar.remote.ui.theme.ConnectingYellow
import com.smartcar.remote.ui.theme.DisconnectedRed
import com.smartcar.remote.ui.theme.NeonCyan
import com.smartcar.remote.ui.theme.NeonGreen

@Composable
fun ConnectionPanel(
    connectionState: ConnectionState,
    savedConnections: List<SavedConnection>,
    autoReconnect: Boolean,
    currentIp: String,
    currentPort: String,
    onConnect: (String, Int) -> Unit,
    onDisconnect: () -> Unit,
    onAutoReconnectChange: (Boolean) -> Unit,
    onConnectionSelect: (SavedConnection) -> Unit,
    modifier: Modifier = Modifier
) {
    var ipInput by remember { mutableStateOf(currentIp) }
    var portInput by remember { mutableStateOf(currentPort) }
    val focusManager = LocalFocusManager.current

    Card(
        modifier = modifier
            .width(260.dp)
            .padding(8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = com.smartcar.remote.ui.theme.DarkCard
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            // Connection Status Header
            ConnectionStatusHeader(connectionState)

            Spacer(modifier = Modifier.height(16.dp))

            // IP Input
            OutlinedTextField(
                value = ipInput,
                onValueChange = { ipInput = it },
                label = { Text("IP Address", color = NeonCyan.copy(alpha = 0.7f)) },
                textStyle = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = FontFamily.Monospace,
                    color = NeonCyan
                ),
                placeholder = { Text("192.168.1.100", color = NeonCyan.copy(alpha = 0.3f)) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = ButtonBorder,
                    cursorColor = NeonCyan
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Port Input
            OutlinedTextField(
                value = portInput,
                onValueChange = { portInput = it },
                label = { Text("Port", color = NeonCyan.copy(alpha = 0.7f)) },
                textStyle = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = FontFamily.Monospace,
                    color = NeonCyan
                ),
                placeholder = { Text("2321", color = NeonCyan.copy(alpha = 0.3f)) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        portInput.toIntOrNull()?.let { port ->
                            onConnect(ipInput, port)
                        }
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = ButtonBorder,
                    cursorColor = NeonCyan
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Connect/Disconnect Button
            val isConnected = connectionState is ConnectionState.Connected
            val isConnecting = connectionState is ConnectionState.Connecting

            Button(
                onClick = {
                    if (isConnected) {
                        onDisconnect()
                    } else {
                        portInput.toIntOrNull()?.let { port ->
                            onConnect(ipInput, port)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isConnected) DisconnectedRed else NeonGreen
                ),
                shape = RoundedCornerShape(12.dp),
                enabled = !isConnecting
            ) {
                Icon(
                    imageVector = if (isConnected) Icons.Default.Close else Icons.Default.Wifi,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        isConnecting -> "Connecting..."
                        isConnected -> "Disconnect"
                        else -> "Connect"
                    },
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Auto Reconnect Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Auto Reconnect",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeonCyan.copy(alpha = 0.8f)
                )
                Switch(
                    checked = autoReconnect,
                    onCheckedChange = onAutoReconnectChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NeonGreen,
                        checkedTrackColor = NeonGreen.copy(alpha = 0.3f),
                        uncheckedThumbColor = ButtonBorder,
                        uncheckedTrackColor = ButtonBackground
                    )
                )
            }

            // Saved Connections
            if (savedConnections.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Recent",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyColumn(
                    modifier = Modifier.height(80.dp)
                ) {
                    items(savedConnections.take(3)) { connection ->
                        SavedConnectionItem(
                            connection = connection,
                            onClick = { onConnectionSelect(connection) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectionStatusHeader(connectionState: ConnectionState) {
    val infiniteTransition = rememberInfiniteTransition(label = "status")

    val (statusColor, statusText, showPulse) = when (connectionState) {
        is ConnectionState.Connected -> Triple(ConnectedGreen, "Connected", false)
        is ConnectionState.Connecting -> Triple(ConnectingYellow, "Connecting", true)
        is ConnectionState.Error -> Triple(DisconnectedRed, "Error: ${connectionState.message}", false)
        is ConnectionState.Disconnected -> Triple(DisconnectedRed, "Disconnected", false)
    }

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (showPulse) 1.3f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(statusColor)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleMedium,
                color = statusColor
            )
            if (connectionState is ConnectionState.Connected) {
                Text(
                    text = "${connectionState.ip}:${connectionState.port}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = statusColor.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun SavedConnectionItem(
    connection: SavedConnection,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(ButtonBackground)
            .border(1.dp, ButtonBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Wifi,
                contentDescription = null,
                tint = NeonCyan.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = connection.ip,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = NeonCyan
                )
                Text(
                    text = "Port: ${connection.port}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan.copy(alpha = 0.5f)
                )
            }
        }
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "Select",
            tint = NeonGreen.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
    }
}
