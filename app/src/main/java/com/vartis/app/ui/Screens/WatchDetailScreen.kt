package com.vartis.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.vartis.app.ui.components.ConfirmDialog
import com.vartis.app.ui.components.DetailRow
import com.vartis.app.ui.components.EmptyState
import com.vartis.app.ui.components.IconTile
import com.vartis.app.ui.components.InstitutionAvatar
import com.vartis.app.ui.components.NavIcon
import com.vartis.app.ui.components.PrimaryButton
import com.vartis.app.ui.components.SecondaryButton
import com.vartis.app.ui.components.SectionHeader
import com.vartis.app.ui.components.SimulatedBadge
import com.vartis.app.ui.components.SkeletonBlock
import com.vartis.app.ui.components.SkeletonCard
import com.vartis.app.ui.components.StatusPill
import com.vartis.app.ui.components.VartisCard
import com.vartis.app.ui.components.VartisDivider
import com.vartis.app.ui.components.VartisIcons
import com.vartis.app.ui.components.VartisTopBar
import com.vartis.app.ui.components.VerificationLine
import com.vartis.app.ui.components.deadlineLabel
import com.vartis.app.ui.components.formatTimestamp
import com.vartis.app.ui.components.relativeTime
import com.vartis.app.ui.components.rememberNow
import com.vartis.app.domain.model.AnnouncementAlert
import com.vartis.app.domain.model.AppSettings
import com.vartis.app.domain.model.Watch
import com.vartis.app.domain.model.WatchEvent
import com.vartis.app.domain.model.WatchEventKind
import com.vartis.app.domain.model.WatchStatus
import com.vartis.app.ui.theme.VartisAmber
import com.vartis.app.ui.theme.VartisBorder
import com.vartis.app.ui.theme.VartisCard
import com.vartis.app.ui.theme.VartisEmerald
import com.vartis.app.ui.theme.VartisEmeraldLine
import com.vartis.app.ui.theme.VartisTextPrimary
import com.vartis.app.ui.theme.VartisTextSecondary
import com.vartis.app.ui.theme.VartisTextTertiary
import java.time.Instant

@Composable
fun WatchDetailScreen(
    watch: Watch?,
    isLoading: Boolean,
    alerts: List<AnnouncementAlert>,
    isChecking: Boolean,
    settings: AppSettings,
    onBack: () -> Unit,
    onTogglePause: () -> Unit,
    onMarkCompleted: () -> Unit,
    onDelete: () -> Unit,
    onCheckNow: () -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val now = rememberNow()

    Column(modifier.fillMaxSize()) {
        VartisTopBar(title = "Watch", navIcon = NavIcon.Back, onNavClick = onBack)

        if (watch == null && isLoading) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SkeletonBlock(Modifier.fillMaxWidth(0.3f), height = 22.dp)
                SkeletonBlock(Modifier.fillMaxWidth(0.8f), height = 30.dp)
                SkeletonCard()
                SkeletonCard()
            }
            return@Column
        }

        if (watch == null) {
            EmptyState(
                icon = VartisIcons.Alert,
                title = "Watch not found",
                message = "It may have been deleted. Your other watches are unaffected.",
                tint = VartisAmber,
                modifier = Modifier.padding(top = 48.dp),
            )
            return@Column
        }

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            // ---- Header
            Spacer(Modifier.height(8.dp))
            StatusPill(watch.status)
            Spacer(Modifier.height(14.dp))
            Text(watch.institution, style = MaterialTheme.typography.titleSmall, color = VartisTextSecondary)
            Spacer(Modifier.height(2.dp))
            Text(
                watch.announcement + (watch.draft.cycle?.let { " · $it" } ?: ""),
                style = MaterialTheme.typography.headlineMedium,
                color = VartisTextPrimary,
            )

            // ---- Announcement found
            val awaited = alerts.firstOrNull { it.isImportant }
            if (watch.status == WatchStatus.FOUND) {
                Spacer(Modifier.height(20.dp))
                VartisCard(borderColor = VartisEmerald) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(VartisIcons.Sparkle, null, tint = VartisEmerald, modifier = Modifier.size(16.dp))
                        Text("ANNOUNCEMENT DETECTED", style = MaterialTheme.typography.labelSmall, color = VartisEmerald)
                    }
                    Spacer(Modifier.height(10.dp))
                    val event = watch.events.first { it.kind == WatchEventKind.ANNOUNCEMENT }
                    Text(awaited?.title ?: event.title, style = MaterialTheme.typography.titleLarge, color = VartisTextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(awaited?.summary ?: event.detail.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = VartisTextSecondary)
                    Spacer(Modifier.height(6.dp))
                    Text("Detected ${formatTimestamp(event.at)}", style = MaterialTheme.typography.bodySmall, color = VartisTextTertiary)
                    Spacer(Modifier.height(16.dp))
                    val url = awaited?.sourceUrl ?: watch.source.url
                    if (url != null) {
                        PrimaryButton(text = "Open official announcement", onClick = { onOpenUrl(url) }, icon = VartisIcons.ExternalLink)
                        Spacer(Modifier.height(10.dp))
                    }
                    SecondaryButton(text = "Mark as completed", onClick = onMarkCompleted, icon = VartisIcons.CheckCircle, modifier = Modifier.fillMaxWidth())
                }
            }

            // ---- Request
            Spacer(Modifier.height(24.dp))
            SectionHeader("Your request")
            Spacer(Modifier.height(10.dp))
            VartisCard {
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.width(2.dp).fillMaxHeight().background(VartisEmeraldLine))
                    Text(
                        "“${watch.request}”",
                        style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                        color = VartisTextPrimary,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("Created ${formatTimestamp(watch.createdAt)}", style = MaterialTheme.typography.bodySmall, color = VartisTextTertiary)
            }

            // ---- Monitoring
            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionHeader("Monitoring", modifier = Modifier.weight(1f))
                SimulatedBadge()
            }
            Spacer(Modifier.height(10.dp))
            VartisCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)) {
                DetailRow(
                    "Last checked",
                    "${relativeTime(watch.lastCheckedAt, now)} · ${formatTimestamp(watch.lastCheckedAt)}",
                    icon = VartisIcons.Clock,
                )
                VartisDivider()
                DetailRow("Next check", nextCheckLabel(watch, settings, now), icon = VartisIcons.Refresh)
                VartisDivider()
                DetailRow("Watching", deadlineLabel(watch.liveSearch.deadline), icon = VartisIcons.Calendar)
                VartisDivider()
                DetailRow("Alerts", preferencesLabel(watch), icon = VartisIcons.Bell)
                if (watch.status == WatchStatus.WAITING || watch.status == WatchStatus.FOUND) {
                    Spacer(Modifier.height(8.dp))
                    SecondaryButton(
                        text = if (isChecking) "Checking source…" else "Check now",
                        onClick = onCheckNow,
                        icon = VartisIcons.Refresh,
                        loading = isChecking,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }

            // ---- Institution & source
            Spacer(Modifier.height(24.dp))
            SectionHeader("Institution & official source")
            Spacer(Modifier.height(10.dp))
            VartisCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    InstitutionAvatar(watch.institution)
                    Column(Modifier.weight(1f)) {
                        Text(watch.institution, style = MaterialTheme.typography.titleMedium, color = VartisTextPrimary)
                        Text(watch.draft.institutionCategory, style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
                    }
                }
                Spacer(Modifier.height(14.dp))
                VartisDivider()
                DetailRow("Source", watch.source.name, icon = VartisIcons.Globe)
                VerificationLine(watch.source.verification, modifier = Modifier.padding(start = 48.dp))
                watch.source.url?.let { url ->
                    Spacer(Modifier.height(14.dp))
                    SecondaryButton(
                        text = "Open ${watch.source.domain}",
                        onClick = { onOpenUrl(url) },
                        icon = VartisIcons.ExternalLink,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // ---- Detected changes
            Spacer(Modifier.height(24.dp))
            SectionHeader("Detected changes")
            Spacer(Modifier.height(10.dp))
            val changes = watch.detectedChanges
            VartisCard {
                if (changes.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        IconTile(VartisIcons.Activity)
                        Text(
                            "No changes detected on the source yet. Vartis compares each check with the last snapshot.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VartisTextSecondary,
                        )
                    }
                } else {
                    changes.forEachIndexed { index, change ->
                        if (index > 0) {
                            Spacer(Modifier.height(12.dp))
                            VartisDivider()
                            Spacer(Modifier.height(12.dp))
                        }
                        ChangeRow(change, now)
                    }
                }
            }

            // ---- History
            Spacer(Modifier.height(24.dp))
            SectionHeader("Announcement history")
            Spacer(Modifier.height(10.dp))
            VartisCard {
                watch.events.forEachIndexed { index, event ->
                    TimelineItem(event, isLast = index == watch.events.lastIndex, now = now)
                }
            }

            // ---- Actions
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (watch.status != WatchStatus.COMPLETED) {
                    SecondaryButton(
                        text = if (watch.status == WatchStatus.PAUSED) "Resume" else "Pause",
                        icon = if (watch.status == WatchStatus.PAUSED) VartisIcons.Play else VartisIcons.Pause,
                        onClick = onTogglePause,
                        modifier = Modifier.weight(1f),
                    )
                }
                SecondaryButton(
                    text = "Delete",
                    icon = VartisIcons.Trash,
                    onClick = { confirmDelete = true },
                    destructive = true,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(32.dp))
        }
    }

    if (confirmDelete && watch != null) {
        ConfirmDialog(
            title = "Delete this watch?",
            message = "Vartis will stop watching ${watch.institution} for “${watch.announcement.lowercase()}”, and its alerts will be removed.",
            confirmLabel = "Delete",
            destructive = true,
            onConfirm = {
                confirmDelete = false
                onDelete()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

private fun nextCheckLabel(watch: Watch, settings: AppSettings, now: Instant): String = when (watch.status) {
    WatchStatus.PAUSED -> "Paused — resume to continue"
    WatchStatus.COMPLETED -> "Stopped — watch completed"
    else -> {
        val next = watch.liveSearch.searchState.nextCheckAt
            ?: watch.lastCheckedAt?.plus(settings.checkFrequency.interval)
        val label = if (next == null || next.isBefore(now)) "Due now" else relativeTime(next, now)
        "$label · ${settings.checkFrequency.label.lowercase()}"
    }
}

private fun preferencesLabel(watch: Watch): String = buildList {
    if (watch.preferences.instantAlert) add("Instant")
    if (watch.preferences.relatedUpdates) add("Related updates")
    if (watch.preferences.emailDigest) add("Email summary")
}.ifEmpty { listOf("In-app only") }.joinToString(" · ")

@Composable
private fun ChangeRow(event: WatchEvent, now: Instant) {
    val isAnnouncement = event.kind == WatchEventKind.ANNOUNCEMENT
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
        IconTile(
            if (isAnnouncement) VartisIcons.Sparkle else VartisIcons.FileText,
            tint = if (isAnnouncement) VartisEmerald else VartisTextSecondary,
            size = 34.dp,
        )
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    event.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isAnnouncement) VartisEmerald else VartisTextPrimary,
                    modifier = Modifier.weight(1f),
                )
                Text(relativeTime(event.at, now), style = MaterialTheme.typography.bodySmall, color = VartisTextTertiary)
            }
            event.detail?.let {
                Spacer(Modifier.height(2.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
            }
        }
    }
}

@Composable
private fun TimelineItem(event: WatchEvent, isLast: Boolean, now: Instant) {
    val color = when (event.kind) {
        WatchEventKind.ANNOUNCEMENT -> VartisEmerald
        WatchEventKind.CHANGE -> VartisTextPrimary
        WatchEventKind.PAUSED -> VartisAmber
        else -> VartisTextTertiary
    }
    Row(Modifier.height(IntrinsicSize.Min)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(16.dp)) {
            Spacer(Modifier.height(5.dp))
            Box(
                Modifier
                    .size(9.dp)
                    .background(if (event.kind == WatchEventKind.ANNOUNCEMENT) VartisEmerald else VartisCard, CircleShape)
                    .border(1.5.dp, color, CircleShape)
            )
            if (!isLast) {
                Box(Modifier.width(1.dp).weight(1f).fillMaxHeight().background(VartisBorder))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).padding(bottom = if (isLast) 0.dp else 18.dp)) {
            Text(event.title, style = MaterialTheme.typography.titleSmall, color = VartisTextPrimary)
            Text(
                "${formatTimestamp(event.at)} · ${relativeTime(event.at, now)}",
                style = MaterialTheme.typography.bodySmall,
                color = VartisTextTertiary,
            )
            event.detail?.let {
                Spacer(Modifier.height(2.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
            }
        }
    }
}
