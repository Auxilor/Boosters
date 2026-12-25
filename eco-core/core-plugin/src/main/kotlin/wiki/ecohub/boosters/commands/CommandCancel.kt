package wiki.ecohub.boosters.commands

import wiki.ecohub.boosters.boosters.service.ActiveBoosterService
import wiki.ecohub.boosters.boosters.service.BoosterService
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext

private val modes = listOf("all", "booster", "category")

private val silentCompletions = listOf("silent")

private const val SILENT_ARGS = 3

internal fun CommandBuilder<CommandSender>.cancelCommand(
    boosters: BoosterService,
    active: ActiveBoosterService
) = subcommand(
    name = "cancel",
    permission = "boosters.command.cancel"
) {
    executes {
        when (argument(0, "cancel-usage").lowercase()) {
            "all" -> {
                active.cancelAll(isSilent(1))
            }
            "booster" -> {
                val boosterId = argument(1, "requires-booster").lowercase()
                if (boosters.getBooster(boosterId)?.let { active.cancel(it, isSilent(2)) } != true) {
                    fail("invalid-active-booster")
                }
            }

            "category" -> {
                val categoryId = boosters.categoryNamed(argument(1, "requires-category"))
                if (!active.cancelCategory(categoryId, isSilent(2))) {
                    fail("invalid-active-category")
                }
            }

            else -> {
                fail("invalid-command")
            }
        }

        reply("cancelled")
    }

    completes {
        when {
            args.size == 1 -> modes
            args.size == 2 -> secondArgCompletions(active, args[0].lowercase())
            args.size == SILENT_ARGS && args[0].lowercase() in listOf("booster", "category") -> silentCompletions
            else -> emptyList()
        }
    }
}

private fun secondArgCompletions(active: ActiveBoosterService, mode: String): List<String> = when (mode) {
    "all" -> silentCompletions
    "booster" -> active.getActiveBoosters().map { it.id }
    "category" -> active.getActiveBoosters().mapNotNull { it.category }.distinct()
    else -> emptyList()
}

private fun CommandContext<CommandSender>.isSilent(index: Int): Boolean =
    args.getOrNull(index)?.equals("silent", true) == true
