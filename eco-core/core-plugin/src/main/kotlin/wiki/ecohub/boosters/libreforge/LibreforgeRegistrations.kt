package wiki.ecohub.boosters.libreforge

import wiki.ecohub.boosters.boosters.service.ActiveBoosterService
import wiki.ecohub.boosters.boosters.service.BoosterService
import wiki.ecohub.rules.condition.Conditions

/** Every libreforge node Boosters adds. */
class LibreforgeRegistrations(
    private val boosters: BoosterService,
    private val active: ActiveBoosterService
) {
    fun register() {
        Conditions.register(ConditionIsBoosterActive(boosters, active))
    }
}
