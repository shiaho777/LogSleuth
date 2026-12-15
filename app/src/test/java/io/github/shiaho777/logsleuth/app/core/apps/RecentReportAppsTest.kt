package io.github.shiaho777.logsleuth.app.core.apps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class RecentReportAppsTest {
    private val apps = (1..10).map { AppChoice("pkg.$it", "App $it") }

    @Test
    fun mostRecentFirstWithoutDuplicatesAndLimitedToEight() {
        var history: String? = null
        for (app in apps) history = RecentReportApps.record(history, app.packageName)
        history = RecentReportApps.record(history, "pkg.5")
        val expected = listOf(5, 10, 9, 8, 7, 6, 4, 3).map { apps[it - 1] }
        assertEquals(expected, RecentReportApps.resolve(history, apps))
    }

    @Test
    fun onlyCurrentChoicesAppearWithTheirCurrentLabels() {
        val renamed = AppChoice("pkg.2", "New label")
        val history = RecentReportApps.record(RecentReportApps.record(null, "pkg.2"), "pkg.1")
        assertEquals(listOf(renamed), RecentReportApps.resolve(history, listOf(renamed)))
        assertEquals(emptyList<AppChoice>(), RecentReportApps.resolve(history, emptyList()))
        assertEquals(emptyList<AppChoice>(), RecentReportApps.resolve(null, apps))
    }

    @Test
    fun localAndRemoteTargetsUseSeparateHistories() {
        val first = RecentReportApps.key("192.0.2.1:5555")
        assertNotEquals(RecentReportApps.key(null), first)
        assertNotEquals(RecentReportApps.key("192.0.2.2:5555"), first)
        assertNotEquals(RecentReportApps.key("192.0.2.1:5556"), first)
    }
}
