package com.vartis.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vartis.app.ui.components.NavIcon
import com.vartis.app.ui.components.SectionHeader
import com.vartis.app.ui.components.SimulatedBadge
import com.vartis.app.ui.components.VartisCard
import com.vartis.app.ui.components.VartisDivider
import com.vartis.app.ui.components.VartisIcons
import com.vartis.app.ui.components.VartisMark
import com.vartis.app.ui.components.VartisTopBar
import com.vartis.app.ui.theme.VartisEmerald
import com.vartis.app.ui.theme.VartisTextPrimary
import com.vartis.app.ui.theme.VartisTextSecondary
import com.vartis.app.ui.theme.VartisTextTertiary

@Composable
fun AboutScreen(
    navIcon: NavIcon,
    onNavClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        VartisTopBar(title = "About Vartis", navIcon = navIcon, onNavClick = onNavClick)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(16.dp))
            VartisMark(size = 60.dp)
            Spacer(Modifier.height(20.dp))
            Text("Vartis", style = MaterialTheme.typography.displaySmall, color = VartisTextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(
                "Your personal monitor for official announcements. Tell Vartis what you're waiting for — it finds the institution's official source and watches it, so you don't have to keep refreshing.",
                style = MaterialTheme.typography.bodyLarge,
                color = VartisTextSecondary,
            )

            Spacer(Modifier.height(28.dp))
            SectionHeader("Principles")
            Spacer(Modifier.height(10.dp))
            VartisCard {
                Principle("Official sources only", "Alerts come from institution and government domains — never rumours, news or coaching sites.")
                Spacer(Modifier.height(14.dp))
                Principle("Your watches, not a feed", "Vartis only tells you about what you asked for. No listings, no recommendations.")
                Spacer(Modifier.height(14.dp))
                Principle("Quiet until it matters", "One clear alert when the announcement lands, with a link to the original notice.")
            }

            Spacer(Modifier.height(28.dp))
            SectionHeader("What's real in this build")
            Spacer(Modifier.height(10.dp))
            VartisCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)) {
                Capability("Intent understanding", "On-device demo rules engine with clarification flow", simulated = false)
                VartisDivider()
                Capability("Source registry", "Small hand-written list of institutions", simulated = true)
                VartisDivider()
                Capability("Source verification", "Registry match only — no live domain checks", simulated = true)
                VartisDivider()
                Capability("Monitoring engine", "Checks and detected changes are simulated", simulated = true)
                VartisDivider()
                Capability("Alerts", "In-app inbox only; no push or email yet", simulated = true)
                VartisDivider()
                Capability("Storage", "On-device database — watches, history and settings persist across restarts", simulated = false, badge = null)
            }

            Spacer(Modifier.height(24.dp))
            Text(appVersion(), style = MaterialTheme.typography.bodySmall, color = VartisTextTertiary)
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun Principle(title: String, body: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        Icon(VartisIcons.Check, null, tint = VartisEmerald, modifier = Modifier.padding(top = 2.dp).size(16.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = VartisTextPrimary)
            Text(body, style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
        }
    }
}

/** [badge] overrides the label for non-simulated capabilities; null shows no badge (fully real). */
@Composable
private fun Capability(title: String, detail: String, simulated: Boolean, badge: String? = "DEMO RULES") {
    Row(Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = VartisTextPrimary)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
        }
        if (simulated) SimulatedBadge() else if (badge != null) SimulatedBadge(text = badge)
    }
}
