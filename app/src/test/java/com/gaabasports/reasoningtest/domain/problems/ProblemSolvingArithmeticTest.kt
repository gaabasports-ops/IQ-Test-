package com.gaabasports.reasoningtest.domain.problems

import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.Message
import com.gaabasports.reasoningtest.domain.Question
import com.gaabasports.reasoningtest.domain.QuestionGenerator
import com.gaabasports.reasoningtest.domain.QuestionSection
import org.junit.Test
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Recomputes the answer of every problem solving question from the numbers that appear in it.
 *
 * The questions are [Message] trees, so the test reads the literals out of the tree instead of
 * parsing rendered English; that keeps the check independent of the string resources while still
 * proving that what the user is shown and what is marked correct agree.
 */
class ProblemSolvingArithmeticTest {

    @Test
    fun `every answer matches the arithmetic of its own question`() {
        Level.entries.forEach { level ->
            repeat(SAMPLES_PER_LEVEL) { seed ->
                problems(level, seed).forEach { question ->
                    val key = (question.text as Message.Resource).key
                    val numbers = numbers(question.text)
                    val answer = answerOf(question)
                    val expected = expectedAnswer(key, numbers)
                    assertEquals(
                        expected,
                        answer,
                        "$key with numbers $numbers should answer $expected",
                    )
                    assertTrue(answer > 0, "$key produced a non-positive answer $answer")
                }
            }
        }
    }

    @Test
    fun `every problem type of a level appears on that level`() {
        val required = mapOf(
            Level.EASY to REQUIRED_ON_EASY,
            Level.MEDIUM to REQUIRED_ON_EASY,
            Level.HARD to REQUIRED_ON_HARD,
        )
        Level.entries.forEach { level ->
            val keys = mutableSetOf<String>()
            repeat(SAMPLES_PER_LEVEL) { seed ->
                problems(level, seed).forEach { keys += (it.text as Message.Resource).key }
            }
            val missing = required.getValue(level) - keys
            assertTrue(missing.isEmpty(), "Level $level never produced $missing")
        }
    }

    @Test
    fun `hard tests include an age puzzle and skip the easiest shapes`() {
        repeat(200) { seed ->
            val keys = problems(Level.HARD, seed).map { (it.text as Message.Resource).key }
            assertTrue(keys.any { it.startsWith("ps_age_question") }, "No age puzzle on hard: $keys")
            assertEquals(keys.size, keys.toSet().size, "Hard repeated a problem type: $keys")
        }
        repeat(200) { seed ->
            val keys = problems(Level.EASY, seed).map { (it.text as Message.Resource).key }
            assertTrue(keys.none { it.startsWith("ps_age_question") }, "Age puzzle on easy: $keys")
        }
    }

    @Test
    fun `problem answers grow with the level`() {
        fun average(level: Level): Double = (0 until 300)
            .flatMap { seed -> problems(level, seed).map { answerOf(it) } }
            .average()

        assertTrue(average(Level.MEDIUM) > average(Level.EASY))
        assertTrue(average(Level.HARD) > average(Level.MEDIUM))
    }

    // ---- helpers ---------------------------------------------------------

    private fun problems(level: Level, seed: Int): List<Question> =
        QuestionGenerator(Random(seed.toLong())).generate(level)
            .filter { it.section == QuestionSection.PROBLEM_SOLVING }

    private fun answerOf(question: Question): Int = (question.correctAnswer as Message.Literal).value.toInt()

    /** Every literal in the message tree, in the order the template uses them. */
    private fun numbers(message: Message): List<String> {
        val literals = mutableListOf<String>()
        message.collectLiterals(literals)
        return literals
    }

    private fun List<String>.number(index: Int): Int = this[index].toInt()

    private fun expectedAnswer(key: String, values: List<String>): Int = when (key) {
        "ps_price_question" -> values.number(0) * values.number(1)

        "ps_sharing_question" -> values.number(0) / values.number(1)

        "ps_speed_question_distance" -> values.number(0) * values.number(1)

        "ps_speed_question_time" -> values.number(0) / values.number(1)

        // index 0 is a name, so the arithmetic starts at index 1
        "ps_total_question_three_events" ->
            values.number(1) + values.number(2) - values.number(3) + values.number(4)

        "ps_total_question_four_events" ->
            values.number(1) - values.number(2) + values.number(3) - values.number(4) + values.number(5)

        "ps_discount_question" -> values.number(0) * 100 / (100 - values.number(1))

        "ps_workrate_question" -> values.number(0) * values.number(1) / values.number(2)

        // indices 0 and 2 are names
        "ps_age_question_gap" -> values.number(4) + values.number(1) * values.number(3) - values.number(1)

        // indices 0 and 1 are names
        "ps_age_question_ratio" -> values.number(2) / (values.number(3) + 1)

        else -> error("Unknown problem solving template: $key")
    }

    private companion object {
        const val SAMPLES_PER_LEVEL = 1_000

        val REQUIRED_ON_EASY = listOf(
            "ps_price_question",
            "ps_sharing_question",
            "ps_speed_question_distance",
            "ps_speed_question_time",
            "ps_total_question_three_events",
            "ps_discount_question",
            "ps_workrate_question",
        )

        val REQUIRED_ON_HARD = listOf(
            "ps_speed_question_distance",
            "ps_speed_question_time",
            "ps_total_question_four_events",
            "ps_discount_question",
            "ps_workrate_question",
            "ps_age_question_gap",
            "ps_age_question_ratio",
        )
    }
}
