package com.vartis.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vartis.app.ui.VartisApp
import com.vartis.app.ui.theme.VartisTheme
import com.vartis.app.ui.viewmodel.VartisViewModel
import com.vartis.app.ui.viewmodel.vartisViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Vartis is dark-only, so system bar icons are always light.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        val viewModelFactory = vartisViewModelFactory((application as VartisApplication).container)

        setContent {
            VartisTheme {
                val viewModel: VartisViewModel = viewModel(factory = viewModelFactory)
                VartisApp(viewModel = viewModel)
            }
        }
    }
}
