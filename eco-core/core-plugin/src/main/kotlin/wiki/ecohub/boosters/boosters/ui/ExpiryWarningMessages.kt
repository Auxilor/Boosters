package wiki.ecohub.boosters.boosters.ui

import wiki.ecohub.boosters.boosters.integration.BoosterSettings
import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.boosters.service.state.BoosterStateStore
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.asAudience
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.ui.text.formatClock
import wiki.ecohub.ui.text.formatEco
import wiki.ecohub.ui.text.toComponent

/** Tells a booster's audience it is about to expire, in chat or the action bar. */
class ExpiryWarningMessages(
    private val plugin: EcoPlugin,
    private val state: BoosterStateStore,
    private val settings: BoosterSettings
) {
    /** No prefix in the action bar - it looks cramped in the HUD. */
    fun send(booster: Booster) {
        val actionBar = settings.expiryWarningInActionBar

        val raw = if (actionBar) {
            plugin.langYml.getString("messages.expiry-warning")
        } else {
            plugin.langYml.getMessage("expiry-warning")
        }

        val text = raw
            .replace(oldValue = "%booster%", newValue = booster.name)
            .replace(oldValue = "%time%", newValue = formatClock(state.secondsLeft(booster).toLong()))
            .formatEco(formatPlaceholders = false)

        for (player in booster.audience) {
            player.runOwned(plugin) {
                if (actionBar) {
                    player.asAudience().sendActionBar(text.toComponent())
                } else {
                    player.sendMessage(text)
                }

                settings.expiryWarningSound?.playTo(player)
            }
        }
    }
}
