package com.gaabasports.reasoningtest.domain.logic

import com.gaabasports.reasoningtest.domain.CalendarMath
import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.Message
import com.gaabasports.reasoningtest.domain.Names
import com.gaabasports.reasoningtest.domain.Options
import com.gaabasports.reasoningtest.domain.Question
import com.gaabasports.reasoningtest.domain.QuestionSection
import com.gaabasports.reasoningtest.domain.WeekDay
import com.gaabasports.reasoningtest.domain.sliceForLevel
import kotlin.random.Random

/**
 * Logic questions: one ordering puzzle, one day-of-week offset question and two syllogisms.
 *
 * The ordering puzzle grows with the level (3, 4 or 5 people) and the day offsets grow from a
 * few days to roughly ten months, in either direction. The syllogisms come from
 * [SyllogismBank], using its easier half on Easy and its harder half on Hard.
 */
internal class LogicGenerator(private val random: Random) {

    /**
     * Generates [count] logic questions for [level].
     *
     * @throws IllegalArgumentException when [count] is not the four questions logic contributes.
     */
    fun generate(level: Level, count: Int): List<Question> {
        require(count == QUESTIONS_PER_SECTION) {
            "Logic always contributes $QUESTIONS_PER_SECTION questions, got $count"
        }
        val syllogisms = SyllogismBank.items.sliceForLevel(level).shuffled(random).take(2)
        return buildList {
            add(orderingPuzzle(level))
            add(dayOffset(level))
            syllogisms.forEach { add(it.toQuestion()) }
        }
    }

    // ---- ordering puzzle -------------------------------------------------

    /** A rank inside the group plus the resource key naming it ("tallest", "second shortest"). */
    private data class Position(val rank: Int, val key: String)

    private fun orderingPuzzle(level: Level): Question {
        val peopleCount = when (level) {
            Level.EASY -> 3
            Level.MEDIUM -> 4
            Level.HARD -> 5
        }
        val names = Names.pick(peopleCount + 1, random)
        val group = names.take(peopleCount)
        val ranking = group.shuffled(random) // index 0 is the tallest
        val clues = (0 until peopleCount - 1).map { index ->
            Message.Resource(
                key = "logic_ordering_clue",
                args = listOf(Message.Literal(ranking[index]), Message.Literal(ranking[index + 1])),
            )
        }
        val position = positionsFor(peopleCount).random(random)
        val answer = Message.Literal(ranking[position.rank])

        // With only three people a fourth option is needed, so one unused name acts as a decoy.
        val optionPool = group.map { Message.Literal(it) } +
            if (peopleCount == 3) listOf(Message.Literal(names.last())) else emptyList()

        return Question(
            section = QuestionSection.LOGIC,
            text = Message.Join(
                clues + Message.Resource("logic_ordering_ask", listOf(Message.Resource(position.key))),
            ),
            options = Options.fromPool(answer, optionPool, random),
            correctAnswer = answer,
            explanation = Message.Resource(
                key = "logic_ordering_explain",
                args = listOf(answer, Message.Resource(position.key)),
            ),
        )
    }

    private fun positionsFor(peopleCount: Int): List<Position> {
        val last = peopleCount - 1
        return listOf(
            Position(0, "ordering_pos_tallest"),
            Position(last, "ordering_pos_shortest"),
            Position(1, "ordering_pos_second_tallest"),
            Position(last - 1, "ordering_pos_second_shortest"),
        ).distinct()
    }

    // ---- day of week -----------------------------------------------------

    private fun dayOffset(level: Level): Question {
        val offset = when (level) {
            Level.EASY -> random.nextInt(1, 11)
            Level.MEDIUM -> random.nextInt(11, 61)
            Level.HARD -> random.nextInt(61, 301)
        }
        val future = random.nextBoolean()
        val start = WeekDay.entries.random(random)
        val answerDay = CalendarMath.dayOfWeekAfter(start, if (future) offset else -offset)
        val startMessage = Message.Resource(start.key)
        val answer = Message.Resource(answerDay.key)

        return Question(
            section = QuestionSection.LOGIC,
            text = Message.Resource(
                key = if (future) "logic_day_question_future" else "logic_day_question_past",
                args = listOf(startMessage, Message.of(offset)),
            ),
            options = Options.fromPool(answer, WeekDay.entries.map { Message.Resource(it.key) }, random),
            correctAnswer = answer,
            explanation = Message.Resource(
                key = if (future) "logic_day_explain_future" else "logic_day_explain_past",
                args = listOf(startMessage, Message.of(offset), answer),
            ),
        )
    }

    // ---- syllogisms ------------------------------------------------------

    private fun SyllogismItem.toQuestion(): Question = Question(
        section = QuestionSection.LOGIC,
        text = Message.Join(premises + Message.Resource("syl_ask")),
        options = Options.fromPool(correct, options, random),
        correctAnswer = correct,
        explanation = explanation,
    )

    private companion object {
        const val QUESTIONS_PER_SECTION = 4
    }
}
