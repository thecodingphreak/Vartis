package com.vartis.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vartis.app.demo.intent.DemoIntentUnderstandingProvider
import com.vartis.app.domain.intent.IntentUnderstandingEngine
import com.vartis.app.ui.VartisApp
import com.vartis.app.ui.theme.VartisTheme
import com.vartis.app.ui.viewmodel.VartisViewModel
import com.vartis.app.ui.viewmodel.VartisViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Demo-only provider — no real AI API in this UI milestone.
        val engine = IntentUnderstandingEngine(DemoIntentUnderstandingProvider())
        val viewModelFactory = VartisViewModelFactory(engine)

        setContent {
            VartisTheme {
                val viewModel: VartisViewModel = viewModel(factory = viewModelFactory)
                VartisApp(viewModel = viewModel)
            }
        }
    }
}