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
import com.vartis.app.ui.components.PrimaryButton
import com.vartis.app.ui.components.VartisTextField
import com.vartis.app.ui.viewmodel.VartisUiState

@Composable
fun ClarificationScreen(
    state: VartisUiState.Clarifying,
    onAnswerChange: (String) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(state.question.prompt, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(28.dp))
        VartisTextField(
            value = state.answerInput,
            onValueChange = onAnswerChange,
            placeholder = "Type your answer...",
            imeAction = ImeAction.Done,
            onImeAction = { if (state.answerInput.isNotBlank() && !state.isSubmitting) onContinue() },
        )
        state.errorMessage?.let { message ->
            Spacer(Modifier.height(12.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(32.dp))
        PrimaryButton(text = "Continue", onClick = onContinue, enabled = state.answerInput.isNotBlank(), loading = state.isSubmitting)
        Spacer(Modifier.height(24.dp))
    }
}