package com.vartis.app.demo.watch

import com.vartis.app.data.settings.DataStoreSettingsRepository
import com.vartis.app.domain.repository.WatchRepository

/**
 * Inserts the [DemoWatchLibrary] once, on first launch, so a fresh install
 * has something to show. Existing rows are never touched, and watches the
 * user deletes don't come back on later launches.
 */
class DemoDataSeeder(
    private val watchRepository: WatchRepository,
    private val settingsRepository: DataStoreSettingsRepository,
    private val library: () -> DemoWatchLibrary = { DemoWatchLibrary() },
) {
    suspend fun seedIfFirstLaunch() {
        if (settingsRepository.isDemoDataSeeded()) return
        val demo = library()
        watchRepository.insertIfAbsent(demo.watches, demo.alerts)
        settingsRepository.markDemoDataSeeded()
    }
}
