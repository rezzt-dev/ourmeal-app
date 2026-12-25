package ourmeal.app

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.util.DisplayMetrics
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.core.view.isVisible
import app.ourmeat.R
import app.ourmeat.databinding.ItemListShareRowBinding
import app.ourmeat.databinding.ViewListShareCardBinding
import ourmeal.app.model.SharedListRow
import ourmeal.app.model.randomTilts
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.random.Random

/** Width of the list image, in dp; at the fixed density below it is always 1200 px. */
private const val LIST_CARD_WIDTH_DP = 400
/** Very long lists are drawn smaller past this size, so the image never exhausts the memory. */
private const val LIST_IMAGE_MAX_PIXELS = 24_000_000.0
/** How far a tilted text may rise or drop at its ends: a long product tilts less than a short one. */
private const val TILT_MAX_DROP_DP = 6f
private const val TORN_TOOTH_WIDTH_DP = 14f
private const val TORN_TOOTH_HEIGHT_DP = 8f

/**
 * Draws a list as a paper note on the app's dark background, with some products written crooked
 * at random. It does not depend on the phone's density, font scale or theme, because whoever
 * receives the image has another phone. Must run on the main thread because it inflates views.
 */
internal fun Context.renderListCard(
  title: String,
  summary: String,
  rows: List<SharedListRow>,
  total: String?,
  random: Random = Random.Default
): Bitmap {
  val fixed = ContextThemeWrapper(this, R.style.Theme_Ourmeal).apply {
    applyOverrideConfiguration(
      Configuration().apply {
        fontScale = 1f
        densityDpi = DisplayMetrics.DENSITY_XXHIGH
        uiMode = Configuration.UI_MODE_NIGHT_YES
      }
    )
  }
  val density = fixed.resources.displayMetrics.density
  val inflater = LayoutInflater.from(fixed)
  val card = ViewListShareCardBinding.inflate(inflater)
  card.layoutSharePaper.background = TornPaperDrawable(
    ContextCompat.getColor(fixed, R.color.cream),
    toothWidth = TORN_TOOTH_WIDTH_DP * density,
    toothHeight = TORN_TOOTH_HEIGHT_DP * density
  )
  card.tvShareListName.text = title
  card.tvShareListSummary.text = summary
  card.tvShareListTotal.isVisible = total != null
  card.tvShareListTotal.text = total
  val names = rows.map { row ->
    val view = ItemListShareRowBinding.inflate(inflater, card.layoutShareRows, false)
    view.bindRow(row)
    card.layoutShareRows.addView(view.root)
    view.tvShareItemName
  }
  card.root.measure(
    View.MeasureSpec.makeMeasureSpec((LIST_CARD_WIDTH_DP * density).toInt(), View.MeasureSpec.EXACTLY),
    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
  )
  card.root.layout(0, 0, card.root.measuredWidth, card.root.measuredHeight)
  randomTilts(rows.size, random).forEachIndexed { index, tilt ->
    names[index].tilt(tilt, maxDrop = TILT_MAX_DROP_DP * density)
  }

  val width = card.root.measuredWidth
  val height = card.root.measuredHeight
  val scale = sqrt(LIST_IMAGE_MAX_PIXELS / (width.toDouble() * height)).coerceAtMost(1.0).toFloat()
  return createBitmap((width * scale).toInt().coerceAtLeast(1), (height * scale).toInt().coerceAtLeast(1))
    .also { bitmap ->
      val canvas = Canvas(bitmap)
      canvas.scale(scale, scale)
      card.root.draw(canvas)
    }
}

private fun ItemListShareRowBinding.bindRow(row: SharedListRow) {
  tvShareItemName.text = row.name
  tvShareItemPrice.isVisible = row.price != null
  tvShareItemPrice.text = row.price
  ivShareItemCheck.setImageResource(if (row.isBought) R.drawable.ic_share_check_done else R.drawable.ic_share_check)
  if (row.isBought) {
    tvShareItemName.paintFlags = tvShareItemName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
    tvShareItemName.setTextColor(ContextCompat.getColor(root.context, R.color.cream_muted))
  }
}

/** Turns a view already laid out around its center, never past [maxDrop] at its ends. */
private fun View.tilt(degrees: Float, maxDrop: Float) {
  if (degrees == 0f || width == 0) return
  val limit = Math.toDegrees(atan(maxDrop / (width / 2.0))).toFloat()
  pivotX = width / 2f
  pivotY = height / 2f
  rotation = degrees.coerceIn(-limit, limit)
}

/** A sheet of paper with its lower edge torn off, like a page from a notepad. */
private class TornPaperDrawable(color: Int, private val toothWidth: Float, private val toothHeight: Float) : Drawable() {
  private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }

  override fun draw(canvas: Canvas) {
    val area = bounds
    val teeth = ceil(area.width() / toothWidth).toInt().coerceAtLeast(1)
    val step = area.width().toFloat() / teeth
    val valley = area.bottom - toothHeight
    val path = Path().apply {
      moveTo(area.left.toFloat(), area.top.toFloat())
      lineTo(area.right.toFloat(), area.top.toFloat())
      lineTo(area.right.toFloat(), valley)
      for (tooth in teeth - 1 downTo 0) {
        lineTo(area.left + (tooth + 0.5f) * step, area.bottom.toFloat())
        lineTo(area.left + tooth * step, valley)
      }
      close()
    }
    canvas.drawPath(path, paint)
  }

  override fun setAlpha(alpha: Int) {
    paint.alpha = alpha
  }

  override fun setColorFilter(colorFilter: ColorFilter?) {
    paint.colorFilter = colorFilter
  }

  @Deprecated("Deprecated in Java")
  override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
