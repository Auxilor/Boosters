package com.willfp.boosters.api.booster

import net.kyori.adventure.bossbar.BossBar

/** How a booster's boss bar looks while it is active. */
data class BoosterBossBar(
    val enabled: Boolean,
    /** Shown instead of the booster name when set; supports `%time_remaining%`. */
    val nameTemplate: String?,
    val color: BossBar.Color,
    val overlay: BossBar.Overlay
)
