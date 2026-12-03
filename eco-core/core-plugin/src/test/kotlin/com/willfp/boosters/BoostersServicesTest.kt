package com.willfp.boosters

import com.willfp.boosters.api.booster.ActiveBoostersManager
import com.willfp.boosters.api.booster.BoostersManager
import com.willfp.boosters.api.booster.PlayerBoostersManager
import com.willfp.boosters.core.api.BoostersServices
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class BoostersServicesTest {
    @Test
    fun `api exposes each manager`() {
        val boosters = mockk<BoostersManager>()
        val players = mockk<PlayerBoostersManager>()
        val active = mockk<ActiveBoostersManager>()

        val api = BoostersServices(boosters, players, active)

        assertSame(boosters, api.boosters)
        assertSame(players, api.players)
        assertSame(active, api.active)
    }
}
