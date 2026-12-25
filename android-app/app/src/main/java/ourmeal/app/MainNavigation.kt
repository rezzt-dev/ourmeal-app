package ourmeal.app

import android.app.Activity
import android.app.ActivityOptions
import android.content.Intent
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.IdRes
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import app.ourmeat.R
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationBarView
import com.google.android.material.navigationrail.NavigationRailView
import kotlin.math.ceil
import kotlin.math.roundToInt

/** The three sections of the app, in the order of the navigation bar. */
internal enum class MainSection(@IdRes val itemId: Int, val screen: Class<out Activity>) {
  MENU(R.id.sectionMenu, MainActivity::class.java),
  LISTS(R.id.sectionLists, ListActivity::class.java),
  PURCHASES(R.id.sectionPurchases, PurchaseHistoryActivity::class.java)
}

/**
 * Shows [content] with the navigation of the app: a bar below it, or a rail at its start in wide
 * windows. Each section is an activity, and the back stack is always the menu alone or the menu
 * and one more section, so going back needs no code of its own.
 */
internal class MainNavigation(
  private val activity: AppCompatActivity,
  private val section: MainSection,
  content: View,
  private val scrollToTop: () -> Unit
) {
  /** A second tap while the next section opens is ignored. */
  private var isSwitching = false
  private val isRail = activity.resources.getBoolean(R.bool.navigation_rail)
  private val bar: NavigationBarView = if (isRail) NavigationRailView(activity) else BottomNavigationView(activity)

  init {
    setUpBar()
    val root = LinearLayout(activity).apply {
      orientation = if (isRail) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
      isBaselineAligned = false
    }
    val fill = ViewGroup.LayoutParams.MATCH_PARENT
    if (isRail) {
      root.addView(bar, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, fill))
      root.addView(content, LinearLayout.LayoutParams(0, fill, 1f))
    } else {
      root.addView(content, LinearLayout.LayoutParams(fill, 0, 1f))
      root.addView(bar, LinearLayout.LayoutParams(fill, ViewGroup.LayoutParams.WRAP_CONTENT))
    }
    activity.setContentView(root)
    applyInsets(root, content)
    drawWhenMeasured()
    activity.lifecycle.addObserver(object : DefaultLifecycleObserver {
      override fun onResume(owner: LifecycleOwner) {
        isSwitching = false
      }
    })
  }

  private fun setUpBar() {
    bar.id = R.id.mainNavigation
    bar.inflateMenu(R.menu.main_sections)
    bar.labelVisibilityMode = NavigationBarView.LABEL_VISIBILITY_LABELED
    bar.setBackgroundResource(if (isRail) R.drawable.bg_section_rail else R.drawable.bg_section_bar)
    bar.elevation = 0f
    val colors = AppCompatResources.getColorStateList(activity, R.color.section_item)
    bar.itemIconTintList = colors
    bar.itemTextAppearanceInactive = R.style.TextAppearance_Ourmeal_Section
    bar.itemTextAppearanceActive = R.style.TextAppearance_Ourmeal_Section
    bar.setItemTextAppearanceActiveBoldEnabled(false)
    bar.itemTextColor = colors
    bar.itemActiveIndicatorColor = ContextCompat.getColorStateList(activity, R.color.surface_raised)
    fitLabels()
    bar.selectedItemId = section.itemId
    // The bar of this screen always marks its own section: the next screen brings its own bar.
    bar.setOnItemSelectedListener { item ->
      MainSection.entries.firstOrNull { it.itemId == item.itemId }?.let(::open)
      false
    }
    bar.setOnItemReselectedListener { scrollToTop() }
  }

  /**
   * Material sizes the indicator of the active section after its first layout. Without this wait
   * the bar of the next screen is drawn once without it and its icons and labels jump.
   */
  private fun drawWhenMeasured() {
    val indicator = bar.findViewById<View>(section.itemId)
      .findViewById<View>(com.google.android.material.R.id.navigation_bar_item_active_indicator_view)
    bar.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
      private var skipped = 0

      override fun onPreDraw(): Boolean {
        val isReady = indicator.width > 0 || !bar.isVisible || skipped++ == MAX_SKIPPED_DRAWS
        if (isReady) bar.viewTreeObserver.removeOnPreDrawListener(this)
        return isReady
      }
    })
  }

  /** Material keeps these labels at a fixed size; here they grow with the font of the device. */
  private fun fitLabels() {
    val resources = activity.resources
    val density = resources.displayMetrics.density
    val textSize = resources.getDimension(R.dimen.type_caption)
    var widest = 0f
    var growth = 0
    MainSection.entries.forEach { section ->
      val item = bar.findViewById<View>(section.itemId)
      item.foreground = AppCompatResources.getDrawable(activity, R.drawable.focus_ring_section)
      LABELS.map { item.findViewById<TextView>(it) }.forEach { label ->
        val normal = label.lineHeight
        label.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize)
        growth = maxOf(growth, label.lineHeight - normal)
        // Capitals are the widest way these labels can be shown.
        widest = maxOf(widest, label.paint.measureText(label.text.toString().uppercase()))
      }
    }
    if (isRail) {
      val rail = bar as NavigationRailView
      rail.itemMinimumHeight = (RAIL_ITEM_HEIGHT_DP * density).roundToInt() + growth
      rail.minimumWidth = maxOf(
        resources.getDimensionPixelSize(R.dimen.section_rail_width),
        ceil(widest + RAIL_LABEL_MARGIN_DP * density).toInt()
      )
    } else {
      bar.itemPaddingTop = resources.getDimensionPixelSize(R.dimen.section_padding_top)
      bar.itemPaddingBottom = resources.getDimensionPixelSize(R.dimen.section_padding_bottom)
      bar.itemActiveIndicatorHeight = resources.getDimensionPixelSize(R.dimen.section_indicator_height)
      bar.minimumHeight = resources.getDimensionPixelSize(R.dimen.section_bar_height) + growth
    }
  }

  /**
   * The bar takes the inset of its edge and hides while the keyboard is open; the content only
   * receives what is left, so no inset is applied twice.
   */
  private fun applyInsets(root: View, content: View) {
    var railWidth = 0
    ViewCompat.setOnApplyWindowInsetsListener(bar) { _, insets -> insets }
    ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
      val edges = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
      if (isRail) {
        val isRtl = root.layoutDirection == View.LAYOUT_DIRECTION_RTL
        val left = if (isRtl) 0 else edges.left
        val right = if (isRtl) edges.right else 0
        bar.updatePadding(left = left, top = edges.top, right = right, bottom = edges.bottom)
        railWidth = bar.minimumWidth + left + right
        bar.layoutParams = bar.layoutParams.apply { width = railWidth }
        insets.inset(left, 0, right, 0)
      } else {
        bar.isVisible = !insets.isVisible(WindowInsetsCompat.Type.ime())
        bar.updatePadding(left = edges.left, right = edges.right, bottom = edges.bottom)
        if (bar.isVisible) insets.inset(0, 0, 0, edges.bottom) else insets
      }
    }
    content.applyScreenInsets { railWidth }
  }

  /** Changes of section have no transition; the system's own is kept for the back gesture. */
  fun open(target: MainSection) {
    if (isSwitching || target == section) return
    isSwitching = true
    // The menu is always below, except when the system opened this section on its own.
    if (target != MainSection.MENU || activity.isTaskRoot) {
      activity.startActivity(
        Intent(activity, target.screen),
        ActivityOptions.makeCustomAnimation(activity, 0, 0).toBundle()
      )
    }
    if (section != MainSection.MENU) {
      activity.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, 0, 0)
      activity.finish()
    }
  }

  private companion object {
    /** The screen is always drawn after a few attempts, whatever the bar does. */
    const val MAX_SKIPPED_DRAWS = 5
    const val RAIL_ITEM_HEIGHT_DP = 60
    const val RAIL_LABEL_MARGIN_DP = 12
    val LABELS = listOf(
      com.google.android.material.R.id.navigation_bar_item_small_label_view,
      com.google.android.material.R.id.navigation_bar_item_large_label_view
    )
  }
}
