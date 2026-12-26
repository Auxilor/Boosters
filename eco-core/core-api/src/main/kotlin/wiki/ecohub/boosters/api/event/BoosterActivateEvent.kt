package wiki.ecohub.boosters.api.event

import wiki.ecohub.boosters.api.booster.ActivationResult
import wiki.ecohub.boosters.api.booster.Booster
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired when a player or the console activates a booster, after its conditions and the player's
 * amount are checked and before anything changes.
 *
 * [result] is what the activation will do: [ActivationResult.ACTIVATED], [ActivationResult.MERGED]
 * into the active booster, or [ActivationResult.QUEUED] behind its category. [durationTicks] is how
 * long the booster will last after it. Cancelling it leaves the player's boosters untouched.
 */
class BoosterActivateEvent(
    override val booster: Booster,
    /** Null when the console activated it. */
    val activator: Player?,
    /** What the activation will do. */
    val result: ActivationResult,
    /** How long the booster will last after the activation, in ticks. */
    val durationTicks: Long
) : Event(), Cancellable, BoosterEvent {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = HANDLERS

    /** Holds the handler list. */
    companion object {
        private val HANDLERS = HandlerList()

        /** The handlers listening for this event. */
        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
