package com.gaabasports.reasoningtest.data

import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.QuestionGenerator
import kotlin.random.Random

/**
 * Turns a [TestSession] into a compact string that [androidx.lifecycle.SavedStateHandle] accepts,
 * and back again.
 *
 * Only the seed, the answers, the position and the two timestamps are written: the questions are
 * regenerated from the seed on the way back in, which is what keeps the payload small enough to
 * survive process death and makes the whole thing independent of any serialisation library.
 *
 * The wire format is deliberately boring and versioned:
 * `v1|EASY|-12345|3|1700000000000|-|0,2,-,1,...`
 */
object TestSessionCodec {

    private const val SEPARATOR = "|"
    private const val ANSWER_SEPARATOR = ","
    private const val NONE = "-"
    private const val FIELD_COUNT = 7

    /** Serialises [session]. */
    fun encode(session: TestSession): String = listOf(
        version(),
        session.level.name,
        session.seed.toString(),
        session.currentIndex.toString(),
        session.startedAtMillis.toString(),
        session.finishedAtMillis?.toString() ?: NONE,
        session.answers.joinToString(ANSWER_SEPARATOR) { it?.toString() ?: NONE },
    ).joinToString(SEPARATOR)

    /**
     * Rebuilds a session from [raw].
     *
     * @param generatorForSeed builds the generator for the stored seed; injectable so tests do not
     * depend on the production randomness source.
     * @return the session, or null when [raw] is missing, corrupt or was written by a different
     * generator version. Callers treat null as "start a fresh test".
     */
    fun decode(
        raw: String?,
        generatorForSeed: (Long) -> QuestionGenerator = { QuestionGenerator(Random(it)) },
    ): TestSession? {
        if (raw.isNullOrBlank()) return null
        val fields = raw.split(SEPARATOR)
        if (fields.size != FIELD_COUNT) return null
        if (fields[VERSION_INDEX] != version()) return null

        val level = Level.entries.firstOrNull { it.name == fields[LEVEL_INDEX] } ?: return null
        val seed = fields[SEED_INDEX].toLongOrNull() ?: return null
        val currentIndex = fields[INDEX_INDEX].toIntOrNull() ?: return null
        val startedAt = fields[STARTED_INDEX].toLongOrNull() ?: return null
        val finishedAt = when (val rawFinished = fields[FINISHED_INDEX]) {
            NONE -> null
            else -> rawFinished.toLongOrNull() ?: return null
        }
        val answers = fields[ANSWERS_INDEX].split(ANSWER_SEPARATOR).map { answer ->
            when (answer) {
                NONE -> null
                else -> answer.toIntOrNull() ?: return null
            }
        }

        return runCatching {
            TestSession(
                level = level,
                seed = seed,
                questions = generatorForSeed(seed).generate(level),
                answers = answers,
                currentIndex = currentIndex,
                startedAtMillis = startedAt,
                finishedAtMillis = finishedAt,
            )
        }.getOrNull()
    }

    private fun version(): String = "v${TestSession.GENERATOR_VERSION}"

    private const val VERSION_INDEX = 0
    private const val LEVEL_INDEX = 1
    private const val SEED_INDEX = 2
    private const val INDEX_INDEX = 3
    private const val STARTED_INDEX = 4
    private const val FINISHED_INDEX = 5
    private const val ANSWERS_INDEX = 6
}
