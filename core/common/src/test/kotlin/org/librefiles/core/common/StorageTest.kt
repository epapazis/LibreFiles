package org.librefiles.core.common

import org.junit.Assert.assertEquals
import org.junit.Test

class StorageTest {
    private fun volume(total: Long, available: Long) =
        StorageVolumeInfo("id", "label", VolumeKind.INTERNAL, total, available)

    @Test fun computesUsedSpace() {
        assertEquals(75L, volume(100, 25).usedBytes)
        assertEquals(0.75f, volume(100, 25).usedFraction, 0.0001f)
    }

    @Test fun freeSpaceIsCapacityMinusUsed() {
        assertEquals(25L, volume(100, 25).freeBytes)
        assertEquals(100L, volume(100, 150).freeBytes)
        assertEquals(0L, volume(-1, 0).freeBytes)
    }

    @Test fun emptyCapacityDoesNotDivideByZero() = assertEquals(0f, volume(0, 0).usedFraction, 0f)

    @Test fun clampsImpossibleProviderValues() {
        assertEquals(0L, volume(100, 150).usedBytes)
        assertEquals(100L, volume(100, -5).usedBytes)
        assertEquals(0L, volume(-1, 0).usedBytes)
    }
}
