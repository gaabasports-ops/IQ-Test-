package com.gaabasports.reasoningtest.domain

/**
 * Difficulty of a generated test.
 *
 * The level only changes the *parameters* used by the generators (size of the numbers,
 * which sub-types are used, how hard the verbal/logic banks are). The shape of the test
 * is always the same: 20 questions split 6 / 4 / 4 / 6 across the four sections.
 */
enum class Level {
    EASY,
    MEDIUM,
    HARD,
    ;

    /** Resource key of the human readable level name, resolved by the UI layer. */
    val labelKey: String = "level_${name.lowercase()}"

    /** Resource key of the one-line description shown under the level name. */
    val descriptionKey: String = "level_${name.lowercase()}_description"
}

/**
 * The slice of a bank that a level may draw from.
 *
 * Banks are curated from easier to harder, so Easy uses the first half, Medium the whole bank
 * and Hard the second half. When the bank has an odd length the middle item belongs to both
 * halves rather than being dropped.
 */
internal fun <T> List<T>.sliceForLevel(level: Level): List<T> {
    val half = size / 2
    return when (level) {
        Level.EASY -> subList(0, half)
        Level.MEDIUM -> this
        Level.HARD -> subList(size - half, size)
    }
}
