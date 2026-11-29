package com.vartis.app.ui.viewmodel

import com.vartis.app.domain.intent.ClarificationQuestion
import com.vartis.app.domain.model.Deadline
import com.vartis.app.domain.model.LiveSearch
import com.vartis.app.domain.model.UserIntent

/**
 * The single source of truth for which screen is showing and what it
 * needs. One sealed hierarchy for the whole flow — rather than a screen
 * enum plus a bag of nullable fields — so "Clarifying" without a question
 * simply can't be constructed.
 */
sealed class VartisUiState {

    data class Home(
        val rawInput: String = "",
        val deadline: Deadline = Deadline.None,
        val isSubmitting: Boolean = false,
        val errorMessage: String? = null,
    ) : VartisUiState()

    data class Clarifying(
        val intent: UserIntent,
        val deadline: Deadline,
        val question: ClarificationQuestion,
        val answerInput: String = "",
        val isSubmitting: Boolean = false,
        val errorMessage: String? = null,
    ) : VartisUiState()

    data class Confirming(
        val intent: UserIntent,
        val deadline: Deadline,
    ) : VartisUiState()

    data class LiveSearchReady(
        val liveSearch: LiveSearch,
    ) : VartisUiState()
}