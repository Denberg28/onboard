package com.denberg28.onboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.denberg28.onboard.data.KnowledgeRepository
import com.denberg28.onboard.data.ProgressStore
import com.denberg28.onboard.ui.OnboardApp
import com.denberg28.onboard.ui.OnboardViewModel
import com.denberg28.onboard.ui.theme.OnboardTheme

// App — Single Activity entry point
// Wires offline KnowledgeRepository (assets) and ProgressStore (filesDir) without external DI frameworks.
class MainActivity : ComponentActivity() {

    private val viewModel: OnboardViewModel by viewModels {
        OnboardViewModel.factory(
            knowledgeRepository = KnowledgeRepository.fromAssets(applicationContext.assets),
            progressStore = ProgressStore(applicationContext.filesDir)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OnboardTheme {
                OnboardApp(viewModel = viewModel)
            }
        }
    }
}
