package wiki.ecohub.boosters

import wiki.ecohub.boosters.api.booster.ActiveBoostersManager
import wiki.ecohub.boosters.api.booster.BoostersManager
import wiki.ecohub.boosters.api.booster.PlayerBoostersManager
import wiki.ecohub.boosters.core.api.BoostersServices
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
