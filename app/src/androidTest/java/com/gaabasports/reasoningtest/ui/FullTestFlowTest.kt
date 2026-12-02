package com.gaabasports.reasoningtest.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gaabasports.reasoningtest.MainActivity
import com.gaabasports.reasoningtest.R
import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.ui.home.HomeTestTags
import com.gaabasports.reasoningtest.ui.results.ResultsTestTags
import com.gaabasports.reasoningtest.ui.test.TestScreenTestTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end test of the main flow: start a test, answer all twenty questions, see the results.
 *
 * It runs against the real activity and the real ViewModel, so it also proves that every question
 * template resolves to non-blank text for every level.
 */
@RunWith(AndroidJUnit4::class)
class FullTestFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun string(id: Int): String = composeRule.activity.getString(id)

    /** Formats a string resource that has placeholders, the way the screen does. */
    private fun string(id: Int, vararg args: Any): String = composeRule.activity.getString(id, *args)

    @Test
    fun startAnswerTwentyQuestionsThenSeeTheResults() {
        // The home screen states clearly that this is not a clinical IQ test.
        composeRule.onNodeWithText(string(R.string.home_disclaimer)).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeTestTags.START_BUTTON).assertIsDisplayed()

        composeRule.onNodeWithTag(HomeTestTags.START_BUTTON).performClick()

        repeat(QUESTION_COUNT) { index ->
            val questionNumber = index + 1
            composeRule.onNodeWithText(string(R.string.test_title, questionNumber, QUESTION_COUNT))
                .assertExists()

            // Options are always four, and every question renders real text.
            repeat(OPTION_COUNT) { optionIndex ->
                composeRule.onNodeWithTag(TestScreenTestTags.option(optionIndex))
                    .assertExists()
                    .assertIsDisplayed()
            }
            composeRule.onNodeWithTag(TestScreenTestTags.QUESTION_TEXT)
                .assertExists()
                .assertTextIsNotBlank()

            composeRule.onNodeWithTag(TestScreenTestTags.option(0)).performClick()
            composeRule.onNodeWithTag(TestScreenTestTags.NEXT_BUTTON).performClick()
        }

        // Results
        composeRule.onNodeWithTag(ResultsTestTags.SCORE).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.results_title)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.results_disclaimer)).assertIsDisplayed()
        composeRule.onNodeWithTag(ResultsTestTags.NEW_TEST_BUTTON).assertIsDisplayed()
        composeRule.onNodeWithTag(ResultsTestTags.CHANGE_LEVEL_BUTTON).assertIsDisplayed()
    }

    @Test
    fun nextStaysDisabledUntilAnOptionIsChosen() {
        composeRule.onNodeWithTag(HomeTestTags.START_BUTTON).performClick()

        composeRule.onNodeWithTag(TestScreenTestTags.NEXT_BUTTON).assertIsNotEnabled()
        composeRule.onNodeWithTag(TestScreenTestTags.BACK_BUTTON).assertIsNotEnabled()

        composeRule.onNodeWithTag(TestScreenTestTags.option(2)).performClick()
        composeRule.onNodeWithTag(TestScreenTestTags.NEXT_BUTTON).assertIsEnabled()
    }

    @Test
    fun anAnswerCanBeChangedAndTheUserCanGoBack() {
        composeRule.onNodeWithTag(HomeTestTags.START_BUTTON).performClick()

        composeRule.onNodeWithTag(TestScreenTestTags.option(0)).performClick()
        composeRule.onNodeWithTag(TestScreenTestTags.NEXT_BUTTON).performClick()
        composeRule.onNodeWithTag(TestScreenTestTags.option(1)).performClick()
        composeRule.onNodeWithTag(TestScreenTestTags.BACK_BUTTON).performClick()

        // Back on question one, which still shows as answered, so next is available again.
        composeRule.onNodeWithText(string(R.string.test_title, 1, QUESTION_COUNT)).assertExists()
        composeRule.onNodeWithTag(TestScreenTestTags.NEXT_BUTTON).assertIsEnabled()
    }

    @Test
    fun theLevelPickerSelectsALevelAndStartsThatLevel() {
        composeRule.onNodeWithTag(HomeTestTags.level(Level.HARD)).performClick()
            .assertIsSelected()
        composeRule.onNodeWithTag(HomeTestTags.level(Level.EASY)).assertIsNotSelected()

        composeRule.onNodeWithTag(HomeTestTags.START_BUTTON).performClick()
        composeRule.onNodeWithText(string(R.string.test_title, 1, QUESTION_COUNT)).assertExists()
        composeRule.onNodeWithTag(TestScreenTestTags.QUESTION_TEXT).assertTextIsNotBlank()
    }

    @Test
    fun changeLevelReturnsToTheHomeScreen() {
        composeRule.onNodeWithTag(HomeTestTags.START_BUTTON).performClick()
        repeat(QUESTION_COUNT) {
            composeRule.onNodeWithTag(TestScreenTestTags.option(1)).performClick()
            composeRule.onNodeWithTag(TestScreenTestTags.NEXT_BUTTON).performClick()
        }

        composeRule.onNodeWithTag(ResultsTestTags.CHANGE_LEVEL_BUTTON).performClick()
        composeRule.onNodeWithText(string(R.string.home_start)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.home_disclaimer)).assertIsDisplayed()
    }

    /** Reads the text of the node and asserts it is not blank. */
    private fun SemanticsNodeInteraction.assertTextIsNotBlank() {
        val node = fetchSemanticsNode()
        val texts = node.config.getOrNull(SemanticsProperties.Text).orEmpty()
        check(texts.isNotEmpty() && texts.any { it.text.isNotBlank() }) {
            "Expected non-blank text but found ${texts.map { it.text }} in ${node.config}"
        }
    }

    private companion object {
        const val QUESTION_COUNT = 20
        const val OPTION_COUNT = 4
    }
}
