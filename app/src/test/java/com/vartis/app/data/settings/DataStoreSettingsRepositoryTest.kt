package com.vartis.app.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.vartis.app.domain.model.AppSettings
import com.vartis.app.domain.model.CheckFrequency
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DataStoreSettingsRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val file: File by lazy { File(folder.root, "settings.preferences_pb") }

    /** Runs [block] against a DataStore on [file], then shuts it down as an app exit would. */
    private fun <T> withRepository(block: suspend (DataStoreSettingsRepository) -> T): T = runBlocking {
        val job = Job()
        val dataStore: DataStore<Preferences> =
            PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }
        try {
            block(DataStoreSettingsRepository(dataStore))
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun `defaults are returned before anything is saved`() {
        assertEquals(AppSettings(), withRepository { it.settings.first() })
    }

    @Test
    fun `settings survive a restart`() {
        val changed = AppSettings(
            displayName = "Asha",
            pushAlerts = false,
            importantOnly = true,
            quietHours = true,
            emailDigest = true,
            checkFrequency = CheckFrequency.HOURLY,
            autoCompleteOnFound = true,
            officialDomainsOnly = false,
        )

        withRepository { it.update { changed } }

        assertEquals(changed, withRepository { it.settings.first() })
    }

    @Test
    fun `update transforms the current value`() {
        withRepository { it.update { s -> s.copy(checkFrequency = CheckFrequency.DAILY) } }
        withRepository { it.update { s -> s.copy(quietHours = true) } }

        val settings = withRepository { it.settings.first() }
        assertEquals(CheckFrequency.DAILY, settings.checkFrequency)
        assertTrue(settings.quietHours)
    }

    @Test
    fun `settings flow emits updates`() {
        withRepository { repository ->
            assertFalse(repository.settings.first().quietHours)
            repository.update { it.copy(quietHours = true) }
            assertTrue(repository.settings.first { it.quietHours }.quietHours)
        }
    }

    @Test
    fun `demo seeded flag persists`() {
        assertFalse(withRepository { it.isDemoDataSeeded() })
        withRepository { it.markDemoDataSeeded() }
        assertTrue(withRepository { it.isDemoDataSeeded() })
    }
}
