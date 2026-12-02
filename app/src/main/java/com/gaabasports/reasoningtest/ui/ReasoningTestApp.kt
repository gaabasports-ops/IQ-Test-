package com.gaabasports.reasoningtest.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gaabasports.reasoningtest.ui.home.HomeScreen
import com.gaabasports.reasoningtest.ui.results.ResultsScreen
import com.gaabasports.reasoningtest.ui.test.TestScreen

/**
 * Root of the app: observes the one [ReasoningTestViewModel.uiState] stream and shows whichever
 * screen the state describes. There is no navigation framework because there is nothing to
 * navigate - the three screens are the three states of a single test.
 *
 * @param viewModel the single activity-scoped ViewModel that owns the session.
 */
@Composable
fun ReasoningTestApp(viewModel: ReasoningTestViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        when (val current = state) {
            is ReasoningTestUiState.Home -> HomeScreen(
                selectedLevel = current.selectedLevel,
                onLevelSelected = viewModel::selectLevel,
                onStartTest = viewModel::startTest,
            )

            is ReasoningTestUiState.InProgress -> TestScreen(
                state = current,
                onOptionSelected = viewModel::selectOption,
                onBack = viewModel::back,
                onNext = viewModel::next,
            )

            is ReasoningTestUiState.Finished -> ResultsScreen(
                state = current,
                onNewTest = viewModel::newTest,
                onChangeLevel = viewModel::changeLevel,
            )
        }
    }
}
