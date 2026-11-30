package com.vartis.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vartis.app.domain.model.SourceVerification
import com.vartis.app.domain.model.WatchStatus
import com.vartis.app.ui.theme.VartisAmber
import com.vartis.app.ui.theme.VartisAmberTint
import com.vartis.app.ui.theme.VartisBackground
import com.vartis.app.ui.theme.VartisBorder
import com.vartis.app.ui.theme.VartisCard
import com.vartis.app.ui.theme.VartisDanger
import com.vartis.app.ui.theme.VartisElevated
import com.vartis.app.ui.theme.VartisEmerald
import com.vartis.app.ui.theme.VartisEmeraldLine
import com.vartis.app.ui.theme.VartisEmeraldTint
import com.vartis.app.ui.theme.VartisOnEmerald
import com.vartis.app.ui.theme.VartisTextPrimary
import com.vartis.app.ui.theme.VartisTextSecondary
import com.vartis.app.ui.theme.VartisTextTertiary
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// ----------------------------------------------------------------- surfaces

@Composable
fun VartisCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    color: Color = VartisCard,
    borderColor: Color = VartisBorder,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val border = BorderStroke(1.dp, borderColor)
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = shape, color = color, border = border) {
            Column(Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(modifier = modifier.fillMaxWidth(), shape = shape, color = color, border = border) {
            Column(Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun VartisDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, thickness = 1.dp, color = VartisBorder)
}

enum class NavIcon { Menu, Back }

@Composable
fun VartisTopBar(
    title: String?,
    navIcon: NavIcon,
    onNavClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBrand: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth().height(64.dp).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onNavClick) {
            Icon(
                imageVector = if (navIcon == NavIcon.Menu) VartisIcons.Menu else VartisIcons.ArrowLeft,
                contentDescription = if (navIcon == NavIcon.Menu) "Open navigation" else "Back",
                tint = VartisTextPrimary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(4.dp))
        Box(Modifier.weight(1f)) {
            when {
                showBrand -> VartisWordmark(markSize = 26.dp)
                title != null -> Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    color = VartisTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/** Icon button with an optional emerald notification dot. */
@Composable
fun BadgedIconButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit, showBadge: Boolean = false) {
    IconButton(onClick = onClick) {
        Box {
            Icon(icon, contentDescription = contentDescription, tint = VartisTextPrimary, modifier = Modifier.size(22.dp))
            if (showBadge) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .size(9.dp)
                        .border(2.dp, VartisBackground, CircleShape)
                        .background(VartisEmerald, CircleShape)
                )
            }
        }
    }
}

/** A small rounded tile holding an icon — used to lead rows and cards. */
@Composable
fun IconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = VartisTextSecondary,
    background: Color = VartisElevated,
    size: Dp = 38.dp,
) {
    Box(
        modifier = modifier.size(size).background(background, RoundedCornerShape(size * 0.3f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.48f))
    }
}

/** Rounded initials badge for an institution. */
@Composable
fun InstitutionAvatar(name: String, modifier: Modifier = Modifier, size: Dp = 42.dp, highlighted: Boolean = false) {
    val words = name.split(' ', '(', ')').filter { it.isNotBlank() }
    val initials = when {
        words.isEmpty() -> "?"
        words.size == 1 -> words[0].take(2)
        else -> "${words[0].first()}${words[1].first()}"
    }.uppercase()
    Box(
        modifier = modifier
            .size(size)
            .background(if (highlighted) VartisEmeraldTint else VartisElevated, RoundedCornerShape(size * 0.3f))
            .border(1.dp, if (highlighted) VartisEmeraldLine else VartisBorder, RoundedCornerShape(size * 0.3f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(initials, style = MaterialTheme.typography.labelLarge, color = if (highlighted) VartisEmerald else VartisTextPrimary)
    }
}

// ----------------------------------------------------------------- status

@Composable
fun PulsingDot(color: Color = VartisEmerald, size: Dp = 7.dp, animate: Boolean = true) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val ring by transition.animateFloat(
        initialValue = 1f,
        targetValue = 2.6f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse-ring",
    )
    Box(Modifier.size(size * 2.6f), contentAlignment = Alignment.Center) {
        if (animate) {
            Box(
                Modifier
                    .size(size)
                    .scale(ring)
                    .alpha((2.6f - ring) / 1.6f * 0.45f)
                    .background(color, CircleShape)
            )
        }
        Box(Modifier.size(size).background(color, CircleShape))
    }
}

@Composable
fun StatusPill(status: WatchStatus, modifier: Modifier = Modifier) {
    val (fg, bg) = when (status) {
        WatchStatus.WAITING -> VartisEmerald to VartisEmeraldTint
        WatchStatus.FOUND -> VartisOnEmerald to VartisEmerald
        WatchStatus.PAUSED -> VartisAmber to VartisAmberTint
        WatchStatus.COMPLETED -> VartisTextSecondary to VartisElevated
    }
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .padding(start = if (status == WatchStatus.WAITING) 4.dp else 10.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        when (status) {
            WatchStatus.WAITING -> PulsingDot(fg, size = 5.dp)
            WatchStatus.FOUND -> Icon(VartisIcons.Sparkle, null, tint = fg, modifier = Modifier.size(12.dp))
            WatchStatus.PAUSED -> Icon(VartisIcons.Pause, null, tint = fg, modifier = Modifier.size(11.dp))
            WatchStatus.COMPLETED -> Icon(VartisIcons.Check, null, tint = fg, modifier = Modifier.size(12.dp))
        }
        Text(status.label, style = MaterialTheme.typography.labelMedium, color = fg, maxLines = 1)
    }
}

/** Marks anything simulated / demo-only, so it is never mistaken for live data. */
@Composable
fun SimulatedBadge(modifier: Modifier = Modifier, text: String = "SIMULATED") {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = VartisAmber,
        maxLines = 1,
        modifier = modifier
            .border(1.dp, VartisAmber.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Composable
fun VerificationLine(verification: SourceVerification, modifier: Modifier = Modifier) {
    val verified = verification == SourceVerification.REGISTRY_MATCH
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            if (verified) VartisIcons.ShieldCheck else VartisIcons.Alert,
            contentDescription = null,
            tint = if (verified) VartisEmerald else VartisAmber,
            modifier = Modifier.size(15.dp),
        )
        Text(
            if (verified) "Official source · demo registry match" else "Official source not yet identified",
            style = MaterialTheme.typography.bodySmall,
            color = if (verified) VartisEmerald else VartisAmber,
        )
    }
}

// ----------------------------------------------------------------- layout helpers

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = VartisTextSecondary,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                Text(actionLabel, style = MaterialTheme.typography.labelMedium, color = VartisEmerald)
                Spacer(Modifier.width(2.dp))
                Icon(VartisIcons.ChevronRight, null, tint = VartisEmerald, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    valueColor: Color = VartisTextPrimary,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        icon?.let { IconTile(it, size = 34.dp) }
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
            Spacer(Modifier.height(1.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, color = valueColor)
        }
        trailing?.invoke()
    }
}

@Composable
fun ToggleRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    badge: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 10.dp).alpha(if (enabled) 1f else 0.5f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        icon?.let { IconTile(it, size = 34.dp) }
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = VartisTextPrimary)
                badge?.invoke()
            }
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary) }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = VartisOnEmerald,
                checkedTrackColor = VartisEmerald,
                checkedBorderColor = VartisEmerald,
                uncheckedThumbColor = VartisTextSecondary,
                uncheckedTrackColor = VartisElevated,
                uncheckedBorderColor = VartisBorder,
            ),
        )
    }
}

@Composable
fun VartisChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        color = if (selected) VartisEmeraldTint else Color.Transparent,
        border = BorderStroke(1.dp, if (selected) VartisEmeraldLine else VartisBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = if (selected) VartisEmerald else VartisTextSecondary)
            count?.let {
                Text(it.toString(), style = MaterialTheme.typography.labelMedium, color = if (selected) VartisEmerald else VartisTextTertiary)
            }
        }
    }
}

// ----------------------------------------------------------------- states

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    tint: Color = VartisEmerald,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(Modifier.size(112.dp).border(1.dp, VartisBorder.copy(alpha = 0.5f), CircleShape))
            Box(Modifier.size(84.dp).border(1.dp, VartisBorder, CircleShape))
            Box(
                Modifier.size(58.dp).background(VartisElevated, CircleShape).border(1.dp, VartisBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = VartisTextPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = VartisTextSecondary, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            SecondaryButton(text = actionLabel, onClick = onAction, icon = VartisIcons.Plus)
        }
    }
}

@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, height: Dp = 16.dp, corner: Dp = 8.dp) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
        label = "skeleton-alpha",
    )
    Box(modifier.height(height).alpha(alpha).background(VartisElevated, RoundedCornerShape(corner)))
}

/** Placeholder shaped like a watch card while the library loads. */
@Composable
fun SkeletonCard(modifier: Modifier = Modifier) {
    VartisCard(modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            SkeletonBlock(Modifier.size(42.dp), height = 42.dp, corner = 12.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SkeletonBlock(Modifier.fillMaxWidth(0.4f), height = 12.dp)
                SkeletonBlock(Modifier.fillMaxWidth(0.8f), height = 16.dp)
            }
        }
        Spacer(Modifier.height(16.dp))
        SkeletonBlock(Modifier.fillMaxWidth(0.6f), height = 12.dp)
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VartisCard,
        shape = RoundedCornerShape(24.dp),
        title = { Text(title, style = MaterialTheme.typography.titleLarge, color = VartisTextPrimary) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium, color = VartisTextSecondary) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = if (destructive) VartisDanger else VartisEmerald, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = VartisTextSecondary, style = MaterialTheme.typography.labelLarge) }
        },
    )
}

@Composable
fun TextInputDialog(
    title: String,
    initialValue: String,
    placeholder: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
    supportingText: String? = null,
) {
    var value by remember { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VartisCard,
        shape = RoundedCornerShape(24.dp),
        title = { Text(title, style = MaterialTheme.typography.titleLarge, color = VartisTextPrimary) },
        text = {
            Column {
                supportingText?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
                    Spacer(Modifier.height(12.dp))
                }
                VartisTextField(
                    value = value,
                    onValueChange = { value = it },
                    placeholder = placeholder,
                    singleLine = true,
                    imeAction = androidx.compose.ui.text.input.ImeAction.Done,
                    onImeAction = { onSave(value) },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(value) }) { Text("Save", color = VartisEmerald, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = VartisTextSecondary, style = MaterialTheme.typography.labelLarge) }
        },
    )
}

// ----------------------------------------------------------------- time

/** Current time, refreshed every 30 s so relative timestamps stay honest. */
@Composable
fun rememberNow(): Instant {
    var now by remember { mutableStateOf(Instant.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = Instant.now()
        }
    }
    return now
}

fun relativeTime(instant: Instant?, now: Instant = Instant.now()): String {
    if (instant == null) return "Never"
    val d = Duration.between(instant, now)
    return when {
        d.isNegative -> "in " + compactDuration(d.negated())
        d.toMinutes() < 1 -> "Just now"
        else -> compactDuration(d) + " ago"
    }
}

private fun compactDuration(d: Duration): String = when {
    d.toMinutes() < 60 -> "${d.toMinutes().coerceAtLeast(1)}m"
    d.toHours() < 24 -> "${d.toHours()}h"
    d.toDays() < 30 -> "${d.toDays()}d"
    else -> "${d.toDays() / 30}mo"
}

private val TimestampFormat = DateTimeFormatter.ofPattern("MMM d, yyyy · HH:mm")

fun formatTimestamp(instant: Instant?): String =
    instant?.atZone(ZoneId.systemDefault())?.format(TimestampFormat) ?: "—"
