package org.librefiles.core.common

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ByteSizeTest {
    private fun format(bytes: Long) = ByteSize.format(bytes, Locale.US)

    @Test fun smallSizesStayInBytes() {
        assertEquals("0 B", format(0))
        assertEquals("999 B", format(999))
    }

    @Test fun usesDecimalUnits() {
        assertEquals("1.0 kB", format(1_000))
        assertEquals("1.5 MB", format(1_500_000))
        assertEquals("128.0 GB", format(128_000_000_000))
    }

    @Test fun neverPrintsOneThousandOfAUnit() {
        assertEquals("1.0 MB", format(999_999))
        assertEquals("1.0 GB", format(999_950_000))
    }

    @Test fun handlesTheLargestValue() = assertEquals("9.2 EB", format(Long.MAX_VALUE))

    @Test fun followsTheLocale() = assertEquals("1,5 kB", ByteSize.format(1_500, Locale.GERMANY))

    @Test fun rejectsNegativeSizes() {
        assertThrows(IllegalArgumentException::class.java) { format(-1) }
    }
}
