package com.vartis.app.domain.model

/**
 * The result of scoring a [] against a [UserIntent]: how well it
 * fits and, crucially, *why* — every meaningful notification must be able
 * to answer "why should I care now?".
 */
data class Match(
    val id: MatchId,
    val candidateId: CandidateId,
    val userIntentId: UserIntentId,
    val score: Double, // 0.0..1.0
    val reasons: List<MatchReason>,
)

/**
 * A single, explainable signal that contributed to a match — e.g.
 * "Matches your role". Built from structured facts, never a vague
 * "AI thinks you'll like this."
 */
data class MatchReason(
    val label: String,
    val satisfied: Boolean = true,
)