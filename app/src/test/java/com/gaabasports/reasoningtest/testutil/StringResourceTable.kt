package com.gaabasports.reasoningtest.testutil

import java.io.File

/**
 * Reads `strings.xml` straight from disk so plain JVM unit tests can check the contract between
 * the message keys the domain emits and the real string resources, without needing an Android
 * context, Robolectric or an emulator.
 *
 * Gradle runs unit tests with the module directory as working directory, but the lookup also
 * walks upwards so the tests keep working from any invocation point.
 */
object StringResourceTable {

    private val ENTRY = Regex("""<string\s+name="([^"]+)"\s*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)
    private val PLACEHOLDER = Regex("""%(\d+)\$[sdf]""")
    private val RESOURCE_PATHS = listOf(
        listOf("src", "main", "res", "values", "strings.xml"),
        listOf("app", "src", "main", "res", "values", "strings.xml"),
    )

    /** Resource key -> raw template, e.g. `ps_price_question` -> `"One %1$s costs ..."`. */
    val entries: Map<String, String> by lazy { parse(locate()) }

    /** The template stored for [key]. */
    fun template(key: String): String =
        entries[key] ?: error("No <string name=\"$key\"> entry in strings.xml")

    /** How many positional arguments [key] expects, derived from its highest placeholder index. */
    fun argumentCount(key: String): Int = PLACEHOLDER.findAll(template(key))
        .maxOfOrNull { it.groupValues[1].toInt() } ?: 0

    private fun locate(): File {
        var directory: File? = File(System.getProperty("user.dir") ?: ".").absoluteFile
        repeat(6) {
            RESOURCE_PATHS.forEach { path ->
                val candidate = File(directory, path.joinToString(File.separator))
                if (candidate.isFile) return candidate
            }
            directory = directory?.parentFile
        }
        error(
            "Could not find ${RESOURCE_PATHS.first().joinToString("/")} from ${System.getProperty("user.dir")}",
        )
    }

    private fun parse(file: File): Map<String, String> =
        ENTRY.findAll(file.readText()).associate { match ->
            match.groupValues[1] to unescape(match.groupValues[2].trim())
        }

    /** Undoes the escaping Android requires inside `<string>` values. */
    private fun unescape(raw: String): String {
        val body = if (raw.length >= 2 && raw.startsWith('"') && raw.endsWith('"')) {
            raw.substring(1, raw.length - 1)
        } else {
            raw
        }
        return body
            .replace("\\'", "'")
            .replace("\\\"", "\"")
            .replace("\\n", "\n")
            .replace("\\\\", "\\")
    }
}
