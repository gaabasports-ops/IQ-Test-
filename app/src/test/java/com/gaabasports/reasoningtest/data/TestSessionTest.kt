package com.gaabasports.reasoningtest.data

import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.QuestionSection
import com.gaabasports.reasoningtest.domain.Rating
import org.junit.Test
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TestSessionTest {

    private val start = 1_700_000_000_000L

    private fun session(level: Level = Level.EASY, seed: Long = 42L): TestSession =
        TestSession.start(level, seed, start)

    @Test
    fun `a new session holds twenty unanswered questions`() {
        val session = session()
        assertEquals(QuestionSection.QUESTIONS_PER_TEST, session.questions.size)
        assertEquals(20, session.answers.size)
        assertTrue(session.answers.all { it == null })
        assertEquals(0, session.currentIndex)
        assertTrue(session.isFirstQuestion)
        assertFalse(session.isLastQuestion)
        assertFalse(session.isFinished)
        assertNull(session.finishedAtMillis)
        assertEquals(start, session.startedAtMillis)
    }

    @Test
    fun `questions are generated from the seed`() {
        val session = session(seed = 99L)
        val expected = com.gaabasports.reasoningtest.domain.QuestionGenerator(Random(99L)).generate(Level.EASY)
        assertEquals(expected, session.questions)
    }

    @Test
    fun `answering records the option for the current question`() {
        val session = session().answer(2)
        assertEquals(2, session.selectedOption)
        assertEquals(listOf(2) + List(19) { null }, session.answers)
    }

    @Test
    fun `an answer can be changed before moving on`() {
        val session = session().answer(0).answer(3)
        assertEquals(3, session.selectedOption)
        assertEquals(1, session.answers.count { it != null })
    }

    @Test
    fun `answering a different question does not touch the earlier answer`() {
        val session = session().answer(1).next(start + 1_000).answer(2)
        assertEquals(1, session.answers[0])
        assertEquals(2, session.answers[1])
    }

    @Test
    fun `only real options can be selected`() {
        assertFailsWith<IllegalArgumentException> { session().answer(-1) }
        assertFailsWith<IllegalArgumentException> { session().answer(4) }
    }

    @Test
    fun `next moves forward and finishes on the last question`() {
        var session = session()
        repeat(19) { index ->
            session = session.answer(0).next(start + index)
            assertEquals(index + 1, session.currentIndex)
            assertFalse(session.isFinished)
        }
        session = session.answer(1).next(start + 20_000)
        assertTrue(session.isFinished)
        assertEquals(start + 20_000, session.finishedAtMillis)
        assertEquals(19, session.currentIndex)
    }

    @Test
    fun `next refuses to skip an unanswered question`() {
        assertFailsWith<IllegalStateException> { session().next(start) }
    }

    @Test
    fun `back returns to the previous question`() {
        val session = session().answer(0).next(start).answer(1).back()
        assertEquals(0, session.currentIndex)
        assertEquals(0, session.selectedOption)
        assertTrue(session.isFirstQuestion)
    }

    @Test
    fun `back on the first question is rejected`() {
        assertFailsWith<IllegalArgumentException> { session().back() }
    }

    @Test
    fun `a finished session cannot be modified`() {
        val finished = session().answer(0).next(start).answer(1).next(start).finish(start + 1)
        assertFailsWith<IllegalStateException> { finished.answer(0) }
        assertFailsWith<IllegalStateException> { finished.next(start) }
        assertFailsWith<IllegalStateException> { finished.back() }
        assertFailsWith<IllegalStateException> { finished.finish(start) }
    }

    @Test
    fun `finish freezes the elapsed time`() {
        val session = session().finish(start + 90_000)
        assertTrue(session.isFinished)
        assertEquals(90_000, session.elapsedMillis(start + 10_000_000))
    }

    @Test
    fun `elapsed time follows the clock while the session is running`() {
        val session = session()
        assertEquals(0, session.elapsedMillis(start))
        assertEquals(5_000, session.elapsedMillis(start + 5_000))
        assertEquals(3_600_000, session.elapsedMillis(start + 3_600_000))
    }

    @Test
    fun `score counts the correct answers`() {
        val session = session()
        var answered = session
        session.questions.forEachIndexed { index, question ->
            val option = if (index < 15) question.correctIndex else (question.correctIndex + 1) % 4
            answered = answered.answer(option).next(start + index)
        }
        assertEquals(15, answered.score)
        assertEquals(Rating.ABOVE_AVERAGE, answered.rating)
    }

    @Test
    fun `questions left unanswered score nothing`() {
        val session = session().answer(0).finish(start + 1_000)
        val expected = if (session.questions[0].isCorrect(0)) 1 else 0
        assertEquals(expected, session.score)
        assertEquals(expected, session.review.count { it.isCorrect })
        assertTrue(session.score <= 1)
    }

    @Test
    fun `review lists every question with its answer`() {
        val session = session().answer(0).next(start).finish(start)
        val review = session.review
        assertEquals(20, review.size)
        assertEquals(0, review[0].selectedIndex)
        assertNotNull(review[0].selectedAnswer)
        assertNull(review[1].selectedAnswer)
        assertEquals(session.questions[0], review[0].question)
        assertEquals(session.questions[0].correctAnswer, review[0].correctAnswer)
        assertEquals(session.questions[0].isCorrect(0), review[0].isCorrect)
    }

    @Test
    fun `a session rejects inconsistent state`() {
        val valid = session()
        assertFailsWith<IllegalArgumentException> {
            valid.copy(answers = valid.answers.drop(1))
        }
        assertFailsWith<IllegalArgumentException> {
            valid.copy(currentIndex = 20)
        }
        assertFailsWith<IllegalArgumentException> {
            valid.copy(questions = valid.questions.drop(1))
        }
        assertFailsWith<IllegalArgumentException> {
            valid.copy(answers = valid.answers.toMutableList().also { it[0] = 4 })
        }
    }
}
