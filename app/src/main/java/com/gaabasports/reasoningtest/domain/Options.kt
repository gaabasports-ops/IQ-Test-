package com.gaabasports.reasoningtest.domain

import kotlin.random.Random

/**
 * Helpers that turn one correct answer plus some plausible wrong answers into the four
 * shuffled options every question needs.
 *
 * Both helpers guarantee the returned list contains exactly [OPTIONS_PER_QUESTION] unique
 * messages, one of which is the correct answer, in random order.
 */
internal object Options {

    /** Number of distractors every question carries. */
    private const val DISTRACTORS: Int = OPTIONS_PER_QUESTION - 1

    /**
     * Builds numeric options. [nearMisses] are tried first, in order, and anything that is
     * missing is topped up with the nearest integers around [answer], so the result is always
     * full even when the caller offers few candidates.
     */
    fun numeric(answer: Int, nearMisses: List<Int>, random: Random): List<Message> {
        val distractors = LinkedHashSet<Int>()
        nearMisses.forEach { candidate -> if (candidate != answer) distractors += candidate }
        var step = 1
        while (distractors.size < DISTRACTORS) {
            distractors += answer + step
            distractors += answer - step
            step++
        }
        val messages = distractors.take(DISTRACTORS).mapTo(ArrayList()) { Message.of(it) }
        messages += Message.of(answer)
        messages.shuffle(random)
        return messages
    }

    /**
     * Builds options out of a pool of non-numeric candidates (names, words, weekdays, ...).
     *
     * @throws IllegalArgumentException when the pool does not hold three distinct alternatives.
     */
    fun fromPool(correct: Message, pool: List<Message>, random: Random): List<Message> {
        val correctFingerprint = correct.fingerprint()
        val alternatives = pool
            .asSequence()
            .distinctBy { it.fingerprint() }
            .filter { it.fingerprint() != correctFingerprint }
            .shuffled(random)
            .take(DISTRACTORS)
            .toList()
        require(alternatives.size == DISTRACTORS) {
            "Need $DISTRACTORS alternatives for $correct but only found $alternatives"
        }
        return (alternatives + correct).shuffled(random)
    }
}
