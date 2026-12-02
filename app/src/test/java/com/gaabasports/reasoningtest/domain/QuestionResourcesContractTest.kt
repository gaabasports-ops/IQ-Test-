package com.gaabasports.reasoningtest.domain

import com.gaabasports.reasoningtest.testutil.StringResourceTable
import org.junit.Test
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The translation contract.
 *
 * The domain never holds user-facing text: it emits resource keys plus arguments. These tests
 * pin down that every key the generators can emit really exists in `strings.xml`, that the
 * number of arguments always matches the number of placeholders in the template, and that no
 * string resource is left unused (an unused key is either a typo or dead content).
 */
class QuestionResourcesContractTest {

    @Test
    fun `every emitted key exists in strings xml`() {
        usedMessages().forEach { (key, args) ->
            assertTrue(
                StringResourceTable.entries.containsKey(key),
                "Missing <string name=\"$key\"> in strings.xml",
            )
            assertEquals(
                StringResourceTable.argumentCount(key),
                args,
                "Argument count mismatch for \"$key\" (template: ${StringResourceTable.template(key)})",
            )
        }
    }

    @Test
    fun `every question string in strings xml is reachable from a generated test`() {
        val used = usedMessages().keys
        val declared = StringResourceTable.entries.keys.filter { it.isQuestionResource() }
        val unreachable = declared - used
        assertTrue(
            unreachable.isEmpty(),
            "Declared but never generated: $unreachable",
        )
    }

    @Test
    fun `rendered text never contains an unresolved placeholder`() {
        Level.entries.forEach { level ->
            repeat(RENDER_SAMPLES) { seed ->
                val questions = QuestionGenerator(Random(seed.toLong())).generate(level)
                questions.forEach { question ->
                    val texts = listOf(question.text, question.explanation) + question.options
                    texts.forEach { message ->
                        val rendered = message.render(StringResourceTable::template)
                        assertTrue('%' !in rendered, "Unresolved placeholder in \"$rendered\"")
                        assertTrue(rendered.isNotBlank(), "Blank rendered text")
                    }
                }
            }
        }
    }

    @Test
    fun `every level, rating and section label exists in strings xml`() {
        val keys = Level.entries.flatMap { listOf(it.labelKey, it.descriptionKey) } +
            Rating.entries.flatMap { listOf(it.labelKey, it.commentKey) } +
            QuestionSection.entries.map { it.labelKey }

        keys.forEach { key ->
            assertTrue(StringResourceTable.entries.containsKey(key), "Missing <string name=\"$key\">")
            assertTrue(StringResourceTable.argumentCount(key) == 0, "\"$key\" should not take arguments")
        }
        assertEquals(keys.size, keys.toSet().size, "Duplicate keys")
    }

    /** Collects every (key, argument count) pair reachable from a large sample of tests. */
    private fun usedMessages(): Map<String, Int> {
        val used = HashMap<String, Int>()
        Level.entries.forEach { level ->
            repeat(SAMPLES_PER_LEVEL) { seed ->
                val questions = QuestionGenerator(Random(seed.toLong())).generate(level)
                questions.forEach { question ->
                    (listOf(question.text, question.explanation) + question.options).forEach { message ->
                        collect(message, used)
                    }
                }
            }
        }
        return used
    }

    private fun collect(message: Message, into: MutableMap<String, Int>) {
        when (message) {
            is Message.Literal -> Unit

            is Message.Resource -> {
                val previous = into[message.key]
                if (previous != null) {
                    assertEquals(
                        previous,
                        message.args.size,
                        "Resource \"${message.key}\" is used with a different argument count",
                    )
                }
                into[message.key] = message.args.size
                message.args.forEach { collect(it, into) }
            }

            is Message.Join -> message.parts.forEach { collect(it, into) }
        }
    }

    private fun String.isQuestionResource(): Boolean = QUESTION_PREFIXES.any { startsWith(it) }

    private companion object {
        const val SAMPLES_PER_LEVEL = 1_000
        const val RENDER_SAMPLES = 100

        val QUESTION_PREFIXES = listOf(
            "number_pattern_",
            "verbal_",
            "rel_",
            "cat_",
            "logic_",
            "ordering_",
            "day_",
            "syl_",
            "ps_",
        )
    }
}
