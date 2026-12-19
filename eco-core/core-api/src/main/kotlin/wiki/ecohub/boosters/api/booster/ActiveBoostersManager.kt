package wiki.ecohub.boosters.api.booster

import org.bukkit.OfflinePlayer

/** What is running now: time left, who activated it, cancelling, and the queue. */
interface ActiveBoostersManager {
    /** Every active booster. */
    fun getActiveBoosters(): Collection<Booster>

    /** If [booster] is active. */
    fun isActive(booster: Booster): Boolean

    /** 0 when [booster] is not active. */
    fun getSecondsRemaining(booster: Booster): Int

    /** How much of [booster]'s time has passed, from 0 to 1; 0 when it is not active. */
    fun getProgress(booster: Booster): Double

    /**
     * Adds [ticks] to [booster]'s time left, as merging another activation does, without firing an event.
     *
     * @return False when [booster] is not active.
     */
    fun addTime(booster: Booster, ticks: Int): Boolean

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
