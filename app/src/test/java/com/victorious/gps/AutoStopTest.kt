package com.victorious.gps

import com.victorious.gps.domain.AutoStop
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoStopTest {
    @Test fun offHasNoDeadline() {
        assertNull(AutoStop.deadline(1_000L, 0))
        assertFalse(AutoStop.isExpired(Long.MAX_VALUE, null))
        assertNull(AutoStop.minutesLeft(0L, null))
    }

    @Test fun deadlineIsStartPlusMinutes() {
        assertEquals(1_000L + 15 * 60_000L, AutoStop.deadline(1_000L, 15))
        assertEquals(60 * 60_000L, AutoStop.deadline(0L, 60))
    }

    @Test fun unknownValuesFallBackToOff() {
        assertEquals(0, AutoStop.sanitize(7))
        assertEquals(0, AutoStop.sanitize(-30))
        assertNull(AutoStop.deadline(0L, 999))
        assertEquals(30, AutoStop.sanitize(30))
    }

    @Test fun expiresExactlyAtTheDeadline() {
        val d = AutoStop.deadline(0L, 15)
        assertFalse(AutoStop.isExpired(15 * 60_000L - 1, d))
        assertTrue(AutoStop.isExpired(15 * 60_000L, d))
        assertTrue(AutoStop.isExpired(15 * 60_000L + 5, d))
    }

    @Test fun minutesLeftRoundsUpAndNeverGoesNegative() {
        val d = AutoStop.deadline(0L, 15)
        assertEquals(15L, AutoStop.minutesLeft(0L, d))
        assertEquals(1L, AutoStop.minutesLeft(15 * 60_000L - 1, d))
        assertEquals(0L, AutoStop.minutesLeft(15 * 60_000L + 90_000L, d))
    }

    @Test fun cycleWalksTheOptionsAndWraps() {
        assertEquals(15, AutoStop.next(0))
        assertEquals(30, AutoStop.next(15))
        assertEquals(60, AutoStop.next(30))
        assertEquals(0, AutoStop.next(60))
        assertEquals(15, AutoStop.next(42)) // unknown counts as off
    }

    @Test fun labels() {
        assertEquals("Off", AutoStop.label(0))
        assertEquals("30 min", AutoStop.label(30))
    }
}
