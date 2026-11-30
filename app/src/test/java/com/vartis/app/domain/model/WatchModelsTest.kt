package com.vartis.app.domain.model

import com.vartis.app.demo.sources.DemoInstitutionDirectory
import com.vartis.app.demo.watch.DemoWatchLibrary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class WatchModelsTest {

    private fun intent(vararg attrs: Pair<String, String>) = UserIntent(
        id = UserIntentId.new(),
        domain = "announcement",
        rawExpression = "raw",
        attributes = attrs.map { IntentAttribute(it.first, listOf(it.second)) },
        isActionable = true,
    )

    @Test
    fun `draft for a registry institution carries its official source`() {
        val draft = WatchDraft.from(directory = DemoInstitutionDirectory, intent = intent("institution" to "IIT Madras", "announcement" to "Admissions opening", "cycle" to "2027"))

        assertEquals(SourceVerification.REGISTRY_MATCH, draft.source.verification)
        assertEquals("iitm.ac.in", draft.source.domain)
        assertTrue(draft.trigger.contains("admissions opening for 2027"))
        assertTrue(draft.trigger.contains("iitm.ac.in"))
    }

    @Test
    fun `draft for an unknown institution is unverified and has no url`() {
        val draft = WatchDraft.from(directory = DemoInstitutionDirectory, intent = intent("institution" to "Anna University", "announcement" to "Results declaration"))

        assertEquals(SourceVerification.UNVERIFIED, draft.source.verification)
        assertNull(draft.source.url)
        assertNull(draft.cycle)
    }

    @Test
    fun `demo library covers every watch status`() {
        val library = DemoWatchLibrary(Instant.now())
        val statuses = library.watches.map { it.status }.toSet()

        assertEquals(WatchStatus.entries.toSet(), statuses)
        library.alerts.forEach { alert ->
            assertTrue(library.watches.any { it.id == alert.watchId })
        }
    }

    @Test
    fun `status follows the live search state and detected announcements`() {
        val waiting = DemoWatchLibrary().watches.first { it.status == WatchStatus.WAITING }

        val paused = waiting.copy(liveSearch = waiting.liveSearch.withStatus(LiveSearchStatus.PAUSED))
        assertEquals(WatchStatus.PAUSED, paused.status)

        val found = waiting.copy(events = listOf(WatchEvent(WatchEventKind.ANNOUNCEMENT, "Out", Instant.now())) + waiting.events)
        assertEquals(WatchStatus.FOUND, found.status)

        val completed = found.copy(liveSearch = found.liveSearch.withStatus(LiveSearchStatus.COMPLETED))
        assertEquals(WatchStatus.COMPLETED, completed.status)
    }
}
