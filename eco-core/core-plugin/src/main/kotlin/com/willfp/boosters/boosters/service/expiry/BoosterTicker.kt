package com.willfp.boosters.boosters.service.expiry

import com.willfp.boosters.boosters.service.Booster
import com.willfp.boosters.core.lifecycle.Tickable

/** Every second: warns about and expires boosters, then redraws whatever shows them. */
class BoosterTicker(
    private val boosters: () -> Collection<Booster>,
    private val expiry: ExpiryService,
    private val afterTick: () -> Unit
) : Tickable {
    override val tickInterval = 20L

    override fun tick() {
        expiry.tick(boosters())
        afterTick()
    }
}
