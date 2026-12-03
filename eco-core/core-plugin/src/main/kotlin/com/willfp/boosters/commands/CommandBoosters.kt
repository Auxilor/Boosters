package com.willfp.boosters.commands

import com.willfp.boosters.boosters.service.ActiveBoosterService
import com.willfp.boosters.boosters.service.BoosterService
import com.willfp.boosters.boosters.service.activation.ActivationService
import com.willfp.boosters.boosters.ui.BoosterBossBars
import com.willfp.boosters.boosters.ui.BoosterGUI
import org.bukkit.entity.Player
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.boostersCommand(
    boosters: BoosterService,
    active: ActiveBoosterService,
    activation: ActivationService,
    gui: BoosterGUI,
    bossBars: BoosterBossBars
) = command(name = "boosters", permission = "boosters.command.boosters") {
    aliases("boost")

    giveCommand(boosters)
    reloadSubcommand(
        "boosters.command.reload",
        "count" to { boosters.getBoosters().size }
    )
    cancelCommand(boosters, active)
    activateCommand(boosters, activation)
    bossbarCommand(boosters, bossBars)
    queueCommand(boosters, active)

    executes {
        gui.open(sender as? Player ?: fail("not-player"))
    }
}
