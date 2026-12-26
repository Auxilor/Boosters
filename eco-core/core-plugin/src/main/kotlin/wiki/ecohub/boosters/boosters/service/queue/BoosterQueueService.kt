package wiki.ecohub.boosters.boosters.service.queue

import wiki.ecohub.boosters.boosters.service.Booster
import java.util.Collections
import java.util.UUID
import java.util.logging.Logger

/**
 * Boosters waiting per category. On a network the stored queue is shared, so it is pulled again
 * before every change unless the plugin uses local storage.
 */
class BoosterQueueService(
    private val store: QueueStore,
    private val isUsingLocalStorage: () -> Boolean,
    private val logger: Logger
) {
    private val queue: MutableMap<String, MutableList<QueuedBooster>> = Collections.synchronizedMap(mutableMapOf())

    @Volatile
    private var loaded = false

    fun queued(category: String): List<QueuedBooster> = synchronized(queue) { queue[category]?.toList() }.orEmpty()

    /** @return The ticks of the last queued booster [booster] would merge into, or -1. */
    fun mergeTicks(booster: Booster): Int = synchronized(queue) {
        val last = booster.category?.let { queue[it] }?.lastOrNull()
        if (last != null && last.booster.canBeMerged(booster)) last.duration else -1
    }

    fun add(booster: Booster, activator: UUID): Unit = synchronized(queue) {
        val category = booster.category

        if (category == null) {
            logger.warning { "Tried queueing ${booster.id} without a category" }
            return
        }

        pullShared()

        val current = queue.getOrPut(category) { mutableListOf() }
        val last = current.lastOrNull()

        if (last != null && last.booster.canBeMerged(booster)) {
            current[current.size - 1] = QueuedBooster(booster, last.duration + booster.duration, last.activator)
        } else {
            current.add(QueuedBooster(booster, booster.duration, activator))
        }

        save()
    }

    fun pop(previous: Booster): QueuedBooster? = synchronized(queue) {
        val category = previous.category ?: return null
        pullShared()

        val next = queue[category]?.removeFirstOrNull()
        if (next != null) {
            save()
        }
        next
    }

    fun clear() {
        queue.clear()
        save()
    }

    fun clearCategory(category: String) {
        queue.remove(category)
        save()
    }

    fun save() {
        if (loaded) {
            store.write(synchronized(queue) { queue.mapValues { it.value.toList() } })
        }
    }

    fun load() {
        val count = readStored()

        loaded = true

        logger.info { "Loaded $count queued boosters" }
    }

    /** Replaces the queue with the stored one, after another server may have changed it. */
    fun sync() {
        if (loaded) {
            readStored()
        }
    }

    private fun pullShared() {
        if (loaded && !isUsingLocalStorage()) {
            store.refresh()
            readStored()
        }
    }

    private fun readStored(): Int = synchronized(queue) {
        queue.clear()
        queue.putAll(store.read())
        queue.values.sumOf { it.size }
    }
}
