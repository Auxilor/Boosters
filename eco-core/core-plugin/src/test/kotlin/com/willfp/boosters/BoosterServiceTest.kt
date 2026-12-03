package com.willfp.boosters

import com.willfp.boosters.api.booster.ActivationResult
import com.willfp.boosters.boosters.service.Booster
import com.willfp.boosters.boosters.service.BoosterService
import com.willfp.boosters.boosters.service.activation.ActivationService
import com.willfp.boosters.boosters.service.activation.BoosterActivationResult
import com.willfp.boosters.boosters.service.state.PlayerBoosterStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.OfflinePlayer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BoosterServiceTest {
    private val players = mockk<PlayerBoosterStore>(relaxed = true)
    private val activation = mockk<ActivationService>()
    private val booster = mockk<Booster>(relaxed = true)
    private val player = mockk<OfflinePlayer>()
    private val service = BoosterService(mockk(relaxed = true), mockk(relaxed = true), players, activation)

    @Test
    fun `console activation delegates`() {
        every { activation.activateAsConsole(booster) } returns BoosterActivationResult(ActivationResult.QUEUED, 20)

        assertEquals(ActivationResult.QUEUED, service.activateAsConsole(booster))
    }

    @Test
    fun `boss bar setting is saved`() {
        every { players.isBossBarVisible(player) } returns true

        service.setBossBarVisible(player, visible = false)

        verify { players.bossBarVisibility.set(player, false) }
        assertTrue(service.isBossBarVisible(player))
    }
}
