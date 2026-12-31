package wiki.ecohub.boosters

import wiki.ecohub.boosters.api.booster.ActivationResult
import wiki.ecohub.boosters.api.event.BoosterActivateEvent
import wiki.ecohub.boosters.api.event.BoosterStartEvent
import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.boosters.service.activation.ActivationService
import wiki.ecohub.boosters.boosters.service.queue.BoosterQueueService
import wiki.ecohub.boosters.boosters.service.state.BoosterStateStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.event.Event
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.util.concurrent.CopyOnWriteArrayList

class ActivationEventTest {
    private val state = mockk<BoosterStateStore>(relaxed = true)
    private val queue = mockk<BoosterQueueService>(relaxed = true)
    private val fired = CopyOnWriteArrayList<Event>()

    private val booster = mockk<Booster>(relaxed = true) {
        every { duration } returns 1200
    }

    private fun service(allow: Boolean) = ActivationService(
        state = state,
        players = mockk(relaxed = true),
        queue = queue,
        effects = mockk(relaxed = true),
        settings = mockk(relaxed = true),
        events = { event ->
            fired += event
            allow
        }
    )

    init {
        every { state.lock } returns Any()
        every { state.activeBoosters() } returns emptySet()
    }

    @Test
    fun `cancelled changes nothing`() {
        val result = service(allow = false).activateAsConsole(booster)

        assertEquals(ActivationResult.CANCELLED, result.result)
        verify(exactly = 0) { state.activate(any(), any()) }
        verify(exactly = 0) { queue.add(any(), any()) }
    }

    @Test
    fun `event carries the plan`() {
        service(allow = true).activateAsConsole(booster)

        val event = fired.first() as BoosterActivateEvent
        assertEquals(ActivationResult.ACTIVATED, event.result)
        assertEquals(1200L, event.durationTicks)
        assertNull(event.activator)
    }

    @Test
    fun `start fires after activate`() {
        service(allow = true).activateAsConsole(booster)

        val start = fired.last() as BoosterStartEvent
        assertEquals(1200L, start.durationTicks)
        assertFalse(start.fromQueue)
        assertEquals(2, fired.size)
    }
}
