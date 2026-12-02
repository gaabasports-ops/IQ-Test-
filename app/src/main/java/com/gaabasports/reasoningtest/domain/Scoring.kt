package com.gaabasports.reasoningtest.domain

/**
 * Scoring rules. A test is scored by counting the questions whose selected option matches
 * [Question.correctIndex]; unanswered questions score nothing.
 */
object Scoring {

    /**
     * Counts how many of [questions] were answered correctly.
     *
     * @param answers the selected option index per question, or `null` when the question was
     * skipped. The list may be shorter than [questions] for an unfinished test.
     */
    fun correctCount(questions: List<Question>, answers: List<Int?>): Int {
        require(answers.size <= questions.size) {
            "Got ${answers.size} answers for ${questions.size} questions"
        }
        return questions.indices.count { index ->
            index < answers.size && questions[index].isCorrect(answers[index])
        }
    }

    /** The score of a finished test, together with its [Rating]. */
    fun rate(correct: Int): Rating = Rating.forScore(correct)
}
