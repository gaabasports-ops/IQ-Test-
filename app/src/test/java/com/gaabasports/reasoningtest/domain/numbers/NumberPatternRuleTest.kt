package com.gaabasports.reasoningtest.domain.numbers

import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.Message
import com.gaabasports.reasoningtest.domain.Question
import com.gaabasports.reasoningtest.domain.QuestionGenerator
import com.gaabasports.reasoningtest.domain.QuestionSection
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.random.Random
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Checks that the *maths* behind every number pattern is right: the five terms shown to the user
 * really do follow one of the published rules, the marked answer really is the next term of that
 * rule, and each level only uses the rules the specification assigns to it.
 */
class NumberPatternRuleTest {

    @Test
    fun `every pattern follows one of the published rules and the answer continues it`() {
        Level.entries.forEach { level ->
            repeat(SAMPLES_PER_LEVEL) { seed ->
                val questions = patterns(level, seed)
                questions.forEach { question ->
                    val terms = termsOf(question)
                    assertEquals(SHOWN_TERMS, terms.size, "A pattern must show five terms: $terms")
                    val answer = answerOf(question)
                    val rules = fittingRules(terms, answer)
                    assertTrue(rules.isNotEmpty(), "No known rule fits $terms -> $answer")
                    assertTrue(
                        rules.all { it in expectedRulesFor(level) },
                        "Level $level used $rules (allowed: ${expectedRulesFor(level)}) for $terms -> $answer",
                    )
                    assertTrue(answer !in terms, "The answer repeats a shown term: $terms -> $answer")
                    assertTrue(terms.all { it > 0 }, "Patterns must stay positive: $terms")
                }
            }
        }
    }

    @Test
    fun `each level uses every rule assigned to it`() {
        Level.entries.forEach { level ->
            val seen = mutableSetOf<String>()
            repeat(SAMPLES_PER_LEVEL) { seed ->
                patterns(level, seed).forEach { question ->
                    seen += fittingRules(termsOf(question), answerOf(question))
                }
            }
            assertEquals(expectedRulesFor(level), seen, "Rules used on $level")
        }
    }

    @Test
    fun `easy patterns keep the numbers small`() {
        repeat(SAMPLES_PER_LEVEL) { seed ->
            patterns(Level.EASY, seed).forEach { question ->
                val all = termsOf(question) + answerOf(question)
                assertTrue(all.max() <= EASY_LIMIT, "Easy pattern too large: $all")
            }
        }
    }

    @Test
    fun `hard patterns are larger than easy ones on average`() {
        fun average(level: Level): Double = (0 until SAMPLES_PER_LEVEL).flatMap { seed ->
            patterns(level, seed).flatMap { termsOf(it) + answerOf(it) }
        }.average()

        assertTrue(average(Level.HARD) > average(Level.EASY) * 2, "Hard should be clearly bigger")
    }

    // ---- helpers ---------------------------------------------------------

    private fun patterns(level: Level, seed: Int): List<Question> =
        QuestionGenerator(Random(seed.toLong())).generate(level)
            .filter { it.section == QuestionSection.NUMBER_PATTERN }

    private fun termsOf(question: Question): List<Int> {
        val resource = question.text as Message.Resource
        assertEquals("number_pattern_question", resource.key)
        val join = resource.args.single() as Message.Join
        return join.parts.map { (it as Message.Literal).value.toInt() }
    }

    private fun answerOf(question: Question): Int =
        (question.correctAnswer as Message.Literal).value.toInt()

    private fun expectedRulesFor(level: Level): Set<String> = when (level) {
        Level.EASY -> setOf(CONSTANT_DIFFERENCE, CONSTANT_FACTOR)
        Level.MEDIUM -> setOf(GROWING_DIFFERENCES, SQUARES, FIBONACCI)
        Level.HARD -> setOf(ALTERNATING_STEPS, CONSTANT_FACTOR)
    }

    /** Every published rule that the sequence plus its answer satisfies. */
    private fun fittingRules(terms: List<Int>, answer: Int): Set<String> {
        val rules = linkedSetOf<String>()
        val last = terms.last()
        val diffs = terms.zipWithNext { a, b -> b - a }

        if (diffs.distinct().size == 1 && answer == last + diffs.first()) {
            rules += CONSTANT_DIFFERENCE
        }
        if (diffs.zipWithNext().all { (a, b) -> b == a + 1 } && answer == last + diffs.last() + 1) {
            rules += GROWING_DIFFERENCES
        }
        if (terms.all { it > 0 } && terms.zipWithNext().all { (a, b) -> b % a == 0 }) {
            val factors = terms.zipWithNext { a, b -> b / a }.distinct()
            if (factors.size == 1 && answer == last * factors.single()) {
                rules += CONSTANT_FACTOR
            }
        }
        val roots = terms.map { sqrt(it.toDouble()).roundToInt() }
        val areSquares = terms.mapIndexed { index, term -> term == roots[index] * roots[index] }.all { it }
        val consecutiveRoots = roots.zipWithNext().all { (a, b) -> b == a + 1 }
        if (areSquares && consecutiveRoots && answer == (roots.last() + 1) * (roots.last() + 1)) {
            rules += SQUARES
        }
        val fibonacci = (2 until terms.size).all { index -> terms[index] == terms[index - 1] + terms[index - 2] }
        if (fibonacci && answer == last + terms[terms.size - 2]) {
            rules += FIBONACCI
        }
        val alternating = diffs.size >= 4 &&
            diffs[0] == diffs[2] && diffs[1] == diffs[3] && diffs[0] != diffs[1]
        if (alternating && answer == last + diffs[0]) {
            rules += ALTERNATING_STEPS
        }
        return rules
    }

    private companion object {
        const val SAMPLES_PER_LEVEL = 1_000
        const val SHOWN_TERMS = 5
        const val EASY_LIMIT = 1_000

        const val CONSTANT_DIFFERENCE = "constant difference"
        const val GROWING_DIFFERENCES = "growing differences"
        const val CONSTANT_FACTOR = "constant factor"
        const val SQUARES = "squares"
        const val FIBONACCI = "fibonacci"
        const val ALTERNATING_STEPS = "alternating steps"
    }
}
