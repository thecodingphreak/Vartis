package com.vartis.app.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.vartis.app.domain.model.AppSettings
import com.vartis.app.domain.model.CheckFrequency
import com.vartis.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

/** [AppSettings] stored in Preferences DataStore. Missing keys fall back to the defaults. */
class DataStoreSettingsRepository(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it.toSettings() }
        .distinctUntilChanged()

    override suspend fun update(transform: (AppSettings) -> AppSettings) {
        dataStore.edit { prefs ->
            val updated = transform(prefs.toSettings())
            prefs[DISPLAY_NAME] = updated.displayName
            prefs[PUSH_ALERTS] = updated.pushAlerts
            prefs[IMPORTANT_ONLY] = updated.importantOnly
            prefs[QUIET_HOURS] = updated.quietHours
            prefs[EMAIL_DIGEST] = updated.emailDigest
            prefs[CHECK_FREQUENCY] = updated.checkFrequency.name
            prefs[AUTO_COMPLETE_ON_FOUND] = updated.autoCompleteOnFound
            prefs[OFFICIAL_DOMAINS_ONLY] = updated.officialDomainsOnly
        }
    }

    /** Whether demo content has already been offered once. Not part of [AppSettings]. */
    suspend fun isDemoDataSeeded(): Boolean = dataStore.data.first()[DEMO_DATA_SEEDED] ?: false

    suspend fun markDemoDataSeeded() {
        dataStore.edit { it[DEMO_DATA_SEEDED] = true }
    }

    private fun Preferences.toSettings(): AppSettings {
        val defaults = AppSettings()
        return AppSettings(
            displayName = this[DISPLAY_NAME] ?: defaults.displayName,
            pushAlerts = this[PUSH_ALERTS] ?: defaults.pushAlerts,
            importantOnly = this[IMPORTANT_ONLY] ?: defaults.importantOnly,
            quietHours = this[QUIET_HOURS] ?: defaults.quietHours,
            emailDigest = this[EMAIL_DIGEST] ?: defaults.emailDigest,
            checkFrequency = CheckFrequency.entries.firstOrNull { it.name == this[CHECK_FREQUENCY] }
                ?: defaults.checkFrequency,
            autoCompleteOnFound = this[AUTO_COMPLETE_ON_FOUND] ?: defaults.autoCompleteOnFound,
            officialDomainsOnly = this[OFFICIAL_DOMAINS_ONLY] ?: defaults.officialDomainsOnly,
        )
    }

    private companion object {
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val PUSH_ALERTS = booleanPreferencesKey("push_alerts")
        val IMPORTANT_ONLY = booleanPreferencesKey("important_only")
        val QUIET_HOURS = booleanPreferencesKey("quiet_hours")
        val EMAIL_DIGEST = booleanPreferencesKey("email_digest")
        val CHECK_FREQUENCY = stringPreferencesKey("check_frequency")
        val AUTO_COMPLETE_ON_FOUND = booleanPreferencesKey("auto_complete_on_found")
        val OFFICIAL_DOMAINS_ONLY = booleanPreferencesKey("official_domains_only")
        val DEMO_DATA_SEEDED = booleanPreferencesKey("demo_data_seeded")
    }
}
