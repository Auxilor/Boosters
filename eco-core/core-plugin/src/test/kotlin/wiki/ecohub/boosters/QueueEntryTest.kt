package wiki.ecohub.boosters

import wiki.ecohub.boosters.boosters.model.QueueEntry
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.util.UUID

class QueueEntryTest {
    private val uuid = UUID.fromString("0f8fad5b-d9cb-469f-a165-70867728950e")

    @Test
    fun `entry round trips`() {
        val entry = QueueEntry.decode(QueueEntry.encode("sell_x2", 1200, uuid))

        assertEquals("sell_x2", entry?.boosterId)
        assertEquals(1200, entry?.duration)
        assertEquals(uuid, entry?.activator)
    }

    @Test
    fun `id with separators survives`() {
        assertEquals("a__b", QueueEntry.decode("a__b__20__$uuid")?.boosterId)
    }

    @Test
    fun `missing parts is malformed`() {
        assertNull(QueueEntry.decode("sell"))
        assertNull(QueueEntry.decode("20__$uuid"))
    }

    @Test
    fun `bad parts decode as null`() {
        assertNull(QueueEntry.decode("sell__abc__$uuid")?.duration)
        assertNull(QueueEntry.decode("sell__20__nope")?.activator)
    }
}
