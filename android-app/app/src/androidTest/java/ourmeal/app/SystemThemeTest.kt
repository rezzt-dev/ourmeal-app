package ourmeal.app

import android.content.Context
import android.content.res.Configuration
import android.os.ParcelFileDescriptor
import android.view.ContextThemeWrapper
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.view.WindowCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.ourmeat.R
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ourmeal.app.Ui.click
import ourmeal.app.Ui.eventually
import ourmeal.app.Ui.onMain
import ourmeal.app.Ui.waitFor
import ourmeal.app.Ui.windowView
import ourmeal.app.model.SharedDay
import ourmeal.app.model.SharedListRow
import ourmeal.app.model.TodayMenu
import java.time.LocalDate
import kotlin.random.Random

/** The app follows the light or dark theme of the device; shared images never change. */
@RunWith(AndroidJUnit4::class)
class SystemThemeTest {
  @get:Rule
  val appData = AppDataSandbox()

  private val instrumentation = InstrumentationRegistry.getInstrumentation()
  private val context = instrumentation.targetContext
  private var deviceMode = "auto"

  @Before
  fun rememberDeviceMode() {
    deviceMode = shell("cmd uimode night").substringAfter(":").trim()
  }

  @After
  fun restoreDeviceMode() {
    Ui.finishResumedActivities()
    shell("cmd uimode night $deviceMode")
  }

  @Test
  fun theAppFollowsTheThemeOfTheDevice() {
    for (night in listOf(false, true)) {
      setNight(night)
      ActivityScenario.launch(MainActivity::class.java).use { scenario ->
        eventually(scenario) { it.isNight() == night }
        scenario.onActivity {
          assertEquals(if (night) 0xFF121212.toInt() else 0xFFF6F7F2.toInt(), it.getColor(R.color.canvas))
          val bars = WindowCompat.getInsetsController(it.window, it.window.decorView)
          assertEquals(!night, bars.isAppearanceLightStatusBars)
          assertEquals(!night, bars.isAppearanceLightNavigationBars)
        }
      }
    }
  }

  @Test
  fun changingTheThemeKeepsTheDishTheWeekAndTheDay() {
    setNight(true)
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      eventually(scenario) { it.findViewById<View>(R.id.btnMenuTools).isEnabled }
      scenario.onActivity { it.findViewById<View>(R.id.btnNextWeek).performClick() }
      eventually(scenario) {
        it.findViewById<View>(R.id.btnToday).visibility == View.VISIBLE && it.findViewById<View>(R.id.btnMenuTools).isEnabled
      }
      scenario.onActivity {
        it.dayChip(2).performClick()
        it.findViewById<EditText>(R.id.etComida).setText("Arroz con verduras")
      }
      setNight(false)
      eventually(scenario) {
        !it.isNight() && it.findViewById<EditText>(R.id.etComida).text.toString() == "Arroz con verduras"
      }
      scenario.onActivity {
        assertEquals(View.VISIBLE, it.findViewById<View>(R.id.btnToday).visibility)
        assertTrue(it.dayChip(2).isSelected)
      }
    }
  }

  @Test
  fun changingTheThemeKeepsAHalfWrittenForm() {
    setNight(true)
    ActivityScenario.launch(ListActivity::class.java).use { scenario ->
      click(R.id.btnAddList)
      waitFor { onMain { windowView<EditText>(R.id.etListName) != null } }
      onMain { windowView<EditText>(R.id.etListName)!!.setText("Compra del domingo") }
      setNight(false)
      eventually(scenario) {
        !it.isNight() && windowView<EditText>(R.id.etListName)?.text?.toString() == "Compra del domingo"
      }
    }
  }

  @Test
  fun sharedImagesAreTheSameInBothThemes() {
    val rows = listOf(SharedListRow("Leche", "1,10 €", isBought = false), SharedListRow("Pan", null, isBought = true))
    val days = listOf(SharedDay("Lunes 21", "Lentejas", "—"))
    onMain {
      val (light, dark) = listOf(themed(night = false), themed(night = true))
      fun list(context: Context) = context.renderListCard("Compra", "1 de 2", rows, "Total: 1,10 €", Random(1))
      assertTrue(list(light).sameAs(list(dark)))
      assertTrue(light.renderMenuCard("21 – 27 dic", days).sameAs(dark.renderMenuCard("21 – 27 dic", days)))
    }
  }

  /** The launcher draws the widget again with its own resources when the theme changes. */
  @Test
  fun theWidgetTakesItsColorsFromWhoeverDrawsIt() {
    val menu = TodayMenuWidget.Content.Ready(TodayMenu(LocalDate.now(), lunch = "Lentejas", dinner = ""))
    onMain {
      val widget = TodayMenuWidget.render(context, menu, R.layout.widget_today_menu_wide, dishLines = 2)
      for (night in listOf(false, true)) {
        val launcher = themed(night)
        val view = widget.apply(launcher, FrameLayout(launcher))
        assertEquals(launcher.getColor(R.color.ink), view.findViewById<TextView>(R.id.widgetLunch).currentTextColor)
        assertEquals(launcher.getColor(R.color.muted), view.findViewById<TextView>(R.id.widgetDinner).currentTextColor)
      }
      assertNotEquals(themed(night = false).getColor(R.color.ink), themed(night = true).getColor(R.color.ink))
    }
  }

  private fun themed(night: Boolean): Context = ContextThemeWrapper(context, R.style.Theme_Ourmeal).apply {
    applyOverrideConfiguration(Configuration().apply {
      uiMode = if (night) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
    })
  }

  private fun MainActivity.dayChip(index: Int): View =
    findViewById<android.view.ViewGroup>(R.id.layoutDaySelector).getChildAt(index)

  private fun Context.isNight(): Boolean =
    resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

  private fun setNight(night: Boolean) {
    shell("cmd uimode night ${if (night) "yes" else "no"}")
  }

  private fun shell(command: String): String =
    ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(command))
      .bufferedReader().use { it.readText() }
}
