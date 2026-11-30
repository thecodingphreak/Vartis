package com.vartis.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vartis.app.ui.components.AlertCard
import com.vartis.app.ui.components.EmptyState
import com.vartis.app.ui.components.NavIcon
import com.vartis.app.ui.components.SkeletonCard
import com.vartis.app.ui.components.VartisChip
import com.vartis.app.ui.components.VartisIcons
import com.vartis.app.ui.components.VartisTopBar
import com.vartis.app.ui.components.rememberNow
import com.vartis.app.domain.model.AnnouncementAlert
import com.vartis.app.ui.theme.VartisEmerald
import com.vartis.app.ui.theme.VartisTextSecondary
import com.vartis.app.ui.theme.VartisTextTertiary
import com.vartis.app.ui.viewmodel.LibraryState

private enum class InboxFilter(val label: String) { ALL("All"), UNREAD("Unread"), IMPORTANT("Awaited") }

@Composable
fun NotificationsScreen(
    library: LibraryState,
    onOpenDrawer: () -> Unit,
    onOpenAlert: (AnnouncementAlert) -> Unit,
    onOpenUrl: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val now = rememberNow()
    var filterName by rememberSaveable { mutableStateOf(InboxFilter.ALL.name) }
    val filter = InboxFilter.valueOf(filterName)
    val alerts = library.alerts
        .filter {
            when (filter) {
                InboxFilter.ALL -> true
                InboxFilter.UNREAD -> !it.isRead
                InboxFilter.IMPORTANT -> it.isImportant
            }
        }
        .sortedByDescending { it.detectedAt }

    Column(modifier.fillMaxSize()) {
        VartisTopBar(
            title = "Notifications",
            navIcon = NavIcon.Menu,
            onNavClick = onOpenDrawer,
            actions = {
                if (library.unreadCount > 0) {
                    IconButton(onClick = onMarkAllRead) {
                        Icon(VartisIcons.CheckCheck, contentDescription = "Mark all as read", tint = VartisEmerald, modifier = Modifier.size(22.dp))
                    }
                }
            },
        )

        Row(
            Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InboxFilter.entries.forEach { option ->
                VartisChip(
                    label = option.label,
                    selected = option == filter,
                    onClick = { filterName = option.name },
                    count = when (option) {
                        InboxFilter.ALL -> null
                        InboxFilter.UNREAD -> library.unreadCount
                        InboxFilter.IMPORTANT -> library.alerts.count { it.isImportant }
                    },
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Only changes on official sources appear here. Awaited announcements are marked in emerald.",
            style = MaterialTheme.typography.bodySmall,
            color = VartisTextSecondary,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(Modifier.height(12.dp))

        when {
            library.isLoading -> Column(
                Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) { repeat(3) { SkeletonCard() } }

            alerts.isEmpty() -> EmptyState(
                icon = if (filter == InboxFilter.UNREAD) VartisIcons.CheckCheck else VartisIcons.Bell,
                title = if (filter == InboxFilter.UNREAD) "You're all caught up" else "No notifications yet",
                message = if (filter == InboxFilter.UNREAD) {
                    "Every detected announcement has been read."
                } else {
                    "When an official source publishes something you're watching for, Vartis will let you know here."
                },
                modifier = Modifier.padding(top = 24.dp),
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(alerts, key = { it.id }) { alert ->
                    AlertCard(
                        alert = alert,
                        now = now,
                        onClick = { onOpenAlert(alert) },
                        onOpenSource = alert.sourceUrl?.let { url -> { onOpenUrl(url) } },
                        modifier = Modifier.animateItem(),
                    )
                }
                item {
                    Text(
                        "Push notifications are simulated in this build — alerts appear in this inbox only.",
                        style = MaterialTheme.typography.bodySmall,
                        color = VartisTextTertiary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }
}
