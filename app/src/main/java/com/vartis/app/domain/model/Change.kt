package com.vartis.app.domain.model

import java.time.Instant

/**
 * A meaningful change detected for a Live Search. Not every diff is worth
 * surfacing — that evaluation happens in the Search Engine (M3); this just
 * models the vocabulary of change types the domain understands.
 */
sealed class Change {
    abstract val detectedAt: Instant

    data class NewCandidate(
        val candidateId: CandidateId,
        override val detectedAt: Instant,
    ) : Change()

    data class UpdatedCandidate(
        val candidateId: CandidateId,
        val updatedFields: Set<String>,
        override val detectedAt: Instant,
    ) : Change()

    data class RemovedCandidate(
        val candidateId: CandidateId,
        override val detectedAt: Instant,
    ) : Change()

    data class DeadlineApproaching(
        val liveSearchId: LiveSearchId,
        override val detectedAt: Instant,
    ) : Change()
}