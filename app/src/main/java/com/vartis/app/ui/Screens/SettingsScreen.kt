package com.vartis.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.vartis.app.ui.components.IconTile
import com.vartis.app.ui.components.InstitutionAvatar
import com.vartis.app.ui.components.NavIcon
import com.vartis.app.ui.components.SectionHeader
import com.vartis.app.ui.components.SimulatedBadge
import com.vartis.app.ui.components.TextInputDialog
import com.vartis.app.ui.components.ToggleRow
import com.vartis.app.ui.components.VartisCard
import com.vartis.app.ui.components.VartisDivider
import com.vartis.app.ui.components.VartisIcons
import com.vartis.app.ui.components.VartisTopBar
import com.vartis.app.domain.model.AppSettings
import com.vartis.app.domain.model.CheckFrequency
import com.vartis.app.ui.theme.VartisBorder
import com.vartis.app.ui.theme.VartisEmerald
import com.vartis.app.ui.theme.VartisEmeraldLine
import com.vartis.app.ui.theme.VartisEmeraldTint
import com.vartis.app.ui.theme.VartisTextPrimary
import com.vartis.app.ui.theme.VartisTextSecondary
import com.vartis.app.ui.theme.VartisTextTertiary

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onOpenDrawer: () -> Unit,
    onSettingsChange: ((AppSettings) -> AppSettings) -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var editingName by rememberSaveable { mutableStateOf(false) }

    Column(modifier.fillMaxSize()) {
        VartisTopBar(title = "Settings", navIcon = NavIcon.Menu, onNavClick = onOpenDrawer)

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            // ---- Profile
            Spacer(Modifier.height(8.dp))
            SectionHeader("Profile")
            Spacer(Modifier.height(10.dp))
            VartisCard(onClick = { editingName = true }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    InstitutionAvatar(settings.displayName, size = 52.dp, highlighted = true)
                    Column(Modifier.weight(1f)) {
                        Text(settings.displayName, style = MaterialTheme.typography.titleMedium, color = VartisTextPrimary)
                        Text("Local profile · not signed in", style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
                    }
                    Icon(VartisIcons.Pencil, contentDescription = "Edit name", tint = VartisTextTertiary, modifier = Modifier.size(18.dp))
                }
            }

            // ---- Notifications
            Spacer(Modifier.height(24.dp))
            SectionHeader("Notification preferences")
            Spacer(Modifier.height(10.dp))
            VartisCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)) {
                ToggleRow(
                    title = "Push alerts",
                    subtitle = "Alert me when an awaited announcement is found",
                    checked = settings.pushAlerts,
                    onCheckedChange = { v -> onSettingsChange { it.copy(pushAlerts = v) } },
                    icon = VartisIcons.Bell,
                    badge = { SimulatedBadge() },
                )
                VartisDivider()
                ToggleRow(
                    title = "Awaited announcements only",
                    subtitle = "Skip related page changes",
                    checked = settings.importantOnly,
                    onCheckedChange = { v -> onSettingsChange { it.copy(importantOnly = v) } },
                    icon = VartisIcons.Sparkle,
                )
                VartisDivider()
                ToggleRow(
                    title = "Quiet hours",
                    subtitle = "Hold alerts between 22:00 and 07:00",
                    checked = settings.quietHours,
                    onCheckedChange = { v -> onSettingsChange { it.copy(quietHours = v) } },
                    icon = VartisIcons.Moon,
                )
                VartisDivider()
                ToggleRow(
                    title = "Email summary",
                    subtitle = "Daily digest of all watches",
                    checked = settings.emailDigest,
                    onCheckedChange = { v -> onSettingsChange { it.copy(emailDigest = v) } },
                    icon = VartisIcons.Inbox,
                    badge = { SimulatedBadge() },
                )
            }

            // ---- Monitoring
            Spacer(Modifier.height(24.dp))
            SectionHeader("Monitoring preferences")
            Spacer(Modifier.height(10.dp))
            VartisCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)) {
                Row(
                    Modifier.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    IconTile(VartisIcons.Refresh, size = 34.dp)
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Check frequency", style = MaterialTheme.typography.titleSmall, color = VartisTextPrimary)
                            SimulatedBadge()
                        }
                        Text("How often sources are checked", style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
                    }
                }
                SegmentedControl(
                    options = CheckFrequency.entries.map { it.label },
                    selectedIndex = settings.checkFrequency.ordinal,
                    onSelect = { index -> onSettingsChange { it.copy(checkFrequency = CheckFrequency.entries[index]) } },
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                VartisDivider()
                ToggleRow(
                    title = "Official domains only",
                    subtitle = "Never treat third-party sites as a source",
                    checked = settings.officialDomainsOnly,
                    onCheckedChange = { v -> onSettingsChange { it.copy(officialDomainsOnly = v) } },
                    icon = VartisIcons.ShieldCheck,
                )
                VartisDivider()
                ToggleRow(
                    title = "Auto-complete when found",
                    subtitle = "Stop watching once the announcement appears",
                    checked = settings.autoCompleteOnFound,
                    onCheckedChange = { v -> onSettingsChange { it.copy(autoCompleteOnFound = v) } },
                    icon = VartisIcons.CheckCircle,
                )
            }

            // ---- Appearance
            Spacer(Modifier.height(24.dp))
            SectionHeader("Appearance")
            Spacer(Modifier.height(10.dp))
            VartisCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)) {
                SettingsLinkRow(VartisIcons.Moon, "Theme", "Dark — Vartis is designed dark-first", trailing = "Dark")
                VartisDivider()
                SettingsLinkRow(VartisIcons.Sparkle, "Accent", "Emerald", trailing = null, swatch = VartisEmerald)
            }

            // ---- About
            Spacer(Modifier.height(24.dp))
            SectionHeader("About")
            Spacer(Modifier.height(10.dp))
            VartisCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)) {
                SettingsLinkRow(VartisIcons.Info, "About Vartis", "What Vartis is, and what's simulated", onClick = onOpenAbout)
                VartisDivider()
                SettingsLinkRow(VartisIcons.FileText, "App version", appVersion(), trailing = null)
            }
            Spacer(Modifier.height(32.dp))
        }
    }

    if (editingName) {
        TextInputDialog(
            title = "Your name",
            initialValue = settings.displayName,
            placeholder = "Name",
            supportingText = "Stored on this device only.",
            onSave = { name ->
                if (name.isNotBlank()) onSettingsChange { it.copy(displayName = name.trim()) }
                editingName = false
            },
            onDismiss = { editingName = false },
        )
    }
}

@Composable
internal fun appVersion(): String {
    val context = LocalContext.current
    return runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull()?.let { "Version $it" } ?: "Version unknown"
}

@Composable
private fun SettingsLinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailing: String? = null,
    swatch: Color? = null,
    onClick: (() -> Unit)? = null,
) {
    val content: @Composable () -> Unit = {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            IconTile(icon, size = 34.dp)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = VartisTextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
            }
            trailing?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = VartisTextSecondary) }
            swatch?.let {
                Surface(shape = RoundedCornerShape(50), color = it, modifier = Modifier.size(18.dp)) {}
            }
            if (onClick != null) {
                Icon(VartisIcons.ChevronRight, null, tint = VartisTextTertiary, modifier = Modifier.size(18.dp))
            }
        }
    }
    if (onClick != null) {
        Surface(onClick = onClick, color = Color.Transparent, shape = RoundedCornerShape(12.dp)) { content() }
    } else {
        content()
    }
}

@Composable
private fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Surface(
                onClick = { onSelect(index) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) VartisEmeraldTint else Color.Transparent,
                border = BorderStroke(1.dp, if (selected) VartisEmeraldLine else VartisBorder),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) VartisEmerald else VartisTextSecondary,
                    modifier = Modifier.padding(vertical = 10.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}
