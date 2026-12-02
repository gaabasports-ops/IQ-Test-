package com.gaabasports.reasoningtest.ui.test

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gaabasports.reasoningtest.R
import com.gaabasports.reasoningtest.ui.ReasoningTestUiState
import com.gaabasports.reasoningtest.ui.components.MinTouchTarget
import com.gaabasports.reasoningtest.ui.components.OptionButton
import com.gaabasports.reasoningtest.ui.components.QuestionHeader
import com.gaabasports.reasoningtest.ui.strings.asString

/**
 * The test screen: progress, timer, the question, four options and the back/next controls.
 *
 * The screen is stateless; it renders [state] and reports intents upwards. Next stays disabled
 * until an option is chosen, and answers can be changed at any time before the test is finished.
 *
 * @param state the in-progress test to render.
 * @param onOptionSelected called with the index of the tapped option.
 * @param onBack called by the back button.
 * @param onNext called by the next (or finish) button.
 */
@Composable
fun TestScreen(
    state: ReasoningTestUiState.InProgress,
    onOptionSelected: (Int) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        enabled = state.canGoBack,
                        modifier = Modifier
                            .testTag(TestScreenTestTags.BACK_BUTTON)
                            .weight(1f)
                            .heightIn(min = MinTouchTarget),
                    ) {
                        Text(text = stringResource(R.string.test_back))
                    }

                    Button(
                        onClick = onNext,
                        enabled = state.selectedIndex != null,
                        modifier = Modifier
                            .testTag(TestScreenTestTags.NEXT_BUTTON)
                            .weight(1f)
                            .heightIn(min = MinTouchTarget),
                    ) {
                        Text(
                            text = stringResource(
                                if (state.isLastQuestion) R.string.test_finish else R.string.test_next,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            QuestionHeader(
                questionNumber = state.questionNumber,
                totalQuestions = state.totalQuestions,
                elapsedSeconds = state.elapsedSeconds,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = state.question.text.asString(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.testTag(TestScreenTestTags.QUESTION_TEXT),
            )

            state.question.options.forEachIndexed { index, option ->
                OptionButton(
                    letter = optionLetter(index),
                    option = option,
                    selected = index == state.selectedIndex,
                    onSelect = { onOptionSelected(index) },
                    modifier = Modifier.testTag(TestScreenTestTags.option(index)),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/** The letter shown in front of an option; kept in resources so other alphabets can be used. */
@Composable
private fun optionLetter(index: Int): String = stringResource(
    when (index) {
        0 -> R.string.option_label_a
        1 -> R.string.option_label_b
        2 -> R.string.option_label_c
        else -> R.string.option_label_d
    },
)

/** Stable identifiers for the test screen, used by the Compose UI tests. */
object TestScreenTestTags {
    const val QUESTION_TEXT = "test_question_text"
    const val BACK_BUTTON = "test_back_button"
    const val NEXT_BUTTON = "test_next_button"

    fun option(index: Int): String = "test_option_$index"
}
