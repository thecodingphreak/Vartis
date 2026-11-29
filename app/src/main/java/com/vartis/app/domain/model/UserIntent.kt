package com.vartis.app.domain.model

/**
 * The structured representation of what a user wants, extracted (by the
 * clarification engine, added in M2) from their natural-language request.
 *
 * The core domain stays domain-agnostic: it doesn't know what a "job" or
 * "apartment" is. [domain] tags which vertical this intent belongs to
 * (e.g. "jobs"), and [attributes] carries the actual structured criteria as
 * generic key/value pairs so a domain-specific layer (e.g. a future Jobs
 * package) can interpret them without the core caring.
 */
data class UserIntent(
    val id: UserIntentId,
    val domain: String,
    val rawExpression: String,
    val attributes: List<IntentAttribute>,
    val isActionable: Boolean,
)

/**
 * A single structured criterion extracted from the user's request, e.g.
 * key = "role", values = ["backend", "ai/ml"].
 *
 * [required] marks a criterion the user explicitly insisted on (as opposed
 * to one loosely inferred), so later stages can weight it more heavily.
 */
data class IntentAttribute(
    val key: String,
    val values: List<String>,
    val required: Boolean = false,
)