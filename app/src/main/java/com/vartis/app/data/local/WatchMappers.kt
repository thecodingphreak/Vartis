package com.vartis.app.data.local

import com.vartis.app.data.IntentJson
import com.vartis.app.domain.model.AnnouncementAlert
import com.vartis.app.domain.model.Deadline
import com.vartis.app.domain.model.LiveSearch
import com.vartis.app.domain.model.LiveSearchId
import com.vartis.app.domain.model.LiveSearchStatus
import com.vartis.app.domain.model.OfficialSource
import com.vartis.app.domain.model.Priority
import com.vartis.app.domain.model.SearchState
import com.vartis.app.domain.model.SourceVerification
import com.vartis.app.domain.model.UserIntent
import com.vartis.app.domain.model.UserIntentId
import com.vartis.app.domain.model.Watch
import com.vartis.app.domain.model.WatchDraft
import com.vartis.app.domain.model.WatchEvent
import com.vartis.app.domain.model.WatchEventKind
import com.vartis.app.domain.model.WatchPreferences
import java.time.Instant
import java.time.LocalDate

/*
 * Conversions between Room rows and domain models. LiveSearch.results and
 * notificationHistory aren't persisted yet: nothing produces them until the
 * real monitoring engine exists.
 */

internal fun Watch.toEntity(): WatchEntity {
    val intent = liveSearch.userIntent
    val state = liveSearch.searchState
    return WatchEntity(
        id = id.value,
        intentId = intent.id.value,
        intentDomain = intent.domain,
        rawExpression = intent.rawExpression,
        intentAttributes = IntentJson.attributesToJson(intent.attributes),
        intentActionable = intent.isActionable,
        deadline = (liveSearch.deadline as? Deadline.On)?.date?.toString(),
        priority = liveSearch.priority.name,
        createdAt = liveSearch.createdAt.toEpochMilli(),
        status = state.status.name,
        lastCheckedAt = state.lastCheckedAt?.toEpochMilli(),
        nextCheckAt = state.nextCheckAt?.toEpochMilli(),
        consecutiveErrorCount = state.consecutiveErrorCount,
        lastError = state.lastError,
        institution = draft.institution,
        institutionCategory = draft.institutionCategory,
        announcement = draft.announcement,
        cycle = draft.cycle,
        sourceName = draft.source.name,
        sourceUrl = draft.source.url,
        sourceVerification = draft.source.verification.name,
        instantAlert = preferences.instantAlert,
        relatedUpdates = preferences.relatedUpdates,
        emailDigest = preferences.emailDigest,
    )
}

internal fun Watch.eventEntities(): List<WatchEventEntity> = events.mapIndexed { index, event ->
    WatchEventEntity(
        watchId = id.value,
        position = index,
        kind = event.kind.name,
        title = event.title,
        at = event.at.toEpochMilli(),
        detail = event.detail,
    )
}

internal fun WatchWithEvents.toDomain(): Watch {
    val row = watch
    val intent = UserIntent(
        id = UserIntentId(row.intentId),
        domain = row.intentDomain,
        rawExpression = row.rawExpression,
        attributes = IntentJson.attributesFromJson(row.intentAttributes),
        isActionable = row.intentActionable,
    )
    return Watch(
        liveSearch = LiveSearch(
            id = LiveSearchId(row.id),
            userIntent = intent,
            deadline = row.deadline?.let { Deadline.On(LocalDate.parse(it)) } ?: Deadline.None,
            priority = enumOr(row.priority, Priority.NORMAL),
            createdAt = Instant.ofEpochMilli(row.createdAt),
            searchState = SearchState(
                status = enumOr(row.status, LiveSearchStatus.ERROR),
                lastCheckedAt = row.lastCheckedAt?.let(Instant::ofEpochMilli),
                nextCheckAt = row.nextCheckAt?.let(Instant::ofEpochMilli),
                consecutiveErrorCount = row.consecutiveErrorCount,
                lastError = row.lastError,
            ),
        ),
        draft = WatchDraft(
            institution = row.institution,
            institutionCategory = row.institutionCategory,
            announcement = row.announcement,
            cycle = row.cycle,
            source = OfficialSource(
                name = row.sourceName,
                url = row.sourceUrl,
                verification = enumOr(row.sourceVerification, SourceVerification.UNVERIFIED),
            ),
        ),
        preferences = WatchPreferences(
            instantAlert = row.instantAlert,
            relatedUpdates = row.relatedUpdates,
            emailDigest = row.emailDigest,
        ),
        events = events.sortedBy { it.position }.mapNotNull { event ->
            val kind = WatchEventKind.entries.firstOrNull { it.name == event.kind } ?: return@mapNotNull null
            WatchEvent(kind, event.title, Instant.ofEpochMilli(event.at), event.detail)
        },
    )
}

internal fun AnnouncementAlert.toEntity() = AnnouncementAlertEntity(
    id = id,
    watchId = watchId.value,
    institution = institution,
    title = title,
    summary = summary,
    sourceUrl = sourceUrl,
    detectedAt = detectedAt.toEpochMilli(),
    isRead = isRead,
    isImportant = isImportant,
)

internal fun AnnouncementAlertEntity.toDomain() = AnnouncementAlert(
    id = id,
    watchId = LiveSearchId(watchId),
    institution = institution,
    title = title,
    summary = summary,
    sourceUrl = sourceUrl,
    detectedAt = Instant.ofEpochMilli(detectedAt),
    isRead = isRead,
    isImportant = isImportant,
)

private inline fun <reified E : Enum<E>> enumOr(name: String, fallback: E): E =
    enumValues<E>().firstOrNull { it.name == name } ?: fallback
