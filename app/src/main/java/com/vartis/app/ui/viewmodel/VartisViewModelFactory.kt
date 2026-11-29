package com.vartis.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vartis.app.domain.intent.IntentUnderstandingEngine

class VartisViewModelFactory(
    private val engine: IntentUnderstandingEngine,
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(
            modelClass.isAssignableFrom(VartisViewModel::class.java)
        ) {
            "Unknown ViewModel class: $modelClass"
        }

        return VartisViewModel(engine) as T
    }
}