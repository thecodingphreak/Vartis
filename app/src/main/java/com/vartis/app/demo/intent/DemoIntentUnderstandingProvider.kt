package com.vartis.app.demo.intent

import com.vartis.app.demo.sources.DemoInstitutionDirectory
import com.vartis.app.domain.model.AnnouncementIntent
import com.vartis.app.domain.intent.IntentUnderstandingContext
import com.vartis.app.domain.intent.IntentUnderstandingProvider
import com.vartis.app.domain.intent.ProviderInterpretation
import com.vartis.app.domain.model.IntentAttribute
import kotlinx.coroutines.delay

/**
 * Deterministic demo provider for the UI milestone.
 *
 * It deliberately does not call an AI API. Its job is to let the complete
 * intent -> clarification -> confirmation flow be exercised end-to-end.
 *
 * The primary domain is "announcement" (institution + announcement type +
 * optional cycle). The older "jobs" / "product" rules are kept so earlier
 * behaviour and tests still hold.
 *
 * @param latencyMillis optional artificial delay so the UI's "thinking"
 * state is visible. Tests leave it at 0.
 */
class DemoIntentUnderstandingProvider(
    private val latencyMillis: Long = 0,
) : IntentUnderstandingProvider {

    override suspend fun interpret(
        context: IntentUnderstandingContext
    ): ProviderInterpretation {
        if (latencyMillis > 0) delay(latencyMillis)

        val rawMessage = context.latestUserMessage.trim()
        val text = rawMessage.lowercase()

        val priorDomain = context.priorIntent?.domain.orEmpty()
        val domain = priorDomain.ifBlank { detectDomain(text) }

        val extracted = extractKeywordAttributes(text = text, rawText = rawMessage, domain = domain)

        val attributes = buildList {
            // A direct answer to the previous question fills that attribute —
            // unless the rules already extracted a cleaner value for it.
            context.previousQuestion?.let { question ->
                if (extracted.none { it.key == question.missingAttributeKey }) {
                    add(
                        IntentAttribute(
                            key = question.missingAttributeKey,
                            values = listOf(rawMessage.trimEnd('.', '!', '?')),
                            required = true,
                        )
                    )
                }
            }
            addAll(extracted)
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

        val knownKeys = (context.priorIntent?.attributes.orEmpty() + mergedAttributes)
            .map { it.key }
            .toSet()

        val missingKey = REQUIRED_KEYS_BY_DOMAIN[domain].orEmpty().firstOrNull { it !in knownKeys }

        return ProviderInterpretation(
            domain = domain,
            attributes = mergedAttributes,
            isActionable = missingKey == null,
            missingAttributeKey = missingKey,
            clarificationPrompt = questionFor(domain = domain, missingKey = missingKey),
        )
    }

    private fun detectDomain(text: String): String = when {
        ANNOUNCEMENT_HINTS.any { text.contains(it) } ||
                DemoInstitutionDirectory.find(text) != null -> DOMAIN_ANNOUNCEMENT

        listOf("internship", "job", "jobs", "career", "developer", "software engineer")
            .any { text.contains(it) } -> "jobs"

        listOf("laptop", "phone", "mobile", "product", "buy", "purchase")
            .any { text.contains(it) } -> "product"

        listOf("flight", "flights", "hotel", "travel").any { text.contains(it) } -> "travel"

        // Vartis is an announcement monitor: anything else is treated as one
        // and clarified from there.
        else -> DOMAIN_ANNOUNCEMENT
    }

    private fun extractKeywordAttributes(
        text: String,
        rawText: String,
        domain: String,
    ): List<IntentAttribute> {
        val result = mutableListOf<IntentAttribute>()

        when (domain) {
            DOMAIN_ANNOUNCEMENT -> {
                institutionFrom(text, rawText)?.let {
                    result += IntentAttribute(KEY_INSTITUTION, listOf(it), required = true)
                }
                announcementFrom(text)?.let {
                    result += IntentAttribute(KEY_ANNOUNCEMENT, listOf(it), required = true)
                }
                CYCLE_REGEX.find(text)?.value?.let {
                    result += IntentAttribute(KEY_CYCLE, listOf(it.replace(Regex("\\s"), "")))
                }
            }

            "jobs" -> {
                val role = when {
                    text.contains("backend") -> "backend"
                    text.contains("frontend") -> "frontend"
                    text.contains("android") -> "android"
                    text.contains("ios") -> "ios"
                    text.contains("machine learning") -> "machine learning"
                    text.contains("data") -> "data"
                    text.contains("software") -> "software"
                    else -> null
                }
                role?.let { result += IntentAttribute(key = "role", values = listOf(it), required = true) }

                val location = when {
                    text.contains("bangalore") || text.contains("bengaluru") -> "Bangalore"
                    text.contains("mumbai") -> "Mumbai"
                    text.contains("delhi") -> "Delhi"
                    text.contains("hyderabad") -> "Hyderabad"
                    text.contains("pune") -> "Pune"
                    text.contains("chennai") -> "Chennai"
                    else -> null
                }
                location?.let { result += IntentAttribute(key = "location", values = listOf(it), required = true) }
            }

            "product" -> {
                result += IntentAttribute(key = "request", values = listOf(text), required = true)
            }
        }

        return result
    }

    private fun institutionFrom(text: String, rawText: String): String? {
        DemoInstitutionDirectory.find(text)?.let { return it.name }

        // "... when <Institution> releases/opens/publishes ..."
        val match = GENERIC_INSTITUTION_REGEX.find(rawText) ?: return null
        val candidate = match.groupValues[1]
            .replace(Regex("^(the|next)\\s+", RegexOption.IGNORE_CASE), "")
            .trim()
        val words = candidate.split(Regex("\\s+"))
        if (candidate.isBlank() || words.size > 5) return null
        return words.joinToString(" ") { word ->
            if (word.length <= 4 && word == word.uppercase()) word else word.replaceFirstChar { it.uppercase() }
        }
    }

    private fun announcementFrom(text: String): String? =
        ANNOUNCEMENT_TYPES.firstOrNull { (keywords, _) -> keywords.any { text.contains(it) } }?.second

    private fun questionFor(domain: String, missingKey: String?): String? = when (domain to missingKey) {
        DOMAIN_ANNOUNCEMENT to KEY_INSTITUTION ->
            "Which institution or exam body should I watch? For example, IIT Madras, UPSC or GATE."

        DOMAIN_ANNOUNCEMENT to KEY_ANNOUNCEMENT ->
            "Got it. What announcement are you waiting for — admissions, admit cards, results, or something else?"

        "jobs" to "role" -> "What kind of role are you looking for?"
        "jobs" to "location" -> "Which location should I search in?"
        else -> null
    }

    companion object {
        const val DOMAIN_ANNOUNCEMENT = AnnouncementIntent.DOMAIN
        const val KEY_INSTITUTION = AnnouncementIntent.KEY_INSTITUTION
        const val KEY_ANNOUNCEMENT = AnnouncementIntent.KEY_ANNOUNCEMENT
        const val KEY_CYCLE = AnnouncementIntent.KEY_CYCLE

        private val REQUIRED_KEYS_BY_DOMAIN = mapOf(
            DOMAIN_ANNOUNCEMENT to listOf(KEY_INSTITUTION, KEY_ANNOUNCEMENT),
            "jobs" to listOf("role", "location"),
        )

        /** Ordered: the first matching type wins. */
        private val ANNOUNCEMENT_TYPES: List<Pair<List<String>, String>> = listOf(
            listOf("admit card", "hall ticket", "admit-card") to "Admit card release",
            listOf("answer key") to "Answer key release",
            listOf("result", "scorecard", "score card", "merit list") to "Results declaration",
            listOf("counselling", "counseling", "seat allocation") to "Counselling schedule",
            listOf("recruitment", "vacanc", "hiring") to "Recruitment notification",
            listOf("admission") to "Admissions opening",
            listOf("scholarship", "application window", "applications open", "application form", "registration") to
                    "Application window opening",
            listOf("date sheet", "datesheet", "exam date", "timetable", "time table", "schedule", "calendar") to
                    "Exam schedule",
            listOf("notification", "notice", "circular") to "Official notification",
        )

        private val ANNOUNCEMENT_HINTS = ANNOUNCEMENT_TYPES.flatMap { it.first } +
                listOf("exam", "notify me", "tell me when", "let me know when", "alert me")

        private val CYCLE_REGEX = Regex("\\b20\\d{2}(\\s*[-–/]\\s*\\d{2,4})?\\b")

        private val GENERIC_INSTITUTION_REGEX = Regex(
            "when\\s+(.+?)\\s+(?:opens|releases|publishes|announces|declares|starts|begins|issues|launches|puts out)\\b",
            RegexOption.IGNORE_CASE,
        )
    }
}
