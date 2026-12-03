package com.willfp.boosters.api.booster

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

interface BoostersManager {
    fun getBoosters(): Collection<Booster>

    fun getBooster(id: String): Booster?

    fun getActiveBoosters(): Collection<Booster>

    /** How many of [booster] [player] owns and can activate. */
    fun getAmount(player: OfflinePlayer, booster: Booster): Int

    fun giveBoosters(player: OfflinePlayer, booster: Booster, amount: Int)

    /** Uses one of [player]'s [booster]s, as the boosters menu does. */
    fun activate(player: Player, booster: Booster): ActivationResult
}
