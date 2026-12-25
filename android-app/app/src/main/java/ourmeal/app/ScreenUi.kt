package ourmeal.app

import android.view.View
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.text.buildSpannedString
import androidx.core.text.color
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import app.ourmeat.R
import app.ourmeat.databinding.ViewLoadingBinding
import app.ourmeat.databinding.ViewStatePanelBinding
import com.google.android.material.appbar.AppBarLayout

/** Local files usually open at once: the loading panel only shows when the wait is noticeable. */
private const val LOADING_DELAY_MS = 300L

/** Farther rows are skipped so a long list does not take seconds to go back to the top. */
private const val SMOOTH_SCROLL_ROWS = 10

/** Shows the reusable loading panel, after a short delay so quick loads do not flicker. */
internal fun ViewLoadingBinding.showLoading(label: String) {
  tvLoadingLabel.text = label
  root.animate().cancel()
  root.alpha = 0f
  root.isVisible = true
  root.animate().alpha(1f).setStartDelay(LOADING_DELAY_MS).setDuration(150L).start()
}

/** Screen title of two halves, the second in the brand text color, read as one sentence. */
internal fun TextView.setTwoToneTitle(@StringRes first: Int, @StringRes second: Int) {
  text = buildSpannedString {
    append(context.getString(first))
    append(" ")
    color(ContextCompat.getColor(context, R.color.brand_text)) { append(context.getString(second)) }
  }
}

/** Back to the first row and to the heading above it, which is a fixed column in wide windows. */
internal fun RecyclerView.scrollToTop(header: AppBarLayout?) {
  if ((layoutManager as LinearLayoutManager).findFirstVisibleItemPosition() > SMOOTH_SCROLL_ROWS) {
    scrollToPosition(SMOOTH_SCROLL_ROWS)
  }
  smoothScrollToPosition(0)
  header?.setExpanded(true)
}

/** Fills the reusable empty/error panel, hiding the body and action when they are not needed. */
internal fun ViewStatePanelBinding.bindState(
  title: String,
  body: String,
  @DrawableRes icon: Int,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null
) {
  ivStateIcon.setImageResource(icon)
  tvStateTitle.text = title
  tvStateBody.text = body
  tvStateBody.visibility = if (body.isEmpty()) View.GONE else View.VISIBLE
  if (actionLabel != null && onAction != null) {
    btnStateAction.text = actionLabel
    btnStateAction.setOnClickListener { onAction() }
    btnStateAction.visibility = View.VISIBLE
  } else {
    btnStateAction.setOnClickListener(null)
    btnStateAction.visibility = View.GONE
  }
}
