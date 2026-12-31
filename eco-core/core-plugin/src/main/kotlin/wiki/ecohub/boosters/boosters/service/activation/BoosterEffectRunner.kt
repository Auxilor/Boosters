package wiki.ecohub.boosters.boosters.service.activation

import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.boosters.service.ChainPair
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.sound.AbstractPlayableSound
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.holder.GlobalDispatcher
import wiki.ecohub.rules.trigger.TriggerData

/** Runs a booster's effect chains and sounds on its audience, each on the player's own thread. */
class BoosterEffectRunner(private val plugin: EcoPlugin) {
    fun runForAudience(booster: Booster, chain: Chain, placeholders: List<NamedValue> = emptyList()) {
        for (target in booster.audience) {
            target.runOwned(plugin) {
                val dispatched = TriggerData(player = target).dispatch(target.toDispatcher())

                for (placeholder in placeholders) {
                    dispatched.addPlaceholder(placeholder)
                }

                chain.trigger(dispatched)
            }
        }
    }

    /**
     * Runs [chain] a single time, server-wide, rather than once per online player.
     *
     * Runs under [GlobalDispatcher], which has no player attached, so %player% resolves to empty
     * and player-scoped effects (send_message, give_item, ...) will not run.
     */
    fun runGlobally(chain: Chain, placeholders: List<NamedValue> = emptyList()) {
        val dispatched = TriggerData().dispatch(GlobalDispatcher)

        for (placeholder in placeholders) {
            dispatched.addPlaceholder(placeholder)
        }

        chain.trigger(dispatched)
    }

    fun playToAudience(booster: Booster, sound: AbstractPlayableSound<*>) {
        for (player in booster.audience) {
            player.runOwned(plugin) { sound.playTo(player) }
        }
    }

    /** Expiry runs its per-player chain without trigger data, and plays the sound in the same task. */
    fun runExpiry(booster: Booster, sound: AbstractPlayableSound<*>?) {
        val chains: ChainPair = booster.chains.expiry

        for (player in booster.audience) {
            player.runOwned(plugin) {
                chains.perPlayer?.trigger(player.toDispatcher())
                sound?.playTo(player)
            }
        }

        chains.global?.let { runGlobally(it) }
    }
}
