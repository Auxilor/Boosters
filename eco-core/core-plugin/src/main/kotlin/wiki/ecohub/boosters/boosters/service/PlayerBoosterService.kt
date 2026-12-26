package wiki.ecohub.boosters.boosters.service

import wiki.ecohub.boosters.api.booster.Booster as BoosterApi
import wiki.ecohub.boosters.api.booster.PlayerBoostersManager
import wiki.ecohub.boosters.boosters.service.state.PlayerBoosterStore
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.player.PlayerToggle

/** The boosters each player owns, and their boss bar setting. */
class PlayerBoosterService(
    private val players: PlayerBoosterStore,
    private val resolve: (BoosterApi) -> Booster
) : PlayerBoostersManager {
    val bossBarVisibility: PlayerToggle
        get() = players.bossBarVisibility

    override fun getAmount(player: OfflinePlayer, booster: BoosterApi): Int = players.amount(player, resolve(booster))

    override fun setAmount(player: OfflinePlayer, booster: BoosterApi, amount: Int) {
        players.setAmount(player, resolve(booster), amount)
    }

    override fun giveBoosters(player: OfflinePlayer, booster: BoosterApi, amount: Int) {
        players.increment(player, resolve(booster), amount)
    }

    override fun meetsConditions(player: Player, booster: BoosterApi): Boolean =
        resolve(booster).meetsConditions(player)

    override fun isBossBarVisible(player: OfflinePlayer): Boolean = players.isBossBarVisible(player)

    override fun setBossBarVisible(player: OfflinePlayer, visible: Boolean) {
        players.bossBarVisibility.set(player, visible)
    }
}
