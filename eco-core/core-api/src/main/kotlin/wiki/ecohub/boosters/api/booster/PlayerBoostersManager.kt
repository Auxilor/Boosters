package wiki.ecohub.boosters.api.booster

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** The boosters each player owns, and their settings. */
interface PlayerBoostersManager {
    /** How many of [booster] [player] owns and can activate. */
    fun getAmount(player: OfflinePlayer, booster: Booster): Int

    /** Sets how many of [booster] [player] owns. */
    fun setAmount(player: OfflinePlayer, booster: Booster, amount: Int)

    /** Gives [player] [amount] more of [booster]. */
    fun giveBoosters(player: OfflinePlayer, booster: Booster, amount: Int)

    /** If [player] meets [booster]'s activation conditions; ignores how many they own. */
    fun meetsConditions(player: Player, booster: Booster): Boolean

    /** If [player] sees booster boss bars, as toggled by `/boosters bossbar`. */
    fun isBossBarVisible(player: OfflinePlayer): Boolean

    /** Saved per player, as `/boosters bossbar` does; takes effect on the next boss bar update. */
    fun setBossBarVisible(player: OfflinePlayer, visible: Boolean)
}
