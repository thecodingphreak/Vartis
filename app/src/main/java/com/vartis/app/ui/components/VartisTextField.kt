package com.vartis.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vartis.app.ui.theme.VartisBorder
import com.vartis.app.ui.theme.VartisElevated
import com.vartis.app.ui.theme.VartisEmerald
import com.vartis.app.ui.theme.VartisEmeraldLine
import com.vartis.app.ui.theme.VartisTextPrimary
import com.vartis.app.ui.theme.VartisTextTertiary

/**
 * Text input with a calm elevated surface and an emerald focus ring.
 * Built on BasicTextField so its look is fully Vartis rather than stock
 * Material.
 */
@Composable
fun VartisTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    imeAction: ImeAction = ImeAction.Default,
    onImeAction: () -> Unit = {},
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    contentPadding: Dp = 16.dp,
    cornerRadius: Dp = 16.dp,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(if (focused) VartisEmeraldLine else VartisBorder, label = "field-border")

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(cornerRadius)),
        shape = RoundedCornerShape(cornerRadius),
        color = VartisElevated,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            textStyle = textStyle.copy(color = VartisTextPrimary),
            cursorBrush = SolidColor(VartisEmerald),
            interactionSource = interaction,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = imeAction),
            keyboardActions = KeyboardActions(onAny = { onImeAction() }),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Box(Modifier.padding(contentPadding)) {
                    if (value.isEmpty()) {
                        Text(placeholder, style = textStyle, color = VartisTextTertiary)
                    }
                    inner()
                }
            },
        )
    }
}
