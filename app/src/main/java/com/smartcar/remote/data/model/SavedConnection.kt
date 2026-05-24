package com.smartcar.remote.data.model

data class SavedConnection(
    val ip: String,
    val port: Int = 2321,
    val nickname: String? = null,
    val lastConnected: Long = 0L
)
