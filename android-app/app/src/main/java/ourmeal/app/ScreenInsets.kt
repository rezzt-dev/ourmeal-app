package ourmeal.app

import android.graphics.Color
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DimenRes
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import app.ourmeat.R

/** Draws behind transparent system bars whose icons follow the theme, without the system's scrim. */
internal fun ComponentActivity.enableThemedEdgeToEdge() {
  enableEdgeToEdge(
    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
  )
  window.isNavigationBarContrastEnforced = false
}

/**
 * Keeps content clear of system bars, cutouts and the keyboard in edge-to-edge windows. On wide
 * windows the content is centered at its maximum width instead of being stretched; [besideWidth]
 * is what the navigation rail takes from the window.
 */
internal fun View.applyScreenInsets(
  @DimenRes maxContentWidth: Int = R.dimen.content_max_width,
  besideWidth: () -> Int = { 0 }
) {
  val maxWidth = resources.getDimensionPixelSize(maxContentWidth)
  ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
    val bars = insets.getInsets(
      WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
    )
    val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
    val availableWidth = view.resources.displayMetrics.widthPixels - besideWidth()
    val side = ((availableWidth - maxWidth) / 2).coerceAtLeast(0)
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
