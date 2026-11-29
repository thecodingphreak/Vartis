package com.vartis.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vartis.app.domain.intent.IntentUnderstandingEngine
import com.vartis.app.domain.intent.IntentUnderstandingException
import com.vartis.app.domain.intent.IntentUnderstandingResult
import com.vartis.app.domain.model.Deadline
import com.vartis.app.domain.model.LiveSearch
import com.vartis.app.domain.model.LiveSearchId
import com.vartis.app.domain.model.LiveSearchStatus
import com.vartis.app.domain.model.Priority
import com.vartis.app.domain.model.SearchState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant

/**
 * Connects the UI to M2's [IntentUnderstandingEngine]. No business logic
 * lives in composables — this is the only place that calls into the
 * domain layer.
 */
class VartisViewModel(
    private val engine: IntentUnderstandingEngine,
) : ViewModel() {

    private val _uiState = MutableStateFlow<VartisUiState>(VartisUiState.Home())
    val uiState: StateFlow<VartisUiState> = _uiState.asStateFlow()

    fun onRawInputChanged(text: String) {
        (_uiState.value as? VartisUiState.Home)?.let { _uiState.value = it.copy(rawInput = text, errorMessage = null) }
    }

    fun onDeadlineChanged(deadline: Deadline) {
        (_uiState.value as? VartisUiState.Home)?.let { _uiState.value = it.copy(deadline = deadline) }
    }

    fun onAnswerChanged(text: String) {
        (_uiState.value as? VartisUiState.Clarifying)?.let { _uiState.value = it.copy(answerInput = text, errorMessage = null) }
    }

    fun onContinueFromHome() {
        val current = _uiState.value as? VartisUiState.Home ?: return
        if (current.rawInput.isBlank() || current.isSubmitting) return
        _uiState.value = current.copy(isSubmitting = true, errorMessage = null)

        viewModelScope.launch {
            try {
                applyResult(engine.start(current.rawInput.trim()), current.deadline)
            } catch (e: IntentUnderstandingException) {
                _uiState.value = current.copy(isSubmitting = false, errorMessage = "Vartis couldn't process that — try rephrasing.")
            }
        }
    }

    fun onContinueClarification() {
        val current = _uiState.value as? VartisUiState.Clarifying ?: return
        if (current.answerInput.isBlank() || current.isSubmitting) return
        _uiState.value = current.copy(isSubmitting = true, errorMessage = null)

        viewModelScope.launch {
            try {
                val previousResult = IntentUnderstandingResult.NeedsClarification(
                    intent = current.intent,
                    question = current.question,
                )

                val result = engine.continueWith(
                    previousResult = previousResult,
                    userMessage = current.answerInput.trim(),
                )
                applyResult(result, current.deadline)
            } catch (e: IntentUnderstandingException) {
                _uiState.value = current.copy(isSubmitting = false, errorMessage = "Vartis couldn't process that — try rephrasing.")
            }
        }
    }

    fun onConfirmLiveSearch() {
        val current = _uiState.value as? VartisUiState.Confirming ?: return

        val liveSearch = LiveSearch(
            id = LiveSearchId.new(),
            userIntent = current.intent,
            deadline = current.deadline,
            priority = Priority.NORMAL,
            createdAt = Instant.now(),
            searchState = SearchState(status = LiveSearchStatus.CREATED),
        )
            .withStatus(LiveSearchStatus.UNDERSTANDING)
            .withStatus(LiveSearchStatus.ACTIVE)

        _uiState.value = VartisUiState.LiveSearchReady(liveSearch)
    }

    fun onStartOver() {
        _uiState.value = VartisUiState.Home()
    }

    private fun applyResult(result: IntentUnderstandingResult, deadline: Deadline) {
        _uiState.value = when (result) {
            is IntentUnderstandingResult.Actionable -> VartisUiState.Confirming(intent = result.intent, deadline = deadline)
            is IntentUnderstandingResult.NeedsClarification -> VartisUiState.Clarifying(
                intent = result.intent,
                deadline = deadline,
                question = result.question,
            )
        }
    }
}