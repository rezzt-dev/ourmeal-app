package ourmeal.app

import android.animation.ValueAnimator
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.RecyclerView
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

/** Rows slide to their new place, slowing down at the end, and never flicker when they change. */
internal class SlideItemAnimator : DefaultItemAnimator() {
  /** While rows only change places, those coming from outside the screen slide in with the rest. */
  var isReordering = false

  init {
    moveDuration = 250L
    supportsChangeAnimations = false
  }

  override fun animateAppearance(
    holder: RecyclerView.ViewHolder,
    before: ItemHolderInfo?,
    after: ItemHolderInfo
  ): Boolean {
    val list = holder.itemView.parent as? View
    if (!isReordering || before != null || list == null) return super.animateAppearance(holder, before, after)
    val edge = if (after.top > list.height / 2) list.height else -holder.itemView.height
    return animateMove(holder, after.left, edge, after.left, after.top)
  }

  override fun animateMove(holder: RecyclerView.ViewHolder, fromX: Int, fromY: Int, toX: Int, toY: Int): Boolean =
    super.animateMove(holder, fromX, fromY, toX, toY).also {
      // The base class resets the interpolator here and starts the animation later.
      holder.itemView.animate().interpolator = DecelerateInterpolator()
    }
}
