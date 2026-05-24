package com.smartcar.remote.data.network

import com.smartcar.remote.data.model.CarCommand
import com.smartcar.remote.data.model.ConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TcpClient @Inject constructor() {
    private var socket: Socket? = null
    private var outputStream: OutputStream? = null
    private var receiveJob: Job? = null

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _currentCommand = MutableStateFlow<CarCommand?>(null)
    val currentCommand: StateFlow<CarCommand?> = _currentCommand.asStateFlow()

    private var currentHost: String = ""
    private var currentPort: Int = 2321

    suspend fun connect(host: String, port: Int): Result<Unit> = withContext(Dispatchers.IO) {
        currentHost = host
        currentPort = port

        _connectionState.value = ConnectionState.Connecting

        try {
            socket = Socket().apply {
                connect(InetSocketAddress(host, port), 3000)
                soTimeout = 5000
            }
            outputStream = socket?.getOutputStream()

            _connectionState.value = ConnectionState.Connected(host, port)
            startReceiving()
            Result.success(Unit)
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error(e.message ?: "Connection failed")
            cleanup()
            Result.failure(e)
        }
    }

    private fun startReceiving() {
        receiveJob = CoroutineScope(Dispatchers.IO).launch {
            socket?.let { sock ->
                try {
                    val buffer = ByteArray(1024)
                    while (isActive && sock.isConnected) {
                        // Keep connection alive
                        delay(1000)
                    }
                } catch (e: Exception) {
                    if (_connectionState.value is ConnectionState.Connected) {
                        _connectionState.value = ConnectionState.Error("Connection lost")
                        reconnect()
                    }
                }
            }
        }
    }

    private suspend fun reconnect() {
        if (currentHost.isNotEmpty()) {
            delay(2000)
            connect(currentHost, currentPort)
        }
    }

    suspend fun sendCommand(command: CarCommand): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            outputStream?.write(command.code.code)
            outputStream?.flush()
            _currentCommand.value = command
            Result.success(Unit)
        } catch (e: Exception) {
            _currentCommand.value = null
            Result.failure(e)
        }
    }

    fun disconnect() {
        CoroutineScope(Dispatchers.IO).launch {
            _connectionState.value = ConnectionState.Disconnected
            currentHost = ""
            cleanup()
        }
    }

    private fun cleanup() {
        receiveJob?.cancel()
        receiveJob = null
        try {
            outputStream?.close()
            socket?.close()
        } catch (e: Exception) {
            // Ignore cleanup errors
        }
        outputStream = null
        socket = null
        _currentCommand.value = null
    }

    fun isAutoReconnectEnabled(): Boolean = currentHost.isNotEmpty()
}
