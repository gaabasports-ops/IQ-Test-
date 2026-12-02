package com.gaabasports.reasoningtest.ui.results

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gaabasports.reasoningtest.R
import com.gaabasports.reasoningtest.ui.ReasoningTestUiState
import com.gaabasports.reasoningtest.ui.components.DisclaimerCard
import com.gaabasports.reasoningtest.ui.components.MinTouchTarget
import com.gaabasports.reasoningtest.ui.components.ReviewCard
import com.gaabasports.reasoningtest.ui.components.formatElapsed
import com.gaabasports.reasoningtest.ui.strings.resourceId

/**
 * The results screen: score, rating, time taken and a review of every wrong answer.
 *
 * The disclaimer from the home screen is repeated here, because this is the screen where a score
 * is most likely to be over-interpreted.
 *
 * @param state the finished test to render.
 * @param onNewTest called by the "new test" button.
 * @param onChangeLevel called by the "change level" button.
 */
@Composable
fun ResultsScreen(
    state: ReasoningTestUiState.Finished,
    onNewTest: () -> Unit,
    onChangeLevel: () -> Unit,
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
                        onClick = onChangeLevel,
                        modifier = Modifier
                            .testTag(ResultsTestTags.CHANGE_LEVEL_BUTTON)
                            .weight(1f)
                            .heightIn(min = MinTouchTarget),
                    ) {
                        Text(text = stringResource(R.string.results_change_level))
                    }

                    Button(
                        onClick = onNewTest,
                        modifier = Modifier
                            .testTag(ResultsTestTags.NEW_TEST_BUTTON)
                            .weight(1f)
                            .heightIn(min = MinTouchTarget),
                    ) {
                        Text(text = stringResource(R.string.results_new_test))
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { ResultSummary(state) }

            item { DisclaimerCard() }

            item {
                Text(
                    text = stringResource(R.string.results_review_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            if (state.wrongAnswers.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.results_review_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(state.wrongAnswers) { review -> ReviewCard(review = review) }
            }
        }
    }
}

@Composable
private fun ResultSummary(state: ReasoningTestUiState.Finished) {
    val ratingLabel = stringResource(resourceId(state.rating.labelKey))
    val scoreDescription = stringResource(
        R.string.results_score_content_description,
        state.score,
        state.totalQuestions,
        ratingLabel,
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.results_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Text(
            text = stringResource(R.string.results_score, state.score, state.totalQuestions),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .testTag(ResultsTestTags.SCORE)
                .semantics { contentDescription = scoreDescription },
        )

        Text(
            text = ratingLabel,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )

        Text(
            text = stringResource(resourceId(state.rating.commentKey)),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column {
                Text(
                    text = stringResource(R.string.results_level_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(resourceId(state.level.labelKey)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Column {
                Text(
                    text = stringResource(R.string.results_time_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatElapsed(state.elapsedSeconds),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

/** Stable identifiers for the results screen, used by the Compose UI tests. */
object ResultsTestTags {
    const val SCORE = "results_score"
    const val NEW_TEST_BUTTON = "results_new_test_button"
    const val CHANGE_LEVEL_BUTTON = "results_change_level_button"
}
