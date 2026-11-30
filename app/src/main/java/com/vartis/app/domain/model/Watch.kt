package com.vartis.app.domain.model

import com.vartis.app.domain.source.InstitutionDirectory
import java.time.Instant

/*
 * Domain models for announcement watches. A "watch" is the user-facing name
 * for a domain [LiveSearch]; these classes wrap it with the announcement-
 * specific facts (source, preferences, event history) the app persists.
 */

/** Attribute keys and domain tag shared by intent providers, drafts and screens. */
object AnnouncementIntent {
    const val DOMAIN = "announcement"
    const val KEY_INSTITUTION = "institution"
    const val KEY_ANNOUNCEMENT = "announcement"
    const val KEY_CYCLE = "cycle"
}

enum class WatchStatus(val label: String) {
    WAITING("Waiting"),
    FOUND("Announcement found"),
    COMPLETED("Completed"),
    PAUSED("Paused"),
}

enum class SourceVerification {
    /** Matched an entry in the demo source registry. Not a live verification. */
    REGISTRY_MATCH,

    /** Not in the demo registry; the official source still needs identifying. */
    UNVERIFIED,
}

data class OfficialSource(
    val name: String,
    val url: String?,
    val verification: SourceVerification,
) {
    val domain: String
        get() = url
            ?.removePrefix("https://")?.removePrefix("http://")?.removePrefix("www.")
            ?.substringBefore('/')
            ?: "Official website pending"
}

/** What the user has asked Vartis to watch, before it becomes a [Watch]. */
data class WatchDraft(
    val institution: String,
    val institutionCategory: String,
    val announcement: String,
    val cycle: String?,
    val source: OfficialSource,
) {
    val trigger: String get() = triggerFor(announcement, cycle, source)

    companion object {
        fun from(intent: UserIntent, directory: InstitutionDirectory): WatchDraft {
            fun attr(key: String) = intent.attributes.firstOrNull { it.key == key }
                ?.values?.firstOrNull { it.isNotBlank() }

            val institution = attr(AnnouncementIntent.KEY_INSTITUTION) ?: "Not specified"
            val entry = directory.find(institution)
            return WatchDraft(
                institution = entry?.name ?: institution,
                institutionCategory = entry?.category ?: "Institution",
                announcement = attr(AnnouncementIntent.KEY_ANNOUNCEMENT) ?: attr("request") ?: intent.rawExpression,
                cycle = attr(AnnouncementIntent.KEY_CYCLE),
                source = if (entry != null) {
                    OfficialSource(entry.sourceName, entry.sourceUrl, SourceVerification.REGISTRY_MATCH)
                } else {
                    OfficialSource("$institution — official website", null, SourceVerification.UNVERIFIED)
                },
            )
        }
    }
}

fun triggerFor(announcement: String, cycle: String?, source: OfficialSource): String {
    val where = if (source.url != null) source.domain else "the institution's official website"
    val forCycle = cycle?.let { " for $it" }.orEmpty()
    return "A new official notice about ${announcement.lowercase()}$forCycle appears on $where."
}

data class WatchPreferences(
    val instantAlert: Boolean = true,
    val relatedUpdates: Boolean = false,
    val emailDigest: Boolean = false,
)

enum class WatchEventKind { CREATED, CHECKED, CHANGE, ANNOUNCEMENT, PAUSED, RESUMED, COMPLETED }

data class WatchEvent(
    val kind: WatchEventKind,
    val title: String,
    val at: Instant,
    val detail: String? = null,
)

data class Watch(
    val liveSearch: LiveSearch,
    val draft: WatchDraft,
    val preferences: WatchPreferences,
    /** Newest first. */
    val events: List<WatchEvent>,
) {
    val id: LiveSearchId get() = liveSearch.id
    val request: String get() = liveSearch.userIntent.rawExpression
    val institution: String get() = draft.institution
    val announcement: String get() = draft.announcement
    val source: OfficialSource get() = draft.source
    val createdAt: Instant get() = liveSearch.createdAt
    val lastCheckedAt: Instant? get() = liveSearch.searchState.lastCheckedAt

    val status: WatchStatus
        get() = when (liveSearch.searchState.status) {
            LiveSearchStatus.PAUSED -> WatchStatus.PAUSED
            LiveSearchStatus.COMPLETED, LiveSearchStatus.CANCELLED -> WatchStatus.COMPLETED
            else -> if (events.any { it.kind == WatchEventKind.ANNOUNCEMENT }) WatchStatus.FOUND else WatchStatus.WAITING
        }

    val detectedChanges: List<WatchEvent>
        get() = events.filter { it.kind == WatchEventKind.CHANGE || it.kind == WatchEventKind.ANNOUNCEMENT }

    /** Pauses an active watch or resumes a paused one; any other status is left unchanged. */
    fun togglePaused(now: Instant): Watch = when (liveSearch.searchState.status) {
        LiveSearchStatus.ACTIVE -> copy(
            liveSearch = liveSearch.withStatus(LiveSearchStatus.PAUSED),
            events = listOf(WatchEvent(WatchEventKind.PAUSED, "Watch paused", now)) + events,
        )

        LiveSearchStatus.PAUSED -> copy(
            liveSearch = liveSearch.withStatus(LiveSearchStatus.ACTIVE),
            events = listOf(WatchEvent(WatchEventKind.RESUMED, "Watch resumed", now)) + events,
        )

        else -> this
    }

    /** Marks the watch completed when the status rules allow it; otherwise unchanged. */
    fun completed(now: Instant): Watch {
        if (!liveSearch.searchState.status.canTransitionTo(LiveSearchStatus.COMPLETED)) return this
        return copy(
            liveSearch = liveSearch.withStatus(LiveSearchStatus.COMPLETED),
            events = listOf(WatchEvent(WatchEventKind.COMPLETED, "Marked as completed", now)) + events,
        )
    }

    /** Records a source check at [now] and schedules the next one. */
    fun checked(now: Instant, nextCheckAt: Instant, event: WatchEvent): Watch = copy(
        liveSearch = liveSearch.copy(
            searchState = liveSearch.searchState.copy(lastCheckedAt = now, nextCheckAt = nextCheckAt),
        ),
        events = listOf(event) + events,
    )
}

/** An announcement (or related change) Vartis detected on an official source. */
data class AnnouncementAlert(
    val id: String,
    val watchId: LiveSearchId,
    val institution: String,
    val title: String,
    val summary: String,
    val sourceUrl: String?,
    val detectedAt: Instant,
    val isRead: Boolean,
    /** True when this is the announcement the watch was waiting for. */
    val isImportant: Boolean,
)
