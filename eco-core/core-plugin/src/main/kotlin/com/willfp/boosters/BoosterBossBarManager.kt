package com.willfp.boosters

import com.willfp.boosters.boosters.Booster
import com.willfp.boosters.boosters.activeBoosters
import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import wiki.ecohub.ui.display.bossbar.SharedBossBar
import wiki.ecohub.ui.text.toComponent
import java.util.concurrent.ConcurrentHashMap

/**
 * One boss bar per active booster that has one, shown to every online player who has not hidden
 * booster boss bars and is not in a world the booster is disabled in.
 */
class BoosterBossBarManager {
    private val bars = ConcurrentHashMap<Booster, SharedBossBar>()

    fun render() {
        val activeBoosters = Bukkit.getServer().activeBoosters
            .map { it.booster }
            .toSet()

        bars.keys.filter { it !in activeBoosters || !it.bossBarEnabled }.forEach(::clearFor)

        for (booster in activeBoosters.filter { it.bossBarEnabled }) {
            val shared = bars.computeIfAbsent(booster) {
                SharedBossBar(plugin, BossBar.bossBar(Component.empty(), 0f, it.bossBarColor, it.bossBarStyle))
            }

            shared.bar
                .name(booster.bossBarName.toComponent())
                .progress(booster.bossBarProgress.toFloat().coerceIn(minimumValue = 0f, maximumValue = 1f))
                .color(booster.bossBarColor)
                .overlay(booster.bossBarStyle)

            shared.showTo(
                Bukkit.getOnlinePlayers().filter { it.isBossBarVisible() && !booster.isDisabledIn(it.world) }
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
}
