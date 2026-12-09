package org.librefiles.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContrastTest {
    @Test fun knownRatios() {
        assertEquals(21.0, Contrast.ratio(0xFF000000, 0xFFFFFFFF), 0.001)
        assertEquals(1.0, Contrast.ratio(0xFF777777, 0xFF777777), 0.001)
    }

    /** WCAG AA asks for at least 4.5:1 for normal-size text. */
    @Test fun everyTextPairMeetsWcagAa() {
        val palettes = mapOf("Light" to Palette.Light, "Dark" to Palette.Dark, "AMOLED" to Palette.Amoled)
        for ((name, p) in palettes) {
            val pairs = mutableListOf(
                "onPrimary" to (p.onPrimary to p.primary),
                "onPrimaryContainer" to (p.onPrimaryContainer to p.primaryContainer),
                "onSecondary" to (p.onSecondary to p.secondary),
                "onSecondaryContainer" to (p.onSecondaryContainer to p.secondaryContainer),
                "onSurfaceVariant/surfaceVariant" to (p.onSurfaceVariant to p.surfaceVariant),
            )
            val surfaces = listOf(
                p.surface, p.surfaceContainerLowest, p.surfaceContainerLow,
                p.surfaceContainer, p.surfaceContainerHigh, p.surfaceContainerHighest,
            )
            surfaces.forEachIndexed { i, surface ->
                pairs += "onSurface/$i" to (p.onSurface to surface)
                pairs += "onSurfaceVariant/$i" to (p.onSurfaceVariant to surface)
                pairs += "primary/$i" to (p.primary to surface)
            }
            for ((pair, colours) in pairs) {
                val ratio = Contrast.ratio(colours.first, colours.second)
                assertTrue("$name $pair is only $ratio", ratio >= 4.5)
            }
        }
    }
}
