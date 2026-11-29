package com.vartis.app.domain.model

import java.time.Instant

/**
 * A normalized, domain-agnostic item found by a connector — a job posting
 * today, potentially a flight or apartment listing in a future vertical.
 *
 * [attributes] holds whatever structured facts the source connector
 * extracted (e.g. "location" -> "Bangalore"), so the core engine can match
 * and rank without knowing what a "job" is.
 */
data class Candidate(
    val id: CandidateId,
    val connectorId: ConnectorId,
    val externalId: String,
    val title: String,
    val summary: String?,
    val url: String,
    val discoveredAt: Instant,
    val attributes: Map<String, String> = emptyMap(),
)