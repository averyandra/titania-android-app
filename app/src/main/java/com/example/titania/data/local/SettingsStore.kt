package com.example.titania.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.titania.data.model.AppSettings
import com.example.titania.data.model.AppThemeMode
import com.example.titania.data.model.ServerProfile
import com.example.titania.data.model.normalizeBaseUrl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "titania_settings")

class SettingsStore(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val SERVERS_JSON = stringPreferencesKey("servers_json")
        val ACTIVE_SERVER_ID = stringPreferencesKey("active_server_id")
        val MOCK_MODE = booleanPreferencesKey("mock_mode")
        val HIDE_BALANCES = booleanPreferencesKey("hide_balances")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val rawServers = prefs[Keys.SERVERS_JSON]
        val parsedServers = runCatching {
            if (rawServers.isNullOrBlank()) null
            else json.decodeFromString<List<ServerProfile>>(rawServers)
        }.getOrNull()?.takeIf { it.isNotEmpty() } ?: listOf(AppSettings.DEFAULT_SERVER)

        val activeId = prefs[Keys.ACTIVE_SERVER_ID] ?: parsedServers.first().id
        val theme = runCatching {
            AppThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: AppThemeMode.SYSTEM.name)
        }.getOrDefault(AppThemeMode.SYSTEM)

        AppSettings(
            servers = parsedServers,
            activeServerId = activeId,
            mockMode = prefs[Keys.MOCK_MODE] ?: false,
            hideBalances = prefs[Keys.HIDE_BALANCES] ?: false,
            themeMode = theme
        )
    }

    suspend fun selectServer(serverId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_SERVER_ID] = serverId
            prefs[Keys.MOCK_MODE] = false
        }
    }

    suspend fun addOrUpdateServer(
        id: String?,
        name: String,
        rawUrl: String,
        setActive: Boolean = false
    ): ServerProfile {
        val normalized = normalizeBaseUrl(rawUrl)
        val profile = ServerProfile(
            id = id ?: UUID.randomUUID().toString(),
            name = name.trim().ifBlank { normalized },
            baseUrl = normalized,
            isDefault = id == AppSettings.DEFAULT_SERVER.id
        )
        context.dataStore.edit { prefs ->
            val current = decodeServers(prefs[Keys.SERVERS_JSON]).toMutableList()
            val index = current.indexOfFirst { it.id == profile.id }
            if (index >= 0) {
                current[index] = profile
            } else {
                current.add(profile)
            }
            prefs[Keys.SERVERS_JSON] = json.encodeToString(current)
            if (setActive) {
                prefs[Keys.ACTIVE_SERVER_ID] = profile.id
                prefs[Keys.MOCK_MODE] = false
            }
        }
        return profile
    }

    suspend fun deleteServer(serverId: String) {
        context.dataStore.edit { prefs ->
            val current = decodeServers(prefs[Keys.SERVERS_JSON]).toMutableList()
            if (current.size <= 1) return@edit
            current.removeAll { it.id == serverId }
            if (current.isEmpty()) current.add(AppSettings.DEFAULT_SERVER)
            prefs[Keys.SERVERS_JSON] = json.encodeToString(current)
            if (prefs[Keys.ACTIVE_SERVER_ID] == serverId) {
                prefs[Keys.ACTIVE_SERVER_ID] = current.first().id
            }
        }
    }

    suspend fun setMockMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MOCK_MODE] = enabled
        }
    }

    suspend fun toggleHideBalances() {
        context.dataStore.edit { prefs ->
            prefs[Keys.HIDE_BALANCES] = !(prefs[Keys.HIDE_BALANCES] ?: false)
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    private fun decodeServers(raw: String?): List<ServerProfile> {
        return runCatching {
            if (raw.isNullOrBlank()) null
            else json.decodeFromString<List<ServerProfile>>(raw)
        }.getOrNull()?.takeIf { it.isNotEmpty() } ?: listOf(AppSettings.DEFAULT_SERVER)
    }
}
