package io.github.shiaho777.logsleuth.app.ui.stream

import io.github.shiaho777.logsleuth.app.core.logcat.LogLevel
import io.github.shiaho777.logsleuth.app.core.logcat.LogcatEntry
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamInteractionTest {
    private fun entry(seq: Long) = UiLogEntry(
        seq,
        LogcatEntry(0L, 1, 1, null, LogLevel.I, "t", "m", "raw"),
    )

    @Test
    fun `selection includes endpoints and survives filtered gaps and trimming`() {
        val entries = listOf(5L, 7L, 10L, 20L).map(::entry)
        assertEquals(3, selectedRangeCount(entries, 5, 10))
        assertEquals(3, selectedRangeCount(entries, 10, 5))
        assertEquals(2, selectedRangeCount(entries, 6, 19))
        assertEquals(1, selectedRangeCount(entries, 0, 5))
        assertEquals(0, selectedRangeCount(entries, 8, 9))
        assertEquals(0, selectedRangeCount(entries, 21, 30))
        assertEquals(0, selectedRangeCount(entries, -1, 20))
        assertEquals(0, selectedRangeCount(emptyList(), 0, 20))
        assertEquals(4, selectedRangeCount(entries, 0, Long.MAX_VALUE))
    }

    @Test
    fun `selection count agrees with scanning across random sparse ranges`() {
        val random = Random(17)
        val entries = (0L..2000L).filter { random.nextBoolean() }.map(::entry)
        repeat(1000) {
            val first = random.nextLong(0, 2500)
            val last = random.nextLong(0, 2500)
            val range = minOf(first, last)..maxOf(first, last)
            assertEquals(entries.count { it.seq in range }, selectedRangeCount(entries, first, last))
        }
    }

    @Test
    fun `million line selection count reads logarithmically rather than scanning`() {
        var reads = 0
        val entries = object : AbstractList<UiLogEntry>() {
            override val size = 1_000_000
            override fun get(index: Int): UiLogEntry {
                reads++
                return entry(index.toLong() * 2)
            }
        }
        assertEquals(500_001, selectedRangeCount(entries, 500_000, 1_500_000))
        assertTrue("$reads list reads", reads <= 42)
    }

    @Test
    fun `copy includes separators in the limit and stops formatting as soon as it overflows`() {
        val max = io.github.shiaho777.logsleuth.app.core.text.ClipboardGuard.MAX_CLIPBOARD_CHARS
        val line = "x".repeat(max - 2)
        val rows = List(100) { entry(it.toLong()) }
        assertEquals("$line\ny", clipboardText(rows.take(2)) { if (it.seq == 0L) line else "y" })
        var calls = 0
        assertEquals(null, clipboardText(rows) {
            calls++
            if (it.seq == 0L) line else "yz"
        })
        assertEquals(2, calls)
    }
}
