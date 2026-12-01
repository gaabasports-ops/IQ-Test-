package com.gaabasports.reasoningtest.domain

import com.gaabasports.reasoningtest.domain.logic.LogicGenerator
import com.gaabasports.reasoningtest.domain.numbers.NumberPatternGenerator
import com.gaabasports.reasoningtest.domain.problems.ProblemSolvingGenerator
import com.gaabasports.reasoningtest.domain.verbal.VerbalGenerator
import kotlin.random.Random

/**
 * Generates a complete, brand-new reasoning test.
 *
 * A test is always 20 questions split into 6 number patterns, 4 verbal, 4 logic and
 * 6 problem solving questions. Nothing is fixed: every call produces new parameters drawn from
 * the injected [Random], so the same seed always reproduces the same test while different seeds
 * never repeat a question list.
 *
 * The generator is pure Kotlin with no Android dependencies, which keeps it unit-testable and
 * free of any state that could leak between tests.
 *
 * @param random source of randomness; inject a seeded [Random] to get a reproducible test.
 */
class QuestionGenerator(private val random: Random = Random.Default) {

    private val numberPatterns = NumberPatternGenerator(random)
    private val verbal = VerbalGenerator(random)
    private val logic = LogicGenerator(random)
    private val problemSolving = ProblemSolvingGenerator(random)

    /**
     * Builds a new test for [level].
     *
     * @throws IllegalStateException if the produced test would break one of the guarantees
     * (wrong size, wrong section split or a repeated question).
     */
    fun generate(level: Level): List<Question> {
        val questions = buildList {
            addAll(numberPatterns.generate(level, QuestionSection.NUMBER_PATTERN.questionsPerTest))
            addAll(verbal.generate(level, QuestionSection.VERBAL.questionsPerTest))
            addAll(logic.generate(level, QuestionSection.LOGIC.questionsPerTest))
            addAll(problemSolving.generate(level, QuestionSection.PROBLEM_SOLVING.questionsPerTest))
        }
        return validated(questions)
    }

    /**
     * Final safety net. Everything upstream already guarantees these properties; this check turns
     * a silent bug in a generator into a crash in development and a failing test in CI.
     */
    private fun validated(questions: List<Question>): List<Question> {
        check(questions.size == QuestionSection.QUESTIONS_PER_TEST) {
            "A test must have ${QuestionSection.QUESTIONS_PER_TEST} questions but got ${questions.size}"
        }
        QuestionSection.entries.forEach { section ->
            val actual = questions.count { it.section == section }
            check(actual == section.questionsPerTest) {
                "Expected ${section.questionsPerTest} ${section.name} questions but got $actual"
            }
        }
        val fingerprints = questions.mapTo(HashSet()) { it.fingerprint() }
        check(fingerprints.size == questions.size) { "A test must not contain the same question twice" }
        return questions
    }

    companion object {
        /**
         * Convenience entry point matching the "(level, Random) -> 20 questions" contract.
         *
         * ```
         * val test = QuestionGenerator.generate(Level.MEDIUM, Random(42))
         * ```
         */
        fun generate(level: Level, random: Random): List<Question> = QuestionGenerator(random).generate(level)
    }
}
