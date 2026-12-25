package ourmeal.app

import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.widget.AppCompatEditText
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.ourmeat.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.TextInputLayout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ourmeal.app.Ui.click
import ourmeal.app.Ui.eventually
import ourmeal.app.Ui.onMain
import ourmeal.app.Ui.waitFor
import ourmeal.app.Ui.windowView
import ourmeal.app.controller.AppSettingsManager
import ourmeal.app.controller.DataManager
import ourmeal.app.controller.DishSuggestionManager
import ourmeal.app.controller.MealDataManager
import ourmeal.app.controller.ProductPriceManager
import ourmeal.app.model.AppSettings
import ourmeal.app.model.TextCase

/** The options of the settings screen besides the theme, and what each one changes elsewhere. */
@RunWith(AndroidJUnit4::class)
class AppSettingsFlowTest {
  @get:Rule
  val appData = AppDataSandbox()

  private val context = InstrumentationRegistry.getInstrumentation().targetContext

  @After
  fun closeScreens() = Ui.finishResumedActivities()

  @Test
  fun theSliderChangesEveryTextAndIsRemembered() {
    ActivityScenario.launch(SettingsActivity::class.java).use { scenario ->
      eventually(scenario) { it.findViewById<View>(R.id.settingsPanels).isShown }
      click(R.id.rbTextUpper)
      eventually(scenario) { drawn(R.id.btnResetSettings) == "RESTABLECER AJUSTES" }
      assertEquals(TextCase.UPPER, AppSettingsManager(context).load().textCase)
      click(R.id.rbTextLower)
      eventually(scenario) { drawn(R.id.btnResetSettings) == "restablecer ajustes" }
      assertEquals("MAYÚSCULAS", onMain { drawn(R.id.rbTextUpper) })
      click(R.id.rbTextNormal)
      eventually(scenario) { drawn(R.id.btnResetSettings) == "Restablecer ajustes" }
    }
  }

  /** The first screen of the app reads the settings before it is drawn. */
  @Test
  fun theCaseIsThereWhenTheAppStarts() {
    save(AppSettings(textCase = TextCase.UPPER))
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      eventually(scenario) {
        drawn(R.id.tvScreenTitle) == "TU SEMANA, SOBRE LA MESA." &&
          it.findViewById<TextView>(R.id.etComida).hint == "AÑADIR COMIDA"
      }
    }
  }

  @Test
  fun aScreenLeftOpenChangesToo() {
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      click(R.id.btnSettings)
      click(R.id.rbTextUpper)
      waitFor { AppSettingsManager(context).load().textCase == TextCase.UPPER }
      click(R.id.btnBack)
      eventually(scenario) { it.hasWindowFocus() && drawn(R.id.btnPrepareShopping) == "PREPARAR LA COMPRA" }
    }
  }

  @Test
  fun whatIsWrittenKeepsItsCase() {
    save(AppSettings(textCase = TextCase.UPPER))
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      eventually(scenario) { it.findViewById<View>(R.id.etComida).isShown }
      scenario.onActivity {
        val field = it.findViewById<AppCompatEditText>(R.id.etComida)
        field.setText("Piñones")
        field.append(" con Arroz")
      }
      assertEquals("PIÑONES CON ARROZ", onMain { drawn(R.id.etComida) })
    }
    waitFor { MealDataManager(context).loadWeeklyMeals().any { week -> week.meals.values.any { it.comida == "Piñones con Arroz" } } }
  }

  @Test
  fun formsAndTheirErrorsFollowTheCase() {
    save(AppSettings(textCase = TextCase.LOWER))
    val list = DataManager(context).createListWithItems("Semana", listOf("Pan"))
    val id = (list as ourmeal.app.controller.MergeOutcome.Saved).listId
    val intent = android.content.Intent(context, ListDetailActivity::class.java)
      .putExtra(ListDetailActivity.EXTRA_LIST_ID, id)
    ActivityScenario.launch<ListDetailActivity>(intent).use {
      click(R.id.btnAddItem)
      waitFor { onMain { windowView<TextView>(R.id.etItemName) != null } }
      onMain { windowView<TextView>(R.id.etItemName)!!.text = "PAN" }
      onMain { windowView<TextView>(android.R.id.button1)!!.performClick() }
      waitFor { onMain { windowView<TextInputLayout>(R.id.itemNameField)?.error == "ese producto ya está en la lista" } }
      onMain {
        assertEquals("producto", windowView<TextInputLayout>(R.id.itemNameField)!!.hint)
        assertEquals("añadir", drawn(android.R.id.button1))
      }
    }
    assertEquals(listOf("Pan"), DataManager(context).getListById(id)!!.items.map { it.name })
  }

  @Test
  fun aListKeepsTheScreenOnOnlyWhenAsked() {
    val list = DataManager(context).createListWithItems("Semana", listOf("Pan"))
    val intent = android.content.Intent(context, ListDetailActivity::class.java)
      .putExtra(ListDetailActivity.EXTRA_LIST_ID, (list as ourmeal.app.controller.MergeOutcome.Saved).listId)
    fun ListDetailActivity.staysOn() =
      window.attributes.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON != 0
    ActivityScenario.launch<ListDetailActivity>(intent).use { scenario ->
      eventually(scenario) { it.findViewById<View>(R.id.progressCard).isShown }
      scenario.onActivity { assertFalse(it.staysOn()) }
    }
    AppPreferences.forget()
    save(AppSettings().withScreenKeptOn(true))
    ActivityScenario.launch<ListDetailActivity>(intent).use { scenario -> eventually(scenario) { it.staysOn() } }
  }

  @Test
  fun resettingCanBeUndone() {
    ActivityScenario.launch(SettingsActivity::class.java).use { scenario ->
      eventually(scenario) { it.findViewById<View>(R.id.settingsPanels).isShown }
      assertFalse(onMain { windowView<View>(R.id.btnResetSettings)!!.isShown })
      click(R.id.switchRepeats)
      waitFor { !AppSettingsManager(context).load().isWarningRepeats }
      click(R.id.btnResetSettings)
      waitFor { AppSettingsManager(context).load() == AppSettings() }
      eventually(scenario) { it.findViewById<MaterialSwitch>(R.id.switchRepeats).isChecked }
      click(com.google.android.material.R.id.snackbar_action)
      waitFor { !AppSettingsManager(context).load().isWarningRepeats }
      eventually(scenario) { !it.findViewById<MaterialSwitch>(R.id.switchRepeats).isChecked }
    }
  }

  @Test
  fun rememberedPricesAreClearedAfterAskingAndComeBack() {
    ProductPriceManager(context).update { it.remember("Pan", 120, now = 1) }
    ActivityScenario.launch(SettingsActivity::class.java).use {
      waitFor { onMain { clearButton(R.id.rowPrices)?.isShown == true } }
      onMain { clearButton(R.id.rowPrices)!!.performClick() }
      assertEquals(1, ProductPriceManager(context).load().prices.size)
      click(android.R.id.button1)
      waitFor { ProductPriceManager(context).load().prices.isEmpty() }
      waitFor { onMain { clearButton(R.id.rowPrices)?.isShown == false } }
      click(com.google.android.material.R.id.snackbar_action)
      waitFor { ProductPriceManager(context).load().byKey() == mapOf("pan" to 120L) }
    }
  }

  @Test
  fun hiddenDishesAreSuggestedAgain() {
    DishSuggestionManager(context).update { it.hide("lentejas").hide("sopa") }
    ActivityScenario.launch(SettingsActivity::class.java).use {
      waitFor { onMain { clearButton(R.id.rowHiddenDishes)?.isShown == true } }
      onMain { clearButton(R.id.rowHiddenDishes)!!.performClick() }
      waitFor { DishSuggestionManager(context).load().hidden.isEmpty() }
      click(com.google.android.material.R.id.snackbar_action)
      waitFor { DishSuggestionManager(context).load().hidden == listOf("lentejas", "sopa") }
    }
  }

  /** A long title takes two lines, which must not bring its original case back. */
  @Test
  fun longDialogTitlesFollowTheCase() {
    save(AppSettings(textCase = TextCase.UPPER))
    ProductPriceManager(context).update { it.remember("Pan", 120, now = 1) }
    ActivityScenario.launch(SettingsActivity::class.java).use {
      waitFor { onMain { clearButton(R.id.rowPrices)?.isShown == true } }
      onMain { clearButton(R.id.rowPrices)!!.performClick() }
      waitFor { onMain { windowView<View>(androidx.appcompat.R.id.alertTitle)?.isLaidOut == true } }
      assertEquals("¿BORRAR LOS PRECIOS RECORDADOS?", onMain { drawn(androidx.appcompat.R.id.alertTitle) })
      click(android.R.id.button2)
    }
  }

  /** A damaged file keeps the app working with the defaults and is left as it was. */
  @Test
  fun aDamagedFileDoesNotStopTheApp() {
    val file = java.io.File(context.filesDir, "app_settings.json").apply { writeText("{broken") }
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      eventually(scenario) { it.findViewById<View>(R.id.etComida).isShown }
    }
    assertNull(AppPreferences.settings.value)
    assertEquals("{broken", file.readText())
  }

  private fun save(settings: AppSettings) {
    assertTrue(AppSettingsManager(context).update { settings } != null)
  }

  private fun clearButton(row: Int): MaterialButton? =
    windowView<View>(row)?.findViewById(R.id.btnDataClear)

  /** The text of a view as the user sees it. */
  private fun drawn(id: Int): String {
    val view = windowView<TextView>(id) ?: return ""
    return (view.transformationMethod?.getTransformation(view.text, view) ?: view.text).toString()
  }
}
