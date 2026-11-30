package com.vartis.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.vartis.app.demo.intent.DemoIntentUnderstandingProvider
import com.vartis.app.demo.sources.DemoInstitutionDirectory
import com.vartis.app.domain.intent.IntentUnderstandingEngine
import com.vartis.app.domain.model.AnnouncementAlert
import com.vartis.app.domain.model.AppSettings
import com.vartis.app.domain.model.CheckFrequency
import com.vartis.app.domain.model.Deadline
import com.vartis.app.domain.model.LiveSearchId
import com.vartis.app.domain.model.Watch
import com.vartis.app.domain.model.WatchPreferences
import com.vartis.app.domain.model.WatchStatus
import com.vartis.app.domain.repository.SettingsRepository
import com.vartis.app.domain.repository.WatchRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.Instant
import java.time.LocalDate

/** Runs under Robolectric because saved state is encoded with the platform's org.json. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class VartisViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val now = Instant.parse("2026-11-30T10:00:00Z")
    private val watches = FakeWatchRepository()
    private val settings = FakeSettingsRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(handle: SavedStateHandle = SavedStateHandle()) = VartisViewModel(
        engine = IntentUnderstandingEngine(DemoIntentUnderstandingProvider()),
        watchRepository = watches,
        settingsRepository = settings,
        institutionDirectory = DemoInstitutionDirectory,
        savedStateHandle = handle,
        simulatedCheckMillis = 10,
        clock = { now },
    )

    private fun VartisViewModel.submit(text: String) {
        onRawInputChanged(text)
        onContinueFromHome()
    }

    @Test
    fun `confirming a request persists the watch and shows it in the library`() = runTest(dispatcher) {
        val vm = viewModel()
        settings.update { it.copy(checkFrequency = CheckFrequency.HOURLY) }

        vm.submit("Notify me when IIT Madras opens admissions for 2027.")
        val confirming = vm.uiState.value as VartisUiState.Confirming
        assertEquals("IIT Madras", confirming.draft.institution)

        vm.onConfirmLiveSearch(WatchPreferences(relatedUpdates = true))
        advanceUntilIdle()

        val ready = vm.uiState.value as VartisUiState.LiveSearchReady
        val stored = watches.getWatch(ready.watchId)!!
        assertEquals(confirming.draft, stored.draft)
        assertTrue(stored.preferences.relatedUpdates)
        assertEquals(now.plus(CheckFrequency.HOURLY.interval), stored.liveSearch.searchState.nextCheckAt)
        assertEquals(stored, vm.library.value.watch(ready.watchId))
        assertFalse(vm.library.value.isLoading)
    }

    @Test
    fun `library actions go through the repository`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.submit("Tell me when GATE 2027 admit cards are released.")
        vm.onConfirmLiveSearch(WatchPreferences())
        val id = (vm.uiState.value as VartisUiState.LiveSearchReady).watchId

        vm.onTogglePause(id)
        assertEquals(WatchStatus.PAUSED, vm.library.value.watch(id)!!.status)

        vm.onTogglePause(id)
        vm.onCheckNow(id)
        assertTrue(id in vm.library.value.checkingIds)
        advanceUntilIdle()
        assertFalse(id in vm.library.value.checkingIds)
        assertEquals("Checked source — no new notice", vm.library.value.watch(id)!!.events.first().title)

        vm.onMarkCompleted(id)
        assertEquals(WatchStatus.COMPLETED, vm.library.value.watch(id)!!.status)

        vm.onDeleteWatch(id)
        assertEquals(null, vm.library.value.watch(id))
    }

    @Test
    fun `settings changes are saved to the settings repository`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.onSettingsChanged { it.copy(quietHours = true) }

        assertTrue(settings.current.value.quietHours)
        assertTrue(vm.library.value.settings.quietHours)
    }

    @Test
    fun `review state is restored after process death`() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val before = viewModel(handle)
        before.submit("Notify me when IIT Madras opens admissions for 2027.")
        before.onDeadlineChanged(Deadline.On(LocalDate.of(2027, 1, 15)))
        before.onEditAttribute("cycle", "2028")
        val expected = before.uiState.value as VartisUiState.Confirming

        val restored = viewModel(handle.copyAsAfterProcessDeath()).uiState.value

        assertEquals(expected, restored)
    }

    @Test
    fun `clarification interrupted mid-answer is restored ready to resend`() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val before = viewModel(handle)
        before.submit("Let me know when admit cards come out")
        val clarifying = before.uiState.value as VartisUiState.Clarifying

        // Simulate the process dying while the answer was being processed.
        val inFlight = clarifying.copy(
            conversation = clarifying.conversation + ConversationTurn(fromUser = true, text = "GATE"),
            isSubmitting = true,
        )
        handle["create_flow"] = CreateFlowStateCodec.encode(inFlight)

        val restored = viewModel(handle.copyAsAfterProcessDeath()).uiState.value as VartisUiState.Clarifying
        assertEquals(clarifying.conversation, restored.conversation)
        assertEquals("GATE", restored.answerInput)
        assertFalse(restored.isSubmitting)

        // And the restored flow still works end to end.
        val vm = viewModel(handle.copyAsAfterProcessDeath())
        vm.onContinueClarification()
        assertEquals("GATE", (vm.uiState.value as VartisUiState.Confirming).draft.institution)
    }

    @Test
    fun `created screen is restored by watch id`() = runTest(dispatcher) {
        val handle = SavedStateHandle()
        val before = viewModel(handle)
        before.submit("Tell me when UPSC publishes its next recruitment notification.")
        before.onConfirmLiveSearch(WatchPreferences())
        val ready = before.uiState.value as VartisUiState.LiveSearchReady

        val after = viewModel(handle.copyAsAfterProcessDeath())

        assertEquals(ready, after.uiState.value)
        assertNotNull(after.library.value.watch(ready.watchId))
    }

    @Test
    fun `unreadable saved state falls back to Home`() = runTest(dispatcher) {
        val vm = viewModel(SavedStateHandle(mapOf("create_flow" to "{not json")))
        assertEquals(VartisUiState.Home(), vm.uiState.value)
    }

    /** Only what a Bundle keeps survives process death: copy the saved values into a fresh handle. */
    private fun SavedStateHandle.copyAsAfterProcessDeath() =
        SavedStateHandle(keys().associateWith { get<Any?>(it) })
}

private class FakeWatchRepository : WatchRepository {
    private val watches = MutableStateFlow<List<Watch>>(emptyList())
    private val alerts = MutableStateFlow<List<AnnouncementAlert>>(emptyList())

    override fun observeWatches(): Flow<List<Watch>> = watches
    override fun observeWatch(id: LiveSearchId): Flow<Watch?> = watches.map { list -> list.firstOrNull { it.id == id } }
    override suspend fun getWatch(id: LiveSearchId): Watch? = watches.value.firstOrNull { it.id == id }

    override suspend fun createWatch(watch: Watch) {
        check(getWatch(watch.id) == null)
        watches.update { listOf(watch) + it }
    }

    override suspend fun updateWatch(watch: Watch) {
        watches.update { list -> list.map { if (it.id == watch.id) watch else it } }
    }

    override suspend fun updateWatch(id: LiveSearchId, transform: (Watch) -> Watch): Watch? {
        val updated = getWatch(id)?.let(transform) ?: return null
        updateWatch(updated)
        return updated
    }

    override suspend fun togglePaused(id: LiveSearchId) = updateWatch(id) { it.togglePaused(Instant.now()) }
    override suspend fun markCompleted(id: LiveSearchId) = updateWatch(id) { it.completed(Instant.now()) }

    override suspend fun deleteWatch(id: LiveSearchId) {
        watches.update { list -> list.filterNot { it.id == id } }
        alerts.update { list -> list.filterNot { it.watchId == id } }
    }

    override fun observeAlerts(): Flow<List<AnnouncementAlert>> = alerts
    override suspend fun addAlert(alert: AnnouncementAlert) = alerts.update { it + alert }
    override suspend fun markAlertRead(alertId: String) =
        alerts.update { list -> list.map { if (it.id == alertId) it.copy(isRead = true) else it } }

    override suspend fun markAllAlertsRead() = alerts.update { list -> list.map { it.copy(isRead = true) } }

    override suspend fun insertIfAbsent(watches: List<Watch>, alerts: List<AnnouncementAlert>) {
        watches.filter { getWatch(it.id) == null }.forEach { createWatch(it) }
        alerts.forEach { alert -> if (this.alerts.value.none { it.id == alert.id }) addAlert(alert) }
    }
}

private class FakeSettingsRepository : SettingsRepository {
    val current = MutableStateFlow(AppSettings())
    override val settings: Flow<AppSettings> = current
    override suspend fun update(transform: (AppSettings) -> AppSettings) = current.update(transform)
}
