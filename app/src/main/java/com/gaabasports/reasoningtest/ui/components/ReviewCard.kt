package com.gaabasports.reasoningtest.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gaabasports.reasoningtest.R
import com.gaabasports.reasoningtest.data.ReviewItem
import com.gaabasports.reasoningtest.ui.strings.asString
import com.gaabasports.reasoningtest.ui.strings.resourceId

/**
 * One entry of the results review list: the question, what the user answered, what the correct
 * answer was, and why.
 *
 * The wrong and right answers are labelled in words as well as coloured, so the card is
 * understandable for colour-blind users and when read aloud by TalkBack.
 */
@Composable
fun ReviewCard(review: ReviewItem, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(resourceId(review.question.section.labelKey)),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = review.question.text.asString(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = yourAnswerLabel(review),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
            )

            Text(
                text = stringResource(
                    R.string.results_correct_answer,
                    review.correctAnswer.asString(),
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
            )

            Text(
                text = stringResource(
                    R.string.results_explanation,
                    review.question.explanation.asString(),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun yourAnswerLabel(review: ReviewItem): String {
    val selected = review.selectedAnswer
    return if (selected == null) {
        stringResource(R.string.results_not_answered)
    } else {
        stringResource(R.string.results_your_answer, selected.asString())
    }
}
