package wiki.ecohub.boosters.api.booster

import net.kyori.adventure.bossbar.BossBar

/** How a booster's boss bar looks while it is active. */
data class BoosterBossBar(
    /** If the booster shows a boss bar while active. */
    val enabled: Boolean,
    /** Shown instead of the booster name when set; supports `%time_remaining%`. */
    val nameTemplate: String?,
    /** The boss bar's colour. */
    val color: BossBar.Color,
    /** The boss bar's style. */
    val overlay: BossBar.Overlay
)
