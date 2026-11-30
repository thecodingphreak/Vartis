package com.vartis.app.domain.repository

import com.vartis.app.domain.model.AnnouncementAlert
import com.vartis.app.domain.model.AppSettings
import com.vartis.app.domain.model.LiveSearchId
import com.vartis.app.domain.model.Watch
import kotlinx.coroutines.flow.Flow

/**
 * Persistent store of the user's watches, their event history and the
 * announcement alerts detected for them. Flows re-emit whenever the
 * underlying data changes.
 */
interface WatchRepository {
    /** All watches, newest first. */
    fun observeWatches(): Flow<List<Watch>>

    fun observeWatch(id: LiveSearchId): Flow<Watch?>

    suspend fun getWatch(id: LiveSearchId): Watch?

    /** Inserts a new watch. Fails if a watch with the same id already exists. */
    suspend fun createWatch(watch: Watch)

    /** Replaces an existing watch, including its event history. No-op if it doesn't exist. */
    suspend fun updateWatch(watch: Watch)

    /** Atomically reads, transforms and writes a watch. Returns the stored result, or null if missing. */
    suspend fun updateWatch(id: LiveSearchId, transform: (Watch) -> Watch): Watch?

    /** Pauses an active watch or resumes a paused one, following the status rules. */
    suspend fun togglePaused(id: LiveSearchId): Watch?

    suspend fun markCompleted(id: LiveSearchId): Watch?

    /** Deletes a watch together with its events and alerts. */
    suspend fun deleteWatch(id: LiveSearchId)

    /** All alerts, newest first. */
    fun observeAlerts(): Flow<List<AnnouncementAlert>>

    suspend fun addAlert(alert: AnnouncementAlert)

    suspend fun markAlertRead(alertId: String)

    suspend fun markAllAlertsRead()

    /**
     * Inserts watches and alerts that don't exist yet, leaving any existing
     * rows untouched. Used to seed demo content on first launch.
     */
    suspend fun insertIfAbsent(watches: List<Watch>, alerts: List<AnnouncementAlert>)
}

/** Persistent app settings. */
interface SettingsRepository {
    val settings: Flow<AppSettings>

    suspend fun update(transform: (AppSettings) -> AppSettings)
}
