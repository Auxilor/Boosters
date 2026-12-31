package wiki.ecohub.boosters.boosters.integration

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.AbstractPlayableSound
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.ui.text.formatEco

/** The plugin-wide settings in `config.yml` and the console name in the lang file, read live. */
class BoosterSettings(private val plugin: EcoPlugin) {
    val activateSound: AbstractPlayableSound<*>?
        get() = sound("activate")

    val incrementSound: AbstractPlayableSound<*>?
        get() = sound("increment")

    val expireSound: AbstractPlayableSound<*>?
        get() = sound("expire")

    val expiryWarningSound: AbstractPlayableSound<*>?
        get() = sound("expiry-warning")

    /** Ticks remaining at which to warn. */
    val expiryWarningIntervals: List<Int>
        get() = plugin.configYml.getInts("expiry-warning-intervals")

    val expiryWarningInActionBar: Boolean
        get() = plugin.configYml.getBool("expiry-warning-action-bar")

    val usesLocalStorage: Boolean
        get() = plugin.configYml.getBool("use-local-storage")

    /** Only the authority expires boosters, runs expiry effects and activates queued boosters. */
    val isAuthority: Boolean
        get() = usesLocalStorage || plugin.configYml.getBoolOrNull("booster-authority") != false

    val consoleName: String
        get() = plugin.langYml.getFormattedString("console-displayname").formatEco(formatPlaceholders = false)

    private fun sound(name: String): AbstractPlayableSound<*>? =
        PlayableSound.create(plugin.configYml.getSubsection("sounds.$name"))
}
