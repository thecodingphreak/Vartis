package com.vartis.app.domain.intent

import com.vartis.app.domain.model.IntentAttribute
import com.vartis.app.domain.model.UserIntent
import com.vartis.app.domain.model.UserIntentId
import kotlinx.coroutines.CancellationException

/**
 * Main coordinator for one or more rounds of intent understanding.
 *
 * The engine:
 * 1. Sends the latest user message to the provider.
 * 2. Merges the provider's attributes with the previous intent.
 * 3. Deterministically validates the resulting intent.
 * 4. Returns either an actionable intent or a clarification question.
 *
 * No Android or AI SDK dependencies belong here.
 */
class IntentUnderstandingEngine(
    private val provider: IntentUnderstandingProvider,
) {

    suspend fun start(
        userMessage: String,
    ): IntentUnderstandingResult {
        require(userMessage.isNotBlank()) {
            "userMessage must not be blank"
        }

        return process(
            previousIntent = null,
            previousQuestion = null,
            userMessage = userMessage,
        )
    }

    suspend fun continueWith(
        previousResult: IntentUnderstandingResult.NeedsClarification,
        userMessage: String,
    ): IntentUnderstandingResult {
        require(userMessage.isNotBlank()) {
            "userMessage must not be blank"
        }

        return process(
            previousIntent = previousResult.intent,
            previousQuestion = previousResult.question,
            userMessage = userMessage,
        )
    }

    private suspend fun process(
        previousIntent: UserIntent?,
        previousQuestion: ClarificationQuestion?,
        userMessage: String,
    ): IntentUnderstandingResult {
        val interpretation = try {
            provider.interpret(
                IntentUnderstandingContext(
                    priorIntent = previousIntent,
                    previousQuestion = previousQuestion,
                    latestUserMessage = userMessage,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw IntentUnderstandingException(
                message = "Intent understanding provider failed.",
                cause = e,
            )
        }

        val domain = interpretation.domain.ifBlank {
            previousIntent?.domain.orEmpty()
        }

        val mergedAttributes = IntentAttributeMerger.merge(
            existing = previousIntent?.attributes.orEmpty(),
            incoming = interpretation.attributes,
        )

        val outcome = IntentValidator.evaluate(
            domain = domain,
            rawExpression = previousIntent?.rawExpression ?: userMessage,
            attributes = mergedAttributes,
            missingAttributeKey = interpretation.missingAttributeKey,
            clarificationPrompt = interpretation.clarificationPrompt,
        )

        val intent = UserIntent(
            id = previousIntent?.id ?: UserIntentId.new(),
            domain = domain,
            rawExpression = previousIntent?.rawExpression ?: userMessage,
            attributes = mergedAttributes,
            isActionable = outcome is ValidationOutcome.Actionable,
        )

        return when (outcome) {
            is ValidationOutcome.Actionable ->
                IntentUnderstandingResult.Actionable(intent)

            is ValidationOutcome.NeedsClarification ->
                IntentUnderstandingResult.NeedsClarification(
                    intent = intent,
                    question = outcome.question,
                )
        }
    }
}

/**
 * Stable domain-level exception exposed by the intent layer.
 */
class IntentUnderstandingException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)