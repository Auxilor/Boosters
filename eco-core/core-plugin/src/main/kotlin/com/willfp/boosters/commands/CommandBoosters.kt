package com.willfp.boosters.commands

import com.willfp.boosters.BoostersPlugin
import com.willfp.boosters.boosters.Boosters
import com.willfp.boosters.gui.BoosterGUI
import org.bukkit.entity.Player
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand

internal fun BoostersPlugin.boostersCommand() = command(name = "boosters", permission = "boosters.command.boosters") {
    aliases("boost")

    giveCommand()
    reloadSubcommand(
        "boosters.command.reload",
        "count" to { Boosters.values().size }
    )
    cancelCommand()
    activateCommand()
    bossbarCommand()
    queueCommand()

    executes {
        BoosterGUI.open(sender as? Player ?: fail("not-player"))
    }
}
