package com.willfp.boosters.commands

import com.willfp.boosters.boosters.service.BoosterService
import com.willfp.boosters.boosters.service.expiry.ExpiryService
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext

private val modes = listOf("all", "booster", "category")

private val silentCompletions = listOf("silent")

private const val SILENT_ARGS = 3

internal fun CommandBuilder<CommandSender>.cancelCommand(
    expiry: ExpiryService,
    boosters: BoosterService
) = subcommand(
    name = "cancel",
    permission = "boosters.command.cancel"
) {
    executes {
        when (argument(0, "cancel-usage").lowercase()) {
            "all" -> {
                expiry.cancelAll(isSilent(1))
            }
            "booster" -> {
                val boosterId = argument(1, "requires-booster").lowercase()
                if (!expiry.cancelBooster(boosterId, isSilent(2))) {
                    fail("invalid-active-booster")
                }
            }

            "category" -> {
                val categoryId = argument(1, "requires-category").lowercase()
                if (!expiry.cancelCategory(categoryId, isSilent(2))) {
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
            args.size == 2 -> secondArgCompletions(boosters, args[0].lowercase())
            args.size == SILENT_ARGS && args[0].lowercase() in listOf("booster", "category") -> silentCompletions
            else -> emptyList()
        }
    }
}

private fun secondArgCompletions(boosters: BoosterService, mode: String): List<String> = when (mode) {
    "all" -> silentCompletions
    "booster" -> boosters.getActiveBoosters().map { it.id }
    "category" -> boosters.getActiveBoosters().mapNotNull { it.category }.distinct()
    else -> emptyList()
}

private fun CommandContext<CommandSender>.isSilent(index: Int): Boolean =
    args.getOrNull(index)?.equals("silent", true) == true
