package org.librefiles.core.common

enum class ThemeMode { SYSTEM, LIGHT, DARK, AMOLED }

data class AppearanceSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
) {
    fun isDark(systemIsDark: Boolean): Boolean = when (themeMode) {
        ThemeMode.SYSTEM -> systemIsDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }

    companion object {
        /** Unknown or missing stored values fall back to the defaults instead of crashing. */
        fun fromStored(themeName: String?, dynamicColor: Boolean?): AppearanceSettings {
            val defaults = AppearanceSettings()
            return AppearanceSettings(
                themeMode = ThemeMode.entries.firstOrNull { it.name == themeName } ?: defaults.themeMode,
                dynamicColor = dynamicColor ?: defaults.dynamicColor,
            )
        }
    }
}
