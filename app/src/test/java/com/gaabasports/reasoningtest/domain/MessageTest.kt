package com.gaabasports.reasoningtest.domain

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MessageTest {

    private val resolve: (String) -> String = { key ->
        when (key) {
            "plain" -> "No arguments here"
            "greeting" -> "Hello %1\$s, you scored %2\$s"
            "twice" -> "%1\$s and %1\$s again"
            else -> error("Unexpected key $key")
        }
    }

    @Test
    fun `literal renders as itself`() {
        assertEquals("42", Message.Literal("42").render(resolve))
    }

    @Test
    fun `resource without arguments renders the template`() {
        assertEquals("No arguments here", Message.Resource("plain").render(resolve))
    }

    @Test
    fun `resource formats its arguments in order`() {
        val message = Message.Resource("greeting", listOf(Message.Literal("Ali"), Message.Literal("7")))
        assertEquals("Hello Ali, you scored 7", message.render(resolve))
    }

    @Test
    fun `a placeholder may be reused inside one template`() {
        val message = Message.Resource("twice", listOf(Message.Literal("5")))
        assertEquals("5 and 5 again", message.render(resolve))
    }

    @Test
    fun `nested resources are resolved before formatting`() {
        val message = Message.Resource(
            "greeting",
            listOf(Message.Resource("plain"), Message.Literal("3")),
        )
        assertEquals("Hello No arguments here, you scored 3", message.render(resolve))
    }

    @Test
    fun `join concatenates the rendered parts`() {
        val message = Message.Join(listOf(Message.Literal("a"), Message.Literal("b")), separator = ", ")
        assertEquals("a, b", message.render(resolve))
    }

    @Test
    fun `fingerprints separate different shapes of message`() {
        val fingerprints = listOf(
            Message.Literal("7"),
            Message.Resource("plain"),
            Message.Resource("plain", listOf(Message.Literal("7"))),
            Message.Join(listOf(Message.Literal("7"))),
        ).map { it.fingerprint() }

        assertEquals(fingerprints.size, fingerprints.toSet().size)
    }

    @Test
    fun `fingerprints are equal for structurally equal messages`() {
        val first = Message.Resource("greeting", listOf(Message.Literal("Ali"), Message.of(7)))
        val second = Message.Resource("greeting", listOf(Message.Literal("Ali"), Message.of(7)))
        assertEquals(first.fingerprint(), second.fingerprint())
    }

    @Test
    fun `blank literals are rejected`() {
        assertFailsWith<IllegalArgumentException> { Message.Literal("  ") }
    }

    @Test
    fun `blank resource keys are rejected`() {
        assertFailsWith<IllegalArgumentException> { Message.Resource("") }
    }

    @Test
    fun `empty joins are rejected`() {
        assertFailsWith<IllegalArgumentException> { Message.Join(emptyList()) }
    }

    @Test
    fun `resource keys are collected recursively`() {
        val keys = mutableSetOf<String>()
        Message.Resource(
            "outer",
            listOf(
                Message.Literal("x"),
                Message.Resource("inner", listOf(Message.Resource("deepest"))),
                Message.Join(listOf(Message.Resource("joined"))),
            ),
        ).collectResourceKeys(keys)

        assertEquals(setOf("outer", "inner", "deepest", "joined"), keys)
    }

    @Test
    fun `literals are collected recursively`() {
        val literals = mutableListOf<String>()
        Message.Resource("outer", listOf(Message.Literal("a"), Message.Join(listOf(Message.Literal("b")))))
            .collectLiterals(literals)

        assertEquals(listOf("a", "b"), literals)
    }

    @Test
    fun `of builds a literal for a number`() {
        assertTrue(Message.of(-3) == Message.Literal("-3"))
    }
}
