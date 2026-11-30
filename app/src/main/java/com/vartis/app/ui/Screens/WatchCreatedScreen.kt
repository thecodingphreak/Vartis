package com.vartis.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vartis.app.ui.components.DetailRow
import com.vartis.app.ui.components.PrimaryButton
import com.vartis.app.ui.components.StatusPill
import com.vartis.app.ui.components.VartisCard
import com.vartis.app.ui.components.VartisDivider
import com.vartis.app.ui.components.VartisIcons
import com.vartis.app.ui.components.deadlineLabel
import com.vartis.app.domain.model.AppSettings
import com.vartis.app.domain.model.Watch
import com.vartis.app.ui.theme.VartisEmerald
import com.vartis.app.ui.theme.VartisEmeraldLine
import com.vartis.app.ui.theme.VartisEmeraldTint
import com.vartis.app.ui.theme.VartisTextPrimary
import com.vartis.app.ui.theme.VartisTextSecondary

/** Shown once a watch has been confirmed. */
@Composable
fun WatchCreatedScreen(
    watch: Watch?,
    settings: AppSettings,
    onViewWatch: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale = remember { Animatable(0.6f) }
    val fade = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        fade.animateTo(1f, tween(250))
    }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }

    Column(modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(56.dp))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.scale(scale.value).alpha(fade.value)) {
                Box(Modifier.size(132.dp).border(1.dp, VartisEmeraldLine.copy(alpha = 0.3f), CircleShape))
                Box(Modifier.size(100.dp).border(1.dp, VartisEmeraldLine, CircleShape))
                Box(
                    Modifier.size(72.dp).background(VartisEmeraldTint, CircleShape).border(1.dp, VartisEmeraldLine, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(VartisIcons.Check, contentDescription = null, tint = VartisEmerald, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(Modifier.height(28.dp))
            Text("You're all set", style = MaterialTheme.typography.headlineMedium, color = VartisTextPrimary, modifier = Modifier.alpha(fade.value))
            Spacer(Modifier.height(8.dp))
            Text(
                if (watch != null) {
                    "Vartis is now watching ${watch.institution} for “${watch.announcement.lowercase()}”. We'll alert you the moment it's published."
                } else {
                    "Your watch has been created."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = VartisTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(fade.value),
            )

            if (watch != null) {
                Spacer(Modifier.height(28.dp))
                VartisCard(modifier = Modifier.alpha(fade.value), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)) {
                    Column(Modifier.padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("STATUS", style = MaterialTheme.typography.labelSmall, color = VartisTextSecondary)
                        StatusPill(watch.status)
                    }
                    VartisDivider()
                    DetailRow("Official source", watch.source.domain, icon = VartisIcons.Globe)
                    VartisDivider()
                    DetailRow("Check frequency", settings.checkFrequency.label + " (simulated)", icon = VartisIcons.Refresh)
                    VartisDivider()
                    DetailRow("Watching", deadlineLabel(watch.liveSearch.deadline), icon = VartisIcons.Calendar)
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        Column(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            PrimaryButton(text = "View watch", onClick = onViewWatch, enabled = watch != null, icon = VartisIcons.ArrowRight)
            TextButton(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                Text("Back to home", style = MaterialTheme.typography.labelLarge, color = VartisTextSecondary)
            }
        }
    }
}
