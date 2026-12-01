package com.gaabasports.reasoningtest.domain

/**
 * A single generated question.
 *
 * The constructor enforces the guarantees every question must satisfy, so a violation fails
 * loudly at generation time instead of surfacing as a broken screen:
 *
 *  - exactly [OPTIONS_PER_QUESTION] options,
 *  - all options unique,
 *  - the correct answer is one of the options.
 *
 * @property section    which part of the test this question belongs to.
 * @property text       the question as shown to the user.
 * @property options    the four answer options, in display order.
 * @property correctAnswer the option that scores a point.
 * @property explanation a short, user readable reason why [correctAnswer] is right.
 */
data class Question(
    val section: QuestionSection,
    val text: Message,
    val options: List<Message>,
    val correctAnswer: Message,
    val explanation: Message,
) {
    init {
        require(options.size == OPTIONS_PER_QUESTION) {
            "A question needs $OPTIONS_PER_QUESTION options but got ${options.size}"
        }
        val fingerprints = options.mapTo(HashSet()) { it.fingerprint() }
        require(fingerprints.size == OPTIONS_PER_QUESTION) { "Options must be unique: $options" }
        require(fingerprints.contains(correctAnswer.fingerprint())) {
            "The correct answer must be one of the options"
        }
    }

    /** Index of [correctAnswer] inside [options]. */
    val correctIndex: Int = options.indexOfFirst { it.fingerprint() == correctAnswer.fingerprint() }

    /** True when the user picked the correct option. */
    fun isCorrect(selectedIndex: Int?): Boolean = selectedIndex != null && selectedIndex == correctIndex

    /**
     * Identity of the whole question, used to guarantee that no test contains the same
     * question twice. Different option order counts as a different question.
     */
    fun fingerprint(): String = buildString {
        append(section.name)
        append('|')
        append(text.fingerprint())
        append('|')
        options.forEachIndexed { index, option ->
            if (index > 0) append(',')
            append(option.fingerprint())
        }
    }
}
