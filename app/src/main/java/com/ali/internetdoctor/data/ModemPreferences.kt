package com.ali.internetdoctor.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "modem_settings")

class ModemPreferences(private val context: Context) {

    private val ipKey = stringPreferencesKey("modem_ip")
    private val userKey = stringPreferencesKey("modem_username")
    private val passKey = stringPreferencesKey("modem_password")

    val modemIp: Flow<String> = context.dataStore.data.map { it[ipKey] ?: "" }
    val modemUsername: Flow<String> = context.dataStore.data.map { it[userKey] ?: "admin" }
    val modemPassword: Flow<String> = context.dataStore.data.map { it[passKey] ?: "" }

    suspend fun save(ip: String, username: String, password: String) {
        context.dataStore.edit { prefs ->
            prefs[ipKey] = ip
            prefs[userKey] = username
            prefs[passKey] = password
        }
    }
}
