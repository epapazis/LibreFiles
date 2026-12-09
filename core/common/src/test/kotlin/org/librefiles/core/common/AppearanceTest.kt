package org.librefiles.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearanceTest {
    @Test fun missingValuesGiveDefaults() =
        assertEquals(AppearanceSettings(), AppearanceSettings.fromStored(null, null))

    @Test fun unknownThemeFallsBack() =
        assertEquals(ThemeMode.SYSTEM, AppearanceSettings.fromStored("NEON", null).themeMode)

    @Test fun storedValuesRoundTrip() {
        for (mode in ThemeMode.entries) {
            val settings = AppearanceSettings.fromStored(mode.name, true)
            assertEquals(mode, settings.themeMode)
            assertTrue(settings.dynamicColor)
        }
    }

    @Test fun onlySystemModeFollowsTheDevice() {
        assertTrue(AppearanceSettings(ThemeMode.SYSTEM).isDark(systemIsDark = true))
        assertFalse(AppearanceSettings(ThemeMode.SYSTEM).isDark(systemIsDark = false))
        assertFalse(AppearanceSettings(ThemeMode.LIGHT).isDark(systemIsDark = true))
        assertTrue(AppearanceSettings(ThemeMode.DARK).isDark(systemIsDark = false))
        assertTrue(AppearanceSettings(ThemeMode.AMOLED).isDark(systemIsDark = false))
    }
}
