package com.willfp.boosters.api.booster

import org.bukkit.World

interface Booster {
    val id: String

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

    val bossBar: BoosterBossBar

    val menuSlot: BoosterMenuSlot

    /** If the booster's effects do not reach [world]. */
    fun isDisabledIn(world: World): Boolean
}
