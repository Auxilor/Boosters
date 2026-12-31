package wiki.ecohub.boosters.effectssystem

import wiki.ecohub.boosters.boosters.service.ActiveBoosterService
import wiki.ecohub.boosters.boosters.service.BoosterService
import wiki.ecohub.rules.condition.Conditions

/** Every effects system node Boosters adds. */
class EffectsSystemRegistrations(
    private val boosters: BoosterService,
    private val active: ActiveBoosterService
) {
    fun register() {
        Conditions.register(ConditionIsBoosterActive(boosters, active))
    }
}
