package wiki.ecohub.boosters.commands

import wiki.ecohub.boosters.api.booster.QueuedBooster
import wiki.ecohub.boosters.boosters.service.ActiveBoosterService
import wiki.ecohub.boosters.boosters.service.BoosterService
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.ui.text.formatClock
import wiki.ecohub.ui.text.formatEco

private const val TICKS_PER_SECOND = 20

internal fun CommandBuilder<CommandSender>.queueCommand(
    boosters: BoosterService,
    active: ActiveBoosterService
) = subcommand(
    name = "queue",
    permission = "boosters.command.queue"
) {
    executes {
        val category = boosters.categoryNamed(argument(0, "requires-category"))
        val player = sender as? Player

        val queued = active.getQueue(category)

        val format = if (queued.isEmpty()) {
            plugin.langYml.getStrings("empty-queue-format")
        } else {
            plugin.langYml.getStrings("queue-format")
        }

        val lines = format.flatMap { line ->
            if (line.contains("%number%")) {
                queued.mapIndexed { index, entry ->
                    line.replace(oldValue = "%number%", newValue = (index + 1).toString())
                        .replace(oldValue = "%booster%", newValue = entry.booster.name)
                        .replace(
                            oldValue = "%time%",
                            newValue = formatClock((entry.durationTicks / TICKS_PER_SECOND).toLong())
                        )
                        .replace(oldValue = "%activator%", newValue = activatorName(plugin, entry))
                        .replace(oldValue = "%category%", newValue = category)
                }
            } else {
                listOf(line.replace(oldValue = "%category%", newValue = category))
            }
        }

        lines.forEach { sender.sendMessage(it.formatEco(player, true)) }
    }

    completes {
        if (args.size == 1) {
            boosters.getCategories()
        } else {
            emptyList()
        }
    }
}

private fun activatorName(plugin: EcoPlugin, entry: QueuedBooster): String {
    val player = entry.queuedBy ?: return plugin.langYml.getFormattedString("console-displayname")

    return player.player?.name ?: PlayerUtils.getSavedDisplayName(player)
}
