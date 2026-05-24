package com.smartcar.remote.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartcar.remote.data.model.CarCommand
import com.smartcar.remote.data.model.ConnectionState
import com.smartcar.remote.data.model.Direction
import com.smartcar.remote.data.model.SavedConnection
import com.smartcar.remote.data.network.TcpClient
import com.smartcar.remote.data.repository.ConnectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RemoteControlViewModel @Inject constructor(
    private val tcpClient: TcpClient,
    private val connectionRepository: ConnectionRepository
) : ViewModel() {

    val connectionState: StateFlow<ConnectionState> = tcpClient.connectionState
    val currentCommand: StateFlow<CarCommand?> = tcpClient.currentCommand

    val savedConnections: StateFlow<List<SavedConnection>> = connectionRepository.savedConnections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val autoReconnect: StateFlow<Boolean> = connectionRepository.autoReconnect
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _currentIp = MutableStateFlow("")
    val currentIp: StateFlow<String> = _currentIp.asStateFlow()

    private val _currentPort = MutableStateFlow("2321")
    val currentPort: StateFlow<String> = _currentPort.asStateFlow()

    private var reconnectJob: Job? = null
    private var lastConnectedTime: Long = 0L

    init {
        viewModelScope.launch {
            combine(
                connectionRepository.lastConnection,
                connectionRepository.autoReconnect
            ) { lastConn, autoRec ->
                Pair(lastConn, autoRec)
            }.collect { (lastConn, autoRec) ->
                if (lastConn != null && autoRec) {
                    lastConnectedTime = System.currentTimeMillis()
                }
            }
        }

        // Monitor connection state for auto-reconnect
        viewModelScope.launch {
            tcpClient.connectionState.collect { state ->
                if (state is ConnectionState.Connected) {
                    _currentIp.value = state.ip
                    _currentPort.value = state.port.toString()
                }
            }
        }
    }

    fun connect(ip: String, port: Int) {
        viewModelScope.launch {
            // Save connection before attempting
            connectionRepository.saveConnection(
                SavedConnection(ip = ip, port = port)
            )
            tcpClient.connect(ip, port)
        }
    }

    fun disconnect() {
        reconnectJob?.cancel()
        reconnectJob = null
        tcpClient.disconnect()
    }

    fun onDirectionPressed(direction: Direction) {
        val command = when (direction) {
            Direction.UP -> CarCommand.FORWARD
            Direction.DOWN -> CarCommand.BACKWARD
            Direction.LEFT -> CarCommand.TURN_LEFT
            Direction.RIGHT -> CarCommand.TURN_RIGHT
        }
        viewModelScope.launch {
            tcpClient.sendCommand(command)
        }
    }

    fun onDirectionReleased() {
        viewModelScope.launch {
            tcpClient.sendCommand(CarCommand.STOP)
        }
    }

    fun onEmergencyStop() {
        viewModelScope.launch {
            tcpClient.sendCommand(CarCommand.STOP)
        }
    }

    fun setAutoReconnect(enabled: Boolean) {
        viewModelScope.launch {
            connectionRepository.setAutoReconnect(enabled)
            if (enabled) {
                attemptAutoReconnect()
            } else {
                reconnectJob?.cancel()
                reconnectJob = null
            }
        }
    }

    fun selectConnection(connection: SavedConnection) {
        _currentIp.value = connection.ip
        _currentPort.value = connection.port.toString()
    }

    private fun attemptAutoReconnect() {
        reconnectJob?.cancel()
        reconnectJob = viewModelScope.launch {
            delay(2000)
            val lastConn = connectionRepository.lastConnection.first()
            val autoRec = connectionRepository.autoReconnect.first()

            if (lastConn != null && autoRec && tcpClient.connectionState.value is ConnectionState.Disconnected) {
                connect(lastConn.first, lastConn.second)
            }
        }
    }
}
