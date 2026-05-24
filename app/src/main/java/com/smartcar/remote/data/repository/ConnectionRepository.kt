package com.smartcar.remote.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.smartcar.remote.data.model.SavedConnection
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smartcar_settings")

@Singleton
class ConnectionRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        private val SAVED_CONNECTIONS_KEY = stringPreferencesKey("saved_connections")
        private val AUTO_RECONNECT_KEY = booleanPreferencesKey("auto_reconnect")
        private val LAST_IP_KEY = stringPreferencesKey("last_ip")
        private val LAST_PORT_KEY = intPreferencesKey("last_port")
    }

    val savedConnections: Flow<List<SavedConnection>> = dataStore.data.map { preferences ->
        val json = preferences[SAVED_CONNECTIONS_KEY] ?: "[]"
        parseConnections(json)
    }

    val autoReconnect: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[AUTO_RECONNECT_KEY] ?: false
    }

    val lastConnection: Flow<Pair<String, Int>?> = dataStore.data.map { preferences ->
        val ip = preferences[LAST_IP_KEY]
        val port = preferences[LAST_PORT_KEY]
        if (ip != null && port != null) {
            Pair(ip, port)
        } else null
    }

    suspend fun saveConnection(connection: SavedConnection) {
        dataStore.edit { preferences ->
            val currentJson = preferences[SAVED_CONNECTIONS_KEY] ?: "[]"
            val connections = parseConnections(currentJson).toMutableList()

            // Remove existing with same IP
            connections.removeAll { it.ip == connection.ip }

            // Add new connection with timestamp
            connections.add(0, connection.copy(lastConnected = System.currentTimeMillis()))

            // Keep only last 5 connections
            val trimmed = connections.take(5)

            preferences[SAVED_CONNECTIONS_KEY] = connectionsToJson(trimmed)
            preferences[LAST_IP_KEY] = connection.ip
            preferences[LAST_PORT_KEY] = connection.port
        }
    }

    suspend fun setAutoReconnect(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[AUTO_RECONNECT_KEY] = enabled
        }
    }

    suspend fun updateLastConnection(ip: String, port: Int) {
        dataStore.edit { preferences ->
            preferences[LAST_IP_KEY] = ip
            preferences[LAST_PORT_KEY] = port
        }
    }

    private fun parseConnections(json: String): List<SavedConnection> {
        return try {
            val array = JSONArray(json)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                SavedConnection(
                    ip = obj.getString("ip"),
                    port = obj.optInt("port", 2321),
                    nickname = obj.optString("nickname", null),
                    lastConnected = obj.optLong("lastConnected", 0L)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun connectionsToJson(connections: List<SavedConnection>): String {
        val array = JSONArray()
        connections.forEach { conn ->
            val obj = JSONObject().apply {
                put("ip", conn.ip)
                put("port", conn.port)
                conn.nickname?.let { put("nickname", it) }
                put("lastConnected", conn.lastConnected)
            }
            array.put(obj)
        }
        return array.toString()
    }
}
