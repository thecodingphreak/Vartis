package com.vartis.app.domain.intent

import com.vartis.app.domain.model.UserIntent

/**
 * The outcome of one round of intent understanding: either the intent is
 * ready to search on, or Vartis still needs one more piece of information.
 *
 * Modeled as a sealed class rather than an enum + nullable question so an
 * illegal state — NEEDS_CLARIFICATION with no question to ask — can't be
 * constructed at all.
 */
sealed class IntentUnderstandingResult {
    abstract val intent: UserIntent

    data class Actionable(
        override val intent: UserIntent
    ) : IntentUnderstandingResult()

    data class NeedsClarification(
        override val intent: UserIntent,
        val question: ClarificationQuestion,
    ) : IntentUnderstandingResult()
}

/**
 * A single thing Vartis still needs to know, tied to the specific missing
 * attribute rather than being an arbitrary UI string — so the user's answer
 * can be routed back to updating that exact attribute.
 */
data class ClarificationQuestion(
    val missingAttributeKey: String,
    val prompt: String,
)