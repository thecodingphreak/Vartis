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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vartis.app.ui.components.deadlineLabel
import com.vartis.app.ui.viewmodel.VartisUiState

@Composable
fun LiveSearchReadyScreen(
    state: VartisUiState.LiveSearchReady,
    onStartOver: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val liveSearch = state.liveSearch

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "Your search is ready.",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(Modifier.height(24.dp))

        liveSearch.userIntent.attributes.forEach { attribute ->
            Text(
                "${attribute.key.replace('_', ' ').replaceFirstChar { it.uppercase() }}: ${attribute.values.joinToString(", ")}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(Modifier.height(6.dp))
        }

        Spacer(Modifier.height(6.dp))

        Text(
            "Deadline: ${deadlineLabel(liveSearch.deadline)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(28.dp))

        Text(
            "Status: Preparing search...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )

        Spacer(Modifier.height(40.dp))

        TextButton(onClick = onStartOver) {
            Text("Start another search")
        }

        Spacer(Modifier.height(24.dp))
    }
}