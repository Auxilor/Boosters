package com.willfp.boosters.boosters.service.state

import com.willfp.boosters.boosters.integration.BoosterSettings
import com.willfp.boosters.boosters.service.Booster
import com.willfp.boosters.boosters.service.queue.BoosterQueueService
import com.willfp.boosters.boosters.service.queue.QueueStore
import com.willfp.boosters.core.lifecycle.Tickable
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * On a network that shares eco storage, pulls booster state and the queue other servers wrote.
 * Reads off the main thread, then rebuilds the active set on the global region.
 */
class BoosterSync(
    private val plugin: EcoPlugin,
    private val boosters: () -> Collection<Booster>,
    private val state: BoosterStateStore,
    private val queueStore: QueueStore,
    private val queue: BoosterQueueService,
    private val settings: BoosterSettings
) : Tickable {
    override val tickInterval = 100L

    override fun tick() {
        if (settings.usesLocalStorage) {
            return
        }

        plugin.scheduler.async().run {
            state.refresh(boosters())
            queueStore.refresh()

            plugin.scheduler.global().run {
                state.scan(boosters())
                queue.sync()
            }
        }
    }
}
