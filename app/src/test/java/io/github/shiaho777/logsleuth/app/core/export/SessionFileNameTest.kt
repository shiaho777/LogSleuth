package io.github.shiaho777.logsleuth.app.core.export

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionFileNameTest {
    @Test
    fun defaultTitleKeepsItsReadableDateAndTime() {
        assertEquals("Session 2026-12-08 06-32.zip", sessionFileName("Session 2026-12-08 06:32"))
    }

    @Test
    fun unsafeCharactersAreReplacedInUserAndImportedTitles() {
        assertEquals("微信 日志-テスト-1.zip", sessionFileName(" 微信 日志:\\/*?\"<>|テスト\u0000\n1. "))
        assertEquals("a-b-c-d-e-f-g-h-i-j.txt", sessionFileName("a:b\\c/d*e?f\"g<h>i|j", "txt"))
        assertEquals("报告_42.zip", sessionFileName("报告.ZIP", "zip", 42))
    }

    @Test
    fun emptyAndReservedNamesHaveUsableBasenames() {
        listOf(null, "", "  ", ".", "..", " ... ").forEach { assertEquals("session.zip", sessionFileName(it)) }
        assertEquals("_CON.zip", sessionFileName("CON"))
        assertEquals("_lpt9.log.zip", sessionFileName("lpt9.log"))
    }

    @Test
    fun boundsUtf8WithoutSplittingCharactersOrLosingCacheIdentity() {
        val title = "日志😀".repeat(100)
        val result = sessionFileName(title, "zip", 123)
        assertEquals("日志😀".repeat(14) + "日志_123.zip", result)
        assertTrue(result.toByteArray().size <= 154)
        assertEquals("x".repeat(150) + ".txt", sessionFileName("x".repeat(300), "txt"))
    }
}
