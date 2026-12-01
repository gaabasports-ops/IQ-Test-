package com.gaabasports.reasoningtest.domain

import kotlin.random.Random
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ScoringTest {

    private val questions: List<Question> = QuestionGenerator(Random(7)).generate(Level.EASY)

    @Test
    fun `a test with every answer right scores 20`() {
        val answers = questions.map { it.correctIndex }
        assertEquals(20, Scoring.correctCount(questions, answers))
    }

    @Test
    fun `a test with every answer wrong scores 0`() {
        val answers = questions.map { (it.correctIndex + 1) % OPTIONS_PER_QUESTION }
        assertEquals(0, Scoring.correctCount(questions, answers))
    }

    @Test
    fun `skipped questions do not score`() {
        val answers: MutableList<Int?> = questions.map { it.correctIndex }.toMutableList()
        answers[0] = null
        answers[19] = null
        assertEquals(18, Scoring.correctCount(questions, answers))
    }

    @Test
    fun `a partially answered test only counts the answers given`() {
        val answers = questions.take(10).map { it.correctIndex }
        assertEquals(10, Scoring.correctCount(questions, answers))
    }

    @Test
    fun `more answers than questions is a programming error`() {
        val answers = questions.map { it.correctIndex } + listOf(0)
        assertFailsWith<IllegalArgumentException> { Scoring.correctCount(questions, answers) }
    }

    @Test
    fun `score and rating combine into the published bands`() {
        val answers = questions.mapIndexed { index, question ->
            if (index < 16) question.correctIndex else null
        }
        val score = Scoring.correctCount(questions, answers)
        assertEquals(16, score)
        assertEquals(Rating.ABOVE_AVERAGE, Scoring.rate(score))
    }
}
