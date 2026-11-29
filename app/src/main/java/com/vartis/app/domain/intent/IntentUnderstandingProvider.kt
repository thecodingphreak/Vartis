package com.vartis.app.domain.intent

import com.vartis.app.domain.model.IntentAttribute
import com.vartis.app.domain.model.UserIntent

/**
 * The AI capability M2 needs, abstracted away from any specific model or
 * SDK. The domain calls this interface only — nothing in domain/ knows
 * about OpenAI, Anthropic, Gemini, or HTTP. A real implementation is added
 * later, outside the domain layer.
 */
interface IntentUnderstandingProvider {
    suspend fun interpret(
        context: IntentUnderstandingContext
    ): ProviderInterpretation
}

/**
 * Everything the provider needs to interpret the latest user message.
 */
data class IntentUnderstandingContext(
    val priorIntent: UserIntent?,
    val previousQuestion: ClarificationQuestion?,
    val latestUserMessage: String,
)

/**
 * The provider's raw, untrusted interpretation.
 */
data class ProviderInterpretation(
    val domain: String,
    val attributes: List<IntentAttribute>,
    val isActionable: Boolean,
    val missingAttributeKey: String? = null,
    val clarificationPrompt: String? = null,
)