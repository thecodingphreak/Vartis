package com.vartis.app.demo.intent

import com.vartis.app.domain.intent.IntentUnderstandingContext
import com.vartis.app.domain.intent.IntentUnderstandingProvider
import com.vartis.app.domain.intent.ProviderInterpretation
import com.vartis.app.domain.model.IntentAttribute

/**
 * Deterministic demo provider for the UI milestone.
 *
 * It deliberately does not call an AI API. Its job is to let the complete
 * intent -> clarification -> confirmation flow be exercised end-to-end.
 */
class DemoIntentUnderstandingProvider : IntentUnderstandingProvider {

    override suspend fun interpret(
        context: IntentUnderstandingContext
    ): ProviderInterpretation {

        val text = context.latestUserMessage.trim().lowercase()

        val priorDomain = context.priorIntent?.domain.orEmpty()

        val domain = if (priorDomain.isNotBlank()) {
            priorDomain
        } else {
            detectDomain(text)
        }

        val attributes = buildList {

            context.previousQuestion?.let { question ->
                add(
                    IntentAttribute(
                        key = question.missingAttributeKey,
                        values = listOf(context.latestUserMessage.trim()),
                        required = true,
                    )
                )
            }

            addAll(
                extractKeywordAttributes(
                    text = text,
                    domain = domain,
                )
            )
        }

        val mergedAttributes = attributes
            .groupBy { it.key }
            .map { (key, values) ->
                IntentAttribute(
                    key = key,
                    values = values.flatMap { it.values }.distinct(),
                    required = values.any { it.required },
                )
            }

        val knownKeys = (
                context.priorIntent?.attributes.orEmpty() +
                        mergedAttributes
                )
            .map { it.key }
            .toSet()

        val requiredKeys = REQUIRED_KEYS_BY_DOMAIN[domain].orEmpty()

        val missingKey = requiredKeys.firstOrNull {
            it !in knownKeys
        }

        return ProviderInterpretation(
            domain = domain,
            attributes = mergedAttributes,
            isActionable = missingKey == null,
            missingAttributeKey = missingKey,
            clarificationPrompt = questionFor(
                domain = domain,
                missingKey = missingKey,
            ),
        )
    }

    private fun detectDomain(text: String): String {
        return when {
            listOf(
                "internship",
                "job",
                "jobs",
                "career",
                "developer",
                "software engineer",
            ).any { text.contains(it) } -> "jobs"

            listOf(
                "laptop",
                "phone",
                "mobile",
                "product",
                "buy",
                "purchase",
            ).any { text.contains(it) } -> "product"

            listOf(
                "flight",
                "flights",
                "hotel",
                "travel",
            ).any { text.contains(it) } -> "travel"

            else -> "general"
        }
    }

    private fun extractKeywordAttributes(
        text: String,
        domain: String,
    ): List<IntentAttribute> {

        val result = mutableListOf<IntentAttribute>()

        when (domain) {

            "jobs" -> {
                if (
                    listOf(
                        "backend",
                        "frontend",
                        "android",
                        "ios",
                        "software",
                        "data",
                        "machine learning",
                    ).any { text.contains(it) }
                ) {
                    val role = when {
                        text.contains("backend") -> "backend"
                        text.contains("frontend") -> "frontend"
                        text.contains("android") -> "android"
                        text.contains("ios") -> "ios"
                        text.contains("machine learning") -> "machine learning"
                        text.contains("data") -> "data"
                        else -> "software"
                    }

                    result += IntentAttribute(
                        key = "role",
                        values = listOf(role),
                        required = true,
                    )
                }

                if (
                    listOf(
                        "bangalore",
                        "bengaluru",
                        "mumbai",
                        "delhi",
                        "hyderabad",
                        "pune",
                        "chennai",
                    ).any { text.contains(it) }
                ) {
                    val location = when {
                        text.contains("bangalore") ||
                                text.contains("bengaluru") -> "Bangalore"

                        text.contains("mumbai") -> "Mumbai"
                        text.contains("delhi") -> "Delhi"
                        text.contains("hyderabad") -> "Hyderabad"
                        text.contains("pune") -> "Pune"
                        text.contains("chennai") -> "Chennai"
                        else -> ""
                    }

                    if (location.isNotBlank()) {
                        result += IntentAttribute(
                            key = "location",
                            values = listOf(location),
                            required = true,
                        )
                    }
                }
            }

            "product" -> {
                result += IntentAttribute(
                    key = "request",
                    values = listOf(text),
                    required = true,
                )
            }
        }

        return result
    }

    private fun questionFor(
        domain: String,
        missingKey: String?,
    ): String? {
        return when (domain to missingKey) {
            "jobs" to "role" ->
                "What kind of role are you looking for?"

            "jobs" to "location" ->
                "Which location should I search in?"

            else -> null
        }
    }

    companion object {

        private val REQUIRED_KEYS_BY_DOMAIN = mapOf(
            "jobs" to listOf(
                "role",
                "location",
            )
        )
    }
}