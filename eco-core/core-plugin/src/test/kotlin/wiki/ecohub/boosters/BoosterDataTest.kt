package wiki.ecohub.boosters

import wiki.ecohub.boosters.api.booster.BoosterBossBar
import wiki.ecohub.boosters.api.booster.BoosterMenuSlot
import wiki.ecohub.boosters.boosters.model.BoosterGrouping
import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.boosters.service.BoosterDisplay
import wiki.ecohub.boosters.boosters.service.BoosterRules
import wiki.ecohub.boosters.boosters.service.BossBarSettings
import wiki.ecohub.boosters.boosters.service.GuiSlotSettings
import io.mockk.every
import io.mockk.mockk
import net.kyori.adventure.bossbar.BossBar
import org.bukkit.World
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.boosters.api.booster.Booster as BoosterApi

class BoosterDataTest {
    private val booster: BoosterApi = Booster(
        id = "sell",
        holder = mockk(),
        rules = BoosterRules(
            grouping = BoosterGrouping(id = "sell", category = "money", mergeTag = "sell_all"),
            duration = 1200,
            disabledWorlds = listOf("Nether"),
            expiryWarningEnabled = true,
            activationConditions = mockk()
        ),
        display = BoosterDisplay(
            name = "Sell",
            bossBar = BossBarSettings(
                enabled = true,
                nameTemplate = null,
                color = BossBar.Color.GREEN,
                style = BossBar.Overlay.PROGRESS
            ),
            gui = GuiSlotSettings(
                item = "emerald",
                name = { "Sell" },
                lore = listOf("%amount%"),
                row = 2,
                column = 5,
                page = 1
            )
        ),
        chains = mockk(),
        keys = mockk()
    )

    @Test
    fun `rules are exposed`() {
        assertEquals("sell_all", booster.mergeTag)
        assertEquals(listOf("Nether"), booster.disabledWorlds)
        assertTrue(booster.expiryWarningEnabled)
    }

    @Test
    fun `display is exposed`() {
        val bossBar = BoosterBossBar(
            enabled = true,
            nameTemplate = null,
            color = BossBar.Color.GREEN,
            overlay = BossBar.Overlay.PROGRESS
        )
        val menuSlot = BoosterMenuSlot(item = "emerald", lore = listOf("%amount%"), row = 2, column = 5, page = 1)

        assertEquals(bossBar, booster.bossBar)
        assertEquals(menuSlot, booster.menuSlot)
    }

    @Test
    fun `disabled world ignores case`() {
        val world = mockk<World> {
            every { name } returns "nether"
        }

        assertTrue(booster.isDisabledIn(world))
    }
}
