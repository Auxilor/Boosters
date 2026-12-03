package com.willfp.boosters

import com.willfp.boosters.api.booster.ActivationResult
import com.willfp.boosters.boosters.service.Booster
import com.willfp.boosters.boosters.service.BoosterService
import com.willfp.boosters.boosters.service.activation.ActivationService
import com.willfp.boosters.boosters.service.activation.BoosterActivationResult
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class BoosterServiceTest {
    private val activation = mockk<ActivationService>()
    private val booster = mockk<Booster>(relaxed = true)
    private val service = BoosterService(mockk(relaxed = true), mockk(relaxed = true), activation)

    @Test
    fun `console activation delegates`() {
        every { activation.activateAsConsole(booster) } returns BoosterActivationResult(ActivationResult.QUEUED, 20)

        assertEquals(ActivationResult.QUEUED, service.activateAsConsole(booster))
    }
}
