package io.github.shiaho777.logsleuth.app.core.export

private const val MAX_STEM_BYTES = 150
private val invalidFileChars = Regex("""[\\/:*?"<>|\p{Cc}]+""")
private val reservedStem = Regex("""(?i)(con|prn|aux|nul|com[1-9]|lpt[1-9])(\..*)?""")

internal fun sessionFileName(name: String?, extension: String = "zip", sessionId: Long? = null): String {
    val suffix = sessionId?.let { "_$it" }.orEmpty()
    val cleaned = name.orEmpty().replace(invalidFileChars, "-").trim { it.isWhitespace() || it == '.' }
    val stem = if (cleaned.endsWith(".$extension", ignoreCase = true)) cleaned.dropLast(extension.length + 1) else cleaned
    val safe = if (reservedStem.matches(stem)) "_$stem" else stem
    val bytes = safe.toByteArray()
    var end = minOf(bytes.size, MAX_STEM_BYTES - suffix.length)
    while (end < bytes.size && bytes[end].toInt() and 0xC0 == 0x80) end--
    val base = bytes.decodeToString(0, end).trimEnd { it.isWhitespace() || it == '.' }.ifEmpty { "session" }
    return "$base$suffix.$extension"
}
