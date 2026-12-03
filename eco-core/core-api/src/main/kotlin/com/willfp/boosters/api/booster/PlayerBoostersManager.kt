package com.willfp.boosters.api.booster

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** The boosters each player owns, and their settings. */
interface PlayerBoostersManager {
    /** How many of [booster] [player] owns and can activate. */
    fun getAmount(player: OfflinePlayer, booster: Booster): Int

    fun setAmount(player: OfflinePlayer, booster: Booster, amount: Int)

    fun giveBoosters(player: OfflinePlayer, booster: Booster, amount: Int)

    /** If [player] meets [booster]'s activation conditions; ignores how many they own. */
    fun meetsConditions(player: Player, booster: Booster): Boolean

    fun isBossBarVisible(player: OfflinePlayer): Boolean

    /** Saved per player, as `/boosters bossbar` does; takes effect on the next boss bar update. */
    fun setBossBarVisible(player: OfflinePlayer, visible: Boolean)
}
