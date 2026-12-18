package com.desarrollamo.storeamo.util

internal fun measuredPercent(bytes: Long, total: Long): Int? = when {
    bytes < 0L || total <= 0L -> null
    bytes >= total -> 100
    else -> (100.0 * bytes / total).toInt().coerceIn(0, 99)
}

internal enum class InstallLogTone { INFO, OK, WAIT, ERROR }

internal data class InstallLogLine(val tone: InstallLogTone, val message: String)

internal class InstallLog {
    private var lines = emptyList<InstallLogLine>()

    fun add(tone: InstallLogTone, message: String): List<InstallLogLine> {
        val event = InstallLogLine(tone, message)
        if (lines.lastOrNull() != event) lines = (lines + event).takeLast(5)
        return lines
    }
}
