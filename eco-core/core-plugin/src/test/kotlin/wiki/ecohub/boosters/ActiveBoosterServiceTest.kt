package wiki.ecohub.boosters

import wiki.ecohub.boosters.boosters.model.QueueEntry
import wiki.ecohub.boosters.boosters.service.ActiveBoosterService
import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.boosters.service.expiry.ExpiryService
import wiki.ecohub.boosters.boosters.service.queue.BoosterQueueService
import wiki.ecohub.boosters.boosters.service.queue.QueuedBooster
import wiki.ecohub.boosters.boosters.service.state.ActivatedBooster
import wiki.ecohub.boosters.boosters.service.state.BoosterStateStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ActiveBoosterServiceTest {
    private val state = mockk<BoosterStateStore>(relaxed = true)
    private val expiry = mockk<ExpiryService>(relaxed = true)
    private val queue = mockk<BoosterQueueService>(relaxed = true)
    private val booster = mockk<Booster>(relaxed = true) {
        every { id } returns "sell"
    }
    private val active = ActiveBoosterService(state, expiry, queue) { booster }

    @Test
    fun `inactive has no time left`() {
        every { state.activeOf(booster) } returns null
        every { state.secondsLeft(booster) } returns 30

        assertFalse(active.isActive(booster))
        assertEquals(0, active.getSecondsRemaining(booster))
    }

    @Test
    fun `active reports time left`() {
        every { state.activeOf(booster) } returns ActivatedBooster(booster, null)
        every { state.secondsLeft(booster) } returns 30

        assertTrue(active.isActive(booster))
        assertEquals(30, active.getSecondsRemaining(booster))
        assertNull(active.getActivator(booster))
    }

    @Test
    fun `cancel goes through expiry`() {
        active.cancel(booster, silent = true)

        verify { expiry.cancelBooster("sell", silent = true) }
    }

    @Test
    fun `console queue has no player`() {
        every { queue.queued("sell") } returns listOf(QueuedBooster(booster, 600, QueueEntry.CONSOLE))

        val queued = active.getQueue("sell").single()
        assertNull(queued.queuedBy)
        assertEquals(600, queued.durationTicks)
    }

    @Test
    fun `cancel all goes through expiry`() {
        active.cancelAll(silent = false)

        verify { expiry.cancelAll(silent = false) }
    }

    @Test
    fun `lists running boosters`() {
        every { state.activeBoosters() } returns setOf(ActivatedBooster(booster, null))

        assertEquals(listOf(booster), active.getActiveBoosters())
    }

    @Test
    fun `progress comes from state`() {
        every { state.progress(booster) } returns 0.25

        assertEquals(0.25, active.getProgress(booster))
    }

    @Test
    fun `add time needs active`() {
        every { state.activeOf(booster) } returns null

        assertFalse(active.addTime(booster, ticks = 200))
        verify(exactly = 0) { state.increase(any(), any(), any()) }
    }

    @Test
    fun `add time extends active`() {
        every { state.activeOf(booster) } returns ActivatedBooster(booster, null)

        assertTrue(active.addTime(booster, ticks = 200))
        verify { state.increase(booster, 200) }
    }
}
