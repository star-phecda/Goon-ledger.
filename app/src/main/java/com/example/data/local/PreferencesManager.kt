package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.LedgerSettings
import com.example.data.model.RoastIntensity
import com.example.ui.theme.ThemePreference
import java.security.MessageDigest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ledger_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_preference")
        val ROAST_INTENSITY = stringPreferencesKey("roast_intensity")
        val SURPRISES_ENABLED = booleanPreferencesKey("surprises_enabled")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val DISCREET_MODE = booleanPreferencesKey("discreet_mode")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val OFFLINE_REDIRECTS = intPreferencesKey("offline_redirects_count")
    }

    val settingsFlow: Flow<LedgerSettings> = context.dataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME]?.let { name ->
            ThemePreference.entries.firstOrNull { it.name == name }
        } ?: ThemePreference.SYSTEM

        val intensity = prefs[Keys.ROAST_INTENSITY]?.let { name ->
            RoastIntensity.entries.firstOrNull { it.name == name }
        } ?: RoastIntensity.SAVAGE

        LedgerSettings(
            themePreference = theme,
            roastIntensity = intensity,
            surprisesEnabled = prefs[Keys.SURPRISES_ENABLED] ?: true,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            discreetMode = prefs[Keys.DISCREET_MODE] ?: false,
            pinHash = prefs[Keys.PIN_HASH],
            offlineRedirectsCount = prefs[Keys.OFFLINE_REDIRECTS] ?: 0,
        )
    }

    suspend fun setThemePreference(preference: ThemePreference) {
        context.dataStore.edit { it[Keys.THEME] = preference.name }
    }

    suspend fun setRoastIntensity(intensity: RoastIntensity) {
        context.dataStore.edit { it[Keys.ROAST_INTENSITY] = intensity.name }
    }

    suspend fun setSurprisesEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SURPRISES_ENABLED] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setDiscreetMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DISCREET_MODE] = enabled }
    }

    suspend fun setPin(pin: String?) {
        context.dataStore.edit { prefs ->
            if (pin.isNullOrBlank()) {
                prefs.remove(Keys.PIN_HASH)
            } else {
                prefs[Keys.PIN_HASH] = hashPin(pin)
            }
        }
    }

    suspend fun incrementOfflineRedirects() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.OFFLINE_REDIRECTS] ?: 0
            prefs[Keys.OFFLINE_REDIRECTS] = current + 1
        }
    }

    fun verifyPin(candidate: String, storedHash: String?): Boolean {
        if (storedHash.isNullOrBlank()) return true
        return hashPin(candidate) == storedHash
    }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(("gooner_ledger_salt_$pin").toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
