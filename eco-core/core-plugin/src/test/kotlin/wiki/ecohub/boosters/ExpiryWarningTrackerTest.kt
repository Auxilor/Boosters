package wiki.ecohub.boosters

import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.boosters.service.expiry.ExpiryWarningTracker
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.concurrent.CopyOnWriteArrayList

class ExpiryWarningTrackerTest {
    private var ticksLeft = 0
    private val warned = CopyOnWriteArrayList<Booster>()
    private val tracker = ExpiryWarningTracker({ ticksLeft }, { listOf(600) }, { warned += it })

    private fun booster(warns: Boolean = true): Booster = mockk {
        every { rules.expiryWarningEnabled } returns warns
    }

    @Test
    fun `first tick only seeds`() {
        ticksLeft = 500
        tracker.tick(booster())

        assertEquals(0, warned.size)
    }

    @Test
    fun `crossing warns once`() {
        val booster = booster()
        for (ticks in listOf(640, 620, 600, 580)) {
            ticksLeft = ticks
            tracker.tick(booster)
        }

        assertEquals(listOf(booster), warned)
    }

    @Test
    fun `opted out never warns`() {
        val booster = booster(warns = false)
        for (ticks in listOf(620, 600)) {
            ticksLeft = ticks
            tracker.tick(booster)
        }

        assertEquals(0, warned.size)
    }

    @Test
    fun `removed booster reseeds`() {
        val booster = booster()
        ticksLeft = 620
        tracker.tick(booster)
        tracker.remove(booster)
        ticksLeft = 600
        tracker.tick(booster)

        assertEquals(0, warned.size)
    }
}
