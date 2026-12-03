package com.willfp.boosters.api

import com.willfp.boosters.api.booster.ActiveBoostersManager
import com.willfp.boosters.api.booster.BoostersManager
import org.bukkit.Bukkit

interface BoostersApi {
    /** Every booster, what players own, and activating them. */
    val boosters: BoostersManager

    /** What is running now: time left, who activated it, cancelling, and the queue. */
    val active: ActiveBoostersManager

    companion object {
        @JvmStatic
        fun get(): BoostersApi =
            Bukkit.getServicesManager().load(BoostersApi::class.java) ?: error("Boosters is not enabled")
    }
}
