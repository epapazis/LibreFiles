package org.librefiles.core.common

/** The LibreFiles colours as opaque ARGB values, kept here so contrast can be unit tested. */
data class Palette(
    val primary: Long,
    val onPrimary: Long,
    val primaryContainer: Long,
    val onPrimaryContainer: Long,
    val secondary: Long,
    val onSecondary: Long,
    val secondaryContainer: Long,
    val onSecondaryContainer: Long,
    val surface: Long,
    val onSurface: Long,
    val surfaceVariant: Long,
    val onSurfaceVariant: Long,
    val surfaceContainerLowest: Long,
    val surfaceContainerLow: Long,
    val surfaceContainer: Long,
    val surfaceContainerHigh: Long,
    val surfaceContainerHighest: Long,
    val outline: Long,
    val outlineVariant: Long,
) {
    companion object {
        val Light = Palette(
            primary = 0xFF006A63, onPrimary = 0xFFFFFFFF,
            primaryContainer = 0xFF9DF2E8, onPrimaryContainer = 0xFF00201D,
            secondary = 0xFF4A635F, onSecondary = 0xFFFFFFFF,
            secondaryContainer = 0xFFCCE8E3, onSecondaryContainer = 0xFF05201C,
            surface = 0xFFF7FAF9, onSurface = 0xFF161D1C,
            surfaceVariant = 0xFFDAE5E2, onSurfaceVariant = 0xFF3F4947,
            surfaceContainerLowest = 0xFFFFFFFF, surfaceContainerLow = 0xFFF1F5F3,
            surfaceContainer = 0xFFEBEFED, surfaceContainerHigh = 0xFFE5E9E8,
            surfaceContainerHighest = 0xFFDFE4E2,
            outline = 0xFF6F7977, outlineVariant = 0xFFBEC9C6,
        )

        val Dark = Palette(
            primary = 0xFF81D5CC, onPrimary = 0xFF003733,
            primaryContainer = 0xFF00504A, onPrimaryContainer = 0xFF9DF2E8,
            secondary = 0xFFB1CCC7, onSecondary = 0xFF1C3531,
            secondaryContainer = 0xFF324B47, onSecondaryContainer = 0xFFCCE8E3,
            surface = 0xFF0E1514, onSurface = 0xFFDDE4E2,
            surfaceVariant = 0xFF3F4947, onSurfaceVariant = 0xFFBEC9C6,
            surfaceContainerLowest = 0xFF090F0F, surfaceContainerLow = 0xFF161D1C,
            surfaceContainer = 0xFF1A2120, surfaceContainerHigh = 0xFF252B2A,
            surfaceContainerHighest = 0xFF303635,
            outline = 0xFF899391, outlineVariant = 0xFF3F4947,
        )

        /** Dark colours on a true black background. */
        val Amoled = Dark.copy(
            surface = 0xFF000000,
            surfaceContainerLowest = 0xFF000000, surfaceContainerLow = 0xFF0A0F0E,
            surfaceContainer = 0xFF0F1514, surfaceContainerHigh = 0xFF171D1C,
            surfaceContainerHighest = 0xFF1F2625,
        )
    }
}
