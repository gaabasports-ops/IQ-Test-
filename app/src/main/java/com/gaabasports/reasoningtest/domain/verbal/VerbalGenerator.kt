package com.gaabasports.reasoningtest.domain.verbal

import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.Options
import com.gaabasports.reasoningtest.domain.Question
import com.gaabasports.reasoningtest.domain.QuestionSection
import com.gaabasports.reasoningtest.domain.sliceForLevel
import kotlin.random.Random

/**
 * Verbal reasoning questions: one analogy, one odd-one-out, one opposite and one synonym.
 *
 * Every category contributes exactly one question, drawn from the curated
 * [VerbalBank]. Easy tests pick from the easier half of each bank and hard tests from the
 * harder half, so the same four shapes get progressively more difficult vocabulary.
 */
internal class VerbalGenerator(private val random: Random) {

    /** The four verbal categories, in the order they appear in a test. */
    private val categories: List<List<VerbalItem>> = listOf(
        VerbalBank.analogies,
        VerbalBank.oddOneOuts,
        VerbalBank.opposites,
        VerbalBank.synonyms,
    )

    /**
     * Generates [count] verbal questions for [level].
     *
     * @throws IllegalArgumentException when [count] does not match the number of categories.
     */
    fun generate(level: Level, count: Int): List<Question> {
        require(count == categories.size) {
            "Verbal questions always come as one per category (${categories.size}), got $count"
        }
        return categories.map { items ->
            val item = items.sliceForLevel(level).random(random)
            item.toQuestion()
        }
    }

    private fun VerbalItem.toQuestion(): Question = Question(
        section = QuestionSection.VERBAL,
        text = text,
        options = Options.fromPool(correct, options, random),
        correctAnswer = correct,
        explanation = explanation,
    )
}
