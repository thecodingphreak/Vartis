package com.vartis.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vartis.app.ui.components.PrimaryButton
import com.vartis.app.ui.components.deadlineLabel
import com.vartis.app.ui.viewmodel.VartisUiState

@Composable
fun ConfirmationScreen(
    state: VartisUiState.Confirming,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "Here's what I understood.",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(Modifier.height(24.dp))

        state.intent.attributes.forEach { attribute ->
            Text(
                "${attribute.key.replace('_', ' ').replaceFirstChar { it.uppercase() }}: ${attribute.values.joinToString(", ")}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(Modifier.height(6.dp))
        }

        Spacer(Modifier.height(6.dp))

        Text(
            "Deadline: ${deadlineLabel(state.deadline)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(40.dp))

        PrimaryButton(
            text = "Start watching",
            onClick = onConfirm,
        )

        Spacer(Modifier.height(24.dp))
    }
}