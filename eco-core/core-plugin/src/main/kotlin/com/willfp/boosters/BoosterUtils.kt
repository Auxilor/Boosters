@file:JvmName("BoosterUtils")

package com.willfp.boosters

import com.willfp.boosters.boosters.ActivatedBooster
import com.willfp.boosters.boosters.ActivationResult
import com.willfp.boosters.boosters.Booster
import com.willfp.boosters.boosters.BoosterActivationResult
import com.willfp.boosters.boosters.BoosterQueue
import com.willfp.boosters.boosters.Boosters
import com.willfp.boosters.boosters.activateBooster
import com.willfp.boosters.boosters.activeBoosters
import com.willfp.boosters.boosters.boosterLock
import com.willfp.boosters.boosters.increaseBooster
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.Server
import org.bukkit.entity.Player
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.game.entity.player.PlayerToggle
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.entity.player.asAudience
import wiki.ecohub.game.entity.player.profile
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.holder.EmptyProvidedHolder
import wiki.ecohub.rules.holder.GlobalDispatcher
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.text.formatEco
import wiki.ecohub.ui.text.toComponent
import java.util.UUID

private val bossBarVisibilityDataKey = PersistentDataKey(
    plugin.namespacedKeyFactory.create("bossbar-visible"),
    PersistentDataKeyType.INT,
    1
)

val OfflinePlayer.boosters: List<Booster>
    get() {
        val found = mutableListOf<Booster>()

        for (booster in Boosters.values()) {
            val amount = this.profile.read(booster.ownedDataKey)
            repeat(amount) {
                found.add(booster)
            }
        }

        return found
    }

val serverUUID = UUID.fromString("00000fff-0000-0000-0000-000000000000")

/**
 * Trigger a chain a single time, server-wide, rather than once per online player.
 *
 * Runs under [GlobalDispatcher], which has no player attached, so %player% resolves
 * to empty and player-scoped effects (send_message, give_item, ...) will not run.
 */
private fun Chain?.triggerGlobally(vararg placeholders: NamedValue) {
    val chain = this ?: return

    val dispatched = TriggerData().dispatch(GlobalDispatcher)

    for (placeholder in placeholders) {
        dispatched.addPlaceholder(placeholder)
    }

    chain.trigger(dispatched)
}

fun Booster.runExpiryEffects() {
    audience.forEach { player ->
        player.runOwned(plugin) {
            this.expiryEffects?.trigger(player.toDispatcher())
            expireSound?.playTo(player)
        }
    }

    this.globalExpiryEffects.triggerGlobally()
}

fun OfflinePlayer.getAmountOfBooster(booster: Booster): Int {
    return this.profile.read(booster.ownedDataKey)
}

fun OfflinePlayer.setAmountOfBooster(booster: Booster, amount: Int) {
    this.profile.write(booster.ownedDataKey, amount)
}

fun OfflinePlayer.incrementBoosters(booster: Booster, amount: Int) {
    this.setAmountOfBooster(booster, this.getAmountOfBooster(booster) + amount)
}

val consoleName: String
    get() = plugin.langYml
        .getFormattedString("console-displayname")
        .formatEco(formatPlaceholders = false)

val activateSound
    get() = PlayableSound.create(plugin.configYml.getSubsection("sounds.activate"))

val incrementSound
    get() = PlayableSound.create(plugin.configYml.getSubsection("sounds.increment"))

val expireSound
    get() = PlayableSound.create(plugin.configYml.getSubsection("sounds.expire"))

val expiryWarningSound
    get() = PlayableSound.create(plugin.configYml.getSubsection("sounds.expiry-warning"))

val expiryWarningIntervals: List<Int>
    get() = plugin.configYml.getInts("expiry-warning-intervals")

fun Booster.runExpiryWarning() {
    val actionBar = plugin.configYml.getBool("expiry-warning-action-bar")

    val raw = if (actionBar) {
        // No prefix in the action bar - it looks cramped in the HUD.
        plugin.langYml.getString("messages.expiry-warning")
    } else {
        plugin.langYml.getMessage("expiry-warning")
    }

    val text = raw
        .replace("%booster%", this.name)
        .replace("%time%", this.getFormattedTimeLeft())
        .formatEco(formatPlaceholders = false)

    for (player in audience) {
        player.runOwned(plugin) {
            if (actionBar) {
                player.asAudience().sendActionBar(text.toComponent())
            } else {
                player.sendMessage(text)
            }

            expiryWarningSound?.playTo(player)
        }
    }
}

fun Server.activateBoosterConsole(booster: Booster): BoosterActivationResult = synchronized(boosterLock) {
    var effects: Chain?
    var globalEffects: Chain?
    var status: ActivationResult
    var newTime = booster.duration.toLong()

    val toMergeWith = Bukkit.getServer().activeBoosters.firstOrNull { it.booster.canBeMerged(booster) }
    val blocking = Bukkit.getServer().activeBoosters.firstOrNull { it.booster.isCategorizedWith(booster) }

    if (toMergeWith != null) {
        effects = booster.incrementEffects
        globalEffects = booster.globalIncrementEffects
        newTime += toMergeWith.booster.secondsLeft * 20
        status = ActivationResult.MERGED
    } else if (blocking != null) {
        val isQueueMerge = BoosterQueue.shouldMergeInQueue(booster)

        effects = if (isQueueMerge > 0) booster.queueIncrementEffects else booster.queueEffects
        globalEffects = if (isQueueMerge > 0) booster.globalQueueIncrementEffects else booster.globalQueueEffects
        status = ActivationResult.QUEUED

        if (isQueueMerge > 0) {
            newTime += isQueueMerge
        }

        BoosterQueue.addBooster(booster, this.consoleSender)
    } else {
        status = ActivationResult.ACTIVATED
        effects = booster.activationEffects
        globalEffects = booster.globalActivationEffects
    }

    booster.audience.forEach { target ->
        target.runOwned(plugin) {
            effects?.trigger(
                TriggerData(player = target)
                    .dispatch(target.toDispatcher())
                    .apply {
                        addPlaceholder(NamedValue("activator", consoleName))
                        addPlaceholder(NamedValue("time", booster.getFormattedTimeLeft(newTime.toInt() / 20)))
                    }
            )
        }
    }

    when (status) {
        ActivationResult.ACTIVATED -> {
            this.activateBooster(ActivatedBooster(booster, null))

            for (player in booster.audience) {
                player.runOwned(plugin) { activateSound?.playTo(player) }
            }
        }

        ActivationResult.MERGED -> {
            Bukkit.getServer().increaseBooster(toMergeWith!!.booster, booster.duration, consoleName)

            for (player in booster.audience) {
                player.runOwned(plugin) { incrementSound?.playTo(player) }
            }
        }

        ActivationResult.QUEUED, ActivationResult.DENIED_CONDITIONS, ActivationResult.INSUFFICIENT_AMOUNT -> {}
    }

    globalEffects.triggerGlobally(
        NamedValue("activator", consoleName),
        NamedValue("time", booster.getFormattedTimeLeft(newTime.toInt() / 20))
    )

    return BoosterActivationResult(status, newTime)
}

fun Server.incrementBoosterConsole(booster: Booster): Unit = synchronized(boosterLock) {
    booster.audience.forEach { target ->
        target.runOwned(plugin) {
            booster.incrementEffects?.trigger(
                TriggerData(player = target)
                    .dispatch(target.toDispatcher())
                    .apply { addPlaceholder(NamedValue("activator", consoleName)) }
            )
        }
    }

    Bukkit.getServer().increaseBooster(booster, incrementer = consoleName)

    booster.globalIncrementEffects.triggerGlobally(
        NamedValue("activator", consoleName)
    )

    for (player in booster.audience) {
        player.runOwned(plugin) { incrementSound?.playTo(player) }
    }
}

fun Player.activateBooster(booster: Booster): BoosterActivationResult = synchronized(boosterLock) {
    val amount = this.getAmountOfBooster(booster)

    if (amount <= 0) {
        return BoosterActivationResult(ActivationResult.INSUFFICIENT_AMOUNT, -1)
    }

    val activationConditions = booster.activationConditions

    if (!activationConditions.areMet(this.toDispatcher(), EmptyProvidedHolder)) {
        return BoosterActivationResult(ActivationResult.DENIED_CONDITIONS, -1)
    }

    this.setAmountOfBooster(booster, amount - 1)

    var effects: Chain?
    var globalEffects: Chain?
    var status: ActivationResult
    var newTime = booster.duration.toLong()

    val toMergeWith = Bukkit.getServer().activeBoosters.firstOrNull { it.booster.canBeMerged(booster) }
    val blocking = Bukkit.getServer().activeBoosters.firstOrNull { it.booster.isCategorizedWith(booster) }

    if (toMergeWith != null) {
        effects = booster.incrementEffects
        globalEffects = booster.globalIncrementEffects
        newTime += toMergeWith.booster.secondsLeft * 20
        status = ActivationResult.MERGED
    } else if (blocking != null) {
        val isQueueMerge = BoosterQueue.shouldMergeInQueue(booster)

        effects = if (isQueueMerge > 0) booster.queueIncrementEffects else booster.queueEffects
        globalEffects = if (isQueueMerge > 0) booster.globalQueueIncrementEffects else booster.globalQueueEffects
        status = ActivationResult.QUEUED

        if (isQueueMerge > 0) {
            newTime += isQueueMerge
        }

        BoosterQueue.addBooster(booster, this)
    } else {
        status = ActivationResult.ACTIVATED
        effects = booster.activationEffects
        globalEffects = booster.globalActivationEffects
    }

    if (status == ActivationResult.ACTIVATED) {
        Bukkit.getServer().activateBooster(ActivatedBooster(booster, this.uniqueId))

        for (player in booster.audience) {
            player.runOwned(plugin) { activateSound?.playTo(player) }
        }
    } else if (status == ActivationResult.MERGED) {
        Bukkit.getServer().increaseBooster(toMergeWith!!.booster, booster.duration, this.name)

        for (player in booster.audience) {
            player.runOwned(plugin) { incrementSound?.playTo(player) }
        }
    }

    globalEffects.triggerGlobally(
        NamedValue("activator", this.name),
        NamedValue("time", booster.getFormattedTimeLeft(newTime.toInt() / 20))
    )

    if (effects != null) {
        booster.audience.forEach { target ->
            target.runOwned(plugin) {
                val dispatched = TriggerData(player = target)
                    .dispatch(target.toDispatcher())

                dispatched.addPlaceholder(NamedValue("activator", this.name))
                dispatched.addPlaceholder(NamedValue("time", booster.getFormattedTimeLeft(newTime.toInt() / 20)))

                effects.trigger(dispatched)
            }
        }
    }

    return BoosterActivationResult(status, newTime)
}

fun OfflinePlayer.activateQueuedBooster(booster: Booster, time: Long): Unit = synchronized(boosterLock) {
    val player = this.player

    if (booster.activationEffects != null) {
        booster.audience.forEach { target ->
            target.runOwned(plugin) {
                val dispatched = TriggerData(player = target)
                    .dispatch(target.toDispatcher())

                dispatched.addPlaceholder(
                    NamedValue("activator", player?.name ?: PlayerUtils.getSavedDisplayName(this))
                )

                dispatched.addPlaceholder(
                    NamedValue("time", booster.getFormattedTimeLeft(time.toInt() / 20))
                )

                booster.activationEffects.trigger(dispatched)
            }
        }
    }

    booster.globalActivationEffects.triggerGlobally(
        NamedValue("activator", player?.name ?: PlayerUtils.getSavedDisplayName(this)),
        NamedValue("time", booster.getFormattedTimeLeft(time.toInt() / 20))
    )

    Bukkit.getServer().activateBooster(
        ActivatedBooster(booster, this.uniqueId),
        durationTicks = time.toInt()
    )

    for (player in booster.audience) {
        player.runOwned(plugin) { activateSound?.playTo(player) }
    }
}

fun Server.activateQueuedBoosterConsole(booster: Booster, time: Long): Unit = synchronized(boosterLock) {
    if (booster.activationEffects != null) {
        booster.audience.forEach { target ->
            target.runOwned(plugin) {
                val dispatched = TriggerData(player = target)
                    .dispatch(target.toDispatcher())

                dispatched.addPlaceholder(
                    NamedValue("activator", consoleName)
                )

                dispatched.addPlaceholder(
                    NamedValue("time", booster.getFormattedTimeLeft(time.toInt() / 20))
                )

                booster.activationEffects.trigger(dispatched)
            }
        }
    }

    booster.globalActivationEffects.triggerGlobally(
        NamedValue("activator", consoleName),
        NamedValue("time", booster.getFormattedTimeLeft(time.toInt() / 20))
    )

    this.activateBooster(
        ActivatedBooster(booster, null),
        durationTicks = time.toInt()
    )

    for (player in booster.audience) {
        player.runOwned(plugin) { activateSound?.playTo(player) }
    }
}

/** If a player sees booster boss bars, saved as 1 or 0. */
internal val bossBarVisibility = PlayerToggle(
    read = { it.profile.read(bossBarVisibilityDataKey) == 1 },
    write = { player, visible -> player.profile.write(bossBarVisibilityDataKey, if (visible) 1 else 0) }
)

fun OfflinePlayer.isBossBarVisible(): Boolean = bossBarVisibility.isEnabled(this)
