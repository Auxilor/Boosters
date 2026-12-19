package wiki.ecohub.boosters.boosters.service

import wiki.ecohub.boosters.boosters.model.BoosterGrouping
import wiki.ecohub.rules.condition.ConditionList

class BoosterRules(
    val grouping: BoosterGrouping,
    /** Ticks. */
    val duration: Int,
    val disabledWorlds: List<String>,
    val expiryWarningEnabled: Boolean,
    val activationConditions: ConditionList
)
