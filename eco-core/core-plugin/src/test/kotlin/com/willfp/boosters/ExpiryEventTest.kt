package com.willfp.boosters

import com.willfp.boosters.api.event.BoosterExpireEvent
import com.willfp.boosters.api.event.BoosterExpireEvent.Reason
import com.willfp.boosters.boosters.service.Booster
import com.willfp.boosters.boosters.service.expiry.ExpiryEvents
import com.willfp.boosters.boosters.service.expiry.ExpiryService
import com.willfp.boosters.boosters.service.state.ActivatedBooster
import com.willfp.boosters.boosters.service.state.BoosterStateStore
import io.mockk.every
import io.mockk.mockk
import org.bukkit.event.Event
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.concurrent.CopyOnWriteArrayList

class ExpiryEventTest {
    private val state = mockk<BoosterStateStore>(relaxed = true)
    private val fired = CopyOnWriteArrayList<Event>()
    private val booster = mockk<Booster>(relaxed = true) {
        every { id } returns "sell"
    }

    private val expiry = ExpiryService(
        state = state,
        queue = mockk(relaxed = true),
        activation = mockk(relaxed = true),
        effects = mockk(relaxed = true),
        settings = mockk(relaxed = true),
        listeners = listOf(ExpiryEvents { event -> fired += event; true })
    )

    init {
        every { state.lock } returns Any()
        every { state.activeBoosters() } returns setOf(ActivatedBooster(booster, null))
    }

    @Test
    fun `cancel fires cancelled`() {
        expiry.cancelBooster("sell", silent = true)

        val event = fired.single() as BoosterExpireEvent
        assertEquals(Reason.CANCELLED, event.reason)
        assertEquals(booster, event.booster)
    }

    @Test
    fun `event fires after state clear`() {
        var firedBeforeClear = -1
        every { state.expire(booster) } answers { firedBeforeClear = fired.size }

        expiry.cancelAll(silent = true)

        assertEquals(0, firedBeforeClear)
        assertEquals(1, fired.size)
    }
}
