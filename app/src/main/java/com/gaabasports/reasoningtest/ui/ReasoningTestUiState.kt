package com.gaabasports.reasoningtest.ui

import com.gaabasports.reasoningtest.data.ReviewItem
import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.Question
import com.gaabasports.reasoningtest.domain.Rating

/**
 * Everything a screen needs to render, and nothing else.
 *
 * The UI is a pure function of this state and sends intents back to the ViewModel
 * (unidirectional data flow). Which screen is on top is part of the state, so there is no
 * navigation framework to keep in sync: [Home], [InProgress] and [Finished] are the three
 * screens of the app.
 */
sealed interface ReasoningTestUiState {

    /** The start screen: pick a level and start a new test. */
    data class Home(val selectedLevel: Level) : ReasoningTestUiState

    /** A test in progress. */
    data class InProgress(
        val level: Level,
        val questionNumber: Int,
        val totalQuestions: Int,
        val question: Question,
        val selectedIndex: Int?,
        val elapsedSeconds: Long,
        val canGoBack: Boolean,
        val isLastQuestion: Boolean,
    ) : ReasoningTestUiState

    /** The results screen of a finished test. */
    data class Finished(
        val level: Level,
        val score: Int,
        val totalQuestions: Int,
        val rating: Rating,
        val elapsedSeconds: Long,
        val wrongAnswers: List<ReviewItem>,
    ) : ReasoningTestUiState
}
