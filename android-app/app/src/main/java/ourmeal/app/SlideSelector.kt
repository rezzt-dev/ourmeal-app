package ourmeal.app

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.RectF
import android.util.AttributeSet
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.animation.DecelerateInterpolator
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.annotation.IdRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.children
import app.ourmeat.R
import kotlin.math.abs

private const val SLIDE_MS = 220L

/**
 * A few exclusive options side by side, with a mark that slides to the chosen one: tap an option
 * or drag the mark over it. Its options are radio buttons, so screen readers and the keyboard use
 * it as any other group. With enlarged fonts the options stack instead of cutting their text.
 */
internal class SlideSelector(context: Context, attrs: AttributeSet?) : RadioGroup(context, attrs) {
  private val mark = AppCompatResources.getDrawable(context, R.drawable.bg_selector_mark)!!
  private val markBounds = Rect()
  private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
  private var slide: ValueAnimator? = null
  private var outerListener: OnCheckedChangeListener? = null
  private var downX = 0f
  private var downY = 0f
  private var isDragging = false

  init {
    setBackgroundResource(R.drawable.bg_selector_track)
    super.setOnCheckedChangeListener { group, checkedId ->
      moveMark(animated = true)
      outerListener?.onCheckedChanged(group, checkedId)
    }
  }

  override fun setOnCheckedChangeListener(listener: OnCheckedChangeListener?) {
    outerListener = listener
  }

  /** Unlike [check], the listener hears of it once, and only when the choice changes. */
  fun select(@IdRes id: Int) {
    findViewById<RadioButton>(id).isChecked = true
  }

  private val options: Sequence<RadioButton> get() = children.filterIsInstance<RadioButton>()
  private val checkedOption: RadioButton? get() = options.firstOrNull { it.isChecked }

  // DISPOSICION

  override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
    val room = MeasureSpec.getSize(widthMeasureSpec) - paddingLeft - paddingRight
    val free = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
    val widest = options.maxOf { it.measure(free, free); it.measuredWidth }
    val isStacked = widest * childCount > room
    orientation = if (isStacked) VERTICAL else HORIZONTAL
    options.forEach { option ->
      (option.layoutParams as LayoutParams).apply {
        width = if (isStacked) LayoutParams.MATCH_PARENT else 0
        weight = if (isStacked) 0f else 1f
      }
    }
    super.onMeasure(widthMeasureSpec, heightMeasureSpec)
  }

  override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
    super.onLayout(changed, l, t, r, b)
    if (!isDragging && (changed || slide?.isRunning != true)) moveMark(animated = false)
  }

  override fun onDraw(canvas: Canvas) {
    super.onDraw(canvas)
    if (markBounds.isEmpty) return
    mark.bounds = markBounds
    mark.draw(canvas)
  }

  // MARCA

  private fun moveMark(animated: Boolean) {
    slide?.cancel()
    val target = checkedOption ?: return
    highlight(target)
    val end = Rect(target.left, target.top, target.right, target.bottom)
    if (!animated || markBounds.isEmpty || !isLaidOut || !ValueAnimator.areAnimatorsEnabled()) {
      markBounds.set(end)
      invalidate()
      return
    }
    val start = RectF(markBounds)
    slide = ValueAnimator.ofFloat(0f, 1f).apply {
      duration = SLIDE_MS
      interpolator = DecelerateInterpolator(2f)
      addUpdateListener {
        val step = it.animatedValue as Float
        fun between(from: Float, to: Int) = (from + (to - from) * step).toInt()
        markBounds.set(
          between(start.left, end.left), between(start.top, end.top),
          between(start.right, end.right), between(start.bottom, end.bottom)
        )
        invalidate()
      }
      start()
    }
  }

  /** The option under the mark takes the text color that reads on it. */
  private fun highlight(marked: View) = options.forEach { it.isActivated = it === marked }

  // ARRASTRE

  override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
    when (event.actionMasked) {
      MotionEvent.ACTION_DOWN -> {
        downX = event.x
        downY = event.y
      }
      MotionEvent.ACTION_MOVE -> {
        val moved = abs(event.x - downX)
        if (orientation == HORIZONTAL && isEnabled && moved > touchSlop && moved > abs(event.y - downY)) {
          // The screen must not scroll while the mark is being dragged.
          parent.requestDisallowInterceptTouchEvent(true)
          slide?.cancel()
          isDragging = true
          return true
        }
      }
    }
    return isDragging
  }

  /** Taps are handled by the options themselves; only drags get here. */
  @SuppressLint("ClickableViewAccessibility")
  override fun onTouchEvent(event: MotionEvent): Boolean {
    if (!isDragging) return super.onTouchEvent(event)
    val nearest = options.minBy { abs((it.left + it.right) / 2f - event.x) }
    when (event.actionMasked) {
      MotionEvent.ACTION_MOVE -> {
        val left = (event.x - markBounds.width() / 2f).toInt()
          .coerceIn(paddingLeft, width - paddingRight - markBounds.width())
        markBounds.offsetTo(left, markBounds.top)
        if (!nearest.isActivated) {
          highlight(nearest)
          performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
        invalidate()
      }
      MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
        isDragging = false
        // The choice is made on release: a new theme rebuilds the screen under the finger.
        if (event.actionMasked == MotionEvent.ACTION_UP && !nearest.isChecked) nearest.isChecked = true
        else moveMark(animated = true)
      }
    }
    return true
  }

  override fun onDetachedFromWindow() {
    slide?.cancel()
    super.onDetachedFromWindow()
  }
}
