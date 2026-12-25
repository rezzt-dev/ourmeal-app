package ourmeal.app

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import app.ourmeat.R

/**
 * Keeps content clear of system bars, cutouts and the keyboard in edge-to-edge windows. On wide
 * windows the content is centered at its maximum width instead of being stretched.
 */
internal fun View.applyScreenInsets() {
  val maxWidth = resources.getDimensionPixelSize(R.dimen.content_max_width)
  ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
    val bars = insets.getInsets(
      WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
    )
    val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
    val windowWidth = view.resources.displayMetrics.widthPixels
    val side = ((windowWidth - maxWidth) / 2).coerceAtLeast(0)
    view.updatePadding(
      left = maxOf(bars.left, side),
      top = bars.top,
      right = maxOf(bars.right, side),
      bottom = maxOf(bars.bottom, ime.bottom)
    )
    insets
  }
  ViewCompat.requestApplyInsets(this)
}
