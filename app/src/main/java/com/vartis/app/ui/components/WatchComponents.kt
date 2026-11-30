package com.vartis.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vartis.app.domain.model.AnnouncementAlert
import com.vartis.app.domain.model.SourceVerification
import com.vartis.app.domain.model.Watch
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

/** Full watch card used on My Watches. */
@Composable
fun WatchCard(watch: Watch, now: Instant, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val found = watch.status == WatchStatus.FOUND
    VartisCard(
        modifier = modifier,
        onClick = onClick,
        borderColor = if (found) VartisEmeraldLine else VartisBorder,
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                InstitutionAvatar(watch.institution, highlighted = found)
                Column(Modifier.weight(1f)) {
                    Text(
                        watch.institution,
                        style = MaterialTheme.typography.bodySmall,
                        color = VartisTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        watch.announcement + (watch.draft.cycle?.let { " · $it" } ?: ""),
                        style = MaterialTheme.typography.titleMedium,
                        color = VartisTextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            StatusPill(watch.status)
        }
        VartisDivider()
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val verified = watch.source.verification == SourceVerification.REGISTRY_MATCH
            Icon(
                if (verified) VartisIcons.ShieldCheck else VartisIcons.Alert,
                contentDescription = if (verified) "Official source" else "Source not identified",
                tint = if (verified) VartisEmerald else VartisAmber,
                modifier = Modifier.size(14.dp),
            )
            Text(
                watch.source.domain,
                style = MaterialTheme.typography.bodySmall,
                color = VartisTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(VartisIcons.Clock, contentDescription = null, tint = VartisTextTertiary, modifier = Modifier.size(13.dp))
            Text(
                "Checked " + relativeTime(watch.lastCheckedAt, now).replaceFirstChar { it.lowercase() },
                style = MaterialTheme.typography.bodySmall,
                color = VartisTextSecondary,
                maxLines = 1,
            )
        }
    }
}

/** Dense one-line watch row used inside the Home overview card. */
@Composable
fun CompactWatchRow(watch: Watch, now: Instant, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        InstitutionAvatar(watch.institution, size = 38.dp, highlighted = watch.status == WatchStatus.FOUND)
        Column(Modifier.weight(1f)) {
            Text(
                watch.announcement,
                style = MaterialTheme.typography.titleSmall,
                color = VartisTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${watch.institution} · checked ${relativeTime(watch.lastCheckedAt, now).replaceFirstChar { it.lowercase() }}",
                style = MaterialTheme.typography.bodySmall,
                color = VartisTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        StatusPill(watch.status)
    }
}

/** An inbox entry. Important (awaited) announcements get an emerald rail. */
@Composable
fun AlertCard(
    alert: AnnouncementAlert,
    now: Instant,
    onClick: () -> Unit,
    onOpenSource: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    VartisCard(
        modifier = modifier,
        onClick = onClick,
        color = VartisCard,
        borderColor = if (alert.isImportant && !alert.isRead) VartisEmeraldLine else VartisBorder,
        contentPadding = PaddingValues(0.dp),
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(
                Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(if (alert.isImportant) VartisEmerald else androidx.compose.ui.graphics.Color.Transparent)
            )
            Column(Modifier.padding(start = 15.dp, end = 18.dp, top = 16.dp, bottom = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!alert.isRead) {
                        Box(Modifier.size(7.dp).background(VartisEmerald, CircleShape))
                    }
                    Text(
                        alert.institution,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (alert.isImportant) VartisEmerald else VartisTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(relativeTime(alert.detectedAt, now), style = MaterialTheme.typography.bodySmall, color = VartisTextTertiary)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    alert.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (alert.isRead) VartisTextSecondary else VartisTextPrimary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    alert.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = VartisTextSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (onOpenSource != null && alert.sourceUrl != null) {
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenSource)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(VartisIcons.ExternalLink, contentDescription = null, tint = VartisEmerald, modifier = Modifier.size(14.dp))
                        Text(
                            alert.sourceUrl.removePrefix("https://").removePrefix("www."),
                            style = MaterialTheme.typography.labelMedium,
                            color = VartisEmerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
