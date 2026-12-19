package wiki.ecohub.boosters.boosters.ui

import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.boosters.service.state.BoosterStateStore
import wiki.ecohub.boosters.boosters.service.state.PlayerBoosterStore
import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.display.bossbar.SharedBossBar
import wiki.ecohub.ui.text.formatClock
import wiki.ecohub.ui.text.formatEco
import wiki.ecohub.ui.text.toComponent
import java.util.concurrent.ConcurrentHashMap

/**
 * One boss bar per active booster that has one, shown to every online player who has not hidden
 * booster boss bars and is not in a world the booster is disabled in.
 */
class BoosterBossBars(
    private val plugin: EcoPlugin,
    private val state: BoosterStateStore,
    private val players: PlayerBoosterStore
) {
    private val bars = ConcurrentHashMap<Booster, SharedBossBar>()

    fun render() {
        val activeBoosters = state.activeBoosters()
            .map { it.booster }
            .toSet()

        bars.keys.filter { it !in activeBoosters || !it.display.bossBar.enabled }.forEach(::clearFor)

        for (booster in activeBoosters.filter { it.display.bossBar.enabled }) {
            val settings = booster.display.bossBar
            val shared = bars.computeIfAbsent(booster) {
                SharedBossBar(plugin, BossBar.bossBar(Component.empty(), 0f, settings.color, settings.style))
            }

            shared.bar
                .name(name(booster).toComponent())
                .progress(state.progress(booster).toFloat().coerceIn(minimumValue = 0f, maximumValue = 1f))
                .color(settings.color)
                .overlay(settings.style)

            shared.showTo(
                Bukkit.getOnlinePlayers().filter { players.isBossBarVisible(it) && !booster.isDisabledIn(it.world) }
            )
        }
    }

    fun clearFor(booster: Booster) {
        bars.remove(booster)?.hideAll()
    }

    fun clearAll() {
        bars.values.forEach { it.hideAll() }
        bars.clear()
    }

    private fun name(booster: Booster): String {
        val template = booster.display.bossBar.nameTemplate ?: return booster.name

        return template
            .replace(oldValue = "%time_remaining%", newValue = formatClock(state.secondsLeft(booster).toLong()))
            .formatEco(formatPlaceholders = true)
    }
}
