package wiki.ecohub.boosters.effectssystem

import wiki.ecohub.boosters.boosters.service.ActiveBoosterService
import wiki.ecohub.boosters.boosters.service.BoosterService
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder

class ConditionIsBoosterActive(
    private val boosters: BoosterService,
    private val active: ActiveBoosterService
) : Condition<NoCompileData>("is_booster_active") {
    override val description = "Passes when the specified booster is currently active."

    override val categories = setOf("world")

    override val arguments = arguments {
        require(
            name = "booster",
            message = "You must specify the booster!",
            description = "The ID of the booster to check.",
            type = ArgType.STRING,
            example = "2sell_multiplier"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean = boosters.getBooster(config.getString("booster"))?.let { active.isActive(it) } == true
}
