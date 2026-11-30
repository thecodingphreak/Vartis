package com.vartis.app.demo.watch

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import com.vartis.app.data.local.RoomWatchRepository
import com.vartis.app.data.local.VartisDatabase
import com.vartis.app.data.settings.DataStoreSettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File

@RunWith(RobolectricTestRunner::class)
class DemoDataSeederTest {

    @get:Rule
    val folder = TemporaryFolder()

    private lateinit var db: VartisDatabase
    private lateinit var repository: RoomWatchRepository
    private lateinit var settings: DataStoreSettingsRepository
    private val dataStoreJob = Job()

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), VartisDatabase::class.java).build()
        repository = RoomWatchRepository(db)
        val file = File(folder.root, "settings.preferences_pb")
        settings = DataStoreSettingsRepository(
            PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + dataStoreJob)) { file }
        )
    }

    @After
    fun tearDown() {
        dataStoreJob.cancel()
        db.close()
    }

    @Test
    fun `seeds demo data on first launch only`() = runBlocking {
        val library = DemoWatchLibrary()
        val seeder = DemoDataSeeder(repository, settings) { library }

        seeder.seedIfFirstLaunch()
        assertEquals(library.watches.size, repository.observeWatches().first().size)

        // The user deletes a demo watch; a later launch must not bring it back.
        val deleted = library.watches.first().id
        repository.deleteWatch(deleted)
        seeder.seedIfFirstLaunch()

        assertNull(repository.getWatch(deleted))
        assertEquals(library.watches.size - 1, repository.observeWatches().first().size)
    }
}
