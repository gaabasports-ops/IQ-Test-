package com.gaabasports.reasoningtest.data

import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.QuestionGenerator
import org.junit.Test
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The codec is what makes the app survive process death: the session goes into SavedStateHandle
 * as one small string and comes back as the same questions, in the same order, with the same
 * option order, so the answers the user already gave still line up.
 */
class TestSessionCodecTest {

    private val start = 1_700_000_000_000L

    private fun generatorForSeed(seed: Long): QuestionGenerator = QuestionGenerator(Random(seed))

    @Test
    fun `a fresh session survives a round trip`() {
        val session = TestSession.start(Level.MEDIUM, 7L, start)
        assertEquals(session, TestSessionCodec.decode(TestSessionCodec.encode(session), ::generatorForSeed))
    }

    @Test
    fun `a partly answered session survives a round trip`() {
        val session = TestSession.start(Level.HARD, -123L, start)
            .answer(1)
            .next(start + 1_000)
            .answer(0)
            .answer(3)
            .back()
            .answer(2)
        assertEquals(session, TestSessionCodec.decode(TestSessionCodec.encode(session), ::generatorForSeed))
    }

    @Test
    fun `a finished session survives a round trip`() {
        var session = TestSession.start(Level.EASY, 5L, start)
        session.questions.forEachIndexed { index, question ->
            session = session.answer(question.correctIndex).next(start + index)
        }
        assertEquals(session, TestSessionCodec.decode(TestSessionCodec.encode(session), ::generatorForSeed))
    }

    @Test
    fun `the restored session shows the same questions in the same option order`() {
        val session = TestSession.start(Level.HARD, 2026L, start)
        val restored = assertNotNull(
            TestSessionCodec.decode(TestSessionCodec.encode(session), ::generatorForSeed),
        )
        assertEquals(session.questions.map { it.fingerprint() }, restored.questions.map { it.fingerprint() })
        assertEquals(
            session.questions.map { question -> question.options.map { it.fingerprint() } },
            restored.questions.map { question -> question.options.map { it.fingerprint() } },
        )
    }

    @Test
    fun `answers keep their position including the trailing skipped ones`() {
        var session = TestSession.start(Level.EASY, 11L, start)
        session = session.answer(0).next(start)
        session = session.answer(2).next(start + 1)
        session = session.finish(start + 2)

        val restored = assertNotNull(
            TestSessionCodec.decode(TestSessionCodec.encode(session), ::generatorForSeed),
        )
        assertEquals(listOf(0, 2) + List(18) { null }, restored.answers)
        assertEquals(session, restored)
    }

    @Test
    fun `every level and a range of seeds round trip`() {
        Level.entries.forEach { level ->
            listOf(Long.MIN_VALUE, -1L, 0L, 1L, Long.MAX_VALUE, 987_654_321L).forEach { seed ->
                val session = TestSession.start(level, seed, start).answer(0)
                assertEquals(
                    session,
                    TestSessionCodec.decode(TestSessionCodec.encode(session), ::generatorForSeed),
                    "Round trip failed for $level / $seed",
                )
            }
        }
    }

    @Test
    fun `the payload stays small`() {
        val session = TestSession.start(Level.MEDIUM, 4_242L, start)
        val encoded = TestSessionCodec.encode(session)
        assertTrue(encoded.length < 200, "Payload is ${encoded.length} characters: $encoded")
        assertEquals(7, encoded.split("|").size)
    }

    @Test
    fun `missing or blank input decodes to null`() {
        assertNull(TestSessionCodec.decode(null, ::generatorForSeed))
        assertNull(TestSessionCodec.decode("", ::generatorForSeed))
        assertNull(TestSessionCodec.decode("   ", ::generatorForSeed))
    }

    @Test
    fun `corrupt input decodes to null instead of crashing`() {
        val valid = TestSessionCodec.encode(TestSession.start(Level.EASY, 1L, start))
        val fields = valid.split("|").toMutableList()

        assertNull(TestSessionCodec.decode("nonsense", ::generatorForSeed))
        assertNull(TestSessionCodec.decode(valid.replace("EASY", "IMPOSSIBLE"), ::generatorForSeed))
        assertNull(TestSessionCodec.decode(valid.replace("v1", "v99"), ::generatorForSeed))
        assertNull(TestSessionCodec.decode(valid.dropLast(5), ::generatorForSeed))

        fields[2] = "not-a-number"
        assertNull(TestSessionCodec.decode(fields.joinToString("|"), ::generatorForSeed))

        fields[2] = "1"
        fields[3] = "999"
        assertNull(TestSessionCodec.decode(fields.joinToString("|"), ::generatorForSeed))

        fields[3] = "0"
        fields[6] = "0,1,2,9,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0"
        assertNull(TestSessionCodec.decode(fields.joinToString("|"), ::generatorForSeed))
    }

    @Test
    fun `a session from an older generator version is discarded`() {
        val session = TestSession.start(Level.EASY, 3L, start)
        val encoded = TestSessionCodec.encode(session).replaceFirst("v${TestSession.GENERATOR_VERSION}", "v0")
        assertNull(TestSessionCodec.decode(encoded, ::generatorForSeed))
    }

    @Test
    fun `encoding is stable for the same session`() {
        val session = TestSession.start(Level.EASY, 3L, start)
        assertEquals(TestSessionCodec.encode(session), TestSessionCodec.encode(session))
        assertNotEquals(
            TestSessionCodec.encode(session),
            TestSessionCodec.encode(session.answer(0)),
        )
    }
}
