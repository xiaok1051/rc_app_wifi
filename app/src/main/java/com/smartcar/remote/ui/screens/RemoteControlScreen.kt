package com.smartcar.remote.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcar.remote.data.model.ConnectionState
import com.smartcar.remote.ui.components.CarIndicator
import com.smartcar.remote.ui.components.ConnectionPanel
import com.smartcar.remote.ui.components.DirectionalPad
import com.smartcar.remote.ui.components.EmergencyStopButton
import com.smartcar.remote.ui.components.StatusBar
import com.smartcar.remote.ui.theme.DarkBackground
import com.smartcar.remote.ui.theme.DarkCard
import com.smartcar.remote.ui.theme.DarkSurface
import com.smartcar.remote.ui.theme.NeonCyan
import com.smartcar.remote.viewmodel.RemoteControlViewModel

@Composable
fun RemoteControlScreen(
    viewModel: RemoteControlViewModel = hiltViewModel()
) {
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val currentCommand by viewModel.currentCommand.collectAsStateWithLifecycle()
    val savedConnections by viewModel.savedConnections.collectAsStateWithLifecycle()
    val autoReconnect by viewModel.autoReconnect.collectAsStateWithLifecycle()
    val currentIp by viewModel.currentIp.collectAsStateWithLifecycle()
    val currentPort by viewModel.currentPort.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        DarkBackground,
                        DarkSurface
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Status Bar
            StatusBar(
                connectionStateText = when (connectionState) {
                    is ConnectionState.Connected -> "ONLINE"
                    is ConnectionState.Connecting -> "..."
                    is ConnectionState.Error -> "ERR"
                    is ConnectionState.Disconnected -> "OFF"
                    else -> "---"
                },
                ipText = if (connectionState is ConnectionState.Connected) {
                    "${(connectionState as ConnectionState.Connected).ip}:${(connectionState as ConnectionState.Connected).port}"
                } else {
                    currentIp.ifEmpty { "Not connected" }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            )

            // Main Content
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp)
            ) {
                // Left Panel - Connection
                ConnectionPanel(
                    connectionState = connectionState,
                    savedConnections = savedConnections,
                    autoReconnect = autoReconnect,
                    currentIp = currentIp,
                    currentPort = currentPort,
                    onConnect = { ip, port -> viewModel.connect(ip, port) },
                    onDisconnect = { viewModel.disconnect() },
                    onAutoReconnectChange = { viewModel.setAutoReconnect(it) },
                    onConnectionSelect = { viewModel.selectConnection(it) },
                    modifier = Modifier.fillMaxHeight()
                )

                // Right Panel - Controls
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Directional Pad with Emergency Stop in center
                    Box(
                        modifier = Modifier
                            .width(280.dp)
                            .fillMaxHeight(0.8f),
                        contentAlignment = Alignment.Center
                    ) {
                        DirectionalPad(
                            onDirectionPressed = { direction ->
                                viewModel.onDirectionPressed(direction)
                            },
                            onDirectionReleased = {
                                viewModel.onDirectionReleased()
                            }
                        )

                        // Emergency Stop Button in center
                        EmergencyStopButton(
                            onStop = { viewModel.onEmergencyStop() }
                        )
                    }

                    // Car Indicator
                    CarIndicator(
                        currentCommand = currentCommand,
                        modifier = Modifier
                            .width(140.dp)
                            .fillMaxHeight(0.6f)
                    )
                }
            }
        }

        // Decorative corner elements
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .width(60.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(NeonCyan.copy(alpha = 0.5f), NeonCyan.copy(alpha = 0.1f))
                    )
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .width(3.dp)
                .height(60.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(NeonCyan.copy(alpha = 0.5f), NeonCyan.copy(alpha = 0.1f))
                    )
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .width(60.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(NeonCyan.copy(alpha = 0.1f), NeonCyan.copy(alpha = 0.5f))
                    )
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .width(3.dp)
                .height(60.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(NeonCyan.copy(alpha = 0.1f), NeonCyan.copy(alpha = 0.5f))
                    )
                )
        )
    }
}
