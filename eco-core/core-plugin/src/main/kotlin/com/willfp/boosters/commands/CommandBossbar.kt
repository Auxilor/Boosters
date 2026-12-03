package com.willfp.boosters.commands

import com.willfp.boosters.bossBarManager
import com.willfp.boosters.bossBarVisibility
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.toggleSubcommand

internal fun CommandBuilder<CommandSender>.bossbarCommand() {
    toggleSubcommand(
        name = "bossbar",
        permission = "boosters.command.bossbar",
        toggle = bossBarVisibility,
        enabledKey = "bossbar-enabled",
        disabledKey = "bossbar-disabled"
    ) {
        bossBarManager.render()
    }
}
