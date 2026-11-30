package com.vartis.app.ui.viewmodel

import com.vartis.app.domain.intent.ClarificationQuestion
import com.vartis.app.domain.model.Deadline
import com.vartis.app.domain.model.LiveSearchId
import com.vartis.app.domain.model.UserIntent
import com.vartis.app.domain.model.AnnouncementAlert
import com.vartis.app.domain.model.AppSettings
import com.vartis.app.domain.model.Watch
import com.vartis.app.domain.model.WatchDraft

/**
 * State of the watch-creation flow. One sealed hierarchy for the whole
 * flow — rather than a screen enum plus a bag of nullable fields — so
 * "Clarifying" without a question simply can't be constructed.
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
        val conversation: List<ConversationTurn>,
        val answerInput: String = "",
        val isSubmitting: Boolean = false,
        val errorMessage: String? = null,
    ) : VartisUiState()

    data class Confirming(
        val intent: UserIntent,
        val deadline: Deadline,
        val draft: WatchDraft,
        val conversation: List<ConversationTurn>,
    ) : VartisUiState()

    /** The watch was saved; screens read it back from the repository by id. */
    data class LiveSearchReady(
        val watchId: LiveSearchId,
    ) : VartisUiState()
}

/** One line of the create-watch conversation. */
data class ConversationTurn(
    val fromUser: Boolean,
    val text: String,
)

/** Everything outside the create flow: the user's watches and alert inbox. */
data class LibraryState(
    val isLoading: Boolean = true,
    val watches: List<Watch> = emptyList(),
    val alerts: List<AnnouncementAlert> = emptyList(),
    val checkingIds: Set<LiveSearchId> = emptySet(),
    val settings: AppSettings = AppSettings(),
) {
    val unreadCount: Int get() = alerts.count { !it.isRead }
    fun watch(id: LiveSearchId): Watch? = watches.firstOrNull { it.id == id }
}
