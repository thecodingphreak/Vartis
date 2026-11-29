package com.vartis.app.domain.model

import java.time.Instant

/**
 * A [Candidate] paired with its [Match] against a specific Live Search —
 * this is what actually gets stored in a search's "relevant results" and
 * shown to the user.
 */
data class SearchResult(
    val candidate: Candidate,
    val match: Match,
    val firstSeenAt: Instant,
    val isNew: Boolean,
)

/**
 * A record that a notification was sent for a Live Search, kept so the
 * notification policy (M9) can avoid re-notifying on the same result and
 * so the user can see their notification history.
 */
data class NotificationRecord(
    val id: String,
    val liveSearchId: LiveSearchId,
    val candidateId: CandidateId,
    val sentAt: Instant,
    val reason: String,
)