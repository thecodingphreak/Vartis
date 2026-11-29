package com.vartis.app.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.time.Instant

class LiveSearchStatusTest {

    @Test
    fun `created can move to understanding or cancelled`() {
        assertTrue(LiveSearchStatus.CREATED.canTransitionTo(LiveSearchStatus.UNDERSTANDING))
        assertTrue(LiveSearchStatus.CREATED.canTransitionTo(LiveSearchStatus.CANCELLED))
    }

    @Test
    fun `created cannot jump straight to active`() {
        assertFalse(LiveSearchStatus.CREATED.canTransitionTo(LiveSearchStatus.ACTIVE))
    }

    @Test
    fun `active can pause, go dormant, complete, cancel or error`() {
        val active = LiveSearchStatus.ACTIVE
        assertTrue(active.canTransitionTo(LiveSearchStatus.PAUSED))
        assertTrue(active.canTransitionTo(LiveSearchStatus.DORMANT))
        assertTrue(active.canTransitionTo(LiveSearchStatus.COMPLETED))
        assertTrue(active.canTransitionTo(LiveSearchStatus.CANCELLED))
        assertTrue(active.canTransitionTo(LiveSearchStatus.ERROR))
    }

    @Test
    fun `completed and cancelled are terminal`() {
        LiveSearchStatus.values()
            .filter { it != LiveSearchStatus.COMPLETED }
            .forEach { assertFalse(LiveSearchStatus.COMPLETED.canTransitionTo(it)) }

        LiveSearchStatus.values()
            .filter { it != LiveSearchStatus.CANCELLED }
            .forEach { assertFalse(LiveSearchStatus.CANCELLED.canTransitionTo(it)) }
    }

    @Test
    fun `liveSearch withStatus enforces the same rules`() {
        val liveSearch = sampleLiveSearch()

        val understanding = liveSearch.withStatus(LiveSearchStatus.UNDERSTANDING)
        assertTrue(understanding.searchState.status == LiveSearchStatus.UNDERSTANDING)

        try {
            liveSearch.withStatus(LiveSearchStatus.COMPLETED)
            fail("expected IllegalStateException: CREATED -> COMPLETED is not legal")
        } catch (e: IllegalStateException) {
            // expected
        }
    }

    private fun sampleLiveSearch(): LiveSearch = LiveSearch(
        id = LiveSearchId.new(),
        userIntent = UserIntent(
            id = UserIntentId.new(),
            domain = "jobs",
            rawExpression = "I want a software internship",
            attributes = listOf(
                IntentAttribute(
                    key = "role",
                    values = listOf("backend")
                )
            ),
            isActionable = true,
        ),
        deadline = Deadline.None,
        priority = Priority.NORMAL,
        createdAt = Instant.now(),
        searchState = SearchState(status = LiveSearchStatus.CREATED),
    )
}