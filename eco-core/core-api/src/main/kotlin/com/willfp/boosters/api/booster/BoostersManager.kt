package com.willfp.boosters.api.booster

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

interface BoostersManager {
    fun getBoosters(): Collection<Booster>

    fun getBooster(id: String): Booster?

    /** Every category some booster is in. */
    fun getCategories(): Set<String>

    /** How many of [booster] [player] owns and can activate. */
    fun getAmount(player: OfflinePlayer, booster: Booster): Int

    fun giveBoosters(player: OfflinePlayer, booster: Booster, amount: Int)

    /** Uses one of [player]'s [booster]s, as the boosters menu does. */
    fun activate(player: Player, booster: Booster): ActivationResult

    /** Activates [booster] for free as the console, as `/boosters activate` from the console does. */
    fun activateAsConsole(booster: Booster): ActivationResult

    fun isBossBarVisible(player: OfflinePlayer): Boolean

    /** Saved per player, as `/boosters bossbar` does; takes effect on the next boss bar update. */
    fun setBossBarVisible(player: OfflinePlayer, visible: Boolean)
}
