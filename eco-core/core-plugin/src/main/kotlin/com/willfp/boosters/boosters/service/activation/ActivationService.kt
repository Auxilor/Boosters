package com.willfp.boosters.boosters.service.activation

import com.willfp.boosters.api.booster.ActivationResult
import com.willfp.boosters.api.event.BoosterActivateEvent
import com.willfp.boosters.api.event.BoosterStartEvent
import com.willfp.boosters.boosters.integration.BoosterSettings
import com.willfp.boosters.boosters.model.ActivationOutcome
import com.willfp.boosters.boosters.model.ActivationPlan
import com.willfp.boosters.boosters.model.QueueEntry
import com.willfp.boosters.boosters.service.Booster
import com.willfp.boosters.boosters.service.queue.BoosterQueueService
import com.willfp.boosters.boosters.service.queue.QueuedBooster
import com.willfp.boosters.boosters.service.state.ActivatedBooster
import com.willfp.boosters.boosters.service.state.BoosterStateStore
import com.willfp.boosters.boosters.service.state.PlayerBoosterStore
import com.willfp.boosters.core.event.EventDispatcher
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.holder.EmptyProvidedHolder
import wiki.ecohub.ui.text.formatClock
import java.util.UUID

/** Activates boosters: straight away, merged into an active one, or queued behind its category. */
class ActivationService(
    private val state: BoosterStateStore,
    private val players: PlayerBoosterStore,
    private val queue: BoosterQueueService,
    private val effects: BoosterEffectRunner,
    private val settings: BoosterSettings,
    private val events: EventDispatcher
) {
    /** Uses one of [player]'s boosters. */
    fun activate(player: Player, booster: Booster): BoosterActivationResult = synchronized(state.lock) {
        val amount = players.amount(player, booster)

        val refusal = when {
            amount <= 0 -> ActivationResult.INSUFFICIENT_AMOUNT
            !booster.rules.activationConditions.areMet(player.toDispatcher(), EmptyProvidedHolder) ->
                ActivationResult.DENIED_CONDITIONS

            else -> null
        }

        val planned = plan(booster)

        if (refusal != null || !events.dispatch(planned.event(player))) {
            return BoosterActivationResult(refusal ?: ActivationResult.CANCELLED, -1)
        }

        players.setAmount(player, booster, amount - 1)
        enqueueIfQueued(planned, player.uniqueId)

        val chains = booster.chains.forOutcome(planned.plan.outcome)
        val placeholders = placeholders(player.name, planned.plan.durationTicks)

        apply(planned, ActivatedBooster(booster, player.uniqueId), player.name)
        chains.global?.let { effects.runGlobally(it, placeholders) }
        chains.perPlayer?.let { effects.runForAudience(booster, it, placeholders) }

        planned.result()
    }

    /** Activates [booster] for free, as the console. */
    fun activateAsConsole(booster: Booster): BoosterActivationResult = synchronized(state.lock) {
        val planned = plan(booster)

        if (!events.dispatch(planned.event(null))) {
            return BoosterActivationResult(ActivationResult.CANCELLED, -1)
        }

        enqueueIfQueued(planned, QueueEntry.CONSOLE)

        val consoleName = settings.consoleName
        val chains = booster.chains.forOutcome(planned.plan.outcome)
        val placeholders = placeholders(consoleName, planned.plan.durationTicks)

        chains.perPlayer?.let { effects.runForAudience(booster, it, placeholders) }
        apply(planned, ActivatedBooster(booster, null), consoleName)
        chains.global?.let { effects.runGlobally(it, placeholders) }

        planned.result()
    }

    /** Activates the next booster from the queue, credited to whoever queued it. */
    fun activateQueued(queued: QueuedBooster): Unit = synchronized(state.lock) {
        val booster = queued.booster
        val isConsole = queued.activator == QueueEntry.CONSOLE
        val activator = if (isConsole) null else Bukkit.getOfflinePlayer(queued.activator)
        val activatorName = activator?.let { it.player?.name ?: PlayerUtils.getSavedDisplayName(it) }
            ?: settings.consoleName
        val placeholders = placeholders(activatorName, queued.duration.toLong())

        booster.chains.activation.perPlayer?.let { effects.runForAudience(booster, it, placeholders) }
        booster.chains.activation.global?.let { effects.runGlobally(it, placeholders) }
        state.activate(ActivatedBooster(booster, activator?.uniqueId), queued.duration)
        settings.activateSound?.let { effects.playToAudience(booster, it) }
        events.dispatch(BoosterStartEvent(booster, activator, queued.duration.toLong(), fromQueue = true))
    }

    private fun plan(booster: Booster): PlannedActivation {
        val mergeTarget = state.activeBoosters().firstOrNull { it.booster.canBeMerged(booster) }?.booster
        val isBlocked = state.activeBoosters().any { it.booster.isCategorizedWith(booster) }

        val plan = ActivationPlan.decide(
            durationTicks = booster.duration,
            mergeSecondsLeft = mergeTarget?.let { state.secondsLeft(it) },
            isBlocked = isBlocked,
            queueMergeTicks = { queue.mergeTicks(booster) }
        )

        return PlannedActivation(booster, plan, mergeTarget)
    }

    private fun enqueueIfQueued(planned: PlannedActivation, activator: UUID) {
        if (planned.result().result == ActivationResult.QUEUED) {
            queue.add(planned.booster, activator)
        }
    }

    private fun apply(planned: PlannedActivation, activated: ActivatedBooster, activatorName: String) {
        val booster = planned.booster
        val mergeTarget = planned.mergeTarget

        when {
            planned.plan.outcome == ActivationOutcome.ACTIVATE -> {
                state.activate(activated)
                settings.activateSound?.let { effects.playToAudience(booster, it) }
                events.dispatch(
                    BoosterStartEvent(booster, activated.player, booster.duration.toLong(), fromQueue = false)
                )
            }

            planned.plan.outcome == ActivationOutcome.MERGE && mergeTarget != null -> {
                state.increase(mergeTarget, booster.duration, activatorName)
                settings.incrementSound?.let { effects.playToAudience(booster, it) }
            }

            else -> {}
        }
    }

    private fun placeholders(activatorName: String, durationTicks: Long): List<NamedValue> = listOf(
        NamedValue(identifier = "activator", value = activatorName),
        NamedValue(identifier = "time", value = formatClock((durationTicks.toInt() / TICKS_PER_SECOND).toLong()))
    )

    private companion object {
        const val TICKS_PER_SECOND = 20
    }
}

/** A decided activation, with the active booster it merges into when it merges. */
private class PlannedActivation(
    val booster: Booster,
    val plan: ActivationPlan,
    val mergeTarget: Booster?
) {
    fun result() = BoosterActivationResult(
        when (plan.outcome) {
            ActivationOutcome.ACTIVATE -> ActivationResult.ACTIVATED
            ActivationOutcome.MERGE -> ActivationResult.MERGED
            ActivationOutcome.QUEUE, ActivationOutcome.QUEUE_MERGE -> ActivationResult.QUEUED
        },
        plan.durationTicks
    )

    fun event(activator: Player?) = BoosterActivateEvent(booster, activator, result().result, plan.durationTicks)
}

class BoosterActivationResult(
    val result: ActivationResult,
    /** Ticks the booster lasts after this activation, or -1 when it was refused. */
    val duration: Long
)
