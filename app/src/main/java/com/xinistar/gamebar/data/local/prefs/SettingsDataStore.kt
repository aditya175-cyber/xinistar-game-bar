package com.xinistar.gamebar.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.xinistar.gamebar.domain.model.ActiveSession
import com.xinistar.gamebar.domain.model.SettingsSnapshot
import com.xinistar.gamebar.domain.repository.ActiveSessionStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("xinistar_settings")

class SettingsDataStore(context: Context) : ActiveSessionStore {
    private val store = context.applicationContext.dataStore

    /** Niat pengguna (toggle di dashboard), bukan status proses service. */
    val serviceEnabled: Flow<Boolean> = store.data.map { it[SERVICE_ENABLED] ?: false }

    suspend fun setServiceEnabled(enabled: Boolean) {
        store.edit { it[SERVICE_ENABLED] = enabled }
    }

    override suspend fun save(session: ActiveSession) {
        store.edit { it[ACTIVE_SESSION] = session.encode() }
    }

    override suspend fun load(): ActiveSession? = store.data.first()[ACTIVE_SESSION]?.decodeSession()

    override suspend fun clear() {
        store.edit { it.remove(ACTIVE_SESSION) }
    }

    private companion object {
        val SERVICE_ENABLED = booleanPreferencesKey("service_enabled")
        val ACTIVE_SESSION = stringPreferencesKey("active_session")
    }
}

// Format: pkg|start|dnd|volume|brightness|brightnessMode ; kosong = null.
private fun ActiveSession.encode(): String = listOf(
    packageName, startTime,
    snapshot.interruptionFilter, snapshot.mediaVolumeIndex, snapshot.brightness, snapshot.brightnessMode,
).joinToString("|") { it?.toString() ?: "" }

private fun String.decodeSession(): ActiveSession? {
    val p = split("|")
    if (p.size != 6) return null
    val start = p[1].toLongOrNull() ?: return null
    return ActiveSession(
        packageName = p[0],
        startTime = start,
        snapshot = SettingsSnapshot(p[2].toIntOrNull(), p[3].toIntOrNull(), p[4].toIntOrNull(), p[5].toIntOrNull()),
    )
}
