package com.gaabasports.reasoningtest.domain.verbal

import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.Message
import com.gaabasports.reasoningtest.domain.QuestionGenerator
import com.gaabasports.reasoningtest.domain.QuestionSection
import com.gaabasports.reasoningtest.domain.sliceForLevel
import com.gaabasports.reasoningtest.testutil.StringResourceTable
import kotlin.random.Random
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class VerbalBankTest {

    private val banks = mapOf(
        "analogies" to VerbalBank.analogies,
        "oddOneOuts" to VerbalBank.oddOneOuts,
        "opposites" to VerbalBank.opposites,
        "synonyms" to VerbalBank.synonyms,
    )

    @Test
    fun `every bank is large enough to split into two halves`() {
        banks.forEach { (name, items) ->
            assertTrue(items.size >= 8, "$name has only ${items.size} items")
            assertTrue(items.sliceForLevel(Level.EASY).isNotEmpty(), "$name has no easy half")
            assertTrue(items.sliceForLevel(Level.HARD).isNotEmpty(), "$name has no hard half")
            assertTrue(
                items.sliceForLevel(Level.EASY).intersect(items.sliceForLevel(Level.HARD).toSet()).isEmpty(),
                "$name halves overlap",
            )
            assertEquals(items, items.sliceForLevel(Level.MEDIUM))
        }
    }

    @Test
    fun `every item offers four distinct options and contains its own answer`() {
        banks.values.flatten().forEach { item ->
            assertEquals(4, item.options.size, "Options of ${item.text}: ${item.options}")
            assertEquals(4, item.options.map { it.fingerprint() }.toSet().size, "Duplicate options")
            assertTrue(item.options.contains(item.correct), "Correct answer missing from options")
        }
    }

    @Test
    fun `no word is reused as the answer of two items in the same bank`() {
        banks.forEach { (name, items) ->
            val answers = items.map { (it.correct as Message.Literal).value }
            assertEquals(answers.size, answers.toSet().size, "$name repeats an answer")
        }
    }

    @Test
    fun `every template used by the banks exists in strings xml`() {
        banks.values.flatten().forEach { item ->
            listOf(item.text, item.explanation).plus(item.options).forEach { message ->
                val keys = mutableSetOf<String>()
                message.collectResourceKeys(keys)
                keys.forEach { key ->
                    assertTrue(StringResourceTable.entries.containsKey(key), "Missing string resource \"$key\"")
                }
            }
        }
    }

    @Test
    fun `easy and hard draw from different halves of every bank`() {
        val easyAnswers = mutableSetOf<String>()
        val hardAnswers = mutableSetOf<String>()
        repeat(500) { seed ->
            easyAnswers += verbalAnswers(Level.EASY, seed)
            hardAnswers += verbalAnswers(Level.HARD, seed)
        }
        assertTrue(easyAnswers.isNotEmpty())
        assertTrue(hardAnswers.isNotEmpty())
        assertTrue(
            easyAnswers.intersect(hardAnswers).isEmpty(),
            "Easy and hard picked the same verbal items: ${easyAnswers.intersect(hardAnswers)}",
        )
    }

    @Test
    fun `a verbal section holds one question of each category`() {
        repeat(300) { seed ->
            val questions = QuestionGenerator(Random(seed.toLong())).generate(Level.MEDIUM)
                .filter { it.section == QuestionSection.VERBAL }
            val keys = questions.map { (it.text as Message.Resource).key }.toSet()
            assertEquals(
                setOf(
                    "verbal_analogy_question",
                    "verbal_odd_question",
                    "verbal_opposite_question",
                    "verbal_synonym_question",
                ),
                keys,
            )
        }
    }

    private fun verbalAnswers(level: Level, seed: Int): List<String> =
        QuestionGenerator(Random(seed.toLong())).generate(level)
            .filter { it.section == QuestionSection.VERBAL }
            .map { question ->
                question.options[question.correctIndex].let { option ->
                    val literals = mutableListOf<String>()
                    option.collectLiterals(literals)
                    literals.joinToString()
                }
            }
}
