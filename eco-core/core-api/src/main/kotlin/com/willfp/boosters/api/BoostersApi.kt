package com.willfp.boosters.api

import com.willfp.boosters.api.booster.BoostersManager
import org.bukkit.Bukkit

interface BoostersApi {
    val boosters: BoostersManager

    companion object {
        @JvmStatic
        fun get(): BoostersApi =
            Bukkit.getServicesManager().load(BoostersApi::class.java) ?: error("Boosters is not enabled")
    }
}
