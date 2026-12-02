package com.gaabasports.reasoningtest.domain

/**
 * A localisable piece of text produced by the question generators.
 *
 * The domain layer has no Android dependencies, so it can never hold a `String` that is
 * shown to the user directly. Instead it describes *what* to show:
 *
 *  - [Literal] is language-neutral content (numbers, names, the words of a verbal bank).
 *  - [Resource] refers to a `strings.xml` entry by key, with translated arguments.
 *  - [Join] concatenates parts, which is how a variable number of clues becomes a sentence.
 *
 * The UI turns a [Message] into a [String] with the current locale; tests can do the same
 * with [render] and a plain key -> template map.
 */
sealed interface Message {

    /** Raw content that must not be translated (digits, proper names, word-bank entries). */
    data class Literal(val value: String) : Message {
        init {
            require(value.isNotBlank()) { "Literal message must not be blank" }
        }
    }

    /** A `strings.xml` entry, referenced by key, with already translated arguments. */
    data class Resource(val key: String, val args: List<Message> = emptyList()) : Message {
        init {
            require(key.isNotBlank()) { "Resource message key must not be blank" }
        }
    }

    /** Parts joined with [separator]; used to build sentences out of a varying number of clues. */
    data class Join(val parts: List<Message>, val separator: String = " ") : Message {
        init {
            require(parts.isNotEmpty()) { "Join message must contain at least one part" }
        }
    }

    /**
     * Structural identity of this message. Two messages with the same fingerprint would render
     * to the same string in every language, so fingerprints are what "unique options" and
     * "no duplicate questions" are measured with.
     */
    fun fingerprint(): String = when (this) {
        is Literal -> "L:$value"
        is Resource -> "R:$key(${args.joinToString(",") { it.fingerprint() }})"
        is Join -> "J(${parts.joinToString(",") { it.fingerprint() }}|$separator)"
    }

    /**
     * Renders this message with the supplied resolver, which maps a resource key to its
     * `java.text.MessageFormat`-style template (`%1$s`, `%2$s`, ...).
     *
     * This lives in the domain so that unit tests can assert that generated text is never blank
     * without needing an Android context. The app itself resolves through `stringResource`.
     */
    fun render(resolve: (String) -> String): String = when (this) {
        is Literal -> value

        is Resource -> {
            val template = resolve(key)
            if (args.isEmpty()) {
                template
            } else {
                val renderedArgs = args.map { it.render(resolve) }.toTypedArray()
                String.format(template, *renderedArgs)
            }
        }

        is Join -> parts.joinToString(separator) { it.render(resolve) }
    }

    /** Adds every resource key reachable from this message to [into]. */
    fun collectResourceKeys(into: MutableSet<String>) {
        when (this) {
            is Literal -> Unit

            is Resource -> {
                into += key
                args.forEach { it.collectResourceKeys(into) }
            }

            is Join -> parts.forEach { it.collectResourceKeys(into) }
        }
    }

    /** Adds every literal reachable from this message to [into]. */
    fun collectLiterals(into: MutableList<String>) {
        when (this) {
            is Literal -> into += value
            is Resource -> args.forEach { it.collectLiterals(into) }
            is Join -> parts.forEach { it.collectLiterals(into) }
        }
    }

    companion object {
        /** Convenience for numbers, which are always literals. */
        fun of(number: Int): Message = Literal(number.toString())
    }
}
