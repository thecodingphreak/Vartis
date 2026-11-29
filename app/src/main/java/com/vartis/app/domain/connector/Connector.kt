package com.vartis.app.domain.connector

import com.vartis.app.domain.model.Candidate
import com.vartis.app.domain.model.ConnectorId
import com.vartis.app.domain.model.UserIntent

/**
 * A source the Search Engine can query for candidates — e.g. Greenhouse,
 * Lever, Ashby (implemented in M6). The domain only knows this contract;
 * it never knows about a specific job board.
 *
 * Deliberately a single-shot suspend function rather than reactive: the
 * Search Engine (M3) owns scheduling, retries and backoff. A connector
 * just answers "given this intent, what's out there right now?".
 */
interface Connector {
    val id: ConnectorId

    /** Whether this connector applies to [intent] (e.g. a Jobs connector
     * returns false for a non-"jobs" domain intent). */
    fun supports(intent: UserIntent): Boolean

    /** Fetches and normalizes current candidates for [intent]. Implementations
     * own their own networking, pagination and normalization; the domain
     * only ever sees [Candidate]. */
    suspend fun fetchCandidates(intent: UserIntent): List<Candidate>
}