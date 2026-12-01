package com.gaabasports.reasoningtest.domain.logic

import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.Message
import com.gaabasports.reasoningtest.domain.sliceForLevel
import com.gaabasports.reasoningtest.testutil.StringResourceTable
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SyllogismBankTest {

    @Test
    fun `the bank holds at least ten syllogisms`() {
        assertTrue(SyllogismBank.items.size >= 10, "Only ${SyllogismBank.items.size} syllogisms")
    }

    @Test
    fun `every syllogism has two premises, four conclusions and one correct answer`() {
        SyllogismBank.items.forEach { item ->
            assertTrue(item.premises.size >= 2, "Not enough premises")
            assertEquals(4, item.options.size, "Wrong number of conclusions")
            assertEquals(4, item.options.map { it.fingerprint() }.toSet().size, "Duplicate conclusions")
            assertTrue(item.options.contains(item.correct), "Correct conclusion missing")
        }
    }

    @Test
    fun `every explanation is a syllogism explanation template`() {
        SyllogismBank.items.forEach { item ->
            val key = (item.explanation as Message.Resource).key
            assertTrue(key.startsWith("syl_explain"), "Unexpected explanation key $key")
        }
    }

    @Test
    fun `the bank covers the classic forms`() {
        val texts = SyllogismBank.items.flatMap { it.premises }.map { it.fingerprint() }
        assertTrue(texts.any { it.contains("syl_all_are") }, "No 'all' premise")
        assertTrue(texts.any { it.contains("syl_some_are") }, "No 'some' premise")
        assertTrue(texts.any { it.contains("syl_none_are") }, "No 'no' premise")
        assertTrue(texts.any { it.contains("syl_if_then") }, "No 'if then' premise")

        val conclusions = SyllogismBank.items.map { it.correct.fingerprint() }
        assertTrue(conclusions.any { it.contains("syl_concl_undetermined") }, "No undetermined item")
        assertTrue(conclusions.any { it.contains("syl_all_are") }, "No 'all' conclusion")
        assertTrue(conclusions.any { it.contains("syl_none_are") }, "No 'no' conclusion")
        assertTrue(conclusions.any { it.contains("syl_some_are") }, "No 'some' conclusion")
        assertTrue(
            conclusions.any { it.contains("not_one_of") || it.contains("named_is_not") },
            "No negative conclusion",
        )
    }

    @Test
    fun `easy and hard use different halves of the bank`() {
        val easy = SyllogismBank.items.sliceForLevel(Level.EASY)
        val hard = SyllogismBank.items.sliceForLevel(Level.HARD)
        assertTrue(easy.isNotEmpty())
        assertTrue(hard.isNotEmpty())
        assertTrue(easy.intersect(hard.toSet()).isEmpty(), "The halves overlap")
        assertEquals(SyllogismBank.items, SyllogismBank.items.sliceForLevel(Level.MEDIUM))
    }

    @Test
    fun `every template used by the bank exists in strings xml`() {
        SyllogismBank.items.forEach { item ->
            (item.premises + item.options + item.explanation).forEach { message ->
                val keys = mutableSetOf<String>()
                message.collectResourceKeys(keys)
                keys.forEach { key ->
                    assertTrue(StringResourceTable.entries.containsKey(key), "Missing string resource \"$key\"")
                }
            }
        }
    }
}
