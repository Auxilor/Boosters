package wiki.ecohub.boosters.api.event

import wiki.ecohub.boosters.api.booster.Booster
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/** Fired after a booster stops being active, before the next queued booster in its category starts. */
class BoosterExpireEvent(
    override val booster: Booster,
    /** Why the booster stopped being active. */
    val reason: Reason
) : Event(), BoosterEvent {
    /** Why a booster stopped being active. */
    enum class Reason {
        /** Its time ran out. */
        EXPIRED,

        /** `/boosters cancel` ended it early. */
        CANCELLED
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
