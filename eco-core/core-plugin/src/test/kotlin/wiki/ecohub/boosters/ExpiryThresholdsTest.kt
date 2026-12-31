package wiki.ecohub.boosters

import wiki.ecohub.boosters.boosters.model.ExpiryThresholds
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ExpiryThresholdsTest {
    private val thresholds = listOf(1200, 600, 200)

    @Test
    fun `crossing down warns`() {
        assertTrue(ExpiryThresholds.crossed(previousTicks = 620, currentTicks = 600, thresholds = thresholds))
        assertTrue(ExpiryThresholds.crossed(previousTicks = 1220, currentTicks = 1180, thresholds = thresholds))
    }

    @Test
    fun `no crossing no warning`() {
        assertFalse(ExpiryThresholds.crossed(previousTicks = 800, currentTicks = 780, thresholds = thresholds))
        assertFalse(ExpiryThresholds.crossed(previousTicks = 600, currentTicks = 580, thresholds = thresholds))
    }

    @Test
    fun `raised time never warns`() {
        assertFalse(ExpiryThresholds.crossed(previousTicks = 180, currentTicks = 2000, thresholds = thresholds))
    }
}
