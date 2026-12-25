package ourmeal.app

import android.animation.ValueAnimator
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.view.isVisible
import com.google.android.material.progressindicator.LinearProgressIndicator

/** Short state transitions shared by the screens. System animation settings take precedence. */
internal fun View.reveal() {
  val wasHidden = !isVisible
  animate().cancel()
  isVisible = true
  if (!wasHidden || !ValueAnimator.areAnimatorsEnabled()) {
    alpha = 1f
    translationY = 0f
    return
  }
  alpha = 0f
  translationY = 8f * resources.displayMetrics.density
  animate()
    .alpha(1f)
    .translationY(0f)
    .setDuration(220L)
    .setInterpolator(DecelerateInterpolator())
    .start()
}

internal fun LinearProgressIndicator.setProgressWithMotion(value: Int) =
  setProgressCompat(value.coerceIn(0, max), ValueAnimator.areAnimatorsEnabled() && isShown)
