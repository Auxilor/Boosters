package wiki.ecohub.boosters

import org.bukkit.plugin.ServicePriority
import wiki.ecohub.boosters.api.BoostersApi
import wiki.ecohub.boosters.api.event.BoosterExpireEvent
import wiki.ecohub.boosters.boosters.integration.BoosterLoader
import wiki.ecohub.boosters.boosters.integration.BoosterPlaceholders
import wiki.ecohub.boosters.boosters.integration.BoosterSettings
import wiki.ecohub.boosters.boosters.service.ActiveBoosterService
import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.boosters.service.BoosterService
import wiki.ecohub.boosters.boosters.service.PlayerBoosterService
import wiki.ecohub.boosters.boosters.service.activation.ActivationService
import wiki.ecohub.boosters.boosters.service.activation.BoosterEffectRunner
import wiki.ecohub.boosters.boosters.service.expiry.BoosterTicker
import wiki.ecohub.boosters.boosters.service.expiry.ExpiryEvents
import wiki.ecohub.boosters.boosters.service.expiry.ExpiryListener
import wiki.ecohub.boosters.boosters.service.expiry.ExpiryService
import wiki.ecohub.boosters.boosters.service.queue.BoosterQueueService
import wiki.ecohub.boosters.boosters.service.queue.QueueStore
import wiki.ecohub.boosters.boosters.service.state.BoosterStateStore
import wiki.ecohub.boosters.boosters.service.state.BoosterSync
import wiki.ecohub.boosters.boosters.service.state.PlayerBoosterStore
import wiki.ecohub.boosters.boosters.ui.BoosterBossBars
import wiki.ecohub.boosters.boosters.ui.BoosterGUI
import wiki.ecohub.boosters.boosters.ui.ExpiryWarningMessages
import wiki.ecohub.boosters.commands.BoosterCommandServices
import wiki.ecohub.boosters.commands.boostersCommand
import wiki.ecohub.boosters.core.api.BoostersServices
import wiki.ecohub.boosters.core.error.LoadReport
import wiki.ecohub.boosters.core.event.BukkitEventDispatcher
import wiki.ecohub.boosters.core.lifecycle.LifecycleManager
import wiki.ecohub.boosters.core.persistence.BoosterDataKeys
import wiki.ecohub.boosters.core.placeholders.PlaceholderRegistrar
import wiki.ecohub.boosters.core.registry.ConfigDrivenRegistry
import wiki.ecohub.boosters.effectssystem.EffectsSystemRegistrations
import wiki.ecohub.config.LegacyLocation
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.holder.registerGenericHolderProvider

/** Composition root: wiring only. */
class BoostersPlugin : EcoPlugin() {
    private val report = LoadReport().apply { quiet = true }
    private val placeholderRegistrar = PlaceholderRegistrar(this)
    private val dataKeys = BoosterDataKeys(this)
    private val settings = BoosterSettings(this)

    private val boosters = ConfigDrivenRegistry<Booster>(
        id = "booster",
        directory = "boosters",
        displayName = "boosters",
        loader = BoosterLoader(this, dataKeys),
        report = report,
        legacyLocation = LegacyLocation(filename = "boosters.yml", section = "boosters")
    )

    private val state = BoosterStateStore(logger)
    private val players = PlayerBoosterStore(dataKeys)
    private val queueStore = QueueStore(dataKeys, boosters::find, logger)
    private val queue = BoosterQueueService(queueStore, { isUsingLocalStorage }, logger)
    private val effects = BoosterEffectRunner(this)
    private val activation = ActivationService(state, players, queue, effects, settings, BukkitEventDispatcher)
    private val boosterService = BoosterService(boosters, state, activation)
    private val playerService = PlayerBoosterService(players, boosterService::resolve)

    private val bossBars = BoosterBossBars(this, state, players)
    private val warningMessages = ExpiryWarningMessages(this, state, settings)

    private val expiry = ExpiryService(
        state,
        queue,
        activation,
        effects,
        settings,
        listOf(
            object : ExpiryListener {
                override fun onWarning(booster: Booster) = warningMessages.send(booster)

                override fun onExpired(booster: Booster, reason: BoosterExpireEvent.Reason) =
                    bossBars.clearFor(booster)
            },
            ExpiryEvents(BukkitEventDispatcher)
        )
    )

    private val lifecycle = LifecycleManager(
        this,
        listOf(
            BoosterTicker(boosterService::getBoosters, expiry) { bossBars.render() },
            BoosterSync(this, boosterService::getBoosters, state, queueStore, queue, settings)
        )
    )

    private val activeBoosters = ActiveBoosterService(state, expiry, queue, boosterService::resolve)

    private val api = BoostersServices(
        boosters = boosterService,
        players = playerService,
        active = activeBoosters
    )

    private val gui = BoosterGUI(this, boosterService, playerService, activation)

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(boosters)

    override fun handleEnable() {
        EffectsSystemRegistrations(boosterService, activeBoosters).register()
        registerGenericHolderProvider { dispatcher -> boosterService.holders(dispatcher) }
        server.servicesManager.register(BoostersApi::class.java, api, this, ServicePriority.Normal)
    }

    override fun handleReload() {
        placeholderRegistrar.registerAll(listOf(BoosterPlaceholders(boosterService, state)))
        gui.update()

        queue.save()
        bossBars.clearAll()
        expiry.clearWarnings()
        queue.load()

        lifecycle.restart()

        scheduler.global().runLater(RESCAN_DELAY_TICKS) {
            state.scan(boosterService.getBoosters())
            bossBars.render()
        }

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleAfterLoad() {
        report.quiet = false
    }

    override fun handleDisable() {
        lifecycle.stop()
        bossBars.clearAll()
        queue.save()
    }

    override fun loadPluginCommands(): List<EcoCommand> = listOf(
        boostersCommand(
            BoosterCommandServices(boosterService, playerService, activeBoosters, activation),
            gui,
            bossBars
        )
    )

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_boosters") { boosterService.getBoosters().size },
        EcoMetricsChart.SingleLine("active_boosters") { state.activeBoosters().size },
        EcoMetricsChart.SimplePie("use_local_storage") {
            if (configYml.getBool("use-local-storage")) "local" else "shared"
        },
        EcoMetricsChart.SimplePie("activate_sound_enabled") {
            if (configYml.getBool("sounds.activate.enabled")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("increment_sound_enabled") {
            if (configYml.getBool("sounds.increment.enabled")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("expire_sound_enabled") {
            if (configYml.getBool("sounds.expire.enabled")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("expiry_warning_sound_enabled") {
            if (configYml.getBool("sounds.expiry-warning.enabled")) "enabled" else "disabled"
        }
    )

    private companion object {
        const val RESCAN_DELAY_TICKS = 3L
    }
}
