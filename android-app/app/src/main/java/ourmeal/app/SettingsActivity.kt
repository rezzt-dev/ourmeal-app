package ourmeal.app

import android.os.Bundle
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.TextView
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.text.buildSpannedString
import androidx.core.text.inSpans
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import app.ourmeat.R
import app.ourmeat.databinding.ActivitySettingsBinding
import app.ourmeat.databinding.ItemSettingsDataBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ourmeal.app.controller.DishMemoryManager
import ourmeal.app.controller.DishSuggestionManager
import ourmeal.app.controller.ProductPriceManager
import ourmeal.app.controller.PurchaseHistoryManager
import ourmeal.app.model.AppSettings
import ourmeal.app.model.AppTheme
import ourmeal.app.model.ProductPrices
import ourmeal.app.model.PurchaseHistory
import ourmeal.app.model.TextCase
import java.io.IOException

/**
 * Settings of the app, opened from the header of the menu: how it looks, what it suggests and
 * what it remembers. Every change is saved at once.
 */
class SettingsActivity : OurmealActivity() {
  private lateinit var binding: ActivitySettingsBinding
  private lateinit var remembered: List<RememberedData>
  private var saved = AppSettings()
  /** True while the controls are filled in, which is not a choice of the user. */
  private var isBinding = false

  /** Rebuilding the screen would cut the slide of the selector short. */
  override val isRebuiltOnChanges = false

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableThemedEdgeToEdge()
    binding = ActivitySettingsBinding.inflate(layoutInflater)
    setContentView(binding.root)
    binding.root.applyScreenInsets(R.dimen.settings_max_width)
    binding.btnBack.setOnClickListener { finish() }
    binding.btnResetSettings.setOnClickListener { reset() }
    binding.tvVersion.text =
      getString(R.string.settings_version, packageManager.getPackageInfo(packageName, 0).versionName)
    binding.switchSuggestions.setTitleAndDetail(R.string.settings_suggestions, getString(R.string.settings_suggestions_hint))
    binding.switchRepeats.setTitleAndDetail(R.string.settings_repeats, getString(R.string.settings_repeats_hint))
    binding.switchScreenOn.setTitleAndDetail(R.string.settings_screen_on, getString(R.string.settings_screen_on_hint))
    listenToControls()
    remembered = rememberedData()
    remembered.forEach { data ->
      data.row.btnDataClear.setText(data.action)
      data.row.btnDataClear.contentDescription = getString(data.actionDescription)
      data.row.btnDataClear.setOnClickListener { askToClear(data) }
    }
    loadSettings()
  }

  private fun loadSettings() {
    lifecycleScope.launch {
      val settings = try {
        AppPreferences.load(applicationContext)
      } catch (_: IOException) {
        null
      }
      binding.settingsPanels.isVisible = settings != null
      binding.statePanel.root.isVisible = settings == null
      if (settings == null) {
        showErrorState()
        return@launch
      }
      show(settings)
      remembered.forEach { refresh(it) }
    }
  }

  private fun showErrorState() {
    binding.statePanel.bindState(
      title = getString(R.string.settings_error_title),
      body = getString(R.string.settings_error_body),
      icon = R.drawable.ic_alert,
      actionLabel = getString(R.string.retry),
      onAction = ::loadSettings
    )
  }

  // OPCIONES

  private fun listenToControls() {
    binding.selectorTextCase.setOnCheckedChangeListener { _, checkedId ->
      val case = TextCase.entries.first { it.option == checkedId }
      change { it.copy(textCase = case) }
    }
    binding.selectorTheme.setOnCheckedChangeListener { _, checkedId ->
      val theme = AppTheme.entries.first { it.option == checkedId }
      change { it.copy(theme = theme) }
    }
    binding.switchSuggestions.setOnCheckedChangeListener { _, on -> change { it.withSuggestions(on) } }
    binding.switchRepeats.setOnCheckedChangeListener { _, on -> change { it.withRepeatWarnings(on) } }
    binding.switchScreenOn.setOnCheckedChangeListener { _, on -> change { it.withScreenKeptOn(on) } }
  }

  private val TextCase.option: Int
    get() = when (this) {
      TextCase.NORMAL -> R.id.rbTextNormal
      TextCase.LOWER -> R.id.rbTextLower
      TextCase.UPPER -> R.id.rbTextUpper
    }

  private val AppTheme.option: Int
    get() = when (this) {
      AppTheme.SYSTEM -> R.id.rbThemeSystem
      AppTheme.LIGHT -> R.id.rbThemeLight
      AppTheme.DARK -> R.id.rbThemeDark
    }

  /** Fills in the controls and draws the screen itself in the chosen case. */
  private fun show(settings: AppSettings) {
    saved = settings
    isBinding = true
    binding.selectorTextCase.select(settings.textCase.option)
    binding.selectorTheme.select(settings.theme.option)
    binding.switchSuggestions.isChecked = settings.isSuggestingDishes
    binding.switchRepeats.isChecked = settings.isWarningRepeats
    binding.switchScreenOn.isChecked = settings.isKeepingScreenOn
    // Its place is kept, so nothing moves when it appears.
    binding.btnResetSettings.isInvisible = settings == AppSettings()
    binding.root.applyTextCase(settings.textCase)
    isBinding = false
  }

  /** [onSaved] receives what was saved before. A failed change goes back to it. */
  private fun change(onSaved: (AppSettings) -> Unit = {}, edit: (AppSettings) -> AppSettings) {
    if (isBinding) return
    changesPending++
    lifecycleScope.launch {
      val previous = saved
      val stored = AppPreferences.update(applicationContext, edit)
      changesPending--
      // With another change on its way, filling in the controls would undo it for a moment.
      if (changesPending == 0) show(stored ?: AppPreferences.settings.value ?: saved)
      if (stored != null) onSaved(previous) else binding.root.showSnackbar(getString(R.string.settings_save_error))
    }
  }

  private var changesPending = 0

  private fun reset() = change(
    onSaved = { previous ->
      binding.root.showSnackbar(
        message = getString(R.string.settings_reset_done),
        actionLabel = getString(R.string.undo),
        onAction = { change { previous } }
      )
    },
    edit = { AppSettings() }
  )

  // DATOS RECORDADOS

  /**
   * Something the app remembers that can be cleared from here. [count] and [clear] read and write
   * files, so they run off the main thread; [count] throws an IOException when it cannot be read.
   */
  private class RememberedData(
    val row: ItemSettingsDataBinding,
    @StringRes val title: Int,
    @StringRes val action: Int,
    @StringRes val actionDescription: Int,
    @StringRes val done: Int,
    @PluralsRes val amount: Int,
    /** Null when there is nothing to lose, so it is not asked first. */
    val question: Question?,
    val count: () -> Int,
    /** Clears it and returns how to undo it, or null when it could not be cleared. */
    val clear: () -> (() -> Boolean)?
  )

  private class Question(@StringRes val title: Int, @StringRes val message: Int)

  private fun rememberedData(): List<RememberedData> {
    val suggestions = DishSuggestionManager(this)
    val purchases = PurchaseHistoryManager(this)
    val prices = ProductPriceManager(this)
    val dishes = DishMemoryManager(this)
    return listOf(
      RememberedData(
        row = binding.rowHiddenDishes,
        title = R.string.settings_hidden,
        action = R.string.settings_hidden_restore,
        actionDescription = R.string.settings_hidden_restore_description,
        done = R.string.settings_hidden_restored,
        amount = R.plurals.settings_dishes,
        question = null,
        count = { suggestions.load().hidden.size },
        clear = {
          var hidden = emptyList<String>()
          val cleared = suggestions.update { hidden = it.hidden; it.unhide(it.hiddenKeys) }
          if (cleared) ({ suggestions.update { hidden.fold(it) { all, key -> all.hide(key) } } }) else null
        }
      ),
      RememberedData(
        row = binding.rowPurchases,
        title = R.string.settings_purchases,
        action = R.string.settings_data_clear,
        actionDescription = R.string.settings_purchases_clear,
        done = R.string.settings_purchases_cleared,
        amount = R.plurals.purchases_count,
        question = Question(R.string.settings_purchases_title, R.string.settings_purchases_message),
        count = { purchases.load().timeline().size },
        clear = {
          var previous = PurchaseHistory()
          val cleared = purchases.update { previous = it; it.cleared() }
          if (cleared != null) ({ purchases.update { it.withAllRestored(previous) } != null }) else null
        }
      ),
      RememberedData(
        row = binding.rowPrices,
        title = R.string.settings_prices,
        action = R.string.settings_data_clear,
        actionDescription = R.string.settings_prices_clear,
        done = R.string.settings_prices_cleared,
        amount = R.plurals.item_count,
        question = Question(R.string.settings_prices_title, R.string.settings_prices_message),
        count = { prices.load().prices.size },
        clear = {
          var previous = ProductPrices()
          val cleared = prices.update { previous = it; it.cleared() }
          if (cleared != null) ({ prices.update { it.withAllRestored(previous) } != null }) else null
        }
      ),
      RememberedData(
        row = binding.rowIngredients,
        title = R.string.settings_ingredients,
        action = R.string.settings_data_clear,
        actionDescription = R.string.settings_ingredients_clear,
        done = R.string.settings_ingredients_cleared,
        amount = R.plurals.settings_dishes,
        question = Question(R.string.settings_ingredients_title, R.string.settings_ingredients_message),
        count = { dishes.load().dishes.size },
        clear = {
          try {
            val previous = dishes.load().dishes
            // A dish saved without ingredients is a dish forgotten.
            if (dishes.save(previous.map { it.copy(ingredients = emptyList()) })) ({ dishes.save(previous) }) else null
          } catch (_: IOException) {
            null
          }
        }
      )
    )
  }

  private suspend fun refresh(data: RememberedData) {
    val count = try {
      withContext(Dispatchers.IO) { data.count() }
    } catch (_: IOException) {
      null
    }
    val detail = when (count) {
      null -> getString(R.string.settings_data_unreadable)
      0 -> getString(R.string.settings_data_none)
      else -> resources.getQuantityString(data.amount, count, count)
    }
    data.row.tvDataText.setTitleAndDetail(data.title, detail)
    // Without hidden dishes there is nothing to say about them.
    if (data.row === binding.rowHiddenDishes) data.row.root.isVisible = count != 0
    data.row.btnDataClear.visibility = if (count != null && count > 0) View.VISIBLE else View.GONE
  }

  /** One text of two lines, read as one by screen readers: the [title] and a quieter [detail]. */
  private fun TextView.setTitleAndDetail(@StringRes title: Int, detail: String) {
    text = buildSpannedString {
      append(getString(title))
      append("\n")
      inSpans(
        AbsoluteSizeSpan(resources.getDimensionPixelSize(R.dimen.type_meta)),
        ForegroundColorSpan(ContextCompat.getColor(context, R.color.muted))
      ) { append(detail) }
    }
  }

  private fun askToClear(data: RememberedData) {
    val question = data.question ?: return clear(data)
    ourmealDialog(destructive = true)
      .setTitle(question.title)
      .setMessage(question.message)
      .setNegativeButton(R.string.cancel, null)
      .setPositiveButton(R.string.settings_data_clear) { _, _ -> clear(data) }
      .show()
  }

  private fun clear(data: RememberedData) {
    data.row.btnDataClear.isEnabled = false
    lifecycleScope.launch {
      val undo = withContext(NonCancellable + Dispatchers.IO) { data.clear() }
      data.row.btnDataClear.isEnabled = true
      refresh(data)
      if (undo == null) {
        binding.root.showSnackbar(getString(R.string.settings_data_error))
        return@launch
      }
      binding.root.showSnackbar(
        message = getString(data.done),
        actionLabel = getString(R.string.undo),
        onAction = { restore(data, undo) }
      )
    }
  }

  private fun restore(data: RememberedData, undo: () -> Boolean) {
    lifecycleScope.launch {
      val restored = withContext(NonCancellable + Dispatchers.IO) { undo() }
      refresh(data)
      if (!restored) binding.root.showSnackbar(getString(R.string.settings_data_error))
    }
  }
}
