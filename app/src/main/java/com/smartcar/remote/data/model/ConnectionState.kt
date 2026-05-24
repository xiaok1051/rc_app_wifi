package com.smartcar.remote.data.model

sealed class ConnectionState {
    data object Disconnected : ConnectionState()
    data object Connecting : ConnectionState()
    data class Connected(val ip: String, val port: Int) : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}
