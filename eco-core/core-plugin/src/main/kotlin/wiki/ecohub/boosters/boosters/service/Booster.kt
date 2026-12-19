package wiki.ecohub.boosters.boosters.service

import wiki.ecohub.boosters.api.booster.Booster as BoosterApi
import wiki.ecohub.boosters.api.booster.BoosterBossBar
import wiki.ecohub.boosters.api.booster.BoosterMenuSlot
import wiki.ecohub.boosters.core.persistence.BoosterKeys
import org.bukkit.Bukkit
import org.bukkit.World
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.holder.EmptyProvidedHolder
import wiki.ecohub.rules.holder.Holder
import wiki.ecohub.ui.text.containsIgnoreCase

/** One loaded booster config. Its live state is in the state store, not here. */
class Booster(
    override val id: String,
    val holder: Holder,
    val rules: BoosterRules,
    val display: BoosterDisplay,
    val chains: BoosterChains,
    val keys: BoosterKeys
) : BoosterApi {
    override val name: String
        get() = display.name

    override val category: String?
        get() = rules.grouping.category

    override val duration: Int
        get() = rules.duration

    override val mergeTag: String?
        get() = rules.grouping.mergeTag

    override val disabledWorlds: List<String>
        get() = rules.disabledWorlds

    override val expiryWarningEnabled: Boolean
        get() = rules.expiryWarningEnabled

    override val bossBar: BoosterBossBar
        get() = display.bossBar.run { BoosterBossBar(enabled, nameTemplate, color, style) }

    override val menuSlot: BoosterMenuSlot
        get() = display.gui.run { BoosterMenuSlot(item, lore, row, column, page) }

    /** Online players the booster reaches: everyone not in a world it is disabled in. */
    val audience: List<Player>
        get() = Bukkit.getOnlinePlayers().filterNot { isDisabledIn(it.world) }

    override fun isDisabledIn(world: World): Boolean = rules.disabledWorlds.containsIgnoreCase(world.name)

    fun meetsConditions(player: Player): Boolean =
        rules.activationConditions.areMet(player.toDispatcher(), EmptyProvidedHolder)

    fun canBeMerged(other: Booster): Boolean = rules.grouping.canMergeWith(other.rules.grouping)

    fun isCategorizedWith(other: Booster): Boolean = rules.grouping.sharesCategoryWith(other.rules.grouping)

    override fun equals(other: Any?): Boolean = other is Booster && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
