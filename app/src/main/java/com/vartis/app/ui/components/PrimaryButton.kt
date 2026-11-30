package com.vartis.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.vartis.app.ui.theme.VartisBorder
import com.vartis.app.ui.theme.VartisDanger
import com.vartis.app.ui.theme.VartisElevated
import com.vartis.app.ui.theme.VartisEmerald
import com.vartis.app.ui.theme.VartisOnEmerald
import com.vartis.app.ui.theme.VartisTextPrimary
import com.vartis.app.ui.theme.VartisTextTertiary

/** The one emerald, full-width call to action on a screen. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingText: String? = null,
    icon: ImageVector? = null,
) {
    val container by animateColorAsState(if (enabled || loading) VartisEmerald else VartisElevated, label = "btn-bg")
    val content by animateColorAsState(if (enabled || loading) VartisOnEmerald else VartisTextTertiary, label = "btn-fg")
    VartisButtonBase(
        onClick = onClick,
        enabled = enabled && !loading,
        container = container,
        border = null,
        modifier = modifier.fillMaxWidth().height(54.dp),
    ) {
        AnimatedContent(
            targetState = loading,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "btn-loading",
        ) { isLoading ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (isLoading) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = content, strokeWidth = 2.dp)
                    Text(loadingText ?: text, style = MaterialTheme.typography.labelLarge, color = content)
                } else {
                    Text(text, style = MaterialTheme.typography.labelLarge, color = content)
                    icon?.let { Icon(it, contentDescription = null, tint = content, modifier = Modifier.size(18.dp)) }
                }
            }
        }
    }
}

/** Quiet outlined button for secondary actions. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
    loading: Boolean = false,
) {
    val tint = when {
        !enabled -> VartisTextTertiary
        destructive -> VartisDanger
        else -> VartisTextPrimary
    }
    VartisButtonBase(
        onClick = onClick,
        enabled = enabled && !loading,
        container = Color.Transparent,
        border = BorderStroke(1.dp, if (destructive) VartisDanger.copy(alpha = 0.35f) else VartisBorder),
        modifier = modifier.height(48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (loading) {
                CircularProgressIndicator(Modifier.size(16.dp), color = tint, strokeWidth = 2.dp)
            } else {
                icon?.let { Icon(it, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp)) }
            }
            Text(text, style = MaterialTheme.typography.labelLarge, color = tint)
        }
    }
}

@Composable
private fun VartisButtonBase(
    onClick: () -> Unit,
    enabled: Boolean,
    container: Color,
    border: BorderStroke?,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.98f else 1f, label = "btn-scale")
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        color = container,
        border = border,
        interactionSource = interaction,
        modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale },
    ) {
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) { content() }
    }
}
