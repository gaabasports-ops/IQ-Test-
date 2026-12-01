package com.gaabasports.reasoningtest.domain

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class RatingTest {

    @Test
    fun `the four bands match the specification`() {
        assertEquals(0, Rating.KEEP_PRACTICING.minScore)
        assertEquals(9, Rating.KEEP_PRACTICING.maxScore)
        assertEquals(10, Rating.AVERAGE.minScore)
        assertEquals(14, Rating.AVERAGE.maxScore)
        assertEquals(15, Rating.ABOVE_AVERAGE.minScore)
        assertEquals(17, Rating.ABOVE_AVERAGE.maxScore)
        assertEquals(18, Rating.EXCELLENT.minScore)
        assertEquals(20, Rating.EXCELLENT.maxScore)
    }

    @Test
    fun `every score from 0 to 20 maps to exactly one band`() {
        (0..Rating.MAX_SCORE).forEach { score ->
            val bands = Rating.entries.filter { it.contains(score) }
            assertEquals(1, bands.size, "Score $score matched $bands")
        }
    }

    @Test
    fun `band boundaries are inclusive`() {
        assertEquals(Rating.KEEP_PRACTICING, Rating.forScore(9))
        assertEquals(Rating.AVERAGE, Rating.forScore(10))
        assertEquals(Rating.AVERAGE, Rating.forScore(14))
        assertEquals(Rating.ABOVE_AVERAGE, Rating.forScore(15))
        assertEquals(Rating.ABOVE_AVERAGE, Rating.forScore(17))
        assertEquals(Rating.EXCELLENT, Rating.forScore(18))
        assertEquals(Rating.EXCELLENT, Rating.forScore(20))
    }

    @Test
    fun `scores outside the range are rejected`() {
        assertFailsWith<IllegalArgumentException> { Rating.forScore(-1) }
        assertFailsWith<IllegalArgumentException> { Rating.forScore(21) }
    }

    @Test
    fun `bands are ordered from lowest to highest`() {
        val sorted = Rating.entries.sortedBy { it.minScore }
        assertEquals(Rating.entries.toList(), sorted)
        Rating.entries.zipWithNext().forEach { (lower, higher) ->
            assertTrue(lower.maxScore + 1 == higher.minScore, "Gap between $lower and $higher")
        }
    }

    @Test
    fun `every band exposes a label and a comment key`() {
        Rating.entries.forEach { rating ->
            assertTrue(rating.labelKey.startsWith("rating_"))
            assertTrue(rating.commentKey.startsWith("rating_"))
            assertTrue(rating.commentKey.endsWith("_comment"))
        }
    }

    @Test
    fun `scoring rates a finished test`() {
        assertEquals(Rating.EXCELLENT, Scoring.rate(20))
        assertEquals(Rating.ABOVE_AVERAGE, Scoring.rate(16))
        assertEquals(Rating.AVERAGE, Scoring.rate(12))
        assertEquals(Rating.KEEP_PRACTICING, Scoring.rate(3))
    }
}
