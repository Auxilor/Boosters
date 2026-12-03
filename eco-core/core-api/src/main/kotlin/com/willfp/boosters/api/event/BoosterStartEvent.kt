package com.willfp.boosters.api.event

import com.willfp.boosters.api.booster.Booster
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
    val durationTicks: Long,
    val fromQueue: Boolean
) : Event(), BoosterEvent {
    override fun getHandlers(): HandlerList = HANDLERS

    companion object {
        private val HANDLERS = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
