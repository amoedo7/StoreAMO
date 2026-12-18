package com.desarrollamo.storeamo.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InstallProgressTest {
    @Test fun keepsUnknownSizesIndeterminate() {
        assertNull(measuredPercent(100, 0))
        assertNull(measuredPercent(100, -1))
        assertNull(measuredPercent(-1, 100))
    }

    @Test fun measuresBytesInsteadOfGuessingByTime() {
        assertEquals(0, measuredPercent(0, 250))
        assertEquals(40, measuredPercent(100, 250))
        assertEquals(99, measuredPercent(Long.MAX_VALUE - 1, Long.MAX_VALUE))
        assertEquals(100, measuredPercent(250, 250))
    }

    @Test fun keepsLatestFiveRealStagesWithoutAdjacentDuplicates() {
        val log = InstallLog()
        log.add(InstallLogTone.INFO, "descarga")
        assertEquals(1, log.add(InstallLogTone.INFO, "descarga").size)
        repeat(5) { log.add(InstallLogTone.WAIT, "$it") }
        val lines = log.add(InstallLogTone.OK, "confirmado")
        assertEquals(5, lines.size)
        assertEquals("1", lines.first().message)
        assertEquals(InstallLogTone.OK, lines.last().tone)
        assertEquals("confirmado", lines.last().message)
    }
}
