package com.vartis.app

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.datastore.preferences.preferencesDataStore
import com.vartis.app.data.local.RoomWatchRepository
import com.vartis.app.data.local.VartisDatabase
import com.vartis.app.data.settings.DataStoreSettingsRepository
import com.vartis.app.demo.intent.DemoIntentUnderstandingProvider
import com.vartis.app.demo.sources.DemoInstitutionDirectory
import com.vartis.app.demo.watch.DemoDataSeeder
import com.vartis.app.domain.intent.IntentUnderstandingEngine
import com.vartis.app.domain.repository.SettingsRepository
import com.vartis.app.domain.repository.WatchRepository
import com.vartis.app.domain.source.InstitutionDirectory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class VartisApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.seedDemoDataIfFirstLaunch()
    }
}

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

/** Manual dependency wiring for the whole app. */
class AppContainer(context: Context) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val database = VartisDatabase.create(context)
    private val dataStoreSettings = DataStoreSettingsRepository(context.settingsDataStore)

    val watchRepository: WatchRepository = RoomWatchRepository(database)
    val settingsRepository: SettingsRepository = dataStoreSettings

    // Demo-only intent provider and source registry — no real AI API or
    // verified registry yet. The small latency makes "understanding" visible.
    val institutionDirectory: InstitutionDirectory = DemoInstitutionDirectory
    val intentEngine = IntentUnderstandingEngine(DemoIntentUnderstandingProvider(latencyMillis = 700))

    fun seedDemoDataIfFirstLaunch() {
        appScope.launch {
            runCatching { DemoDataSeeder(watchRepository, dataStoreSettings).seedIfFirstLaunch() }
                .onFailure { Log.w("Vartis", "Demo data seeding failed", it) }
        }
    }
}
