package com.gaabasports.reasoningtest.data

import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.Message
import com.gaabasports.reasoningtest.domain.OPTIONS_PER_QUESTION
import com.gaabasports.reasoningtest.domain.Question
import com.gaabasports.reasoningtest.domain.QuestionGenerator
import com.gaabasports.reasoningtest.domain.QuestionSection
import com.gaabasports.reasoningtest.domain.Rating
import com.gaabasports.reasoningtest.domain.Scoring
import kotlin.random.Random

/**
 * The complete state of one test attempt, from the first question to the results screen.
 *
 * The session is immutable: every transition ([answer], [next], [back], [finish]) returns a new
 * instance, which keeps the ViewModel a pure function of its state and makes the whole flow
 * trivially testable without Android.
 *
 * Questions are regenerated from [seed] rather than stored. [QuestionGenerator] is deterministic
 * for a given seed, so a session restored after process death shows exactly the questions,
 * options and option order the user was looking at, while the persisted payload stays tiny.
 * The seed is versioned by [GENERATOR_VERSION]; if the generators ever change, an old session is
 * discarded instead of silently reordering options under the user's saved answers.
 */
data class TestSession(
    val level: Level,
    val seed: Long,
    val questions: List<Question>,
    val answers: List<Int?>,
    val currentIndex: Int,
    val startedAtMillis: Long,
    val finishedAtMillis: Long?,
) {
    init {
        require(questions.size == QuestionSection.QUESTIONS_PER_TEST) {
            "A session needs ${QuestionSection.QUESTIONS_PER_TEST} questions but got ${questions.size}"
        }
        require(answers.size == questions.size) {
            "Expected one answer slot per question but got ${answers.size} for ${questions.size}"
        }
        require(currentIndex in questions.indices) { "Question index $currentIndex is out of range" }
        require(answers.all { it == null || it in 0 until OPTIONS_PER_QUESTION }) {
            "Answers must be option indices between 0 and ${OPTIONS_PER_QUESTION - 1}: $answers"
        }
    }

    val isFinished: Boolean get() = finishedAtMillis != null
    val isFirstQuestion: Boolean get() = currentIndex == 0
    val isLastQuestion: Boolean get() = currentIndex == questions.lastIndex
    val currentQuestion: Question get() = questions[currentIndex]

    /** The option the user picked for the current question, or null while unanswered. */
    val selectedOption: Int? get() = answers[currentIndex]

    val score: Int get() = Scoring.correctCount(questions, answers)

    val rating: Rating get() = Rating.forScore(score)

    /** Time spent so far, frozen once the session is finished. */
    fun elapsedMillis(nowMillis: Long): Long = (finishedAtMillis ?: nowMillis) - startedAtMillis

    /** One entry per question for the results review list. */
    val review: List<ReviewItem>
        get() = questions.mapIndexed { index, question ->
            ReviewItem(question = question, selectedIndex = answers[index])
        }

    /** Records [optionIndex] as the answer to the current question. Answers can be changed. */
    fun answer(optionIndex: Int): TestSession {
        check(!isFinished) { "Cannot answer a finished session" }
        require(optionIndex in currentQuestion.options.indices) {
            "Option $optionIndex is out of range for a question with ${currentQuestion.options.size} options"
        }
        val updated = answers.toMutableList()
        updated[currentIndex] = optionIndex
        return copy(answers = updated)
    }

    /**
     * Moves to the next question, finishing the test when the last one is reached.
     *
     * @throws IllegalStateException when the current question has no answer yet, so the UI cannot
     * skip past an unanswered question.
     */
    fun next(nowMillis: Long): TestSession {
        check(!isFinished) { "The session is already finished" }
        check(selectedOption != null) { "Pick an answer before moving on" }
        return if (isLastQuestion) finish(nowMillis) else copy(currentIndex = currentIndex + 1)
    }

    /** Moves back to the previous question so an earlier answer can be changed. */
    fun back(): TestSession {
        check(!isFinished) { "Cannot go back on a finished session" }
        require(!isFirstQuestion) { "Already on the first question" }
        return copy(currentIndex = currentIndex - 1)
    }

    /** Ends the test. Unanswered questions simply score nothing. */
    fun finish(nowMillis: Long): TestSession {
        check(!isFinished) { "The session is already finished" }
        return copy(finishedAtMillis = nowMillis)
    }

    companion object {
        /**
         * Bumped whenever the question generators change in a way that could alter the questions
         * produced for a given seed. A persisted session with a different version is dropped.
         */
        const val GENERATOR_VERSION: Int = 1

        /** Starts a new test for [level], generated from [seed]. */
        fun start(
            level: Level,
            seed: Long,
            nowMillis: Long,
            generator: QuestionGenerator = QuestionGenerator(Random(seed)),
        ): TestSession = TestSession(
            level = level,
            seed = seed,
            questions = generator.generate(level),
            answers = List(QuestionSection.QUESTIONS_PER_TEST) { null },
            currentIndex = 0,
            startedAtMillis = nowMillis,
            finishedAtMillis = null,
        )
    }
}

/**
 * One row of the results review list.
 *
 * @property question the question that was asked.
 * @property selectedIndex the option the user picked, or null when it was left unanswered.
 */
data class ReviewItem(
    val question: Question,
    val selectedIndex: Int?,
) {
    val isCorrect: Boolean get() = question.isCorrect(selectedIndex)

    /** The option the user picked, or null when unanswered. */
    val selectedAnswer: Message? get() = selectedIndex?.let { question.options.getOrNull(it) }

    /** The option that should have been picked. */
    val correctAnswer: Message get() = question.correctAnswer
}
