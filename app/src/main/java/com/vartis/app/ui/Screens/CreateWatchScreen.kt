package com.vartis.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.vartis.app.domain.model.AnnouncementIntent.KEY_ANNOUNCEMENT
import com.vartis.app.domain.model.AnnouncementIntent.KEY_CYCLE
import com.vartis.app.domain.model.AnnouncementIntent.KEY_INSTITUTION
import com.vartis.app.domain.model.UserIntent
import com.vartis.app.ui.components.IconTile
import com.vartis.app.ui.components.NavIcon
import com.vartis.app.ui.components.PrimaryButton
import com.vartis.app.ui.components.SimulatedBadge
import com.vartis.app.ui.components.TextInputDialog
import com.vartis.app.ui.components.VartisCard
import com.vartis.app.ui.components.VartisDivider
import com.vartis.app.ui.components.VartisIcons
import com.vartis.app.ui.components.VartisMark
import com.vartis.app.ui.components.VartisTextField
import com.vartis.app.ui.components.VartisTopBar
import com.vartis.app.ui.components.VerificationLine
import com.vartis.app.domain.model.WatchDraft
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
import com.vartis.app.ui.viewmodel.VartisUiState

/**
 * Conversational watch creation: the user's request, any clarifying
 * questions, and finally Vartis' interpretation — editable before review.
 */
@Composable
fun CreateWatchScreen(
    state: VartisUiState,
    onBack: () -> Unit,
    onAnswerChange: (String) -> Unit,
    onSendAnswer: () -> Unit,
    onEditAttribute: (key: String, value: String) -> Unit,
    onReview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val conversation = when (state) {
        is VartisUiState.Clarifying -> state.conversation
        is VartisUiState.Confirming -> state.conversation
        else -> emptyList()
    }
    val listState = rememberLazyListState()
    var editing by remember { mutableStateOf<EditableField?>(null) }

    val itemCount = conversation.size + 3
    LaunchedEffect(conversation.size, state::class, (state as? VartisUiState.Clarifying)?.isSubmitting) {
        listState.animateScrollToItem(itemCount - 1)
    }

    Column(modifier.fillMaxSize()) {
        VartisTopBar(title = "New watch", navIcon = NavIcon.Back, onNavClick = onBack)

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "intro") {
                Text(
                    "Vartis reads your request, works out the institution and announcement, then finds the official source to watch.",
                    style = MaterialTheme.typography.bodySmall,
                    color = VartisTextTertiary,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            itemsIndexed(conversation, key = { index, _ -> "turn-$index" }) { _, turn ->
                AppearIn { if (turn.fromUser) UserBubble(turn.text) else AssistantBubble(turn.text) }
            }
            item(key = "tail") {
                when (state) {
                    is VartisUiState.Clarifying -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        if (state.isSubmitting) {
                            TypingIndicator()
                        } else if (state.intent.attributes.isNotEmpty()) {
                            AppearIn { UnderstoodSoFar(state.intent) }
                        }
                    }

                    is VartisUiState.Confirming -> AppearIn {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            AssistantBubble("Here's what I understood. Tap any detail to adjust it before you review the watch.")
                            InterpretationCard(
                                intent = state.intent,
                                draft = state.draft,
                                onEdit = { editing = it },
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(start = 4.dp),
                            ) {
                                SimulatedBadge(text = "DEMO")
                                Text(
                                    "Interpreted by on-device demo rules, not a live AI model.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = VartisTextTertiary,
                                )
                            }
                        }
                    }

                    else -> Unit
                }
            }
            item(key = "spacer") { Spacer(Modifier.height(8.dp)) }
        }

        // ---- Bottom action area
        Column(
            Modifier
                .fillMaxWidth()
                .background(VartisBackground)
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            when (state) {
                is VartisUiState.Clarifying -> {
                    state.errorMessage?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = VartisDanger, modifier = Modifier.padding(bottom = 8.dp))
                    }
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        VartisTextField(
                            value = state.answerInput,
                            onValueChange = onAnswerChange,
                            placeholder = "Type your answer…",
                            modifier = Modifier.weight(1f),
                            maxLines = 4,
                            imeAction = ImeAction.Send,
                            onImeAction = onSendAnswer,
                            enabled = !state.isSubmitting,
                            contentPadding = 14.dp,
                        )
                        val canSend = state.answerInput.isNotBlank() && !state.isSubmitting
                        Surface(
                            onClick = onSendAnswer,
                            enabled = canSend,
                            shape = CircleShape,
                            color = if (canSend) VartisEmerald else VartisElevated,
                            modifier = Modifier.size(52.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    VartisIcons.ArrowUp,
                                    contentDescription = "Send answer",
                                    tint = if (canSend) VartisOnEmerald else VartisTextTertiary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }

                is VartisUiState.Confirming -> {
                    PrimaryButton(text = "Review watch", onClick = onReview, icon = VartisIcons.ArrowRight)
                    TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text("Rewrite my request", style = MaterialTheme.typography.labelLarge, color = VartisTextSecondary)
                    }
                }

                else -> Unit
            }
        }
    }

    editing?.let { field ->
        TextInputDialog(
            title = "Edit ${field.label.lowercase()}",
            initialValue = field.value,
            placeholder = field.placeholder,
            supportingText = field.hint,
            onSave = { value ->
                onEditAttribute(field.key, value)
                editing = null
            },
            onDismiss = { editing = null },
        )
    }
}

private data class EditableField(
    val key: String,
    val label: String,
    val value: String,
    val placeholder: String,
    val hint: String? = null,
)

@Composable
private fun AppearIn(content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    AnimatedVisibility(visible = visible, enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 5 }) {
        content()
    }
}

@Composable
private fun UserBubble(text: String) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            color = VartisEmeraldTint,
            border = BorderStroke(1.dp, VartisEmeraldLine),
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Text(text, style = MaterialTheme.typography.bodyLarge, color = VartisTextPrimary, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
        }
    }
}

@Composable
private fun AssistantBubble(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        VartisMark(size = 30.dp)
        Surface(
            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            color = VartisCard,
            border = BorderStroke(1.dp, VartisBorder),
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Text(text, style = MaterialTheme.typography.bodyLarge, color = VartisTextPrimary, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
        }
    }
}

@Composable
private fun TypingIndicator() {
    val transition = rememberInfiniteTransition(label = "typing")
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        VartisMark(size = 30.dp)
        Surface(
            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
            color = VartisCard,
            border = BorderStroke(1.dp, VartisBorder),
        ) {
            Row(Modifier.padding(horizontal = 18.dp, vertical = 16.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(3) { index ->
                    val alpha by transition.animateFloat(
                        initialValue = 0.25f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(tween(500, delayMillis = index * 150), RepeatMode.Reverse),
                        label = "dot-$index",
                    )
                    Box(Modifier.size(7.dp).alpha(alpha).background(VartisEmerald, CircleShape))
                }
            }
        }
    }
}

@Composable
private fun UnderstoodSoFar(intent: UserIntent) {
    VartisCard(contentPadding = PaddingValues(16.dp)) {
        Text("UNDERSTOOD SO FAR", style = MaterialTheme.typography.labelSmall, color = VartisTextSecondary)
        Spacer(Modifier.height(10.dp))
        intent.attributes.forEach { attribute ->
            Row(Modifier.padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(VartisIcons.Check, null, tint = VartisEmerald, modifier = Modifier.size(14.dp))
                Text(labelFor(attribute.key), style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
                Text(attribute.values.joinToString(", "), style = MaterialTheme.typography.titleSmall, color = VartisTextPrimary)
            }
        }
    }
}

@Composable
private fun InterpretationCard(intent: UserIntent, draft: WatchDraft, onEdit: (EditableField) -> Unit) {
    val isAnnouncement = intent.domain == "announcement"
    val primaryFields = if (isAnnouncement) {
        listOf(
            EditableField(KEY_INSTITUTION, "Institution", draft.institution, "e.g. IIT Madras", "Vartis looks this up in its source registry."),
            EditableField(KEY_ANNOUNCEMENT, "Announcement", draft.announcement, "e.g. Admissions opening"),
            EditableField(KEY_CYCLE, "Academic cycle", draft.cycle.orEmpty(), "e.g. 2027", "Leave empty to watch the next cycle."),
        )
    } else emptyList()
    val extraFields = intent.attributes
        .filter { it.key !in setOf(KEY_INSTITUTION, KEY_ANNOUNCEMENT, KEY_CYCLE) }
        .map { EditableField(it.key, labelFor(it.key), it.values.joinToString(", "), "") }

    VartisCard(borderColor = VartisEmeraldLine, contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)) {
        Row(Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(VartisIcons.Sparkle, null, tint = VartisEmerald, modifier = Modifier.size(16.dp))
            Text("INTERPRETED REQUEST", style = MaterialTheme.typography.labelSmall, color = VartisEmerald)
        }
        (primaryFields + extraFields).forEachIndexed { index, field ->
            if (index > 0) VartisDivider()
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onEdit(field) }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(field.label, style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
                    Text(
                        field.value.ifBlank { "Next available cycle" },
                        style = MaterialTheme.typography.titleMedium,
                        color = if (field.value.isBlank()) VartisTextTertiary else VartisTextPrimary,
                    )
                }
                Icon(VartisIcons.Pencil, contentDescription = "Edit ${field.label}", tint = VartisTextTertiary, modifier = Modifier.size(16.dp))
            }
        }
        VartisDivider()
        Row(Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
            IconTile(VartisIcons.Bell, tint = VartisEmerald, size = 32.dp)
            Column(Modifier.weight(1f)) {
                Text("Trigger", style = MaterialTheme.typography.bodySmall, color = VartisTextSecondary)
                Text(draft.trigger, style = MaterialTheme.typography.bodyMedium, color = VartisTextPrimary)
                Spacer(Modifier.height(6.dp))
                VerificationLine(draft.source.verification)
            }
        }
    }
}

internal fun labelFor(key: String): String = when (key) {
    KEY_INSTITUTION -> "Institution"
    KEY_ANNOUNCEMENT -> "Announcement"
    KEY_CYCLE -> "Cycle"
    else -> key.replace('_', ' ').replaceFirstChar { it.uppercase() }
}
