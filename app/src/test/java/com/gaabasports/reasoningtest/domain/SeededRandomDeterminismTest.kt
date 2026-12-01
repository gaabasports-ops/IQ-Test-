package com.gaabasports.reasoningtest.domain

import kotlin.random.Random
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * The generator takes an injected [Random], so a fixed seed must reproduce exactly the same test
 * and different seeds must not.
 */
class SeededRandomDeterminismTest {

    @Test
    fun `the same seed produces the same test`() {
        Level.entries.forEach { level ->
            val seeds = listOf(0L, 1L, 42L, -7L, 987_654_321L, Long.MAX_VALUE)
            seeds.forEach { seed ->
                val first = QuestionGenerator(Random(seed)).generate(level)
                val second = QuestionGenerator(Random(seed)).generate(level)
                assertEquals(first, second, "Seed $seed on $level must be reproducible")
            }
        }
    }

    @Test
    fun `the same seed produces the same option order`() {
        val first = QuestionGenerator(Random(11L)).generate(Level.HARD)
        val second = QuestionGenerator(Random(11L)).generate(Level.HARD)
        assertEquals(
            first.map { it.options.map { option -> option.fingerprint() } },
            second.map { it.options.map { option -> option.fingerprint() } },
        )
    }

    @Test
    fun `the companion entry point matches the class`() {
        Level.entries.forEach { level ->
            assertEquals(
                QuestionGenerator(Random(5L)).generate(level),
                QuestionGenerator.generate(level, Random(5L)),
            )
        }
    }

    @Test
    fun `different seeds produce different tests`() {
        Level.entries.forEach { level ->
            val fingerprints = (0 until DIFFERENT_SAMPLES)
                .map { seed -> QuestionGenerator(Random(seed.toLong())).generate(level).fingerprints() }
                .toSet()
            assertEquals(DIFFERENT_SAMPLES, fingerprints.size, "Seeds collided on $level")
        }
    }

    @Test
    fun `a single generator instance produces a fresh test every call`() {
        val generator = QuestionGenerator(Random(3L))
        val tests = (0 until DIFFERENT_SAMPLES).map { generator.generate(Level.MEDIUM).fingerprints() }
        assertEquals(DIFFERENT_SAMPLES, tests.toSet().size)
    }

    @Test
    fun `levels really do differ`() {
        val seeds = (0 until 25).map { it.toLong() }
        val easy = seeds.map { QuestionGenerator(Random(it)).generate(Level.EASY).fingerprints() }
        val hard = seeds.map { QuestionGenerator(Random(it)).generate(Level.HARD).fingerprints() }
        assertTrue(easy.toSet().intersect(hard.toSet()).isEmpty(), "Easy and hard produced the same test")
        assertNotEquals(easy.first(), hard.first())
    }

    private fun List<Question>.fingerprints(): List<String> = map { it.fingerprint() }

    private companion object {
        const val DIFFERENT_SAMPLES = 200
    }
}
