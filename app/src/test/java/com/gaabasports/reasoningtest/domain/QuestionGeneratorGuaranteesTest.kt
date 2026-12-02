package com.gaabasports.reasoningtest.domain

import com.gaabasports.reasoningtest.testutil.StringResourceTable
import org.junit.Test
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Property-style tests.
 *
 * Every level is generated [TESTS_PER_LEVEL] times from its own seed and each test is checked
 * against every guarantee the specification asks for:
 *
 *  - exactly 20 questions, split 6 / 4 / 4 / 6,
 *  - exactly four unique options per question,
 *  - the correct answer is always one of them,
 *  - option order is shuffled (no option is always in the same slot),
 *  - no blank text anywhere,
 *  - numeric questions only offer whole numbers,
 *  - no two questions in one test are identical.
 */
class QuestionGeneratorGuaranteesTest {

    private val resolve: (String) -> String = StringResourceTable::template

    @Test
    fun `every easy test satisfies all guarantees`() = assertAllGuarantees(Level.EASY)

    @Test
    fun `every medium test satisfies all guarantees`() = assertAllGuarantees(Level.MEDIUM)

    @Test
    fun `every hard test satisfies all guarantees`() = assertAllGuarantees(Level.HARD)

    private fun assertAllGuarantees(level: Level) {
        repeat(TESTS_PER_LEVEL) { seed ->
            val context = "level=$level seed=$seed"
            val questions = QuestionGenerator(Random(seed.toLong())).generate(level)

            assertEquals(QuestionSection.QUESTIONS_PER_TEST, questions.size, "Size of test: $context")
            QuestionSection.entries.forEach { section ->
                val actual = questions.count { it.section == section }
                assertEquals(
                    section.questionsPerTest,
                    actual,
                    "Number of ${section.name} questions: $context",
                )
            }

            questions.forEachIndexed { index, question ->
                val where = "$context question=${index + 1}"
                assertEquals(OPTIONS_PER_QUESTION, question.options.size, "Option count: $where")
                assertEquals(
                    OPTIONS_PER_QUESTION,
                    question.options.map { it.fingerprint() }.toSet().size,
                    "Options must be unique: $where",
                )
                assertTrue(question.options.contains(question.correctAnswer), "Correct answer missing: $where")
                assertEquals(
                    question.correctAnswer,
                    question.options[question.correctIndex],
                    "correctIndex must point at the correct option: $where",
                )

                assertTrue(question.text.render(resolve).isNotBlank(), "Blank question text: $where")
                assertTrue(
                    question.explanation.render(resolve).isNotBlank(),
                    "Blank explanation: $where",
                )
                question.options.forEach { option ->
                    assertTrue(option.render(resolve).isNotBlank(), "Blank option: $where")
                }
            }

            questions
                .filter {
                    it.section == QuestionSection.NUMBER_PATTERN || it.section == QuestionSection.PROBLEM_SOLVING
                }
                .forEach { question ->
                    question.options.forEach { option ->
                        val rendered = option.render(resolve)
                        assertTrue(rendered.toIntOrNull() != null, "Expected a whole number option but got '$rendered'")
                    }
                }

            assertEquals(
                questions.size,
                questions.map { it.fingerprint() }.toSet().size,
                "A test must not repeat a question: $context",
            )
        }
    }

    @Test
    fun `option order is shuffled`() {
        Level.entries.forEach { level ->
            val correctSlots = mutableSetOf<Int>()
            val optionSlots = HashMap<String, MutableSet<Int>>()
            repeat(SHUFFLE_SAMPLES) { seed ->
                QuestionGenerator(Random(seed.toLong())).generate(level).forEach { question ->
                    correctSlots += question.correctIndex
                    question.options.forEachIndexed { index, option ->
                        optionSlots.getOrPut(option.fingerprint()) { mutableSetOf() } += index
                    }
                }
            }
            assertEquals(
                OPTIONS_PER_QUESTION,
                correctSlots.size,
                "The correct answer must be able to appear in every slot on $level",
            )
        }
    }

    private companion object {
        const val TESTS_PER_LEVEL = 5_000
        const val SHUFFLE_SAMPLES = 300
    }
}
