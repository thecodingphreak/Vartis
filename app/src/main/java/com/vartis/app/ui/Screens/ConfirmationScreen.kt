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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import com.vartis.app.domain.model.Deadline
import com.vartis.app.ui.components.DeadlineControl
import com.vartis.app.ui.components.DetailRow
import com.vartis.app.ui.components.IconTile
import com.vartis.app.ui.components.InstitutionAvatar
import com.vartis.app.ui.components.NavIcon
import com.vartis.app.ui.components.PrimaryButton
import com.vartis.app.ui.components.SectionHeader
import com.vartis.app.ui.components.SimulatedBadge
import com.vartis.app.ui.components.ToggleRow
import com.vartis.app.ui.components.VartisCard
import com.vartis.app.ui.components.VartisDivider
import com.vartis.app.ui.components.VartisIcons
import com.vartis.app.ui.components.VartisTopBar
import com.vartis.app.domain.model.AppSettings
import com.vartis.app.domain.model.SourceVerification
import com.vartis.app.domain.model.WatchPreferences
import com.vartis.app.ui.theme.VartisAmber
import com.vartis.app.ui.theme.VartisAmberTint
import com.vartis.app.ui.theme.VartisEmerald
import com.vartis.app.ui.theme.VartisEmeraldTint
import com.vartis.app.ui.theme.VartisTextPrimary
import com.vartis.app.ui.theme.VartisTextSecondary
import com.vartis.app.ui.theme.VartisTextTertiary
import com.vartis.app.ui.viewmodel.VartisUiState

/** Final review before a watch is created: what, where, when to alert, and how. */
@Composable
fun ConfirmationScreen(
    state: VartisUiState.Confirming,
    settings: AppSettings,
    onBack: () -> Unit,
    onDeadlineChange: (Deadline) -> Unit,
    onConfirm: (WatchPreferences) -> Unit,
    modifier: Modifier = Modifier,
) {
    val draft = state.draft
    var instantAlert by rememberSaveable { mutableStateOf(settings.pushAlerts) }
    var relatedUpdates by rememberSaveable { mutableStateOf(false) }
    var emailDigest by rememberSaveable { mutableStateOf(settings.emailDigest) }
    val verified = draft.source.verification == SourceVerification.REGISTRY_MATCH

    Column(modifier.fillMaxSize()) {
        VartisTopBar(title = "Review watch", navIcon = NavIcon.Back, onNavClick = onBack)

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            Text("Confirm your watch", style = MaterialTheme.typography.headlineMedium, color = VartisTextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(
                "Vartis will keep checking the official source and alert you as soon as this announcement appears.",
                style = MaterialTheme.typography.bodyMedium,
                color = VartisTextSecondary,
            )

            // ---- What
            Spacer(Modifier.height(24.dp))
            SectionHeader("What you're waiting for")
            Spacer(Modifier.height(10.dp))
            VartisCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)) {
                Row(Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    InstitutionAvatar(draft.institution)
                    Column(Modifier.weight(1f)) {
                        Text(draft.institution, style = MaterialTheme.typography.titleMedium, color = VartisTextPrimary)
                        Text(draft.institutionCategory, style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
                    }
                }
                VartisDivider()
                DetailRow("Expected announcement", draft.announcement, icon = VartisIcons.FileText)
                VartisDivider()
                DetailRow("Academic cycle", draft.cycle ?: "Next available cycle", icon = VartisIcons.Calendar)
            }

            // ---- Where
            Spacer(Modifier.height(24.dp))
            SectionHeader("Official source")
            Spacer(Modifier.height(10.dp))
            VartisCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    IconTile(VartisIcons.Globe, tint = if (verified) VartisEmerald else VartisAmber)
                    Column(Modifier.weight(1f)) {
                        Text(draft.source.name, style = MaterialTheme.typography.titleSmall, color = VartisTextPrimary)
                        Text(draft.source.domain, style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
                    }
                }
                Spacer(Modifier.height(14.dp))
                VerificationBanner(verified)
            }

            // ---- When
            Spacer(Modifier.height(24.dp))
            SectionHeader("Alert trigger")
            Spacer(Modifier.height(10.dp))
            VartisCard {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
                    IconTile(VartisIcons.Bell, tint = VartisEmerald, background = VartisEmeraldTint)
                    Column(Modifier.weight(1f)) {
                        Text("You'll be alerted when", style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
                        Spacer(Modifier.height(2.dp))
                        Text(draft.trigger, style = MaterialTheme.typography.bodyLarge, color = VartisTextPrimary)
                    }
                }
                Spacer(Modifier.height(14.dp))
                VartisDivider()
                Spacer(Modifier.height(12.dp))
                Text(
                    "Ignored: news coverage, coaching sites, social media and unofficial copies of notices.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VartisTextTertiary,
                )
            }

            // ---- How
            Spacer(Modifier.height(24.dp))
            SectionHeader("Notification preferences")
            Spacer(Modifier.height(10.dp))
            VartisCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)) {
                ToggleRow(
                    title = "Instant alert",
                    subtitle = "As soon as the announcement is detected",
                    checked = instantAlert,
                    onCheckedChange = { instantAlert = it },
                    icon = VartisIcons.Bell,
                )
                VartisDivider()
                ToggleRow(
                    title = "Related updates",
                    subtitle = "Other changes on the same official page",
                    checked = relatedUpdates,
                    onCheckedChange = { relatedUpdates = it },
                    icon = VartisIcons.Activity,
                )
                VartisDivider()
                ToggleRow(
                    title = "Email summary",
                    subtitle = "A daily digest of this watch",
                    checked = emailDigest,
                    onCheckedChange = { emailDigest = it },
                    icon = VartisIcons.Inbox,
                    badge = { SimulatedBadge() },
                )
                VartisDivider()
                DeadlineControl(deadline = state.deadline, onDeadlineChange = onDeadlineChange)
            }

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(VartisIcons.Info, null, tint = VartisTextTertiary, modifier = Modifier.size(14.dp))
                Text(
                    "Monitoring and alerts are simulated in this build — no live requests are made.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VartisTextTertiary,
                )
            }
            Spacer(Modifier.height(20.dp))
        }

        Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            PrimaryButton(
                text = "Confirm watch",
                icon = VartisIcons.Check,
                onClick = {
                    onConfirm(WatchPreferences(instantAlert = instantAlert, relatedUpdates = relatedUpdates, emailDigest = emailDigest))
                },
            )
        }
    }
}

@Composable
private fun VerificationBanner(verified: Boolean) {
    val tint = if (verified) VartisEmerald else VartisAmber
    VartisCard(
        color = if (verified) VartisEmeraldTint else VartisAmberTint,
        borderColor = tint.copy(alpha = 0.25f),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
            Icon(if (verified) VartisIcons.ShieldCheck else VartisIcons.Alert, null, tint = tint, modifier = Modifier.size(18.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (verified) "Matched to an official domain" else "Source not yet identified",
                        style = MaterialTheme.typography.titleSmall,
                        color = tint,
                    )
                    SimulatedBadge(text = "DEMO")
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    if (verified) {
                        "Found in Vartis' demo source registry. Live verification of the domain isn't implemented yet."
                    } else {
                        "This institution isn't in the demo registry. Vartis will try to identify its official website once monitoring is live."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = VartisTextSecondary,
                )
            }
        }
    }
}
