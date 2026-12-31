package wiki.ecohub.boosters.boosters.integration

import wiki.ecohub.boosters.boosters.model.BoosterGrouping
import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.boosters.service.BoosterChains
import wiki.ecohub.boosters.boosters.service.BoosterDisplay
import wiki.ecohub.boosters.boosters.service.BoosterRules
import wiki.ecohub.boosters.boosters.service.BossBarSettings
import wiki.ecohub.boosters.boosters.service.ChainPair
import wiki.ecohub.boosters.boosters.service.GuiSlotSettings
import wiki.ecohub.boosters.core.error.LoadContext
import wiki.ecohub.boosters.core.persistence.BoosterDataKeys
import wiki.ecohub.boosters.core.registry.ConfigLoader
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.holder.SimpleHolder
import wiki.ecohub.ui.display.bossbar.getBossBarColor
import wiki.ecohub.ui.display.bossbar.getBossBarOverlay

class BoosterLoader(
    private val plugin: EcoPlugin,
    private val dataKeys: BoosterDataKeys
) : ConfigLoader<Booster> {
    override fun load(id: String, config: Config, context: LoadContext): Booster {
        val violations = context.violationContext

        return Booster(
            id = id,
            holder = SimpleHolder(
                plugin.createNamespacedKey(id),
                Effects.compile(config.getSubsections("effects"), violations.with("effects")),
                Conditions.compile(config.getSubsections("conditions"), violations.with("conditions"))
            ),
            rules = BoosterRules(
                grouping = BoosterGrouping(
                    id = id,
                    category = config.getStringOrNull("category"),
                    mergeTag = config.getStringOrNull("merge-tag")
                ),
                duration = config.getInt("duration"),
                disabledWorlds = config.getStrings("disabled-in-worlds"),
                expiryWarningEnabled = config.getBoolOrNull("expiry-warning") != false,
                activationConditions = Conditions.compile(
                    config.getSubsections("activation-conditions"),
                    violations.with("activation-conditions")
                )
            ),
            display = loadDisplay(config),
            chains = BoosterChains(
                activation = perPlayerAndGlobal(config, violations, "activation-effects"),
                queue = perPlayerAndGlobal(config, violations, "queue-effects"),
                expiry = perPlayerAndGlobal(config, violations, "expiry-effects"),
                increment = perPlayerAndGlobal(config, violations, "increment-effects"),
                queueIncrement = perPlayerAndGlobal(config, violations, "queue-increment-effects")
            ),
            keys = dataKeys.forBooster(id)
        )
    }

    private fun loadDisplay(config: Config) = BoosterDisplay(
        name = config.getFormattedString("name"),
        bossBar = BossBarSettings(
            enabled = config.getBool("bossbar.enabled"),
            nameTemplate = if (config.has("bossbar.name")) config.getFormattedString("bossbar.name") else null,
            color = config.getBossBarColor("bossbar.color"),
            style = config.getBossBarOverlay("bossbar.style")
        ),
        gui = GuiSlotSettings(
            item = config.getString("gui.item"),
            name = { config.getFormattedString("gui.name") },
            lore = config.getStrings("gui.lore"),
            row = config.getInt("gui.position.row"),
            column = config.getInt("gui.position.column"),
            page = config.getIntOrNull("gui.position.page") ?: 1
        )
    )

    private fun perPlayerAndGlobal(config: Config, violations: ViolationContext, key: String) = ChainPair(
        perPlayer = chain(config, violations, key),
        global = chain(config, violations, "global-$key")
    )

    private fun chain(config: Config, violations: ViolationContext, key: String) = Effects.compileChain(
        config.getSubsections(key),
        NormalExecutorFactory.create(),
        violations.with(key)
    )
}
