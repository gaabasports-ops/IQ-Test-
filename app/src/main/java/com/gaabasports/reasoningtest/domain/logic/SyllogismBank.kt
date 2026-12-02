package com.gaabasports.reasoningtest.domain.logic

import com.gaabasports.reasoningtest.domain.Message

/**
 * One syllogism: a list of premises, four candidate conclusions of which exactly one follows,
 * and the explanation of why it follows.
 *
 * Class membership is always phrased in the plural ("All roses are flowers", "This one is not
 * one of the birds") so the templates need no singular/plural logic and translate cleanly.
 * Whole clauses ("if it rains, then the match is cancelled") are content; only the template
 * around them is translated.
 */
internal data class SyllogismItem(
    val premises: List<Message>,
    val options: List<Message>,
    val correct: Message,
    val explanation: Message,
) {
    init {
        require(premises.size >= 2) { "A syllogism needs at least two premises" }
        require(options.size == 4) { "A syllogism needs four candidate conclusions" }
        require(options.map { it.fingerprint() }.toSet().size == 4) { "Conclusions must be distinct" }
        require(options.any { it.fingerprint() == correct.fingerprint() }) {
            "The correct conclusion must be one of the options"
        }
    }
}

/**
 * Curated bank of syllogisms covering the classic forms: all / some / none, if-then,
 * modus ponens, modus tollens and contraposition, plus two items whose correct answer is that
 * nothing can be deduced.
 *
 * Ordered from easier to harder so the generator can split it into halves per level.
 */
internal object SyllogismBank {

    val items: List<SyllogismItem> = listOf(
        // 1 - all A are B, all B are C, therefore all A are C
        item(
            premises = listOf(allAre("roses", "flowers"), allAre("flowers", "plants")),
            correct = allAre("roses", "plants"),
            wrong = listOf(
                allAre("plants", "roses"),
                allAre("flowers", "roses"),
                noneAre("roses", "plants"),
            ),
            explanation = explain("syl_explain_chain_all", "roses", "flowers", "plants"),
        ),
        // 2 - no A are B, all C are B, therefore no C are A
        item(
            premises = listOf(noneAre("fish", "mammals"), allAre("whales", "mammals")),
            correct = noneAre("whales", "fish"),
            wrong = listOf(
                allAre("whales", "fish"),
                someAre("whales", "fish"),
                allAre("fish", "whales"),
            ),
            explanation = explain("syl_explain_none_chain", "fish", "mammals", "whales"),
        ),
        // 3 - all A are B, this one is not a B, therefore it is not an A
        item(
            premises = listOf(allAre("birds", "winged creatures"), thisIsNot("winged creatures")),
            correct = notOneOf("birds"),
            wrong = listOf(
                oneOf("birds"),
                allAre("winged creatures", "birds"),
                noneAre("birds", "winged creatures"),
            ),
            explanation = explain("syl_explain_tollens_terms", "birds", "winged creatures"),
        ),
        // 4 - some A are B, all B are C, therefore some A are C
        item(
            premises = listOf(
                someAre("students", "cricket players"),
                allAre("cricket players", "people who wear white"),
            ),
            correct = someAre("students", "people who wear white"),
            wrong = listOf(
                allAre("students", "people who wear white"),
                noneAre("students", "people who wear white"),
                allAre("cricket players", "students"),
            ),
            explanation = explain(
                "syl_explain_some_all",
                "students",
                "cricket players",
                "people who wear white",
            ),
        ),
        // 5 - if P then Q, not Q, therefore not P
        item(
            premises = listOf(
                ifThen("it rains", "the match is cancelled"),
                statement("The match was not cancelled"),
            ),
            correct = statement("It did not rain"),
            wrong = listOf(
                statement("It rained"),
                statement("The match was cancelled"),
                statement("Rain never cancels a match"),
            ),
            explanation = Message.Resource(
                key = "syl_explain_tollens_clauses",
                args = listOf(
                    Message.Literal("it rains"),
                    Message.Literal("the match is cancelled"),
                    Message.Literal("The match was not cancelled".inline()),
                    Message.Literal("It did not rain".inline()),
                ),
            ),
        ),
        // 6 - the premises never connect squares with blue shapes
        undetermined(
            first = "squares",
            middle = "rectangles",
            last = "blue shapes",
        ),
        // 7 - no A are B, all C are B, therefore no C are A
        item(
            premises = listOf(
                noneAre("triangles", "shapes with four sides"),
                allAre("squares", "shapes with four sides"),
            ),
            correct = noneAre("squares", "triangles"),
            wrong = listOf(
                allAre("squares", "triangles"),
                someAre("squares", "triangles"),
                allAre("triangles", "squares"),
            ),
            explanation = explain("syl_explain_none_chain", "triangles", "shapes with four sides", "squares"),
        ),
        // 8 - all A are B, this one is not a B, therefore it is not an A
        item(
            premises = listOf(allAre("multiples of 4", "even numbers"), thisIsNot("even numbers")),
            correct = notOneOf("multiples of 4"),
            wrong = listOf(
                oneOf("multiples of 4"),
                oneOf("multiples of 8"),
                oneOf("multiples of 3"),
            ),
            explanation = explain("syl_explain_tollens_terms", "multiples of 4", "even numbers"),
        ),
        // 9 - some A are B, all B are C, therefore some A are C
        item(
            premises = listOf(someAre("doctors", "writers"), allAre("writers", "people who love language")),
            correct = someAre("doctors", "people who love language"),
            wrong = listOf(
                allAre("doctors", "people who love language"),
                noneAre("doctors", "people who love language"),
                allAre("writers", "doctors"),
            ),
            explanation = explain("syl_explain_some_all", "doctors", "writers", "people who love language"),
        ),
        // 10 - the premises never connect cats with dogs
        undetermined(
            first = "cats",
            middle = "animals",
            last = "dogs",
        ),
        // 11 - all A are B, Bilal is not a B, therefore Bilal is not an A
        item(
            premises = listOf(
                allAre("honest people", "people who tell the truth"),
                namedIsNot("Bilal", "people who tell the truth"),
            ),
            correct = namedIsNot("Bilal", "honest people"),
            wrong = listOf(
                namedIs("Bilal", "honest people"),
                allAre("honest people", "people who sometimes lie"),
                statement("Nobody tells the truth"),
            ),
            explanation = explain("syl_explain_tollens_terms", "honest people", "people who tell the truth"),
        ),
        // 12 - all A are B, N is an A, therefore N is a B
        item(
            premises = listOf(allAre("multiples of 6", "multiples of 3"), namedIs("N", "multiples of 6")),
            correct = namedIs("N", "multiples of 3"),
            wrong = listOf(
                namedIs("N", "multiples of 9"),
                namedIsNot("N", "multiples of 3"),
                namedIs("N", "prime numbers"),
            ),
            explanation = explain("syl_explain_ponens_terms", "multiples of 6", "multiples of 3"),
        ),
        // 13 - all A are B, this one is not a B, therefore it is not an A (contrapositive)
        item(
            premises = listOf(
                allAre("squares", "shapes with four equal sides"),
                thisIsNot("shapes with four equal sides"),
            ),
            correct = notOneOf("squares"),
            wrong = listOf(
                oneOf("squares"),
                oneOf("rectangles"),
                statement("It has four sides"),
            ),
            explanation = explain("syl_explain_tollens_terms", "squares", "shapes with four equal sides"),
        ),
        // 14 - some A are B, all B are C, therefore some A are C
        item(
            premises = listOf(someAre("politicians", "lawyers"), allAre("lawyers", "graduates")),
            correct = someAre("politicians", "graduates"),
            wrong = listOf(
                allAre("politicians", "graduates"),
                noneAre("politicians", "graduates"),
                allAre("lawyers", "politicians"),
            ),
            explanation = explain("syl_explain_some_all", "politicians", "lawyers", "graduates"),
        ),
    )

    // ---- builders -------------------------------------------------------

    private fun item(
        premises: List<Message>,
        correct: Message,
        wrong: List<Message>,
        explanation: Message,
    ): SyllogismItem {
        require(wrong.size == 3) { "A syllogism needs three wrong conclusions" }
        return SyllogismItem(
            premises = premises,
            options = wrong + correct,
            correct = correct,
            explanation = explanation,
        )
    }

    private fun undetermined(first: String, middle: String, last: String): SyllogismItem = item(
        premises = listOf(allAre(first, middle), someAre(middle, last)),
        correct = Message.Resource("syl_concl_undetermined"),
        wrong = listOf(
            someAre(first, last),
            allAre(first, last),
            noneAre(first, last),
        ),
        explanation = explain("syl_explain_undetermined", first, last),
    )

    private fun explain(key: String, vararg terms: String): Message =
        Message.Resource(key, terms.map { Message.Literal(it) })

    private fun allAre(subject: String, predicate: String): Message =
        Message.Resource("syl_all_are", listOf(Message.Literal(subject), Message.Literal(predicate)))

    private fun noneAre(subject: String, predicate: String): Message =
        Message.Resource("syl_none_are", listOf(Message.Literal(subject), Message.Literal(predicate)))

    private fun someAre(subject: String, predicate: String): Message =
        Message.Resource("syl_some_are", listOf(Message.Literal(subject), Message.Literal(predicate)))

    private fun thisIsNot(group: String): Message = Message.Resource("syl_this_is_not", listOf(Message.Literal(group)))

    private fun namedIs(name: String, group: String): Message =
        Message.Resource("syl_named_is", listOf(Message.Literal(name), Message.Literal(group)))

    private fun namedIsNot(name: String, group: String): Message =
        Message.Resource("syl_named_is_not", listOf(Message.Literal(name), Message.Literal(group)))

    private fun oneOf(group: String): Message = Message.Resource("syl_concl_one_of", listOf(Message.Literal(group)))

    private fun notOneOf(group: String): Message =
        Message.Resource("syl_concl_not_one_of", listOf(Message.Literal(group)))

    private fun ifThen(condition: String, consequence: String): Message =
        Message.Resource("syl_if_then", listOf(Message.Literal(condition), Message.Literal(consequence)))

    private fun statement(text: String): Message = Message.Resource("syl_statement", listOf(Message.Literal(text)))

    /** Drops the leading capital so a clause reads correctly in the middle of a sentence. */
    private fun String.inline(): String = replaceFirstChar { it.lowercase() }
}
