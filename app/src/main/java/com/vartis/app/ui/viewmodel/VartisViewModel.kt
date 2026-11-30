package com.vartis.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vartis.app.domain.intent.IntentUnderstandingEngine
import com.vartis.app.domain.intent.IntentUnderstandingException
import com.vartis.app.domain.intent.IntentUnderstandingResult
import com.vartis.app.domain.model.AppSettings
import com.vartis.app.domain.model.Deadline
import com.vartis.app.domain.model.IntentAttribute
import com.vartis.app.domain.model.LiveSearch
import com.vartis.app.domain.model.LiveSearchId
import com.vartis.app.domain.model.LiveSearchStatus
import com.vartis.app.domain.model.Priority
import com.vartis.app.domain.model.SearchState
import com.vartis.app.domain.model.UserIntent
import com.vartis.app.domain.model.Watch
import com.vartis.app.domain.model.WatchDraft
import com.vartis.app.domain.model.WatchEvent
import com.vartis.app.domain.model.WatchEventKind
import com.vartis.app.domain.model.WatchPreferences
import com.vartis.app.domain.model.WatchStatus
import com.vartis.app.domain.repository.SettingsRepository
import com.vartis.app.domain.repository.WatchRepository
import com.vartis.app.domain.source.InstitutionDirectory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * Connects the UI to the [IntentUnderstandingEngine] and to the persisted
 * watch library. No business logic lives in composables — this is the only
 * place that calls into the domain layer.
 *
 * The create flow is mirrored into [SavedStateHandle] so it survives process
 * death; the library is observed from [WatchRepository] and [SettingsRepository].
 */
class VartisViewModel(
    private val engine: IntentUnderstandingEngine,
    private val watchRepository: WatchRepository,
    private val settingsRepository: SettingsRepository,
    private val institutionDirectory: InstitutionDirectory,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
    private val simulatedCheckMillis: Long = 1400,
    private val clock: () -> Instant = Instant::now,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CreateFlowStateCodec.decode(savedStateHandle[KEY_CREATE_FLOW], ::draftFor) ?: VartisUiState.Home()
    )
    val uiState: StateFlow<VartisUiState> = _uiState.asStateFlow()

    private val checkingIds = MutableStateFlow<Set<LiveSearchId>>(emptySet())

    val library: StateFlow<LibraryState> = combine(
        watchRepository.observeWatches(),
        watchRepository.observeAlerts(),
        settingsRepository.settings,
        checkingIds,
    ) { watches, alerts, settings, checking ->
        LibraryState(isLoading = false, watches = watches, alerts = alerts, checkingIds = checking, settings = settings)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, LibraryState())

    /** Guards against a double-tap on "Start watching" while the insert is in flight. */
    private var isCreating = false

    init {
        viewModelScope.launch {
            _uiState.collect { savedStateHandle[KEY_CREATE_FLOW] = CreateFlowStateCodec.encode(it) }
        }
    }

    private fun draftFor(intent: UserIntent): WatchDraft = WatchDraft.from(intent, institutionDirectory)

    // ---------------------------------------------------------------- create flow

    fun onRawInputChanged(text: String) {
        (_uiState.value as? VartisUiState.Home)?.let { _uiState.value = it.copy(rawInput = text, errorMessage = null) }
    }

    fun onDeadlineChanged(deadline: Deadline) {
        _uiState.update { state ->
            when (state) {
                is VartisUiState.Home -> state.copy(deadline = deadline)
                is VartisUiState.Confirming -> state.copy(deadline = deadline)
                else -> state
            }
        }
    }

    fun onAnswerChanged(text: String) {
        (_uiState.value as? VartisUiState.Clarifying)?.let { _uiState.value = it.copy(answerInput = text, errorMessage = null) }
    }

    fun onContinueFromHome() {
        val current = _uiState.value as? VartisUiState.Home ?: return
        if (current.rawInput.isBlank() || current.isSubmitting) return
        _uiState.value = current.copy(isSubmitting = true, errorMessage = null)

        val message = current.rawInput.trim()
        viewModelScope.launch {
            try {
                applyResult(
                    result = engine.start(message),
                    deadline = current.deadline,
                    conversation = listOf(ConversationTurn(fromUser = true, text = message)),
                )
            } catch (e: IntentUnderstandingException) {
                _uiState.value = current.copy(isSubmitting = false, errorMessage = "Vartis couldn't process that — try rephrasing.")
            }
        }
    }

    fun onContinueClarification() {
        val current = _uiState.value as? VartisUiState.Clarifying ?: return
        if (current.answerInput.isBlank() || current.isSubmitting) return

        val answer = current.answerInput.trim()
        val conversation = current.conversation + ConversationTurn(fromUser = true, text = answer)
        _uiState.value = current.copy(isSubmitting = true, errorMessage = null, conversation = conversation, answerInput = "")

        viewModelScope.launch {
            try {
                val previousResult = IntentUnderstandingResult.NeedsClarification(
                    intent = current.intent,
                    question = current.question,
                )
                val result = engine.continueWith(previousResult = previousResult, userMessage = answer)
                applyResult(result, current.deadline, conversation)
            } catch (e: IntentUnderstandingException) {
                _uiState.value = current.copy(isSubmitting = false, errorMessage = "Vartis couldn't process that — try rephrasing.")
            }
        }
    }

    /** Lets the user correct one interpreted detail before confirming. */
    fun onEditAttribute(key: String, value: String) {
        val current = _uiState.value as? VartisUiState.Confirming ?: return
        val trimmed = value.trim()
        val existing = current.intent.attributes
        val updated = when {
            trimmed.isEmpty() -> existing.filterNot { it.key == key }
            existing.any { it.key == key } -> existing.map { if (it.key == key) it.copy(values = listOf(trimmed)) else it }
            else -> existing + IntentAttribute(key = key, values = listOf(trimmed), required = true)
        }
        val intent = current.intent.copy(attributes = updated)
        _uiState.value = current.copy(intent = intent, draft = draftFor(intent))
    }

    /** Leaves the flow and returns to Home with the original request still in the input. */
    fun onEditRequest() {
        val raw = when (val state = _uiState.value) {
            is VartisUiState.Clarifying -> state.intent.rawExpression
            is VartisUiState.Confirming -> state.intent.rawExpression
            is VartisUiState.Home -> return
            is VartisUiState.LiveSearchReady -> ""
        }
        _uiState.value = VartisUiState.Home(rawInput = raw)
    }

    fun onConfirmLiveSearch(preferences: WatchPreferences) {
        val current = _uiState.value as? VartisUiState.Confirming ?: return
        if (isCreating) return
        isCreating = true
        val now = clock()

        var liveSearch = LiveSearch(
            id = LiveSearchId.new(),
            userIntent = current.intent,
            deadline = current.deadline,
            priority = Priority.NORMAL,
            createdAt = now,
            searchState = SearchState(status = LiveSearchStatus.CREATED),
        )
            .withStatus(LiveSearchStatus.UNDERSTANDING)
            .withStatus(LiveSearchStatus.ACTIVE)
        liveSearch = liveSearch.copy(
            searchState = liveSearch.searchState.copy(
                lastCheckedAt = now,
                nextCheckAt = now.plus(library.value.settings.checkFrequency.interval),
            )
        )

        val watch = Watch(
            liveSearch = liveSearch,
            draft = current.draft,
            preferences = preferences,
            events = listOf(
                WatchEvent(WatchEventKind.CHECKED, "Initial snapshot of the source captured", now, "Simulated — no network request was made."),
                WatchEvent(WatchEventKind.CREATED, "Watch created", now),
            ),
        )
        viewModelScope.launch {
            try {
                watchRepository.createWatch(watch)
                if (_uiState.value is VartisUiState.Confirming) {
                    _uiState.value = VartisUiState.LiveSearchReady(watch.id)
                }
            } finally {
                isCreating = false
            }
        }
    }

    fun onStartOver() {
        _uiState.value = VartisUiState.Home()
    }

    private fun applyResult(result: IntentUnderstandingResult, deadline: Deadline, conversation: List<ConversationTurn>) {
        _uiState.value = when (result) {
            is IntentUnderstandingResult.Actionable -> VartisUiState.Confirming(
                intent = result.intent,
                deadline = deadline,
                draft = draftFor(result.intent),
                conversation = conversation,
            )

            is IntentUnderstandingResult.NeedsClarification -> VartisUiState.Clarifying(
                intent = result.intent,
                deadline = deadline,
                question = result.question,
                conversation = conversation + ConversationTurn(fromUser = false, text = result.question.prompt),
            )
        }
    }

    // ---------------------------------------------------------------- library

    fun onTogglePause(id: LiveSearchId) {
        viewModelScope.launch { watchRepository.togglePaused(id) }
    }

    fun onMarkCompleted(id: LiveSearchId) {
        viewModelScope.launch { watchRepository.markCompleted(id) }
    }

    fun onDeleteWatch(id: LiveSearchId) {
        viewModelScope.launch { watchRepository.deleteWatch(id) }
    }

    /** Simulated "check now": no network request is made. */
    fun onCheckNow(id: LiveSearchId) {
        val watch = library.value.watch(id) ?: return
        if (id in checkingIds.value || watch.status == WatchStatus.PAUSED || watch.status == WatchStatus.COMPLETED) return

        checkingIds.update { it + id }
        viewModelScope.launch {
            try {
                delay(simulatedCheckMillis)
                val now = clock()
                val next = now.plus(library.value.settings.checkFrequency.interval)
                watchRepository.updateWatch(id) {
                    it.checked(now, next, WatchEvent(WatchEventKind.CHECKED, "Checked source — no new notice", now, "Simulated check."))
                }
            } finally {
                checkingIds.update { it - id }
            }
        }
    }

    fun onAlertRead(alertId: String) {
        viewModelScope.launch { watchRepository.markAlertRead(alertId) }
    }

    fun onMarkAllRead() {
        viewModelScope.launch { watchRepository.markAllAlertsRead() }
    }

    fun onSettingsChanged(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { settingsRepository.update(transform) }
    }

    private companion object {
        const val KEY_CREATE_FLOW = "create_flow"
    }
}
