package io.github.shiaho777.logsleuth.app.core.apps

internal object RecentReportApps {
    private const val LIMIT = 8

    fun key(endpoint: String?): String = "recent_report_apps:" + (endpoint ?: "local")

    fun record(previous: String?, packageName: String): String =
        (sequenceOf(packageName) + packages(previous)).distinct().take(LIMIT).joinToString("\n")

    fun resolve(history: String?, apps: List<AppChoice>): List<AppChoice> {
        if (history.isNullOrEmpty()) return emptyList()
        val available = apps.associateBy { it.packageName }
        return packages(history).mapNotNull(available::get).toList()
    }

    private fun packages(history: String?) = history.orEmpty().lineSequence().filter { it.isNotBlank() }
}
