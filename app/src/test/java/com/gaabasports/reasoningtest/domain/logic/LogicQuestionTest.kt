package com.gaabasports.reasoningtest.domain.logic

import com.gaabasports.reasoningtest.domain.CalendarMath
import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.Message
import com.gaabasports.reasoningtest.domain.Question
import com.gaabasports.reasoningtest.domain.QuestionGenerator
import com.gaabasports.reasoningtest.domain.QuestionSection
import com.gaabasports.reasoningtest.domain.WeekDay
import org.junit.Test
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Solves every generated logic question from its own clues.
 *
 * The ordering puzzle is solved by chaining the "X is taller than Y" clues, and the day-of-week
 * question by redoing the modular arithmetic, so both checks are independent of the generators.
 */
class LogicQuestionTest {

    @Test
    fun `the ordering puzzle answer really holds that position`() {
        Level.entries.forEach { level ->
            repeat(SAMPLES_PER_LEVEL) { seed ->
                val question = logicQuestions(level, seed).first { it.text is Message.Join }
                val (ranking, positionKey) = orderingOf(question)
                val rank = rank(positionKey, ranking.size)
                val expected = ranking[rank]
                val actual = (question.correctAnswer as Message.Literal).value
                assertEquals(expected, actual, "Wrong answer for $ranking / $positionKey")
                assertTrue(actual in ranking, "Answer is not one of the people in the puzzle")
            }
        }
    }

    @Test
    fun `the ordering puzzle uses three, four or five people depending on the level`() {
        val expected = mapOf(Level.EASY to 3, Level.MEDIUM to 4, Level.HARD to 5)
        Level.entries.forEach { level ->
            repeat(100) { seed ->
                val question = logicQuestions(level, seed).first { it.text is Message.Join }
                val (ranking, _) = orderingOf(question)
                assertEquals(expected.getValue(level), ranking.size, "People count on $level")
            }
        }
    }

    @Test
    fun `day offsets stay inside the range of their level`() {
        val ranges = mapOf(Level.EASY to 1..10, Level.MEDIUM to 11..60, Level.HARD to 61..300)
        Level.entries.forEach { level ->
            repeat(SAMPLES_PER_LEVEL) { seed ->
                val question = logicQuestions(level, seed).first { it.text is Message.Resource }
                val (start, offset, future) = dayOf(question)
                assertTrue(offset in ranges.getValue(level), "Offset $offset outside ${ranges[level]}")
                assertTrue(future || offset > 0, "Past questions need a positive offset")
                assertEquals(
                    CalendarMath.dayOfWeekAfter(start, if (future) offset else -offset).key,
                    (question.correctAnswer as Message.Resource).key,
                )
            }
        }
    }

    @Test
    fun `day questions ask about both the past and the future`() {
        val directions = mutableSetOf<Boolean>()
        repeat(SAMPLES_PER_LEVEL) { seed ->
            directions += dayOf(logicQuestions(Level.HARD, seed).first { it.text is Message.Resource }).third
        }
        assertEquals(setOf(true, false), directions)
    }

    @Test
    fun `every logic test holds one ordering puzzle, one day question and two syllogisms`() {
        Level.entries.forEach { level ->
            repeat(200) { seed ->
                val questions = logicQuestions(level, seed)
                assertEquals(1, questions.count { it.text is Message.Join && isOrdering(it) })
                assertEquals(1, questions.count { it.text is Message.Resource && isDayQuestion(it) })
                assertEquals(2, questions.count { isSyllogism(it) })
            }
        }
    }

    @Test
    fun `the two syllogisms of one test are different`() {
        Level.entries.forEach { level ->
            repeat(500) { seed ->
                val syllogisms = logicQuestions(level, seed).filter { isSyllogism(it) }
                assertEquals(syllogisms.size, syllogisms.map { it.text.fingerprint() }.toSet().size)
            }
        }
    }

    // ---- helpers ---------------------------------------------------------

    private fun logicQuestions(level: Level, seed: Int): List<Question> =
        QuestionGenerator(Random(seed.toLong())).generate(level)
            .filter { it.section == QuestionSection.LOGIC }

    private fun isOrdering(question: Question): Boolean =
        question.explanation.let { it as? Message.Resource }?.key == "logic_ordering_explain"

    private fun isDayQuestion(question: Question): Boolean =
        question.explanation.let { it as? Message.Resource }?.key?.startsWith("logic_day_explain") == true

    private fun isSyllogism(question: Question): Boolean =
        question.explanation.let { it as? Message.Resource }?.key?.startsWith("syl_explain") == true

    /** Returns the ranking (tallest first) and the resource key of the position asked about. */
    private fun orderingOf(question: Question): Pair<List<String>, String> {
        val text = question.text as Message.Join
        val clues = text.parts.dropLast(1).map { it as Message.Resource }
        clues.forEach { assertEquals("logic_ordering_clue", it.key) }
        val ask = text.parts.last() as Message.Resource
        assertEquals("logic_ordering_ask", ask.key)
        val positionKey = (ask.args.single() as Message.Resource).key

        val pairs = clues.map { clue ->
            (clue.args[0] as Message.Literal).value to (clue.args[1] as Message.Literal).value
        }
        pairs.zipWithNext().forEach { (first, second) ->
            assertEquals(first.second, second.first, "The clues must form one chain")
        }
        val ranking = buildList {
            add(pairs.first().first)
            pairs.forEach { add(it.second) }
        }
        return ranking to positionKey
    }

    private fun rank(positionKey: String, peopleCount: Int): Int = when (positionKey) {
        "ordering_pos_tallest" -> 0
        "ordering_pos_shortest" -> peopleCount - 1
        "ordering_pos_second_tallest" -> 1
        "ordering_pos_second_shortest" -> peopleCount - 2
        else -> error("Unknown position $positionKey")
    }

    /** Returns the start day, the offset in days and whether the question looks forward. */
    private fun dayOf(question: Question): Triple<WeekDay, Int, Boolean> {
        val text = question.text as Message.Resource
        val future = when (text.key) {
            "logic_day_question_future" -> true
            "logic_day_question_past" -> false
            else -> error("Unknown day question template ${text.key}")
        }
        val startKey = (text.args[0] as Message.Resource).key
        val offset = (text.args[1] as Message.Literal).value.toInt()
        return Triple(WeekDay.entries.first { it.key == startKey }, offset, future)
    }

    private companion object {
        const val SAMPLES_PER_LEVEL = 1_000
    }
}
