package wiki.ecohub.boosters

import wiki.ecohub.boosters.boosters.model.BoosterClock
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class BoosterClockTest {
    @Test
    fun `hms pads each part`() {
        assertEquals("00:00:00", BoosterClock.formatHms(0))
        assertEquals("00:01:05", BoosterClock.formatHms(65))
        assertEquals("01:00:01", BoosterClock.formatHms(3601))
    }

    @Test
    fun `hms hours grow past 99`() {
        assertEquals("100:00:00", BoosterClock.formatHms(360_000))
    }

    @Test
    fun `seconds left floors`() {
        assertEquals(1, BoosterClock.secondsLeft(2999.0, 1000))
        assertEquals(0, BoosterClock.secondsLeft(999.0, 1000))
    }

    @Test
    fun `progress is clamped`() {
        assertEquals(0.5, BoosterClock.progress(expiryMillis = 1500.0, totalMillis = 1000.0, nowMillis = 1000))
        assertEquals(0.0, BoosterClock.progress(expiryMillis = 500.0, totalMillis = 1000.0, nowMillis = 1000))
        assertEquals(1.0, BoosterClock.progress(expiryMillis = 5000.0, totalMillis = 0.0, nowMillis = 1000))
    }
}
