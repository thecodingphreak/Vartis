package com.vartis.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vartis.app.ui.components.AlertCard
import com.vartis.app.ui.components.BadgedIconButton
import com.vartis.app.ui.components.CompactWatchRow
import com.vartis.app.ui.components.IconTile
import com.vartis.app.ui.components.NavIcon
import com.vartis.app.ui.components.PrimaryButton
import com.vartis.app.ui.components.PulsingDot
import com.vartis.app.ui.components.SectionHeader
import com.vartis.app.ui.components.SkeletonBlock
import com.vartis.app.ui.components.VartisCard
import com.vartis.app.ui.components.VartisDivider
import com.vartis.app.ui.components.VartisIcons
import com.vartis.app.ui.components.VartisTextField
import com.vartis.app.ui.components.VartisTopBar
import com.vartis.app.ui.components.rememberNow
import com.vartis.app.domain.model.WatchStatus
import com.vartis.app.ui.theme.VartisBorder
import com.vartis.app.ui.theme.VartisDanger
import com.vartis.app.ui.theme.VartisEmerald
import com.vartis.app.ui.theme.VartisTextPrimary
import com.vartis.app.ui.theme.VartisTextSecondary
import com.vartis.app.ui.viewmodel.LibraryState
import com.vartis.app.ui.viewmodel.VartisUiState

private val ExamplePrompts = listOf(
    "IIT Madras admissions 2027" to "Notify me when IIT Madras opens admissions for 2027.",
    "GATE 2027 admit cards" to "Tell me when GATE 2027 admit cards are released.",
    "Next NSP scholarship window" to "Notify me when the next NSP scholarship application window opens.",
    "UPSC recruitment notice" to "Tell me when UPSC publishes its next recruitment notification.",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: VartisUiState.Home,
    library: LibraryState,
    onInputChange: (String) -> Unit,
    onContinue: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenWatches: () -> Unit,
    onOpenWatch: (String) -> Unit,
    onOpenAlert: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val now = rememberNow()
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    Column(modifier.fillMaxSize()) {
        VartisTopBar(
            title = null,
            showBrand = true,
            navIcon = NavIcon.Menu,
            onNavClick = onOpenDrawer,
            actions = {
                BadgedIconButton(VartisIcons.Bell, "Notifications", onOpenNotifications, showBadge = library.unreadCount > 0)
            },
        )

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(20.dp))

            // ---- Hero
            AnimatedVisibility(
                visible = entered,
                enter = fadeIn() + slideInVertically { it / 8 },
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PulsingDot(size = 6.dp)
                        Spacer(Modifier.size(4.dp))
                        Text(
                            "PERSONAL ANNOUNCEMENT MONITOR",
                            style = MaterialTheme.typography.labelSmall,
                            color = VartisEmerald,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "What are you\nwaiting for?",
                        style = MaterialTheme.typography.displaySmall,
                        color = VartisTextPrimary,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Tell us what you're waiting for. We'll watch the official sources.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = VartisTextSecondary,
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            // ---- Composer
            VartisTextField(
                value = state.rawInput,
                onValueChange = onInputChange,
                placeholder = "e.g. Tell me when GATE 2027 admit cards are released",
                minLines = 4,
                imeAction = ImeAction.Done,
                onImeAction = { if (state.rawInput.isNotBlank()) onContinue() },
                enabled = !state.isSubmitting,
                contentPadding = 18.dp,
                cornerRadius = 20.dp,
            )
            Spacer(Modifier.height(14.dp))
            PrimaryButton(
                text = "Create watch",
                loadingText = "Understanding your request…",
                onClick = onContinue,
                enabled = state.rawInput.isNotBlank(),
                loading = state.isSubmitting,
                icon = VartisIcons.ArrowRight,
            )
            AnimatedVisibility(visible = state.errorMessage != null, enter = fadeIn(), exit = fadeOut()) {
                Row(
                    Modifier.padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(VartisIcons.Alert, null, tint = VartisDanger, modifier = Modifier.size(16.dp))
                    Text(state.errorMessage.orEmpty(), style = MaterialTheme.typography.bodySmall, color = VartisDanger)
                }
            }

            // ---- Example prompts
            Spacer(Modifier.height(24.dp))
            Text("TRY ASKING", style = MaterialTheme.typography.labelSmall, color = VartisTextSecondary)
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ExamplePrompts.forEach { (label, prompt) ->
                    Surface(
                        onClick = { onInputChange(prompt) },
                        enabled = !state.isSubmitting,
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, VartisBorder),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(VartisIcons.Sparkle, null, tint = VartisEmerald, modifier = Modifier.size(14.dp))
                            Text(label, style = MaterialTheme.typography.labelMedium, color = VartisTextPrimary)
                        }
                    }
                }
            }

            // ---- How it works
            Spacer(Modifier.height(28.dp))
            HowItWorks()

            // ---- Active watches overview
            Spacer(Modifier.height(32.dp))
            SectionHeader("Your watches", actionLabel = "View all", onAction = onOpenWatches)
            Spacer(Modifier.height(10.dp))
            WatchOverview(library = library, now = now, onOpenWatch = onOpenWatch)

            // ---- Recently detected
            Spacer(Modifier.height(32.dp))
            SectionHeader("Recently detected", actionLabel = "Inbox", onAction = onOpenNotifications)
            Spacer(Modifier.height(10.dp))
            val recent = library.alerts.filter { it.isImportant }.sortedByDescending { it.detectedAt }.take(2)
            when {
                library.isLoading -> SkeletonBlock(Modifier.fillMaxWidth(), height = 120.dp, corner = 20.dp)
                recent.isEmpty() -> VartisCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        IconTile(VartisIcons.Inbox)
                        Text(
                            "Nothing detected yet. When an awaited announcement appears on an official source, it shows up here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VartisTextSecondary,
                        )
                    }
                }

                else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    recent.forEach { alert ->
                        AlertCard(
                            alert = alert,
                            now = now,
                            onClick = { onOpenAlert(alert.id) },
                            onOpenSource = alert.sourceUrl?.let { url -> { onOpenUrl(url) } },
                        )
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun HowItWorks() {
    val steps = listOf(
        Triple(VartisIcons.Sparkle, "You describe it", "In plain words"),
        Triple(VartisIcons.ShieldCheck, "We find the source", "Official sites only"),
        Triple(VartisIcons.Bell, "You get alerted", "The moment it's out"),
    )
    VartisCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            steps.forEachIndexed { index, (icon, title, subtitle) ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(icon, tint = VartisEmerald, size = 32.dp)
                        if (index < steps.lastIndex) {
                            Spacer(Modifier.size(6.dp))
                            VartisDivider(Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(title, style = MaterialTheme.typography.titleSmall, color = VartisTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun WatchOverview(library: LibraryState, now: java.time.Instant, onOpenWatch: (String) -> Unit) {
    if (library.isLoading) {
        SkeletonBlock(Modifier.fillMaxWidth(), height = 220.dp, corner = 20.dp)
        return
    }
    val watches = library.watches
    val stats = listOf(
        "Watching" to watches.count { it.status == WatchStatus.WAITING },
        "Found" to watches.count { it.status == WatchStatus.FOUND },
        "Paused" to watches.count { it.status == WatchStatus.PAUSED },
    )
    VartisCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
            stats.forEachIndexed { index, (label, count) ->
                Column(Modifier.weight(1f)) {
                    Text(
                        count.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (index == 1 && count > 0) VartisEmerald else VartisTextPrimary,
                    )
                    Text(label, style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
                }
            }
        }
        val active = watches
            .filter { it.status == WatchStatus.FOUND || it.status == WatchStatus.WAITING }
            .sortedWith(compareBy({ it.status != WatchStatus.FOUND }, { -(it.lastCheckedAt?.toEpochMilli() ?: 0) }))
            .take(3)
        Spacer(Modifier.height(14.dp))
        VartisDivider()
        if (active.isEmpty()) {
            Text(
                "No active watches. Describe an announcement above and Vartis will start watching for it.",
                style = MaterialTheme.typography.bodyMedium,
                color = VartisTextSecondary,
                modifier = Modifier.padding(top = 14.dp, start = 4.dp, end = 4.dp),
            )
        } else {
            Spacer(Modifier.height(4.dp))
            active.forEach { watch -> CompactWatchRow(watch, now) { onOpenWatch(watch.id.value) } }
        }
    }
}
