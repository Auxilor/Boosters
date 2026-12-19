package wiki.ecohub.boosters.commands

import wiki.ecohub.boosters.boosters.ui.BoosterBossBars
import wiki.ecohub.boosters.boosters.ui.BoosterGUI
import org.bukkit.entity.Player
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.boostersCommand(
    services: BoosterCommandServices,
    gui: BoosterGUI,
    bossBars: BoosterBossBars
) = command(name = "boosters", permission = "boosters.command.boosters") {
    val boosters = services.boosters
    val active = services.active

    aliases("boost")

    giveCommand(boosters, services.players)
    reloadSubcommand(
        "boosters.command.reload",
        "count" to { boosters.getBoosters().size }
    )
    cancelCommand(boosters, active)
    activateCommand(boosters, services.activation)
    bossbarCommand(services.players, bossBars)
    queueCommand(boosters, active)

    executes {
        gui.open(sender as? Player ?: fail("not-player"))
    }
}
