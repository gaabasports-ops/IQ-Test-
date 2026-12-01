package com.gaabasports.reasoningtest.domain.numbers

import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.Message
import com.gaabasports.reasoningtest.domain.Options
import com.gaabasports.reasoningtest.domain.Question
import com.gaabasports.reasoningtest.domain.QuestionSection
import kotlin.random.Random

/**
 * Number pattern questions: five terms of a sequence, and the sixth term is the answer.
 *
 * The rule behind the sequence depends on the level:
 *
 *  - Easy: add a constant, subtract a constant, multiply by 2 or 3.
 *  - Medium: growing differences (+1, +2, +3 ...), perfect squares, Fibonacci-style sums.
 *  - Hard: alternating additions (+a, +b, +a ...), multiply by up to 4.
 *
 * Wrong options are near misses taken from the same rule (forgetting the last step, applying
 * the step twice, off-by-one), never random noise.
 */
internal class NumberPatternGenerator(private val random: Random) {

    /** The rules a sequence can follow, with the explanation template for each. */
    private enum class Kind(val explanationKey: String) {
        ADD_CONSTANT("number_pattern_explain_add_constant"),
        SUBTRACT_CONSTANT("number_pattern_explain_subtract_constant"),
        MULTIPLY("number_pattern_explain_multiply"),
        GROWING_DIFFERENCES("number_pattern_explain_growing_differences"),
        SQUARES("number_pattern_explain_squares"),
        FIBONACCI("number_pattern_explain_fibonacci"),
        ALTERNATING_ADD("number_pattern_explain_alternating_add"),
    }

    /** Rules available per level, in the order they are used for the six questions. */
    private fun kindsFor(level: Level): List<Kind> = when (level) {
        Level.EASY -> listOf(Kind.ADD_CONSTANT, Kind.SUBTRACT_CONSTANT, Kind.MULTIPLY)
        Level.MEDIUM -> listOf(Kind.GROWING_DIFFERENCES, Kind.SQUARES, Kind.FIBONACCI)
        Level.HARD -> listOf(Kind.ALTERNATING_ADD, Kind.MULTIPLY)
    }

    /**
     * Generates [count] distinct number pattern questions for [level].
     *
     * @throws IllegalStateException when the generator cannot produce enough distinct questions,
     * which would indicate a bug in the parameter ranges rather than bad luck.
     */
    fun generate(level: Level, count: Int): List<Question> {
        val kinds = kindsFor(level)
        val used = HashSet<String>()
        val questions = ArrayList<Question>(count)
        var kindIndex = 0
        var attempts = 0
        while (questions.size < count) {
            check(attempts < count * MAX_ATTEMPTS_PER_QUESTION) {
                "Could not generate $count distinct number patterns for $level"
            }
            attempts++
            val question = produce(kinds[kindIndex % kinds.size], level)
            if (used.add(question.fingerprint())) {
                questions += question
                kindIndex++
            }
        }
        return questions
    }

    private fun produce(kind: Kind, level: Level): Question {
        val sequence = when (kind) {
            Kind.ADD_CONSTANT -> addConstant(level)
            Kind.SUBTRACT_CONSTANT -> subtractConstant(level)
            Kind.MULTIPLY -> multiply(level)
            Kind.GROWING_DIFFERENCES -> growingDifferences()
            Kind.SQUARES -> squares()
            Kind.FIBONACCI -> fibonacci()
            Kind.ALTERNATING_ADD -> alternatingAdd()
        }
        return sequence.toQuestion(kind, random)
    }

    /** A finished sequence: the five shown terms, the answer and the near misses. */
    private data class Sequence(
        val terms: List<Int>,
        val answer: Int,
        val nearMisses: List<Int>,
        val explanationArgs: List<Message>,
    ) {
        init {
            require(terms.size == SHOWN_TERMS) { "Expected $SHOWN_TERMS terms but got ${terms.size}" }
        }

        fun toQuestion(kind: Kind, random: Random): Question = Question(
            section = QuestionSection.NUMBER_PATTERN,
            text = Message.Resource(
                key = "number_pattern_question",
                args = listOf(Message.Join(terms.map { Message.of(it) }, separator = ", ")),
            ),
            options = Options.numeric(answer, nearMisses, random),
            correctAnswer = Message.of(answer),
            explanation = Message.Resource(kind.explanationKey, explanationArgs),
        )
    }

    private fun addConstant(level: Level): Sequence {
        val step = random.nextInt(2, 10)
        val start = random.nextInt(1, 20)
        val terms = List(SHOWN_TERMS) { index -> start + index * step }
        val last = terms.last()
        val answer = last + step
        return Sequence(
            terms = terms,
            answer = answer,
            nearMisses = listOf(last, answer + step, answer - step, answer + 1, answer - 1),
            explanationArgs = listOf(Message.of(step), Message.of(last), Message.of(answer)),
        )
    }

    private fun subtractConstant(@Suppress("UNUSED_PARAMETER") level: Level): Sequence {
        val step = random.nextInt(2, 10)

        // The start must be large enough that the sixth term stays positive.
        val start = random.nextInt(STEP_MULTIPLIER * step + 1, STEP_MULTIPLIER * step + 40)
        val terms = List(SHOWN_TERMS) { index -> start - index * step }
        val last = terms.last()
        val answer = last - step
        return Sequence(
            terms = terms,
            answer = answer,
            nearMisses = listOf(last, answer + step, answer - step, answer + 1, answer - 1),
            explanationArgs = listOf(Message.of(step), Message.of(last), Message.of(answer)),
        )
    }

    private fun multiply(level: Level): Sequence {
        val maxFactor = if (level == Level.HARD) 4 else 3
        val factor = random.nextInt(2, maxFactor + 1)
        val maxStart = when (factor) {
            2 -> 8
            3 -> 4
            else -> 3
        }
        val start = random.nextInt(1, maxStart + 1)
        val terms = List(SHOWN_TERMS) { index ->
            var value = start
            repeat(index) { value *= factor }
            value
        }
        val last = terms.last()
        val answer = last * factor
        return Sequence(
            terms = terms,
            answer = answer,
            nearMisses = listOf(last, answer + factor, answer - factor, answer + 1, last + factor),
            explanationArgs = listOf(Message.of(factor), Message.of(last), Message.of(answer)),
        )
    }

    private fun growingDifferences(): Sequence {
        val start = random.nextInt(1, 10)
        val firstGap = random.nextInt(1, 5)
        val terms = ArrayList<Int>(SHOWN_TERMS)
        terms += start
        repeat(SHOWN_TERMS - 1) { index -> terms += terms.last() + firstGap + index }
        val last = terms.last()
        val nextGap = firstGap + SHOWN_TERMS - 1
        val answer = last + nextGap
        return Sequence(
            terms = terms,
            answer = answer,
            nearMisses = listOf(last, last + firstGap, answer + 1, answer - 1, answer + 2),
            explanationArgs = listOf(Message.of(nextGap), Message.of(last), Message.of(answer)),
        )
    }

    private fun squares(): Sequence {
        val base = random.nextInt(1, 10)
        val terms = List(SHOWN_TERMS) { index -> (base + index) * (base + index) }
        val answer = (base + SHOWN_TERMS) * (base + SHOWN_TERMS)
        return Sequence(
            terms = terms,
            answer = answer,
            nearMisses = listOf(terms.last(), answer - 1, answer + 1, answer - 2, answer + 2),
            explanationArgs = listOf(Message.of(answer)),
        )
    }

    private fun fibonacci(): Sequence {
        val first = random.nextInt(1, 5)
        val second = random.nextInt(1, 6)
        val terms = ArrayList<Int>(SHOWN_TERMS)
        terms += first
        terms += second
        while (terms.size < SHOWN_TERMS) {
            terms += terms[terms.size - 1] + terms[terms.size - 2]
        }
        val answer = terms[terms.size - 1] + terms[terms.size - 2]
        val last = terms.last()
        return Sequence(
            terms = terms,
            answer = answer,
            nearMisses = listOf(last, answer - 1, answer + 1, answer + 2, last + first),
            explanationArgs = listOf(
                Message.of(terms[terms.size - 2]),
                Message.of(last),
                Message.of(answer),
            ),
        )
    }

    private fun alternatingAdd(): Sequence {
        val firstStep = random.nextInt(1, 10)
        var secondStep = random.nextInt(1, 10)
        while (secondStep == firstStep) {
            secondStep = random.nextInt(1, 10)
        }
        val start = random.nextInt(1, 16)
        val terms = ArrayList<Int>(SHOWN_TERMS)
        terms += start
        repeat(SHOWN_TERMS - 1) { index ->
            terms += terms.last() + if (index % 2 == 0) firstStep else secondStep
        }
        val last = terms.last()
        val answer = last + firstStep
        return Sequence(
            terms = terms,
            answer = answer,
            nearMisses = listOf(last, last + secondStep, answer + 1, answer - 1, answer + secondStep),
            explanationArgs = listOf(
                Message.of(firstStep),
                Message.of(secondStep),
                Message.of(last),
                Message.of(answer),
            ),
        )
    }

    private companion object {
        /** Terms shown to the user; the next one is the answer. */
        const val SHOWN_TERMS = 5

        /** How many times the step must fit in the start so a descending sequence stays positive. */
        const val STEP_MULTIPLIER = 5

        const val MAX_ATTEMPTS_PER_QUESTION = 200
    }
}
