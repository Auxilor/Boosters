package wiki.ecohub.boosters.api.booster

import org.bukkit.World

/** A booster, loaded from a config file in the `boosters` folder. */
interface Booster {
    /** The booster's ID: its config file name. */
    val id: String

    /** The display name, formatted. */
    val name: String

    /** Boosters sharing a category cannot be active together; later ones queue. */
    val category: String?

    /** Boosters sharing a merge tag add their time together instead of queueing; null for none. */
    val mergeTag: String?

    /** How long one activation lasts, in ticks. */
    val duration: Int

    /** Worlds the booster's effects do not reach. */
    val disabledWorlds: List<String>

    /** If players are warned before the booster runs out. */
    val expiryWarningEnabled: Boolean

    /** How the booster's boss bar looks. */
    val bossBar: BoosterBossBar

    /** Where and how the booster shows in the boosters menu. */
    val menuSlot: BoosterMenuSlot

    /** If the booster's effects do not reach [world]. */
    fun isDisabledIn(world: World): Boolean
}
