package com.vartis.app.domain.intent

import com.vartis.app.domain.model.UserIntentId
import com.vartis.app.domain.model.IntentAttribute
import com.vartis.app.domain.model.UserIntent

/**
 * Deterministically validates the structural completeness of an interpreted
 * intent.
 *
 * The provider's isActionable flag is deliberately NOT trusted.
 *
 * Vartis decides actionability from the actual content of the intent.
 */
internal object IntentValidator {

    fun evaluate(
        domain: String?,
        rawExpression: String,
        attributes: List<IntentAttribute>,
        missingAttributeKey: String?,
        clarificationPrompt: String?,
    ): ValidationOutcome {
        val normalizedDomain = domain?.trim().orEmpty()
        val normalizedExpression = rawExpression.trim()

        if (normalizedDomain.isEmpty()) {
            return ValidationOutcome.NeedsClarification(
                ClarificationQuestion(
                    missingAttributeKey = "domain",
                    prompt = "What are you looking for?",
                )
            )
        }

        val validAttributes = attributes
            .filter { it.key.isNotBlank() }
            .filter { it.values.any { value -> value.isNotBlank() } }

        val normalizedMissingKey = missingAttributeKey?.trim().orEmpty()

        if (
            normalizedMissingKey.isNotEmpty() &&
            validAttributes.none { it.key == normalizedMissingKey }
        ) {
            val question = clarificationPrompt
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: "Could you provide more information about $normalizedMissingKey?"
`
            .
            return ValidationOutcome.NeedsClarification(
                ClarificationQuestion(
                    missingAttributeKey = normalizedMissingKey,
                    prompt = question,
                )
            )
        }

        if (validAttributes.isEmpty()) {
            return ValidationOutcome.NeedsClarification(
                ClarificationQuestion(
                    missingAttributeKey = "requirements",
                    prompt = "What requirements are important to you?",
                )
            )
        }

        val intent = UserIntent(
            id = UserIntentId.new(),
            domain = normalizedDomain,
            rawExpression = normalizedExpression,
            attributes = validAttributes,
            isActionable = true,
        )

        return ValidationOutcome.Actionable(intent)
    }
}

internal sealed class ValidationOutcome {

    data class Actionable(
        val intent: UserIntent,
    ) : ValidationOutcome()

    data class NeedsClarification(
        val question: ClarificationQuestion,
    ) : ValidationOutcome()
}