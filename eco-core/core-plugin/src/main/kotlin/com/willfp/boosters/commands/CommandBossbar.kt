package com.willfp.boosters.commands

import com.willfp.boosters.boosters.service.PlayerBoosterService
import com.willfp.boosters.boosters.ui.BoosterBossBars
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.toggleSubcommand

internal fun CommandBuilder<CommandSender>.bossbarCommand(players: PlayerBoosterService, bossBars: BoosterBossBars) {
    toggleSubcommand(
        name = "bossbar",
        permission = "boosters.command.bossbar",
        toggle = players.bossBarVisibility,
        enabledKey = "bossbar-enabled",
        disabledKey = "bossbar-disabled"
    ) {
        bossBars.render()
    }
}
