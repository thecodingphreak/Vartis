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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.vartis.app.domain.model.Deadline
import com.vartis.app.ui.components.DeadlineControl
import com.vartis.app.ui.components.PrimaryButton
import com.vartis.app.ui.components.VartisTextField
import com.vartis.app.ui.viewmodel.VartisUiState

@Composable
fun HomeScreen(
    state: VartisUiState.Home,
    onInputChange: (String) -> Unit,
    onDeadlineChange: (Deadline) -> Unit,
    onContinue: () -> Unit,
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
            "What's on your radar?",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Tell Vartis what you want. It keeps watching and comes back when something's worth your attention.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(32.dp))

        VartisTextField(
            value = state.rawInput,
            onValueChange = onInputChange,
            placeholder = "I want...",
            imeAction = ImeAction.Done,
            onImeAction = { if (state.rawInput.isNotBlank()) onContinue() },
            enabled = !state.isSubmitting,
            singleLine = false,
        )

        Spacer(Modifier.height(16.dp))

        DeadlineControl(
            value = state.deadline,
            onValueChange = onDeadlineChange,
        )

        Spacer(Modifier.height(28.dp))

        PrimaryButton(
            text = if (state.isSubmitting) "Thinking..." else "Continue",
            onClick = onContinue,
            enabled = state.rawInput.isNotBlank() && !state.isSubmitting,
        )

        state.errorMessage?.let { message ->
            Spacer(Modifier.height(12.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}