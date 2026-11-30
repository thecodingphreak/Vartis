package com.vartis.app.data.local

import android.content.Context
import androidx.room.Room
import org.robolectric.RuntimeEnvironment
import com.vartis.app.demo.watch.DemoWatchLibrary
import com.vartis.app.domain.model.AnnouncementAlert
import com.vartis.app.domain.model.Deadline
import com.vartis.app.domain.model.LiveSearchId
import com.vartis.app.domain.model.LiveSearchStatus
import com.vartis.app.domain.model.Watch
import com.vartis.app.domain.model.WatchEvent
import com.vartis.app.domain.model.WatchEventKind
import com.vartis.app.domain.model.WatchStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@RunWith(RobolectricTestRunner::class)
class RoomWatchRepositoryTest {

    private val context: Context = RuntimeEnvironment.getApplication()
    private val now: Instant = Instant.parse("2026-11-30T10:00:00Z")
    private lateinit var db: VartisDatabase
    private lateinit var repository: RoomWatchRepository

    // Millisecond precision, as stored.
    private val demo = DemoWatchLibrary(now)
    private val iitm get() = demo.watches.first { it.id.value == "demo-iitm" }

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(context, VartisDatabase::class.java).allowMainThreadQueries().build()
        repository = RoomWatchRepository(db, clock = { now })
    }

    @After
    fun tearDown() {
        db.close()
    }

    private suspend fun <T> awaitValue(flow: kotlinx.coroutines.flow.Flow<T>, predicate: (T) -> Boolean): T =
        withTimeout(5_000) { flow.first(predicate) }

    @Test
    fun `created watch is read back unchanged`() = runBlocking {
        val watch = iitm.withDeadline(LocalDate.of(2027, 3, 1))

        repository.createWatch(watch)

        assertEquals(watch, repository.getWatch(watch.id))
        assertEquals(listOf(watch), repository.observeWatches().first())
        assertEquals(watch, repository.observeWatch(watch.id).first())
    }

    @Test
    fun `watches survive closing and reopening the database`() = runBlocking {
        val name = "persist-test.db"
        context.deleteDatabase(name)
        val first = Room.databaseBuilder(context, VartisDatabase::class.java, name).build()
        RoomWatchRepository(first).createWatch(iitm)
        first.close()

        val reopened = Room.databaseBuilder(context, VartisDatabase::class.java, name).build()
        try {
            assertEquals(iitm, RoomWatchRepository(reopened).getWatch(iitm.id))
        } finally {
            reopened.close()
            context.deleteDatabase(name)
        }
    }

    @Test
    fun `toggle pause follows the status rules and records events`() = runBlocking {
        repository.createWatch(iitm)

        val paused = repository.togglePaused(iitm.id)!!
        assertEquals(LiveSearchStatus.PAUSED, paused.liveSearch.searchState.status)
        assertEquals(WatchEventKind.PAUSED, paused.events.first().kind)
        assertEquals(paused, repository.getWatch(iitm.id))

        val resumed = repository.togglePaused(iitm.id)!!
        assertEquals(LiveSearchStatus.ACTIVE, resumed.liveSearch.searchState.status)
        assertEquals(WatchEventKind.RESUMED, resumed.events.first().kind)
        assertEquals(iitm.events.size + 2, repository.getWatch(iitm.id)!!.events.size)
    }

    @Test
    fun `completed watches are terminal`() = runBlocking {
        repository.createWatch(iitm)

        repository.markCompleted(iitm.id)
        val afterToggle = repository.togglePaused(iitm.id)!!

        assertEquals(WatchStatus.COMPLETED, afterToggle.status)
        assertEquals(WatchEventKind.COMPLETED, afterToggle.events.first().kind)
        assertEquals(iitm.events.size + 1, afterToggle.events.size)
    }

    @Test
    fun `update replaces the stored watch and its history`() = runBlocking {
        repository.createWatch(iitm)
        val event = WatchEvent(WatchEventKind.ANNOUNCEMENT, "Admissions open", now, "Notice published.")
        val updated = iitm.copy(events = listOf(event) + iitm.events.take(1))

        repository.updateWatch(updated)

        assertEquals(updated, repository.getWatch(iitm.id))
        assertEquals(WatchStatus.FOUND, repository.getWatch(iitm.id)!!.status)
    }

    @Test
    fun `updating a missing watch does nothing`() = runBlocking {
        repository.updateWatch(iitm)
        assertNull(repository.getWatch(iitm.id))
        assertNull(repository.togglePaused(iitm.id))
    }

    @Test
    fun `delete removes the watch with its events and alerts`() = runBlocking {
        repository.createWatch(iitm)
        repository.addAlert(alert("a1", iitm.id))

        repository.deleteWatch(iitm.id)

        assertNull(repository.getWatch(iitm.id))
        assertTrue(repository.observeAlerts().first().isEmpty())
        assertEquals(0, db.query("SELECT * FROM watch_events", null).use { it.count })
    }

    @Test
    fun `observeWatches emits on create, update and delete`() = runBlocking {
        val watches = repository.observeWatches()
        assertEquals(emptyList<Watch>(), watches.first())

        repository.createWatch(iitm)
        awaitValue(watches) { it.map(Watch::id) == listOf(iitm.id) }

        repository.togglePaused(iitm.id)
        awaitValue(watches) { it.singleOrNull()?.status == WatchStatus.PAUSED }

        repository.deleteWatch(iitm.id)
        awaitValue(watches) { it.isEmpty() }
        Unit
    }

    @Test
    fun `observeWatch emits null once the watch is deleted`() = runBlocking {
        repository.createWatch(iitm)
        val single = repository.observeWatch(iitm.id)
        awaitValue(single) { it != null }

        repository.deleteWatch(iitm.id)
        awaitValue(single) { it == null }
        Unit
    }

    @Test
    fun `watches are listed newest first`() = runBlocking {
        demo.watches.forEach { repository.createWatch(it) }

        val stored = repository.observeWatches().first()

        assertEquals(demo.watches.sortedByDescending { it.createdAt }.map { it.id }, stored.map { it.id })
    }

    @Test
    fun `alerts can be marked read individually and all at once`() = runBlocking {
        repository.createWatch(iitm)
        repository.addAlert(alert("a1", iitm.id))
        repository.addAlert(alert("a2", iitm.id))

        repository.markAlertRead("a1")
        assertEquals(setOf("a1"), repository.observeAlerts().first().filter { it.isRead }.map { it.id }.toSet())

        repository.markAllAlertsRead()
        assertTrue(repository.observeAlerts().first().all { it.isRead })
    }

    @Test
    fun `insertIfAbsent never overwrites existing data`() = runBlocking {
        val userVersion = iitm.togglePaused(now)
        repository.createWatch(userVersion)

        repository.insertIfAbsent(demo.watches, demo.alerts + alert("orphan", LiveSearchId("missing")))

        assertEquals(userVersion, repository.getWatch(iitm.id))
        assertEquals(demo.watches.size, repository.observeWatches().first().size)
        assertEquals(demo.alerts.map { it.id }.toSet(), repository.observeAlerts().first().map { it.id }.toSet())
    }

    private fun Watch.withDeadline(date: LocalDate) =
        copy(liveSearch = liveSearch.copy(deadline = Deadline.On(date)))

    private fun alert(id: String, watchId: LiveSearchId) = AnnouncementAlert(
        id = id,
        watchId = watchId,
        institution = "IIT Madras",
        title = "Title $id",
        summary = "Summary",
        sourceUrl = null,
        detectedAt = now.minus(1, ChronoUnit.HOURS),
        isRead = false,
        isImportant = true,
    )
}
