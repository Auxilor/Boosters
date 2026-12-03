package com.willfp.boosters.api.event

import com.willfp.boosters.api.booster.Booster
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/** Fired after a booster stops being active, before the next queued booster in its category starts. */
class BoosterExpireEvent(
    override val booster: Booster,
    val reason: Reason
) : Event(), BoosterEvent {
    enum class Reason {
        /** Its time ran out. */
        EXPIRED,

        /** `/boosters cancel` ended it early. */
        CANCELLED
    }

    override fun getHandlers(): HandlerList = HANDLERS

    companion object {
        private val HANDLERS = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
