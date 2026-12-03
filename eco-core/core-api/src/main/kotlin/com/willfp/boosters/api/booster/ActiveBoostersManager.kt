package com.willfp.boosters.api.booster

import org.bukkit.OfflinePlayer

interface ActiveBoostersManager {
    fun getActiveBoosters(): Collection<Booster>

    fun isActive(booster: Booster): Boolean

    /** 0 when [booster] is not active. */
    fun getSecondsRemaining(booster: Booster): Int

    /** Null when [booster] is not active, or the console activated it. */
    fun getActivator(booster: Booster): OfflinePlayer?

    /**
     * Ends [booster] early, as `/boosters cancel` does, then starts the next queued booster in its category.
     * [silent] skips its expiry effects and sound.
     *
     * @return False when [booster] is not active.
     */
    fun cancel(booster: Booster, silent: Boolean): Boolean

    /** Ends every active booster and clears every queue, as `/boosters cancel all` does. */
    fun cancelAll(silent: Boolean)

    /**
     * Ends every active booster in [category] and clears its queue.
     *
     * @return False when no active booster is in [category].
     */
    fun cancelCategory(category: String, silent: Boolean): Boolean

    /** Boosters waiting for [category] to free up, next first. */
    fun getQueue(category: String): List<QueuedBooster>
}
