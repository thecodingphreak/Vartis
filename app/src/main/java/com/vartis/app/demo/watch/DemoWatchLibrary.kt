package com.vartis.app.demo.watch

import com.vartis.app.demo.sources.DemoInstitutionDirectory
import com.vartis.app.domain.model.Deadline
import com.vartis.app.domain.model.IntentAttribute
import com.vartis.app.domain.model.LiveSearch
import com.vartis.app.domain.model.LiveSearchId
import com.vartis.app.domain.model.LiveSearchStatus
import com.vartis.app.domain.model.Priority
import com.vartis.app.domain.model.SearchState
import com.vartis.app.domain.model.UserIntent
import com.vartis.app.domain.model.UserIntentId
import com.vartis.app.domain.model.AnnouncementAlert
import com.vartis.app.domain.model.Watch
import com.vartis.app.domain.model.WatchDraft
import com.vartis.app.domain.model.WatchEvent
import com.vartis.app.domain.model.WatchEventKind
import com.vartis.app.domain.model.WatchPreferences
import java.time.Duration
import java.time.Instant

/**
 * DEMO DATA. A realistic starting library so every screen has something to
 * show before the real monitoring engine exists. Timestamps are relative to
 * [now] so the data always looks fresh.
 */
class DemoWatchLibrary(private val now: Instant = Instant.now()) {

    private fun ago(minutes: Long): Instant = now.minus(Duration.ofMinutes(minutes))
    private fun hours(h: Long) = h * 60
    private fun days(d: Long) = d * 24 * 60

    private val iitm = watch(
        id = "demo-iitm",
        request = "Notify me when IIT Madras opens admissions for 2027.",
        institution = "IIT Madras", announcement = "Admissions opening", cycle = "2027",
        createdAt = ago(days(9)), lastChecked = ago(12),
        events = listOf(
            WatchEvent(WatchEventKind.CHECKED, "Checked admissions page — no new notice", ago(12)),
            WatchEvent(
                WatchEventKind.CHANGE, "Admissions page updated",
                ago(days(2) + hours(3)),
                "The FAQ section was revised. This is not the admission announcement, so no alert was sent.",
            ),
            WatchEvent(WatchEventKind.CREATED, "Watch created", ago(days(9))),
        ),
    )

    private val gate = watch(
        id = "demo-gate",
        request = "Tell me when GATE 2027 admit cards are released.",
        institution = "GATE", announcement = "Admit card release", cycle = "2027",
        createdAt = ago(days(21)), lastChecked = ago(hours(2)),
        events = listOf(
            WatchEvent(
                WatchEventKind.ANNOUNCEMENT, "Admit cards released",
                ago(hours(2)),
                "A new notice titled “Admit cards available for download” was published on the official portal.",
            ),
            WatchEvent(WatchEventKind.CHANGE, "Exam schedule PDF re-uploaded", ago(days(6)), "Minor correction to session timings."),
            WatchEvent(WatchEventKind.CREATED, "Watch created", ago(days(21))),
        ),
    )

    private val nsp = watch(
        id = "demo-nsp",
        request = "Notify me when the next NSP scholarship application window opens.",
        institution = "National Scholarship Portal", announcement = "Application window opening", cycle = null,
        createdAt = ago(days(14)), lastChecked = ago(48),
        events = listOf(
            WatchEvent(WatchEventKind.CHECKED, "Checked notices — no new notice", ago(48)),
            WatchEvent(
                WatchEventKind.CHANGE, "New portal notice posted", ago(days(1) + hours(5)),
                "A notice about One Time Registration (OTR) was added. Related, but not the application window.",
            ),
            WatchEvent(WatchEventKind.CREATED, "Watch created", ago(days(14))),
        ),
        preferences = WatchPreferences(relatedUpdates = true),
    )

    private val upsc = watch(
        id = "demo-upsc",
        request = "Tell me when UPSC publishes its next recruitment notification.",
        institution = "UPSC", announcement = "Recruitment notification", cycle = null,
        createdAt = ago(days(32)), lastChecked = ago(days(3)),
        status = LiveSearchStatus.PAUSED,
        events = listOf(
            WatchEvent(WatchEventKind.PAUSED, "Watch paused", ago(days(3))),
            WatchEvent(WatchEventKind.CHANGE, "Annual exam calendar published", ago(days(10)), "Calendar for the next cycle is now available."),
            WatchEvent(WatchEventKind.CREATED, "Watch created", ago(days(32))),
        ),
    )

    private val jee = watch(
        id = "demo-jee",
        request = "Let me know when JEE Main 2026 session 1 results are declared.",
        institution = "JEE Main", announcement = "Results declaration", cycle = "2026",
        createdAt = ago(days(60)), lastChecked = ago(days(18)),
        status = LiveSearchStatus.COMPLETED,
        events = listOf(
            WatchEvent(WatchEventKind.COMPLETED, "Marked as completed", ago(days(18))),
            WatchEvent(WatchEventKind.ANNOUNCEMENT, "Session 1 results declared", ago(days(19)), "Scorecards published on the official portal."),
            WatchEvent(WatchEventKind.CREATED, "Watch created", ago(days(60))),
        ),
    )

    private val anna = watch(
        id = "demo-anna",
        request = "Tell me when Anna University releases semester results.",
        institution = "Anna University", announcement = "Results declaration", cycle = null,
        createdAt = ago(days(1)), lastChecked = ago(hours(5)),
        events = listOf(
            WatchEvent(WatchEventKind.CHECKED, "Looked for the official results page", ago(hours(5)), "Source not yet confirmed."),
            WatchEvent(WatchEventKind.CREATED, "Watch created", ago(days(1))),
        ),
    )

    val watches: List<Watch> = listOf(gate, iitm, nsp, anna, upsc, jee)

    val alerts: List<AnnouncementAlert> = listOf(
        AnnouncementAlert(
            id = "alert-gate", watchId = gate.id, institution = "GATE",
            title = "GATE 2027 admit cards released",
            summary = "Admit cards are now available for download on the official GATE portal. Check your exam centre and session.",
            sourceUrl = gate.source.url, detectedAt = ago(hours(2)), isRead = false, isImportant = true,
        ),
        AnnouncementAlert(
            id = "alert-nsp", watchId = nsp.id, institution = "National Scholarship Portal",
            title = "New notice: One Time Registration",
            summary = "A related notice about OTR was published. The application window itself has not opened yet.",
            sourceUrl = nsp.source.url, detectedAt = ago(days(1) + hours(5)), isRead = false, isImportant = false,
        ),
        AnnouncementAlert(
            id = "alert-upsc", watchId = upsc.id, institution = "UPSC",
            title = "Annual examination calendar published",
            summary = "The calendar lists tentative notification dates for upcoming examinations.",
            sourceUrl = upsc.source.url, detectedAt = ago(days(10)), isRead = true, isImportant = false,
        ),
        AnnouncementAlert(
            id = "alert-jee", watchId = jee.id, institution = "JEE Main",
            title = "JEE Main 2026 session 1 results declared",
            summary = "Scorecards were published on the official NTA portal.",
            sourceUrl = jee.source.url, detectedAt = ago(days(19)), isRead = true, isImportant = true,
        ),
    )

    private fun watch(
        id: String,
        request: String,
        institution: String,
        announcement: String,
        cycle: String?,
        createdAt: Instant,
        lastChecked: Instant,
        events: List<WatchEvent>,
        status: LiveSearchStatus = LiveSearchStatus.ACTIVE,
        preferences: WatchPreferences = WatchPreferences(),
    ): Watch {
        val intent = UserIntent(
            id = UserIntentId.new(),
            domain = "announcement",
            rawExpression = request,
            attributes = listOfNotNull(
                IntentAttribute("institution", listOf(institution), required = true),
                IntentAttribute("announcement", listOf(announcement), required = true),
                cycle?.let { IntentAttribute("cycle", listOf(it)) },
            ),
            isActionable = true,
        )

        var liveSearch = LiveSearch(
            id = LiveSearchId(id),
            userIntent = intent,
            deadline = Deadline.None,
            priority = Priority.NORMAL,
            createdAt = createdAt,
            searchState = SearchState(status = LiveSearchStatus.CREATED),
        )
            .withStatus(LiveSearchStatus.UNDERSTANDING)
            .withStatus(LiveSearchStatus.ACTIVE)
        if (status != LiveSearchStatus.ACTIVE) liveSearch = liveSearch.withStatus(status)
        liveSearch = liveSearch.copy(searchState = liveSearch.searchState.copy(lastCheckedAt = lastChecked))

        return Watch(
            liveSearch = liveSearch,
            draft = WatchDraft.from(intent, DemoInstitutionDirectory),
            preferences = preferences,
            events = events,
        )
    }
}
