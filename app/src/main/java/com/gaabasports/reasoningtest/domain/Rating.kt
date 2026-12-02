package com.gaabasports.reasoningtest.domain

/**
 * Rating bands for a 20 question test.
 *
 * | Score  | Rating           |
 * |--------|------------------|
 * | 18 -20 | Excellent        |
 * | 15 -17 | Above average    |
 * | 10 -14 | Average          |
 * |  0 - 9 | Keep practicing  |
 */
enum class Rating(val minScore: Int, val maxScore: Int) {
    KEEP_PRACTICING(0, 9),
    AVERAGE(10, 14),
    ABOVE_AVERAGE(15, 17),
    EXCELLENT(18, 20),
    ;

    init {
        require(minScore <= maxScore) { "Invalid rating band $minScore..$maxScore" }
    }

    /** True when [score] falls inside this band. */
    fun contains(score: Int): Boolean = score in minScore..maxScore

    /** Resource key of the rating name shown on the results screen. */
    val labelKey: String = "rating_${name.lowercase()}"

    /** Resource key of the one-line comment shown next to the rating. */
    val commentKey: String = "rating_${name.lowercase()}_comment"

    companion object {
        /** Highest score a test can award. */
        const val MAX_SCORE: Int = QuestionSection.QUESTIONS_PER_TEST

        /** The rating band that [score] falls into. */
        fun forScore(score: Int): Rating {
            require(score in 0..MAX_SCORE) { "Score $score is outside 0..$MAX_SCORE" }
            return entries.first { it.contains(score) }
        }
    }
}
