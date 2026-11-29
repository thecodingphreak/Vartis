package com.vartis.app.domain.model

import java.time.Instant

/**
 * The central persistent object in Vartis: a user's standing intention,
 * which keeps working until it's fulfilled, cancelled, or otherwise
 * resolved. Everything else in the engine exists to serve this.
 */
data class LiveSearch(
    val id: LiveSearchId,
    val userIntent: UserIntent,
    val deadline: Deadline,
    val priority: Priority,
    val createdAt: Instant,
    val searchState: SearchState,
    val results: List<SearchResult> = emptyList(),
    val notificationHistory: List<NotificationRecord> = emptyList(),
) {
    /**
     * Moves this Live Search to [newStatus], enforcing the state machine
     * defined on [LiveSearchStatus]. Throws on an illegal transition so bad
     * states fail loudly instead of silently corrupting data.
     */
    fun withStatus(newStatus: LiveSearchStatus): LiveSearch {
        val current = searchState.status
        check(current.canTransitionTo(newStatus)) {
            "Illegal LiveSearch transition: $current -> $newStatus"
        }
        return copy(searchState = searchState.copy(status = newStatus))
    }
}