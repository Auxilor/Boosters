package wiki.ecohub.boosters.boosters.service.state

import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.core.persistence.BoosterDataKeys
import org.bukkit.OfflinePlayer
import wiki.ecohub.game.entity.player.PlayerToggle
import wiki.ecohub.game.entity.player.profile

/** Per-player booster data: how many of each booster a player owns, and their boss bar setting. */
class PlayerBoosterStore(dataKeys: BoosterDataKeys) {
    val bossBarVisibility = PlayerToggle(
        read = { it.profile.read(dataKeys.bossBarVisible) == 1 },
        write = { player, visible -> player.profile.write(dataKeys.bossBarVisible, if (visible) 1 else 0) }
    )

    fun amount(player: OfflinePlayer, booster: Booster): Int = player.profile.read(booster.keys.owned)

    fun setAmount(player: OfflinePlayer, booster: Booster, amount: Int) {
        player.profile.write(booster.keys.owned, amount)
    }

    fun increment(player: OfflinePlayer, booster: Booster, amount: Int) {
        setAmount(player, booster, amount(player, booster) + amount)
    }

    fun isBossBarVisible(player: OfflinePlayer): Boolean = bossBarVisibility.isEnabled(player)
}
