package ourmeal.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ourmeal.app.model.PURCHASE_TRIP_GAP_MS
import ourmeal.app.model.ProductPrices
import ourmeal.app.model.PurchaseHistory
import ourmeal.app.model.PurchasedItem

/** Clearing what the app remembers from the settings, and taking it back. */
class RememberedDataTest {
  private val start = 1_000_000L

  @Test
  fun clearedPurchasesComeBackNextToTheNewOnes() {
    val previous = PurchaseHistory()
      .mark(1L, "Semana", PurchasedItem(1L, "Pan", at = start))
      .mark(2L, "Cena", PurchasedItem(2L, "Vino", at = start + 2 * PURCHASE_TRIP_GAP_MS))
    assertEquals(1, previous.trips.size)
    assertEquals(1, previous.open.size)

    val cleared = previous.cleared()
    assertTrue(cleared.isEmpty)
    assertEquals(previous, cleared.withAllRestored(previous))

    val later = cleared.mark(3L, "Fiesta", PurchasedItem(3L, "Hielo", at = start + 2 * PURCHASE_TRIP_GAP_MS + 1))
    assertEquals(
      setOf("Semana", "Cena", "Fiesta"),
      later.withAllRestored(previous).timeline().map { it.listName }.toSet()
    )
  }

  @Test
  fun aPriceWrittenAfterClearingWinsOverTheRestoredOne() {
    val previous = ProductPrices().remember("Pan", 100, now = 1).remember("Leche", 90, now = 2)
    val cleared = previous.cleared()
    assertTrue(cleared.prices.isEmpty())
    assertEquals(previous, cleared.withAllRestored(previous))
    assertEquals(
      mapOf("pan" to 120L, "leche" to 90L),
      cleared.remember("Pan", 120, now = 3).withAllRestored(previous).byKey()
    )
  }
}
