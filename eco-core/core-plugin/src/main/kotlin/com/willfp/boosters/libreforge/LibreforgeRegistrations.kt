package com.willfp.boosters.libreforge

import com.willfp.boosters.boosters.service.BoosterService
import wiki.ecohub.rules.condition.Conditions

/** Every libreforge node Boosters adds. */
class LibreforgeRegistrations(private val boosters: BoosterService) {
    fun register() {
        Conditions.register(ConditionIsBoosterActive(boosters))
    }
}
