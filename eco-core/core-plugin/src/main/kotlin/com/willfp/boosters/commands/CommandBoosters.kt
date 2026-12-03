package com.willfp.boosters.commands

import com.willfp.boosters.boosters.service.BoosterService
import com.willfp.boosters.boosters.service.activation.ActivationService
import com.willfp.boosters.boosters.service.expiry.ExpiryService
import com.willfp.boosters.boosters.ui.BoosterBossBars
import com.willfp.boosters.boosters.ui.BoosterGUI
import org.bukkit.entity.Player
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.boostersCommand(
    boosters: BoosterService,
    activation: ActivationService,
    expiry: ExpiryService,
    gui: BoosterGUI,
    bossBars: BoosterBossBars
) = command(name = "boosters", permission = "boosters.command.boosters") {
    aliases("boost")

    giveCommand(boosters)
    reloadSubcommand(
        "boosters.command.reload",
        "count" to { boosters.getBoosters().size }
    )
    cancelCommand(expiry, boosters)
    activateCommand(boosters, activation)
    bossbarCommand(boosters, bossBars)
    queueCommand(boosters)

    executes {
        gui.open(sender as? Player ?: fail("not-player"))
    }
}
