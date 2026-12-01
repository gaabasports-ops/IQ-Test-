package com.gaabasports.reasoningtest.domain

/**
 * Names used as the "people" of logic and problem solving questions.
 *
 * They are question *content*, not UI chrome: like the verbal word banks they stay in Latin
 * script so that a test is always readable, and a localisation that wants native names swaps
 * this pool (and the banks) rather than the templates.
 */
internal object Names {
    val POOL: List<String> = listOf(
        "Ali",
        "Sara",
        "Bilal",
        "Zara",
        "Omar",
        "Hina",
        "Danish",
        "Ayesha",
        "Hamza",
        "Mehak",
        "Usman",
        "Fatima",
        "Kamran",
        "Nida",
    )

    /** Picks [count] distinct names. */
    fun pick(count: Int, random: kotlin.random.Random): List<String> = POOL.shuffled(random).take(count)
}
