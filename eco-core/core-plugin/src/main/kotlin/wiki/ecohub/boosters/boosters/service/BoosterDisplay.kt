package wiki.ecohub.boosters.boosters.service

import net.kyori.adventure.bossbar.BossBar

class BoosterDisplay(
    val name: String,
    val bossBar: BossBarSettings,
    val gui: GuiSlotSettings
)

class BossBarSettings(
    val enabled: Boolean,
    /** Shown instead of the booster name when set; supports `%time_remaining%`. */
    val nameTemplate: String?,
    val color: BossBar.Color,
    val style: BossBar.Overlay
)

class GuiSlotSettings(
    val item: String,
    /** Formatted on every read, so placeholders in it stay current. */
    val name: () -> String,
    val lore: List<String>,
    val row: Int,
    val column: Int,
    val page: Int
)
