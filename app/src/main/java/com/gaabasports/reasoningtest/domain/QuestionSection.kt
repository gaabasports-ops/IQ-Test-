package com.gaabasports.reasoningtest.domain

/**
 * The four sections every generated test is made of.
 *
 * @property questionsPerTest how many questions of this section one test contains.
 */
enum class QuestionSection(val questionsPerTest: Int) {
    NUMBER_PATTERN(6),
    VERBAL(4),
    LOGIC(4),
    PROBLEM_SOLVING(6),
    ;

    /** Resource key of the section name shown in the results review list. */
    val labelKey: String = "section_${name.lowercase()}"

    companion object {
        /** Total number of questions in a single test. */
        const val QUESTIONS_PER_TEST: Int = 20
    }
}

/** Number of answer options every question offers. */
const val OPTIONS_PER_QUESTION: Int = 4
