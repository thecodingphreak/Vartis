package com.vartis.app.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vartis.app.AppContainer

/** Builds [VartisViewModel] with the app's dependencies and a [androidx.lifecycle.SavedStateHandle]. */
fun vartisViewModelFactory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        VartisViewModel(
            engine = container.intentEngine,
            watchRepository = container.watchRepository,
            settingsRepository = container.settingsRepository,
            institutionDirectory = container.institutionDirectory,
            savedStateHandle = createSavedStateHandle(),
        )
    }
}
