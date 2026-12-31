package wiki.ecohub.boosters.boosters.integration

import wiki.ecohub.boosters.boosters.model.BoosterClock
import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.boosters.service.BoosterService
import wiki.ecohub.boosters.boosters.service.state.ActivatedBooster
import wiki.ecohub.boosters.boosters.service.state.BoosterStateStore
import wiki.ecohub.boosters.core.placeholders.PlaceholderSource
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder
import wiki.ecohub.ui.text.formatClock
import wiki.ecohub.ui.text.formatEco

/** `%boosters_<booster>_*%` for each booster, and the `%boosters_active_*%` summaries. */
class BoosterPlaceholders(
    private val boosters: BoosterService,
    private val state: BoosterStateStore
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> =
        boosters.getBoosters().flatMap { placeholdersFor(plugin, it) } + summaryPlaceholders(plugin)

    private fun placeholdersFor(plugin: EcoPlugin, booster: Booster): List<Placeholder> {
        val id = booster.id

        return listOf(
            PlayerlessPlaceholder(plugin, "${id}_info") {
                val active = state.activeOf(booster)

                if (active != null) {
                    plugin.langYml.getString("active-placeholder")
                        .replace(
                            oldValue = "%player%",
                            newValue = activatorName(active) { plugin.langYml.getString("console-displayname") }
                        )
                        .replace(oldValue = "%booster%", newValue = active.booster.name)
                        .formatEco(formatPlaceholders = false)
                } else {
                    plugin.langYml.getString("no-currently-active").formatEco(formatPlaceholders = false)
                }
            },
            PlayerlessPlaceholder(plugin, "${id}_player") {
                val active = state.activeOf(booster)

                if (active == null) "" else activatorName(active) { consoleName(plugin) }
            },
            PlayerlessPlaceholder(plugin, "${id}_incrementer") {
                val active = state.activeOf(booster)

                if (active == null) {
                    ""
                } else {
                    state.incrementer(booster).ifEmpty { activatorName(active) { consoleName(plugin) } }
                }
            },
            PlayerlessPlaceholder(plugin, "${id}_active_name") {
                val active = state.activeOf(booster)

                if (active == null) "" else active.player?.name ?: consoleName(plugin)
            },
            PlayerlessPlaceholder(plugin, "${id}_name") { booster.name },
            PlayerlessPlaceholder(plugin, "${id}_seconds_remaining") { state.secondsLeft(booster).toString() },
            PlayerlessPlaceholder(plugin, "${id}_time_remaining") { BoosterClock.formatHms(state.secondsLeft(booster)) }
        )
    }

    private fun summaryPlaceholders(plugin: EcoPlugin): List<Placeholder> = listOf(
        PlayerlessPlaceholder(plugin, "active_list") {
            val names = state.activeBoosters().map { it.booster.name }

            if (names.isEmpty()) {
                plugin.langYml.getString("no-currently-active-list").formatEco(formatPlaceholders = false)
            } else {
                names.joinToString(", ")
            }
        },
        PlayerlessPlaceholder(plugin, "active_ids_list") {
            val ids = state.activeBoosters().map { it.booster.id }

            if (ids.isEmpty()) {
                plugin.langYml.getString("no-currently-active-ids-list").formatEco(formatPlaceholders = false)
            } else {
                ids.joinToString(",")
            }
        },
        PlayerlessPlaceholder(plugin, "time_remaining") {
            val first = state.activeBoosters().firstOrNull()

            if (first == null) "00:00:00" else formatClock(state.secondsLeft(first.booster).toLong())
        }
    )

    private fun activatorName(active: ActivatedBooster, console: () -> String): String =
        active.player?.let { PlayerUtils.getSavedDisplayName(it) } ?: console()

    private fun consoleName(plugin: EcoPlugin): String =
        plugin.langYml.getString("console-displayname").formatEco(formatPlaceholders = false)
}
