package wiki.ecohub.boosters.boosters.ui

import wiki.ecohub.boosters.api.booster.ActivationResult
import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.boosters.service.BoosterService
import wiki.ecohub.boosters.boosters.service.PlayerBoosterService
import wiki.ecohub.boosters.boosters.service.activation.ActivationService
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.addPage
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.SlotHandler
import wiki.ecohub.ui.text.StringUtils
import wiki.ecohub.ui.text.formatClock
import wiki.ecohub.ui.text.formatEco

/** The `/boosters` menu: each booster at its configured slot, clicked to activate one. */
class BoosterGUI(
    private val plugin: EcoPlugin,
    private val boosters: BoosterService,
    private val players: PlayerBoosterService,
    private val activation: ActivationService
) {
    @Volatile
    private var gui: Menu? = null

    /** One booster with no position would otherwise stop the whole menu from building, so it is left out. */
    fun update() {
        val rows = plugin.configYml.getGUIRows("gui")

        gui = menu(rows) {
            val maxPage = boosters.getBoosters().maxOfOrNull { it.display.gui.page } ?: 1

            setTitle(StringUtils.format(plugin.configYml.getString("gui.title")))

            maxPages(maxPage)

            val pageChangeSound = PlayableSound.create(plugin.configYml.getSubsection("gui.sound"))

            addPageChanger(plugin.configYml, "gui.forwards-arrow", PageChanger.Direction.FORWARDS, pageChangeSound)
            addPageChanger(plugin.configYml, "gui.backwards-arrow", PageChanger.Direction.BACKWARDS, pageChangeSound)

            for (pageNumber in 1..maxPage) {
                addPage(pageNumber) {
                    setMask(plugin.configYml, "gui")

                    val onPage = boosters.getBoosters()
                        .filter { it.display.gui.page == pageNumber && fitsInMenu(it, rows) }

                    for (booster in onPage) {
                        val position = booster.display.gui

                        setSlot(
                            row = position.row,
                            column = position.column,
                            slot = slot({ player, _ -> item(player, booster) }) {
                                onLeftClick(clickHandler(booster))
                            }
                        )
                    }

                    addCustomSlots(plugin.configYml, "gui")
                }
            }
        }
    }

    private fun fitsInMenu(booster: Booster, rows: Int): Boolean {
        val position = booster.display.gui
        val fits = position.row in 1..rows && position.column in 1..COLUMNS

        if (!fits) {
            plugin.logger.warning(
                "Booster ${booster.id} has no valid gui.position (row ${position.row}, " +
                    "column ${position.column}), so it is left out of the GUI"
            )
        }

        return fits
    }

    fun open(player: Player) {
        val menu = gui

        if (menu == null) {
            plugin.logger.warning("Tried to open the boosters GUI for ${player.name} before it finished loading")
            return
        }

        menu.open(player)
    }

    private fun item(player: Player, booster: Booster): ItemStack {
        val settings = booster.display.gui

        return ItemStackBuilder(Items.lookup(settings.item))
            .setDisplayName(settings.name())
            .addLoreLines(
                settings.lore
                    .map {
                        it.replace(oldValue = "%amount%", newValue = players.getAmount(player, booster).toString())
                    }
                    .formatEco(player)
            )
            .build()
    }

    private fun clickHandler(booster: Booster) = SlotHandler { event, _, _ ->
        PlayerUtils.tryAsPlayer(event.whoClicked)?.let { player -> activate(player, booster) }
    }

    private fun activate(player: Player, booster: Booster) {
        val activationResult = activation.activate(player, booster)
        val langKey = activationResult.result.langKey ?: return

        player.sendMessage(
            plugin.langYml.getMessage(langKey)
                .replace(oldValue = "%booster%", newValue = booster.name)
                .replace(
                    oldValue = "%duration%",
                    newValue = formatClock((activationResult.duration.toInt() / TICKS_PER_SECOND).toLong())
                )
        )

        if (activationResult.result in REFUSED) {
            player.playSound(player.location, Sound.BLOCK_NOTE_BLOCK_BASS, 1f, REFUSED_PITCH)
        } else {
            player.closeInventory()
        }
    }

    private companion object {
        const val COLUMNS = 9
        const val TICKS_PER_SECOND = 20
        const val REFUSED_PITCH = 0.5f
        val REFUSED = setOf(ActivationResult.DENIED_CONDITIONS, ActivationResult.INSUFFICIENT_AMOUNT)
    }
}
