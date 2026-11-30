package com.vartis.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.vartis.app.ui.components.EmptyState
import com.vartis.app.ui.components.NavIcon
import com.vartis.app.ui.components.SkeletonCard
import com.vartis.app.ui.components.VartisChip
import com.vartis.app.ui.components.VartisIcons
import com.vartis.app.ui.components.VartisTopBar
import com.vartis.app.ui.components.WatchCard
import com.vartis.app.ui.components.rememberNow
import com.vartis.app.domain.model.Watch
import com.vartis.app.domain.model.WatchStatus
import com.vartis.app.ui.theme.VartisCard
import com.vartis.app.ui.theme.VartisEmerald
import com.vartis.app.ui.theme.VartisTextPrimary
import com.vartis.app.ui.theme.VartisTextSecondary
import com.vartis.app.ui.viewmodel.LibraryState

private enum class WatchSort(val label: String) {
    ATTENTION("Needs attention first"),
    RECENTLY_CHECKED("Recently checked"),
    NEWEST("Newest first"),
    INSTITUTION("Institution A–Z"),
}

@Composable
fun MyWatchesScreen(
    library: LibraryState,
    onOpenDrawer: () -> Unit,
    onOpenWatch: (String) -> Unit,
    onNewWatch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val now = rememberNow()
    var filterName by rememberSaveable { mutableStateOf<String?>(null) }
    var sortName by rememberSaveable { mutableStateOf(WatchSort.ATTENTION.name) }
    var sortMenuOpen by rememberSaveable { mutableStateOf(false) }
    val filter = filterName?.let(WatchStatus::valueOf)
    val sort = WatchSort.valueOf(sortName)

    val visible = library.watches
        .filter { filter == null || it.status == filter }
        .let { sortWatches(it, sort) }

    Column(modifier.fillMaxSize()) {
        VartisTopBar(
            title = "My Watches",
            navIcon = NavIcon.Menu,
            onNavClick = onOpenDrawer,
            actions = {
                Box {
                    IconButton(onClick = { sortMenuOpen = true }) {
                        Icon(VartisIcons.Sort, contentDescription = "Sort watches", tint = VartisTextPrimary, modifier = Modifier.size(20.dp))
                    }
                    DropdownMenu(
                        expanded = sortMenuOpen,
                        onDismissRequest = { sortMenuOpen = false },
                        containerColor = VartisCard,
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(
                            "SORT BY",
                            style = MaterialTheme.typography.labelSmall,
                            color = VartisTextSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        WatchSort.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        option.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (option == sort) VartisEmerald else VartisTextPrimary,
                                    )
                                },
                                trailingIcon = {
                                    if (option == sort) Icon(VartisIcons.Check, null, tint = VartisEmerald, modifier = Modifier.size(16.dp))
                                },
                                onClick = {
                                    sortName = option.name
                                    sortMenuOpen = false
                                },
                            )
                        }
                    }
                }
                IconButton(onClick = onNewWatch) {
                    Icon(VartisIcons.Plus, contentDescription = "New watch", tint = VartisEmerald, modifier = Modifier.size(22.dp))
                }
            },
        )

        // ---- Filters
        val counts = WatchStatus.entries.associateWith { status -> library.watches.count { it.status == status } }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { VartisChip("All", selected = filter == null, onClick = { filterName = null }, count = library.watches.size) }
            items(WatchStatus.entries) { status ->
                VartisChip(
                    label = if (status == WatchStatus.FOUND) "Found" else status.label,
                    selected = filter == status,
                    onClick = { filterName = if (filter == status) null else status.name },
                    count = counts[status],
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (library.isLoading) "Loading watches…" else "${visible.size} ${if (visible.size == 1) "watch" else "watches"} · ${sort.label.lowercase()}",
                style = MaterialTheme.typography.bodySmall,
                color = VartisTextSecondary,
            )
        }
        Spacer(Modifier.height(8.dp))

        when {
            library.isLoading -> Column(
                Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) { repeat(3) { SkeletonCard() } }

            library.watches.isEmpty() -> EmptyState(
                icon = VartisIcons.Eye,
                title = "No watches yet",
                message = "Tell Vartis what announcement you're waiting for, and it will watch the official source for you.",
                actionLabel = "Create your first watch",
                onAction = onNewWatch,
                modifier = Modifier.padding(top = 24.dp),
            )

            visible.isEmpty() -> EmptyState(
                icon = VartisIcons.Search,
                title = "Nothing here",
                message = "No watches are ${filter?.label?.lowercase() ?: "in this view"} right now.",
                modifier = Modifier.padding(top = 24.dp),
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(visible, key = { it.id.value }) { watch ->
                    WatchCard(watch = watch, now = now, onClick = { onOpenWatch(watch.id.value) }, modifier = Modifier.animateItem())
                }
            }
        }
    }
}

private fun sortWatches(watches: List<Watch>, sort: WatchSort): List<Watch> = when (sort) {
    WatchSort.ATTENTION -> watches.sortedWith(
        compareBy<Watch> { listOf(WatchStatus.FOUND, WatchStatus.WAITING, WatchStatus.PAUSED, WatchStatus.COMPLETED).indexOf(it.status) }
            .thenByDescending { it.lastCheckedAt }
    )
    WatchSort.RECENTLY_CHECKED -> watches.sortedByDescending { it.lastCheckedAt }
    WatchSort.NEWEST -> watches.sortedByDescending { it.createdAt }
    WatchSort.INSTITUTION -> watches.sortedBy { it.institution.lowercase() }
}
