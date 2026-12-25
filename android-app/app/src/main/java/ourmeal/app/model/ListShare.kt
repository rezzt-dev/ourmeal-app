package ourmeal.app.model

import kotlin.random.Random

/** Smallest and largest tilt of a crooked product, in degrees; less would look like a mistake. */
const val TILT_MIN_DEGREES = 2f
const val TILT_MAX_DEGREES = 4f
private const val TILTED_SHARE_MIN = 0.25
private const val TILTED_SHARE_MAX = 0.45

/** A product as drawn in the image of a list; [price] is null when prices are not shared. */
data class SharedListRow(val name: String, val price: String?, val isBought: Boolean)

/**
 * The tilt of each of [count] rows, 0 for the straight ones. Which rows are crooked, how many,
 * how much and to which side changes every time, as if the list had been written by hand; at
 * least one always is, and never all of them when there are several.
 */
fun randomTilts(count: Int, random: Random = Random.Default): List<Float> {
  if (count <= 0) return emptyList()
  val share = random.nextDouble(TILTED_SHARE_MIN, TILTED_SHARE_MAX)
  val tilted = (0 until count).shuffled(random).take((count * share).toInt().coerceAtLeast(1)).toSet()
  return List(count) { index ->
    if (index !in tilted) return@List 0f
    val degrees = TILT_MIN_DEGREES + random.nextFloat() * (TILT_MAX_DEGREES - TILT_MIN_DEGREES)
    if (random.nextBoolean()) degrees else -degrees
  }
}
