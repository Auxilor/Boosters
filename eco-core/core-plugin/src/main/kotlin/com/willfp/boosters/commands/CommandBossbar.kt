package com.willfp.boosters.commands

import com.willfp.boosters.boosters.service.BoosterService
import com.willfp.boosters.boosters.ui.BoosterBossBars
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.toggleSubcommand

internal fun CommandBuilder<CommandSender>.bossbarCommand(boosters: BoosterService, bossBars: BoosterBossBars) {
    toggleSubcommand(
        name = "bossbar",
        permission = "boosters.command.bossbar",
        toggle = boosters.bossBarVisibility,
        enabledKey = "bossbar-enabled",
        disabledKey = "bossbar-disabled"
    ) {
        bossBars.render()
    }
}
