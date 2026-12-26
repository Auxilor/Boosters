package wiki.ecohub.boosters.api.booster

import org.bukkit.OfflinePlayer

/** A booster waiting for its category to free up. */
interface QueuedBooster {
    /** The queued booster. */
    val booster: Booster

    /** How long it lasts once it starts, in ticks; queued activations of the same booster add up. */
    val durationTicks: Int

    /** Null when the console queued it. */
    val queuedBy: OfflinePlayer?
}
