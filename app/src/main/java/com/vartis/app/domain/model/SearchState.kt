package com.vartis.app.domain.model

import java.time.Instant

enum class LiveSearchStatus {
    CREATED,
    UNDERSTANDING,
    ACTIVE,
    PAUSED,
    DORMANT,
    COMPLETED,
    CANCELLED,
    ERROR;

    /**
     * Deterministic, testable state machine per the Vartis spec (§11).
     * COMPLETED and CANCELLED are terminal. ERROR allows recovery back to
     * ACTIVE, or a manual CANCELLED.
     */
    fun canTransitionTo(target: LiveSearchStatus): Boolean = when (this) {
        CREATED -> target in setOf(UNDERSTANDING, CANCELLED)
        UNDERSTANDING -> target in setOf(ACTIVE, CANCELLED, ERROR)
        ACTIVE -> target in setOf(PAUSED, DORMANT, COMPLETED, CANCELLED, ERROR)
        PAUSED -> target in setOf(ACTIVE, CANCELLED)
        DORMANT -> target in setOf(ACTIVE, CANCELLED)
        COMPLETED -> false
        CANCELLED -> false
        ERROR -> target in setOf(ACTIVE, CANCELLED)
    }
}

/**
 * The scheduling/health state of a Live Search — kept separate from the
 * coarse [LiveSearchStatus] so "what is it doing" and "when does it run
 * next" can evolve independently once the Search Engine (M3) starts
 * scheduling checks.
 */
data class SearchState(
    val status: LiveSearchStatus,
    val lastCheckedAt: Instant? = null,
    val nextCheckAt: Instant? = null,
    val consecutiveErrorCount: Int = 0,
    val lastError: String? = null,
)