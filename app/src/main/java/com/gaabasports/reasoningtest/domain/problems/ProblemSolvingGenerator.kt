package com.gaabasports.reasoningtest.domain.problems

import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.Message
import com.gaabasports.reasoningtest.domain.Names
import com.gaabasports.reasoningtest.domain.Options
import com.gaabasports.reasoningtest.domain.Question
import com.gaabasports.reasoningtest.domain.QuestionSection
import kotlin.random.Random

/**
 * Problem solving questions.
 *
 * Six shapes are used: price times quantity, equal sharing, speed and distance, running totals,
 * finding the original price before a percentage discount, and work rate (workers versus days).
 * Hard tests swap in an age puzzle, which is the hardest arithmetic in the app.
 *
 * Every parameter range is chosen so the answer is always a whole number.
 */
internal class ProblemSolvingGenerator(private val random: Random) {

    private enum class Kind {
        PRICE_QUANTITY,
        EQUAL_SHARING,
        SPEED_DISTANCE,
        RUNNING_TOTAL,
        PERCENT_DISCOUNT,
        WORK_RATE,
        AGE_PUZZLE,
    }

    private fun kindsFor(level: Level): List<Kind> = when (level) {
        Level.EASY, Level.MEDIUM -> listOf(
            Kind.PRICE_QUANTITY,
            Kind.EQUAL_SHARING,
            Kind.SPEED_DISTANCE,
            Kind.RUNNING_TOTAL,
            Kind.PERCENT_DISCOUNT,
            Kind.WORK_RATE,
        )

        Level.HARD -> listOf(
            Kind.SPEED_DISTANCE,
            Kind.RUNNING_TOTAL,
            Kind.PERCENT_DISCOUNT,
            Kind.WORK_RATE,
            Kind.AGE_PUZZLE,
            listOf(Kind.PRICE_QUANTITY, Kind.EQUAL_SHARING).random(random),
        )
    }

    /**
     * Generates [count] distinct problem solving questions for [level].
     *
     * @throws IllegalStateException when the generator cannot produce enough distinct questions.
     */
    fun generate(level: Level, count: Int): List<Question> {
        val kinds = kindsFor(level)
        require(kinds.size == count) { "Expected $count problem kinds but got ${kinds.size}" }
        val used = HashSet<String>()
        val questions = ArrayList<Question>(count)
        var kindIndex = 0
        var attempts = 0
        while (questions.size < count) {
            check(attempts < count * MAX_ATTEMPTS_PER_QUESTION) {
                "Could not generate $count distinct problem solving questions for $level"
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

    private fun produce(kind: Kind, level: Level): Question = when (kind) {
        Kind.PRICE_QUANTITY -> priceQuantity(level)
        Kind.EQUAL_SHARING -> equalSharing(level)
        Kind.SPEED_DISTANCE -> speedDistance(level)
        Kind.RUNNING_TOTAL -> runningTotal(level)
        Kind.PERCENT_DISCOUNT -> percentDiscount(level)
        Kind.WORK_RATE -> workRate(level)
        Kind.AGE_PUZZLE -> if (random.nextBoolean()) ageGap() else ageRatio()
    }

    private fun numeric(
        textKey: String,
        textArgs: List<Message>,
        answer: Int,
        nearMisses: List<Int>,
        explanationKey: String,
        explanationArgs: List<Message>,
    ): Question = Question(
        section = QuestionSection.PROBLEM_SOLVING,
        text = Message.Resource(textKey, textArgs),
        options = Options.numeric(answer, nearMisses, random),
        correctAnswer = Message.of(answer),
        explanation = Message.Resource(explanationKey, explanationArgs),
    )

    /** Price of one item times the number of items. */
    private fun priceQuantity(level: Level): Question {
        val unitRange = when (level) {
            Level.EASY -> 2..9
            Level.MEDIUM -> 10..25
            Level.HARD -> 15..60
        }
        val quantityRange = when (level) {
            Level.EASY -> 2..9
            Level.MEDIUM -> 5..15
            Level.HARD -> 12..30
        }
        val unit = unitRange.random(random)
        val quantity = quantityRange.random(random)
        val answer = unit * quantity
        return numeric(
            textKey = "ps_price_question",
            textArgs = listOf(
                Message.Resource("ps_word_item"),
                Message.of(unit),
                Message.Resource("ps_word_rupees"),
                Message.of(quantity),
            ),
            answer = answer,
            nearMisses = listOf(answer + unit, answer - unit, unit + quantity, answer + quantity, answer - 1),
            explanationKey = "ps_price_explain",
            explanationArgs = listOf(Message.of(unit), Message.of(quantity), Message.of(answer)),
        )
    }

    /** A total shared equally between some people. */
    private fun equalSharing(level: Level): Question {
        val peopleRange = when (level) {
            Level.EASY -> 2..6
            Level.MEDIUM -> 3..9
            Level.HARD -> 4..12
        }
        val eachRange = when (level) {
            Level.EASY -> 2..9
            Level.MEDIUM -> 5..15
            Level.HARD -> 10..30
        }
        val people = peopleRange.random(random)
        val each = eachRange.random(random)
        val total = people * each
        return numeric(
            textKey = "ps_sharing_question",
            textArgs = listOf(Message.of(total), Message.Resource("ps_word_sweets"), Message.of(people)),
            answer = each,
            nearMisses = listOf(total, each + 1, each - 1, people, each + 2),
            explanationKey = "ps_sharing_explain",
            explanationArgs = listOf(Message.of(total), Message.of(people), Message.of(each)),
        )
    }

    /** Speed, distance and time; the unknown is picked at random. */
    private fun speedDistance(level: Level): Question {
        val speeds = when (level) {
            Level.EASY -> listOf(5, 10, 15, 20, 25, 30)
            Level.MEDIUM -> listOf(12, 18, 24, 36, 45, 60)
            Level.HARD -> listOf(24, 35, 48, 64, 75, 90)
        }
        val maxHours = if (level == Level.HARD) 12 else 6
        val speed = speeds.random(random)
        val hours = (2..maxHours).random(random)
        val distance = speed * hours
        return if (random.nextBoolean()) {
            numeric(
                textKey = "ps_speed_question_distance",
                textArgs = listOf(Message.of(speed), Message.of(hours)),
                answer = distance,
                nearMisses = listOf(distance + speed, distance - speed, speed + hours, distance + hours, distance + 1),
                explanationKey = "ps_speed_explain_distance",
                explanationArgs = listOf(Message.of(speed), Message.of(hours), Message.of(distance)),
            )
        } else {
            numeric(
                textKey = "ps_speed_question_time",
                textArgs = listOf(Message.of(distance), Message.of(speed)),
                answer = hours,
                nearMisses = listOf(hours + 1, hours - 1, distance - speed, speed, hours + 2),
                explanationKey = "ps_speed_explain_time",
                explanationArgs = listOf(Message.of(distance), Message.of(speed), Message.of(hours)),
            )
        }
    }

    /** A starting amount plus and minus a few events. */
    private fun runningTotal(level: Level): Question {
        val startRange = when (level) {
            Level.EASY -> 5..30
            Level.MEDIUM -> 20..80
            Level.HARD -> 40..150
        }
        val name = Message.Literal(Names.pick(1, random).single())
        val start = startRange.random(random)
        val largest = maxOf(1, start / 3)

        return if (level == Level.HARD) {
            val first = (1..largest).random(random)
            val second = (1..largest).random(random)
            val third = (1..largest).random(random)
            val fourth = (1..largest).random(random)
            val answer = start - first + second - third + fourth
            numeric(
                textKey = "ps_total_question_four_events",
                textArgs = listOf(
                    name,
                    Message.of(start),
                    Message.of(first),
                    Message.of(second),
                    Message.of(third),
                    Message.of(fourth),
                ),
                answer = answer,
                nearMisses = listOf(start, answer + second, answer - second, answer + 1, answer - 1, answer + first),
                explanationKey = "ps_total_explain_four_events",
                explanationArgs = listOf(
                    Message.of(start),
                    Message.of(first),
                    Message.of(second),
                    Message.of(third),
                    Message.of(fourth),
                    Message.of(answer),
                ),
            )
        } else {
            val first = (1..largest).random(random)
            val second = (1..largest).random(random)
            val third = (1..largest).random(random)
            val answer = start + first - second + third
            numeric(
                textKey = "ps_total_question_three_events",
                textArgs = listOf(name, Message.of(start), Message.of(first), Message.of(second), Message.of(third)),
                answer = answer,
                nearMisses = listOf(start, answer + second, answer - second, answer + 1, answer - 1, answer + first),
                explanationKey = "ps_total_explain_three_events",
                explanationArgs = listOf(
                    Message.of(start),
                    Message.of(first),
                    Message.of(second),
                    Message.of(third),
                    Message.of(answer),
                ),
            )
        }
    }

    /** The original price, given the sale price and the percentage discount. */
    private fun percentDiscount(level: Level): Question {
        val discounts = when (level) {
            Level.EASY -> listOf(10, 20, 50)
            Level.MEDIUM -> listOf(10, 20, 25, 50)
            Level.HARD -> listOf(15, 20, 25, 30, 40)
        }
        val discount = discounts.random(random)

        // A multiple of 100 keeps the sale price a whole number for every discount in the list.
        val hundreds = when (level) {
            Level.EASY -> 2..10
            Level.MEDIUM -> 3..20
            Level.HARD -> 5..40
        }
        val original = hundreds.random(random) * 100
        val sale = original * (PERCENT - discount) / PERCENT
        return numeric(
            textKey = "ps_discount_question",
            textArgs = listOf(Message.of(sale), Message.Resource("ps_word_rupees"), Message.of(discount)),
            answer = original,
            nearMisses = listOf(sale, sale + discount, original + 100, original - 100, sale * 2, original + 50),
            explanationKey = "ps_discount_explain",
            explanationArgs = listOf(Message.of(sale), Message.of(PERCENT - discount), Message.of(original)),
        )
    }

    /** Workers versus days: the total amount of work stays the same. */
    private fun workRate(level: Level): Question {
        var workers = 0
        var days = 0
        var secondWorkers = 0
        var attempts = 0
        while (secondWorkers == 0) {
            check(attempts < MAX_ATTEMPTS_PER_QUESTION) { "Could not build a whole-number work rate question" }
            attempts++
            workers = (2..5).random(random)
            days = when (level) {
                Level.EASY -> (4..8).random(random)
                Level.MEDIUM -> (6..12).random(random)
                Level.HARD -> (8..16).random(random)
            }
            secondWorkers = (2..10)
                .filter { it != workers && (workers * days) % it == 0 }
                .randomOrNull(random) ?: 0
        }
        val totalWork = workers * days
        val answer = totalWork / secondWorkers
        return numeric(
            textKey = "ps_workrate_question",
            textArgs = listOf(Message.of(workers), Message.of(days), Message.of(secondWorkers)),
            answer = answer,
            nearMisses = listOf(days, secondWorkers, answer + 1, answer - 1, days * 2, answer + 2),
            explanationKey = "ps_workrate_explain",
            explanationArgs = listOf(
                Message.of(workers),
                Message.of(days),
                Message.of(totalWork),
                Message.of(secondWorkers),
                Message.of(answer),
            ),
        )
    }

    /** Age puzzle: the age gap between two people never changes. */
    private fun ageGap(): Question {
        val names = Names.pick(2, random)
        val younger = Message.Literal(names[0])
        val older = Message.Literal(names[1])
        val youngerAge = (6..15).random(random)
        val factor = (2..4).random(random)
        val olderAge = youngerAge * factor
        val gap = olderAge - youngerAge
        val target = (youngerAge + 5..youngerAge + 20).random(random)
        val answer = target + gap
        return numeric(
            textKey = "ps_age_question_gap",
            textArgs = listOf(
                younger,
                Message.of(youngerAge),
                older,
                Message.of(factor),
                Message.of(target),
            ),
            answer = answer,
            nearMisses = listOf(olderAge, answer + gap, answer - gap, answer + 1, answer - 1, target + factor),
            explanationKey = "ps_age_explain_gap",
            explanationArgs = listOf(
                Message.of(olderAge),
                Message.of(youngerAge),
                Message.of(gap),
                Message.of(target),
                Message.of(answer),
            ),
        )
    }

    /** Age puzzle: the sum of two ages and the ratio between them. */
    private fun ageRatio(): Question {
        val names = Names.pick(2, random)
        val older = Message.Literal(names[0])
        val younger = Message.Literal(names[1])
        val youngerAge = (3..12).random(random)
        val factor = (2..4).random(random)
        val total = youngerAge * (factor + 1)
        return numeric(
            textKey = "ps_age_question_ratio",
            textArgs = listOf(older, younger, Message.of(total), Message.of(factor)),
            answer = youngerAge,
            nearMisses = listOf(total, youngerAge * factor, youngerAge + 1, youngerAge - 1, factor, youngerAge + 2),
            explanationKey = "ps_age_explain_ratio",
            explanationArgs = listOf(
                Message.of(total),
                Message.of(factor),
                Message.of(factor + 1),
                Message.of(youngerAge),
            ),
        )
    }

    private companion object {
        const val PERCENT = 100
        const val MAX_ATTEMPTS_PER_QUESTION = 200
    }
}
