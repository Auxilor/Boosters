package com.willfp.boosters.boosters.service

import com.willfp.boosters.api.booster.ActivationResult
import com.willfp.boosters.api.booster.Booster as BoosterApi
import com.willfp.boosters.api.booster.BoostersManager
import com.willfp.boosters.boosters.service.activation.ActivationService
import com.willfp.boosters.boosters.service.state.BoosterStateStore
import com.willfp.boosters.boosters.service.state.PlayerBoosterStore
import com.willfp.boosters.core.registry.ConfigDrivenRegistry
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.player.PlayerToggle
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.SimpleProvidedHolder

class BoosterService(
    private val boosters: ConfigDrivenRegistry<Booster>,
    private val state: BoosterStateStore,
    private val players: PlayerBoosterStore,
    private val activation: ActivationService
) : BoostersManager {
    override fun getBoosters(): Collection<Booster> = boosters.all()

    override fun getBooster(id: String): Booster? = boosters.find(id)

    val bossBarVisibility: PlayerToggle
        get() = players.bossBarVisibility

    override fun getCategories(): Set<String> = boosters.all().mapNotNull { it.category }.toSet()

    override fun getAmount(player: OfflinePlayer, booster: BoosterApi): Int = players.amount(player, resolve(booster))

    override fun giveBoosters(player: OfflinePlayer, booster: BoosterApi, amount: Int) {
        players.increment(player, resolve(booster), amount)
    }

    override fun activate(player: Player, booster: BoosterApi): ActivationResult =
        activation.activate(player, resolve(booster)).result

    override fun activateAsConsole(booster: BoosterApi): ActivationResult =
        activation.activateAsConsole(resolve(booster)).result

    override fun isBossBarVisible(player: OfflinePlayer): Boolean = players.isBossBarVisible(player)

    override fun setBossBarVisible(player: OfflinePlayer, visible: Boolean) {
        players.bossBarVisibility.set(player, visible)
    }

    /** Active boosters as effect holders, leaving out any disabled in the dispatcher's world. */
    fun holders(dispatcher: Dispatcher<*>): Collection<ProvidedHolder> =
        state.activeBoosters()
            .asSequence()
            .map { it.booster }
            .filterNot { booster -> dispatcher.location?.world?.let { booster.isDisabledIn(it) } == true }
            .map { SimpleProvidedHolder(it.holder) }
            .toList()

    fun resolve(booster: BoosterApi): Booster =
        booster as? Booster ?: requireNotNull(boosters.find(booster.id)) { "Unknown booster ${booster.id}" }
}
