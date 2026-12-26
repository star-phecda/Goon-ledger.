package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ActivityCategory
import com.example.data.model.CommentaryFrequency
import com.example.data.model.LedgerSettings
import com.example.data.model.RoastIntensity
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ledger_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_preference")
        val ROAST_INTENSITY = stringPreferencesKey("roast_intensity")
        val COMMENTARY_FREQ = stringPreferencesKey("commentary_frequency")
        val MASCOT_ENABLED = booleanPreferencesKey("mascot_enabled")
        val SURPRISES_ENABLED = booleanPreferencesKey("surprises_enabled")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val DISCREET_MODE = booleanPreferencesKey("discreet_mode")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val URGE_SCALE_MAX = intPreferencesKey("urge_scale_max")
        val SELECTED_CATEGORIES = stringPreferencesKey("selected_categories")
        val OFFLINE_REDIRECTS = intPreferencesKey("offline_redirects_count")
    }

    val settingsFlow: Flow<LedgerSettings> = context.dataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME]?.let { name ->
            ThemePreference.entries.firstOrNull { it.name == name }
        } ?: ThemePreference.DARK

        val intensity = prefs[Keys.ROAST_INTENSITY]?.let { name ->
            RoastIntensity.entries.firstOrNull { it.name == name }
        } ?: RoastIntensity.SAVAGE

        val frequency = prefs[Keys.COMMENTARY_FREQ]?.let { name ->
            CommentaryFrequency.entries.firstOrNull { it.name == name }
        } ?: CommentaryFrequency.BALANCED

        LedgerSettings(
            themePreference = theme,
            roastIntensity = intensity,
            commentaryFrequency = frequency,
            mascotEnabled = prefs[Keys.MASCOT_ENABLED] ?: true,
            surprisesEnabled = prefs[Keys.SURPRISES_ENABLED] ?: true,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            discreetMode = prefs[Keys.DISCREET_MODE] ?: false,
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            pinHash = prefs[Keys.PIN_HASH],
            pinSalt = prefs[Keys.PIN_SALT],
            onboardingComplete = prefs[Keys.ONBOARDING_COMPLETE] ?: false,
            urgeScaleMax = (prefs[Keys.URGE_SCALE_MAX] ?: 10).coerceIn(5, 10),
            selectedCategoriesCsv = prefs[Keys.SELECTED_CATEGORIES]
                ?: ActivityCategory.entries.joinToString(",") { it.name },
            offlineRedirectsCount = prefs[Keys.OFFLINE_REDIRECTS] ?: 0,
        )
    }

    suspend fun setThemePreference(preference: ThemePreference) {
        context.dataStore.edit { it[Keys.THEME] = preference.name }
    }

    suspend fun setRoastIntensity(intensity: RoastIntensity) {
        context.dataStore.edit { it[Keys.ROAST_INTENSITY] = intensity.name }
    }

    suspend fun setCommentaryFrequency(frequency: CommentaryFrequency) {
        context.dataStore.edit { it[Keys.COMMENTARY_FREQ] = frequency.name }
    }

    suspend fun setMascotEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MASCOT_ENABLED] = enabled }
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

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun setOnboardingComplete(done: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETE] = done }
    }

    suspend fun setSelectedCategories(categories: Set<ActivityCategory>) {
        val csv = categories.ifEmpty { ActivityCategory.entries }.joinToString(",") { it.name }
        context.dataStore.edit { it[Keys.SELECTED_CATEGORIES] = csv }
    }

    suspend fun setUrgeScaleMax(max: Int) {
        context.dataStore.edit { it[Keys.URGE_SCALE_MAX] = max.coerceIn(5, 10) }
    }

    suspend fun setPin(pin: String?) {
        context.dataStore.edit { prefs ->
            if (pin.isNullOrBlank()) {
                prefs.remove(Keys.PIN_HASH)
                prefs.remove(Keys.PIN_SALT)
            } else {
                val salt = CryptoSecurityManager.generateSaltBase64()
                prefs[Keys.PIN_SALT] = salt
                prefs[Keys.PIN_HASH] = CryptoSecurityManager.hashPinWithSalt(pin, salt)
            }
        }
    }

    suspend fun incrementOfflineRedirects() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.OFFLINE_REDIRECTS] ?: 0
            prefs[Keys.OFFLINE_REDIRECTS] = current + 1
        }
    }

    fun verifyPin(candidate: String, storedHash: String?, storedSalt: String?): Boolean {
        if (storedHash.isNullOrBlank()) return true
        return if (!storedSalt.isNullOrBlank()) {
            val computed = CryptoSecurityManager.hashPinWithSalt(candidate, storedSalt)
            CryptoSecurityManager.constantTimeEquals(computed, storedHash)
        } else {
            val legacy = CryptoSecurityManager.legacySha256Hash(candidate)
            CryptoSecurityManager.constantTimeEquals(legacy, storedHash)
        }
    }
}
