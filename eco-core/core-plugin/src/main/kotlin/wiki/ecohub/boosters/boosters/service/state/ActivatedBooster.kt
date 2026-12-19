package wiki.ecohub.boosters.boosters.service.state

import wiki.ecohub.boosters.boosters.service.Booster
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import java.util.UUID

/** An active booster and who activated it; null [uuid] means the console. Equal by booster. */
class ActivatedBooster(
    val booster: Booster,
    val uuid: UUID?
) {
    val player: OfflinePlayer?
        get() = uuid?.let { Bukkit.getOfflinePlayer(it) }

    override fun equals(other: Any?): Boolean = other is ActivatedBooster && other.booster == booster

    override fun hashCode(): Int = booster.hashCode()
}
