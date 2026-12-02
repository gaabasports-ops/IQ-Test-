package com.gaabasports.reasoningtest.domain

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class QuestionTest {

    private fun question(options: List<Message>, correct: Message = options.first()) = Question(
        section = QuestionSection.VERBAL,
        text = Message.Literal("Which one?"),
        options = options,
        correctAnswer = correct,
        explanation = Message.Literal("Because."),
    )

    private val fourOptions = listOf(
        Message.Literal("A"),
        Message.Literal("B"),
        Message.Literal("C"),
        Message.Literal("D"),
    )

    @Test
    fun `a question needs exactly four options`() {
        assertFailsWith<IllegalArgumentException> { question(fourOptions.take(3)) }
        assertFailsWith<IllegalArgumentException> { question(fourOptions + Message.Literal("E")) }
        question(fourOptions)
    }

    @Test
    fun `options must be unique`() {
        val duplicated = listOf(
            Message.Literal("A"),
            Message.Literal("B"),
            Message.Literal("A"),
            Message.Literal("C"),
        )
        assertFailsWith<IllegalArgumentException> { question(duplicated) }
    }

    @Test
    fun `structurally different messages with the same text count as different options`() {
        val options = listOf(
            Message.Literal("7"),
            Message.Literal("8"),
            Message.Literal("9"),
            Message.Literal("10"),
        )
        question(options, correct = Message.Literal("9"))
    }

    @Test
    fun `the correct answer must be one of the options`() {
        assertFailsWith<IllegalArgumentException> {
            question(fourOptions, correct = Message.Literal("Z"))
        }
    }

    @Test
    fun `correctIndex points at the correct option`() {
        val question = question(fourOptions, correct = Message.Literal("C"))
        assertEquals(2, question.correctIndex)
    }

    @Test
    fun `isCorrect is false for unanswered questions`() {
        val question = question(fourOptions, correct = Message.Literal("C"))
        assertFalse(question.isCorrect(null))
        assertFalse(question.isCorrect(0))
        assertTrue(question.isCorrect(2))
    }

    @Test
    fun `fingerprints differ when the option order differs`() {
        val first = question(fourOptions, correct = Message.Literal("A"))
        val second = question(fourOptions.reversed(), correct = Message.Literal("A"))
        assertTrue(first.fingerprint() != second.fingerprint())
    }

    @Test
    fun `fingerprints differ between sections`() {
        val verbal = question(fourOptions).copy(section = QuestionSection.VERBAL)
        val logic = question(fourOptions).copy(section = QuestionSection.LOGIC)
        assertTrue(verbal.fingerprint() != logic.fingerprint())
    }

    @Test
    fun `sections add up to one test`() {
        assertEquals(
            QuestionSection.QUESTIONS_PER_TEST,
            QuestionSection.entries.sumOf { it.questionsPerTest },
        )
    }
}
