package com.gaabasports.reasoningtest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gaabasports.reasoningtest.data.Clock
import com.gaabasports.reasoningtest.ui.ReasoningTestApp
import com.gaabasports.reasoningtest.ui.ReasoningTestViewModel
import com.gaabasports.reasoningtest.ui.theme.ReasoningTestTheme
import kotlin.random.Random

/**
 * The single activity of the app.
 *
 * Edge-to-edge is enabled by letting the window draw behind the system bars; every screen then
 * consumes the window insets through its Scaffold, so content is never hidden behind them.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            val viewModel: ReasoningTestViewModel = viewModel {
                ReasoningTestViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    clock = Clock.SYSTEM,
                    random = Random.Default,
                )
            }

            ReasoningTestTheme {
                ReasoningTestApp(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
