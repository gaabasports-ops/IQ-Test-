package com.gaabasports.reasoningtest.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gaabasports.reasoningtest.R
import com.gaabasports.reasoningtest.domain.Message
import com.gaabasports.reasoningtest.ui.strings.asString

/**
 * Minimum height of every tappable row in the app, comfortably above the 48dp accessibility
 * target so the rows are easy to hit and comfortable with large font sizes.
 */
val MinTouchTarget: Dp = 56.dp

/**
 * One of the four answer options.
 *
 * The whole row is the touch target, it announces itself to TalkBack as one radio button with the
 * letter, the option text and its selected state, and selection is conveyed by colour *and* by the
 * radio circle, so it never depends on colour alone.
 *
 * A plain layout is used rather than `Surface`, because `Surface` forces
 * `mergeDescendants = false` and would make TalkBack read the row and its children separately.
 *
 * @param letter the option letter, A to D.
 * @param option the option text.
 * @param selected whether this option is the currently chosen answer.
 * @param onSelect called when the row is tapped.
 */
@Composable
fun OptionButton(
    letter: String,
    option: Message,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val optionText = option.asString()
    val selectedLabel = stringResource(R.string.option_selected)
    val description = stringResource(R.string.option_content_description, letter, optionText) +
        if (selected) ", $selectedLabel" else ""

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = MinTouchTarget)
            .clip(MaterialTheme.shapes.medium)
            .background(containerColor(selected))
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onSelect,
            )
            .semantics { contentDescription = description }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = letter,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = optionText,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * One row of the level picker on the home screen.
 *
 * @param title the level name, for example "Medium".
 * @param description the one-line hint shown under the name.
 * @param selected whether this level is currently chosen.
 * @param onSelect called when the row is tapped.
 */
@Composable
fun LevelOptionRow(
    title: String,
    description: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedLabel = stringResource(R.string.option_selected)
    val mergedDescription = if (selected) {
        "$title, $description, $selectedLabel"
    } else {
        "$title, $description"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = MinTouchTarget)
            .clip(MaterialTheme.shapes.medium)
            .background(containerColor(selected))
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onSelect,
            )
            .semantics { contentDescription = mergedDescription }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * The disclaimer that this is a practice quiz and not a clinical IQ test. Shown on the home
 * screen and repeated on the results screen, the two places where a score could be
 * misinterpreted.
 */
@Composable
fun DisclaimerCard(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text = stringResource(R.string.home_disclaimer),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(16.dp),
        )
    }
}

/** Background of a selectable row: the primary container once it is the current choice. */
@Composable
private fun containerColor(selected: Boolean): Color = if (selected) {
    MaterialTheme.colorScheme.primaryContainer
} else {
    MaterialTheme.colorScheme.surfaceVariant
}
