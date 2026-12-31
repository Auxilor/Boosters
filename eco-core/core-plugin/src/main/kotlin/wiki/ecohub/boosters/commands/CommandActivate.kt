package wiki.ecohub.boosters.commands

import wiki.ecohub.boosters.boosters.service.BoosterService
import wiki.ecohub.boosters.boosters.service.activation.ActivationService
import wiki.ecohub.boosters.boosters.ui.langKey
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.ui.text.formatClock

private const val TICKS_PER_SECOND = 20

internal fun CommandBuilder<CommandSender>.activateCommand(
    boosters: BoosterService,
    activation: ActivationService
) = subcommand(
    name = "activate",
    permission = "boosters.command.activate"
) {
    executes {
        val booster = argument(index = 0, missingKey = "requires-booster", invalidKey = "invalid-booster") {
            boosters.getBooster(it.lowercase())
        }
        val player = sender as? Player

        val result = if (player == null) {
            activation.activateAsConsole(booster)
        } else {
            activation.activate(player, booster)
        }

        val langKey = result.result.langKey

        if (langKey != null) {
            reply(
                langKey,
                "booster" to booster.name,
                "duration" to formatClock((result.duration.toInt() / TICKS_PER_SECOND).toLong())
            )
        }
    }

    completes {
        if (args.size == 1) {
            boosters.getBoosters().map { it.id }
        } else {
            emptyList()
        }
    }
}
