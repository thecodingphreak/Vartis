package com.vartis.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vartis.app.ui.screens.ClarificationScreen
import com.vartis.app.ui.screens.ConfirmationScreen
import com.vartis.app.ui.screens.HomeScreen
import com.vartis.app.ui.screens.LiveSearchReadyScreen
import com.vartis.app.ui.viewmodel.VartisUiState
import com.vartis.app.ui.viewmodel.VartisViewModel

@Composable
fun VartisApp(viewModel: VartisViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        AnimatedContent(
            targetState = state,
            modifier = Modifier.fillMaxSize().imePadding(),
            transitionSpec = {
                (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 6 }) togetherWith
                        (fadeOut(tween(150)) + slideOutHorizontally(tween(150)) { -it / 6 })
            },
            contentKey = { it::class },
            label = "vartis-flow",
        ) { targetState ->
            when (targetState) {
                is VartisUiState.Home -> HomeScreen(
                    state = targetState,
                    onInputChange = viewModel::onRawInputChanged,
                    onDeadlineChange = viewModel::onDeadlineChanged,
                    onContinue = viewModel::onContinueFromHome,
                )

                is VartisUiState.Clarifying -> ClarificationScreen(
                    state = targetState,
                    onAnswerChange = viewModel::onAnswerChanged,
                    onContinue = viewModel::onContinueClarification,
                )

                is VartisUiState.Confirming -> ConfirmationScreen(
                    state = targetState,
                    onConfirm = viewModel::onConfirmLiveSearch
                )

                is VartisUiState.LiveSearchReady -> LiveSearchReadyScreen(
                    state = targetState,
                    onStartOver = viewModel::onStartOver
                )
            }
        }
    }
}