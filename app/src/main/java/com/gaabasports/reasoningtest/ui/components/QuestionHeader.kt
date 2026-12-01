package com.gaabasports.reasoningtest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.gaabasports.reasoningtest.R

private const val SECONDS_PER_MINUTE = 60L

/**
 * The header of the test screen: which question this is, the progress bar and the elapsed time.
 *
 * All three are exposed to TalkBack through content descriptions rather than raw digits, and the
 * progress bar is decorative for screen readers because "question X of Y" already says the same
 * thing in words.
 *
 * @param questionNumber one-based index of the current question.
 * @param totalQuestions how many questions the test has.
 * @param elapsedSeconds whole seconds since the test started.
 */
@Composable
fun QuestionHeader(
    questionNumber: Int,
    totalQuestions: Int,
    elapsedSeconds: Long,
    modifier: Modifier = Modifier,
) {
    val progressDescription = stringResource(R.string.test_progress_content_description)
    val timerDescription = stringResource(R.string.test_timer_content_description)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.test_title, questionNumber, totalQuestions),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = formatElapsed(elapsedSeconds),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { contentDescription = timerDescription },
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = { questionNumber.toFloat() / totalQuestions.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = progressDescription },
        )
    }
}

/** Renders [elapsedSeconds] as minutes and seconds, for example 04:27. */
@Composable
fun formatElapsed(elapsedSeconds: Long): String {
    val minutes = elapsedSeconds / SECONDS_PER_MINUTE
    val seconds = elapsedSeconds % SECONDS_PER_MINUTE
    return stringResource(R.string.test_timer_format, minutes.toInt(), seconds.toInt())
}
