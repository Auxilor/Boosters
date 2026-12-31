package wiki.ecohub.boosters

import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.boosters.service.PlayerBoosterService
import wiki.ecohub.boosters.boosters.service.state.PlayerBoosterStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PlayerBoosterServiceTest {
    private val players = mockk<PlayerBoosterStore>(relaxed = true)
    private val booster = mockk<Booster>(relaxed = true)
    private val player = mockk<OfflinePlayer>()
    private val service = PlayerBoosterService(players) { booster }

    @Test
    fun `amounts go through store`() {
        every { players.amount(player, booster) } returns 3

        service.setAmount(player, booster, amount = 5)
        service.giveBoosters(player, booster, amount = 2)

        assertEquals(3, service.getAmount(player, booster))
        verify { players.setAmount(player, booster, 5) }
        verify { players.increment(player, booster, 2) }
    }

    @Test
    fun `conditions come from booster`() {
        val online = mockk<Player>()
        every { booster.meetsConditions(online) } returns true

        assertTrue(service.meetsConditions(online, booster))
    }

    @Test
    fun `boss bar setting is saved`() {
        every { players.isBossBarVisible(player) } returns true

        service.setBossBarVisible(player, visible = false)

        verify { players.bossBarVisibility.set(player, false) }
        assertTrue(service.isBossBarVisible(player))
    }
}
