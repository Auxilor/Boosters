package com.willfp.boosters.api.booster

import org.bukkit.entity.Player

interface BoostersManager {
    fun getBoosters(): Collection<Booster>

    fun getBooster(id: String): Booster?

    /** Every category some booster is in. */
    fun getCategories(): Set<String>

    /** Uses one of [player]'s [booster]s, as the boosters menu does. */
    fun activate(player: Player, booster: Booster): ActivationResult

    /** Activates [booster] for free as the console, as `/boosters activate` from the console does. */
    fun activateAsConsole(booster: Booster): ActivationResult
}
