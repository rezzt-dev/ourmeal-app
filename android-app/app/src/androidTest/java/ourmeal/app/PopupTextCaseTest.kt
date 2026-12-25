package ourmeal.app

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.view.inspector.WindowInspector
import android.widget.EditText
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import app.ourmeat.R
import com.google.android.material.textfield.TextInputLayout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import ourmeal.app.Ui.click
import ourmeal.app.Ui.clickEntry
import ourmeal.app.Ui.eventually
import ourmeal.app.Ui.onMain
import ourmeal.app.Ui.waitFor
import ourmeal.app.Ui.windowView
import ourmeal.app.controller.AppSettingsManager
import ourmeal.app.controller.DataManager
import ourmeal.app.controller.MealDataManager
import ourmeal.app.controller.MergeOutcome
import ourmeal.app.controller.ProductPriceManager
import ourmeal.app.model.AppSettings
import ourmeal.app.model.Meal
import ourmeal.app.model.TextCase
import ourmeal.app.model.WeekUtils
import ourmeal.app.model.WeeklyMeals

/** Every menu, dialog, calendar and snackbar is drawn in the case chosen in the settings. */
@RunWith(Parameterized::class)
class PopupTextCaseTest(private val case: TextCase) {
  @get:Rule
  val appData = AppDataSandbox()

  private val context = InstrumentationRegistry.getInstrumentation().targetContext
  private val problems = mutableListOf<String>()

  @Before
  fun chooseCase() {
    assertTrue(AppSettingsManager(context).update { AppSettings(textCase = case) } != null)
  }

  @After
  fun closeScreens() = Ui.finishResumedActivities()

  @Test
  fun popupsOfTheMenu() {
    val weekId = WeekUtils.getCurrentWeekId()
    for (id in listOf(weekId, WeekUtils.getPreviousWeek(weekId))) {
      MealDataManager(context).saveWeeklyMeal(WeeklyMeals(id).apply {
        WeeklyMeals.DAYS.forEach { setMealForDay(it, if (id == weekId) Meal("Lentejas", "") else Meal("Arroz", "Sopa")) }
      })
    }
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      eventually(scenario) { it.findViewById<View>(R.id.btnShareMenu).isEnabled }
      click(R.id.btnShareMenu)
      checkPopup("share menu", "Como texto")
      closeMenu()
      click(R.id.btnMenuTools)
      checkPopup("menu tools", "Vaciar la semana")
      clickEntry("Vaciar la semana")
      checkDialog("clear week")
      click(R.id.btnMenuTools)
      clickEntry("Copiar la semana anterior")
      checkDialog("copy conflict")
      click(R.id.btnMenuTools)
      clickEntry("Copiar el " + dayName() + " a otros días…")
      checkDialog("copy day")
      click(R.id.btnOpenCalendar)
      waitFor { onMain { windowView<View>(com.google.android.material.R.id.mtrl_picker_header_toggle)?.isShown == true } }
      check("calendar")
      click(com.google.android.material.R.id.mtrl_picker_header_toggle)
      waitFor { onMain { windowView<View>(com.google.android.material.R.id.mtrl_picker_text_input_date)?.isShown == true } }
      onMain { pickerField().editText!!.setText("99/99/9999") }
      waitFor { onMain { pickerField().error != null } }
      check("calendar as text")
      onMain {
        pickerField().editText!!.apply { requestFocus(); text = null }
      }
      waitFor { onMain { pickerField().error == null } }
      check("calendar example")
      click(com.google.android.material.R.id.cancel_button)
    }
    finish()
  }

  @Test
  fun popupsOfTheLists() {
    val id = createList()
    ActivityScenario.launch(ListActivity::class.java).use {
      waitFor { onMain { windowView<View>(R.id.btnListRowActions)?.isShown == true } }
      click(R.id.btnAddList)
      checkDialog("create list")
      click(R.id.btnListRowActions)
      checkPopup("row actions", "Eliminar")
      clickEntry("Cambiar nombre")
      checkDialog("rename list")
      click(R.id.btnListRowActions)
      clickEntry("Eliminar")
      checkDialog("delete list", android.R.id.button1)
      waitFor { DataManager(context).getListById(id) == null }
      waitFor { Ui.snackbarText().isNotEmpty() }
      check("snackbar")
    }
    finish()
  }

  @Test
  fun popupsOfAList() {
    val id = createList()
    ProductPriceManager(context).update { it.remember("Pan", 120, now = 1) }
    val intent = Intent(context, ListDetailActivity::class.java).putExtra(ListDetailActivity.EXTRA_LIST_ID, id)
    ActivityScenario.launch<ListDetailActivity>(intent).use {
      waitFor { onMain { windowView<View>(R.id.btnItemActions)?.isShown == true } }
      click(R.id.btnItemActions)
      checkPopup("item actions", "Eliminar")
      clickEntry("Cambiar nombre")
      checkDialog("rename item")
      click(R.id.btnItemPrice)
      waitFor { onMain { windowView<View>(R.id.btnQuantityMore)?.isShown == true } }
      click(R.id.btnQuantityMore)
      checkDialog("price")
      click(R.id.btnShare)
      checkPopup("share list", "Texto con precios")
      closeMenu()
      click(R.id.btnListActions)
      checkPopup("list actions", "Duplicar la lista")
      clickEntry("Duplicar la lista")
      checkDialog("duplicate")
      click(R.id.btnAddItem)
      checkDialog("add item")
    }
    finish()
  }

  /** A snackbar still open when the case changes follows it like the screen below. */
  @Test
  fun anOpenSnackbarFollowsTheChange() {
    ActivityScenario.launch(SettingsActivity::class.java).use { scenario ->
      eventually(scenario) { it.findViewById<View>(R.id.settingsPanels).isShown }
      click(R.id.btnResetSettings)
      waitFor { Ui.snackbarText().isNotEmpty() }
      click(if (case == TextCase.UPPER) R.id.rbTextUpper else R.id.rbTextLower)
      waitFor { AppSettingsManager(context).load().textCase == case }
      eventually(scenario) { AppPreferences.textCase == case }
      InstrumentationRegistry.getInstrumentation().waitForIdleSync()
      onMain {
        val bar = windowView<View>(com.google.android.material.R.id.snackbar_text)!!.parent as View
        shownTexts(bar).filter { it != case.convert(it) }.forEach { problems += "open snackbar: $it" }
      }
    }
    finish()
  }

  /** After the system closes the app, a calendar comes back before the settings are read. */
  @Test
  fun aCalendarRestoredOnStartFollowsTheCase() {
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      eventually(scenario) { it.findViewById<View>(R.id.btnOpenCalendar).isShown }
      click(R.id.btnOpenCalendar)
      waitFor { onMain { windowView<View>(com.google.android.material.R.id.mtrl_picker_header_toggle)?.isShown == true } }
      scenario.onActivity { AppPreferences.forget() }
      scenario.recreate()
      waitFor { onMain { windowView<View>(com.google.android.material.R.id.mtrl_picker_header_toggle)?.isShown == true } }
      waitFor { AppPreferences.settings.value != null }
      check("restored calendar")
    }
    finish()
  }

  private fun createList(): Long =
    (DataManager(context).createListWithItems("Semana", listOf("Pan")) as MergeOutcome.Saved).listId

  private fun dayName(): String = java.time.LocalDate.now().dayOfWeek
    .getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.forLanguageTag("es-ES"))

  private fun pickerField(): TextInputLayout =
    windowView(com.google.android.material.R.id.mtrl_picker_text_input_date)!!

  private fun checkPopup(name: String, entry: String) {
    waitFor { Ui.entryEnabled(entry) != null }
    check(name)
  }

  private fun closeMenu() = InstrumentationRegistry.getInstrumentation().run {
    val open = onMain { WindowInspector.getGlobalWindowViews().size }
    uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
    waitFor { onMain { WindowInspector.getGlobalWindowViews().size < open } }
  }

  /** Checks the open dialog and closes it with [button]. */
  private fun checkDialog(name: String, button: Int = android.R.id.button2) {
    waitFor { onMain { windowView<View>(android.R.id.button2)?.isShown == true } }
    check(name)
    click(button)
    waitFor { onMain { windowView<View>(android.R.id.button2) == null } }
  }

  /** Notes every visible text, in any window, that is not drawn in the chosen case. */
  private fun check(name: String) {
    InstrumentationRegistry.getInstrumentation().waitForIdleSync()
    onMain {
      WindowInspector.getGlobalWindowViews().flatMap(::shownTexts)
        .filter { it != case.convert(it) }
        .forEach { problems += "$name: $it" }
    }
  }

  private fun shownTexts(view: View): List<String> = when {
    !view.isShown -> emptyList()
    view is TextView -> listOf(
      // What the view really draws, not what its transformation would return.
      view.layout?.text?.toString().orEmpty(),
      if (view is EditText) view.hint?.toString().orEmpty() else ""
    )
    view is ViewGroup -> (0 until view.childCount).flatMap { shownTexts(view.getChildAt(it)) } +
      listOfNotNull((view as? TextInputLayout)?.hint?.toString())
    else -> emptyList()
  }

  private fun finish() = assertEquals("", problems.distinct().joinToString("\n"))

  companion object {
    @JvmStatic
    @Parameterized.Parameters(name = "{0}")
    fun cases() = listOf(TextCase.LOWER, TextCase.UPPER)
  }
}
