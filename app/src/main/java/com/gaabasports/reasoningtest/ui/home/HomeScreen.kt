package com.gaabasports.reasoningtest.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gaabasports.reasoningtest.R
import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.QuestionSection
import com.gaabasports.reasoningtest.ui.components.DisclaimerCard
import com.gaabasports.reasoningtest.ui.components.LevelOptionRow
import com.gaabasports.reasoningtest.ui.components.MinTouchTarget
import com.gaabasports.reasoningtest.ui.strings.resourceId

/**
 * The start screen: pick a level, read what the test contains, and start.
 *
 * @param selectedLevel the level the next test will use.
 * @param onLevelSelected called when a level row is tapped.
 * @param onStartTest called by the start button.
 */
@Composable
fun HomeScreen(
    selectedLevel: Level,
    onLevelSelected: (Level) -> Unit,
    onStartTest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Button(
                    onClick = onStartTest,
                    modifier = Modifier
                        .testTag(HomeTestTags.START_BUTTON)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .heightIn(min = MinTouchTarget),
                ) {
                    Text(
                        text = stringResource(R.string.home_start),
                        style = MaterialTheme.typography.titleMedium,
                    )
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

            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Text(
                text = stringResource(R.string.home_tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = stringResource(
                    R.string.home_questions_summary,
                    QuestionSection.QUESTIONS_PER_TEST,
                    QuestionSection.NUMBER_PATTERN.questionsPerTest,
                    QuestionSection.VERBAL.questionsPerTest,
                    QuestionSection.LOGIC.questionsPerTest,
                    QuestionSection.PROBLEM_SOLVING.questionsPerTest,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = stringResource(R.string.home_level_label),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Level.entries.forEach { level ->
                LevelOptionRow(
                    title = stringResource(resourceId(level.labelKey)),
                    description = stringResource(resourceId(level.descriptionKey)),
                    selected = level == selectedLevel,
                    onSelect = { onLevelSelected(level) },
                    modifier = Modifier.testTag(HomeTestTags.level(level)),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            DisclaimerCard()

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/** Stable identifiers for the home screen, used by the Compose UI tests. */
object HomeTestTags {
    const val START_BUTTON = "home_start_button"

    fun level(level: Level): String = "home_level_${level.name.lowercase()}"
}
