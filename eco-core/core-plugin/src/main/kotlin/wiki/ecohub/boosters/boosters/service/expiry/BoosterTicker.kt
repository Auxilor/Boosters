package wiki.ecohub.boosters.boosters.service.expiry

import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.core.lifecycle.Tickable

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
