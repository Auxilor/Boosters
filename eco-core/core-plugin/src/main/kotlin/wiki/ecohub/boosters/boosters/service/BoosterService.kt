package wiki.ecohub.boosters.boosters.service

import wiki.ecohub.boosters.api.booster.ActivationResult
import wiki.ecohub.boosters.api.booster.Booster as BoosterApi
import wiki.ecohub.boosters.api.booster.BoostersManager
import wiki.ecohub.boosters.boosters.service.activation.ActivationService
import wiki.ecohub.boosters.boosters.service.state.BoosterStateStore
import wiki.ecohub.boosters.core.registry.ConfigDrivenRegistry
import org.bukkit.entity.Player
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.SimpleProvidedHolder

class BoosterService(
    private val boosters: ConfigDrivenRegistry<Booster>,
    private val state: BoosterStateStore,
    private val activation: ActivationService
) : BoostersManager {
    override fun getBoosters(): Collection<Booster> = boosters.all()

    override fun getBooster(id: String): Booster? = boosters.find(id)

    override fun getCategories(): Set<String> = boosters.all().mapNotNull { it.category }.toSet()

    /** The loaded category called [name] in any letter case, or [name] itself if there is none. */
    fun categoryNamed(name: String): String =
        getCategories().firstOrNull { it.equals(name, ignoreCase = true) } ?: name

    override fun activate(player: Player, booster: BoosterApi): ActivationResult =
        activation.activate(player, resolve(booster)).result

    override fun activateAsConsole(booster: BoosterApi): ActivationResult =
        activation.activateAsConsole(resolve(booster)).result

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
