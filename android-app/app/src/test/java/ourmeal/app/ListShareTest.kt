package ourmeal.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ourmeal.app.model.TILT_MAX_DEGREES
import ourmeal.app.model.TILT_MIN_DEGREES
import ourmeal.app.model.randomTilts
import kotlin.math.abs
import kotlin.random.Random

class ListShareTest {
  @Test
  fun someProductsAreCrookedButNeverAll() {
    repeat(200) { seed ->
      (2..40).forEach { count ->
        val tilts = randomTilts(count, Random(seed))
        assertEquals(count, tilts.size)
        assertTrue(tilts.count { it != 0f } in 1 until count)
        assertTrue(tilts.filter { it != 0f }.all { abs(it) in TILT_MIN_DEGREES..TILT_MAX_DEGREES })
      }
    }
  }

  @Test
  fun crookedPositionsAndSidesChangeBetweenImages() {
    val images = (0 until 200).map { randomTilts(10, Random(it)) }
    // Every position ends up crooked in some image and straight in another.
    (0 until 10).forEach { row ->
      assertTrue(images.any { it[row] != 0f })
      assertTrue(images.any { it[row] == 0f })
    }
    assertTrue(images.flatten().any { it > 0f } && images.flatten().any { it < 0f })
    assertTrue(images.distinct().size > 190)
  }

  @Test
  fun anEmptyListHasNoTiltsAndASingleProductIsCrooked() {
    assertEquals(emptyList<Float>(), randomTilts(0))
    assertTrue(randomTilts(1, Random(1)).single() != 0f)
  }
}
