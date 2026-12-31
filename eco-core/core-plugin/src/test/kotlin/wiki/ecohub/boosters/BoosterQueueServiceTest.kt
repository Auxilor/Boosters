package wiki.ecohub.boosters

import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.boosters.service.queue.BoosterQueueService
import wiki.ecohub.boosters.boosters.service.queue.QueueStore
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.util.UUID
import java.util.logging.Logger

class BoosterQueueServiceTest {
    private val first = UUID.randomUUID()
    private val second = UUID.randomUUID()
    private val store = mockk<QueueStore>(relaxed = true)
    private val queue = BoosterQueueService(store, { true }, mockk<Logger>(relaxed = true))

    private fun booster(id: String, category: String?): Booster {
        val booster = mockk<Booster>()
        every { booster.id } returns id
        every { booster.category } returns category
        every { booster.duration } returns 100
        every { booster.canBeMerged(any()) } answers { firstArg<Booster>().id == id }
        return booster
    }

    @Test
    fun `uncategorised is not queued`() {
        queue.add(booster(id = "a", category = null), first)

        assertEquals(0, queue.queued("sell").size)
    }

    @Test
    fun `uncategorised never merges`() {
        assertEquals(-1, queue.mergeTicks(booster(id = "a", category = null)))
    }

    @Test
    fun `mergeable tail is extended`() {
        val sell = booster(id = "sell", category = "sell")
        queue.add(sell, first)
        queue.add(sell, second)

        val queued = queue.queued("sell").single()
        assertEquals(200, queued.duration)
        assertEquals(first, queued.activator)
        assertEquals(200, queue.mergeTicks(sell))
    }

    @Test
    fun `other boosters line up`() {
        val sell = booster(id = "sell", category = "sell")
        val bigSell = booster(id = "big_sell", category = "sell")
        queue.add(sell, first)
        queue.add(bigSell, second)

        assertEquals(-1, queue.mergeTicks(sell))
        assertEquals(sell, queue.pop(sell)?.booster)
        assertEquals(bigSell, queue.pop(sell)?.booster)
        assertNull(queue.pop(sell))
    }
}
