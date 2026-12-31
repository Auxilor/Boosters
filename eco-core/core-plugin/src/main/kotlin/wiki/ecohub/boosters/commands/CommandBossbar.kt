package wiki.ecohub.boosters.commands

import wiki.ecohub.boosters.boosters.service.PlayerBoosterService
import wiki.ecohub.boosters.boosters.ui.BoosterBossBars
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
