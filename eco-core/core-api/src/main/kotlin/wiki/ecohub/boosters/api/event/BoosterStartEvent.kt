package wiki.ecohub.boosters.api.event

import wiki.ecohub.boosters.api.booster.Booster
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a booster becomes active, on activation or when it comes off the queue.
 * Not fired when an activation merges into a booster that is already active.
 */
class BoosterStartEvent(
    override val booster: Booster,
    /** Null when the console activated it. */
    val activator: OfflinePlayer?,
    /** How long the booster lasts, in ticks. */
    val durationTicks: Long,
    /** If the booster came off the queue rather than being activated directly. */
    val fromQueue: Boolean
) : Event(), BoosterEvent {
    override fun getHandlers(): HandlerList = HANDLERS

    /** Holds the handler list. */
    companion object {
        private val HANDLERS = HandlerList()

        /** The handlers listening for this event. */
        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
