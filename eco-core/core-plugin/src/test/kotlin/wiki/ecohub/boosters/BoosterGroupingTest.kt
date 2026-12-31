package wiki.ecohub.boosters

import wiki.ecohub.boosters.boosters.model.BoosterGrouping
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BoosterGroupingTest {
    private val sell = BoosterGrouping(id = "sell", category = "sell", mergeTag = null)
    private val bigSell = BoosterGrouping(id = "big_sell", category = "sell", mergeTag = null)
    private val taggedA = BoosterGrouping(id = "a", category = null, mergeTag = "x")
    private val taggedB = BoosterGrouping(id = "b", category = null, mergeTag = "x")
    private val plain = BoosterGrouping(id = "plain", category = null, mergeTag = null)

    @Test
    fun `same id always merges`() {
        assertTrue(sell.canMergeWith(sell))
    }

    @Test
    fun `shared merge tag merges`() {
        assertTrue(taggedA.canMergeWith(taggedB))
    }

    @Test
    fun `missing merge tag never merges`() {
        assertFalse(sell.canMergeWith(bigSell))
        assertFalse(taggedA.canMergeWith(plain))
    }

    @Test
    fun `category needs both sides`() {
        assertTrue(sell.sharesCategoryWith(bigSell))
        assertFalse(sell.sharesCategoryWith(plain))
        assertFalse(plain.sharesCategoryWith(taggedA))
    }
}
