package org.librefiles.core.common

import java.util.Locale

/** Formats byte counts with decimal (SI) units, matching Android's own storage screens. */
object ByteSize {
    private val UNITS = listOf("B", "kB", "MB", "GB", "TB", "PB", "EB")

    fun format(bytes: Long, locale: Locale = Locale.getDefault()): String {
        require(bytes >= 0) { "A size cannot be negative: $bytes" }
        if (bytes < 1000) return "$bytes B"
        var value = bytes.toDouble()
        var unit = 0
        // 999.95 and above would print as "1000.0", so move to the next unit first.
        while (value >= 999.95 && unit < UNITS.lastIndex) {
            value /= 1000
            unit++
        }
        return String.format(locale, "%.1f %s", value, UNITS[unit])
    }
}
