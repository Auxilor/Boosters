package wiki.ecohub.boosters.commands

import wiki.ecohub.boosters.boosters.service.BoosterService
import wiki.ecohub.boosters.boosters.service.PlayerBoosterService
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.player.findKnownPlayer
import wiki.ecohub.ui.text.StringUtils

private val amountCompletions = listOf("1", "2", "3", "4", "5", "10")

private const val AMOUNT_ARGS = 3

internal fun CommandBuilder<CommandSender>.giveCommand(
    boosters: BoosterService,
    players: PlayerBoosterService
) = subcommand(
    name = "give",
    permission = "boosters.command.give"
) {
    executes {
        val playerName = argument(0, "requires-player")
        val booster = argument(index = 1, missingKey = "requires-booster", invalidKey = "invalid-booster") {
            boosters.getBooster(it.lowercase())
        }
        val amount = intOrDefault(index = 2, default = 1)

        val player = findKnownPlayer(playerName) ?: fail("invalid-player")

        players.giveBoosters(player, booster, amount)

        sender.sendMessage(
            plugin.langYml.getMessage("gave-booster", StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
                .replace(oldValue = "%player%", newValue = player.name ?: playerName)
                .replace(oldValue = "%booster%", newValue = booster.name)
                .replace(oldValue = "%amount%", newValue = amount.toString())
        )
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> boosters.getBoosters().map { it.id }
            AMOUNT_ARGS -> amountCompletions
            else -> emptyList()
        }
    }
}
