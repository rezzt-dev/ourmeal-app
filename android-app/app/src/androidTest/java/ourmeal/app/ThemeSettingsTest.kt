package ourmeal.app

import android.content.Context
import android.content.res.Configuration
import android.os.ParcelFileDescriptor
import android.view.View
import android.widget.RadioButton
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.ourmeat.R
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ourmeal.app.Ui.click
import ourmeal.app.Ui.eventually
import ourmeal.app.Ui.onMain
import ourmeal.app.Ui.waitFor
import ourmeal.app.Ui.windowView
import ourmeal.app.controller.AppSettingsManager
import ourmeal.app.model.AppSettings
import ourmeal.app.model.AppTheme
import java.io.File

/** The theme picked in the settings wins over the one of the phone, and is remembered. */
@RunWith(AndroidJUnit4::class)
class ThemeSettingsTest {
  @get:Rule
  val appData = AppDataSandbox()

  private val instrumentation = InstrumentationRegistry.getInstrumentation()
  private val context = instrumentation.targetContext
  private var deviceMode = "auto"

  @Before
  fun startInLightFollowingTheDevice() {
    deviceMode = shell("cmd uimode night").substringAfter(":").trim()
    shell("cmd uimode night no")
    context.applyTheme(AppTheme.SYSTEM)
  }

  @After
  fun restoreThemes() {
    Ui.finishResumedActivities()
    context.applyTheme(AppTheme.SYSTEM)
    shell("cmd uimode night $deviceMode")
  }

  @Test
  fun theGearOfTheMenuOpensTheSettings() {
    ActivityScenario.launch(MainActivity::class.java).use {
      click(R.id.btnSettings)
      waitFor { onMain { isChecked(R.id.rbThemeSystem) } }
    }
  }

  @Test
  fun aPickedThemeIsAppliedAndRemembered() {
    ActivityScenario.launch(SettingsActivity::class.java).use { scenario ->
      eventually(scenario) { !it.isNight() && isChecked(R.id.rbThemeSystem) }
      click(R.id.rbThemeDark)
      eventually(scenario) { it.isNight() && isChecked(R.id.rbThemeDark) }
      assertEquals(AppTheme.DARK, AppSettingsManager(context).load().theme)
    }
    ActivityScenario.launch(MainActivity::class.java).use { scenario -> eventually(scenario) { it.isNight() } }
    ActivityScenario.launch(SettingsActivity::class.java).use { scenario ->
      eventually(scenario) { isChecked(R.id.rbThemeDark) }
      click(R.id.rbThemeSystem)
      eventually(scenario) { !it.isNight() && isChecked(R.id.rbThemeSystem) }
    }
  }

  @Test
  fun theLightThemeIgnoresADarkPhone() {
    shell("cmd uimode night yes")
    ActivityScenario.launch(SettingsActivity::class.java).use { scenario ->
      eventually(scenario) { it.isNight() && isChecked(R.id.rbThemeSystem) }
      click(R.id.rbThemeLight)
      eventually(scenario) { !it.isNight() && isChecked(R.id.rbThemeLight) }
    }
  }

  /** As on a new phone: the settings came in a backup, but the system knows nothing of them. */
  @Test
  fun openingTheAppAppliesTheSavedTheme() {
    AppSettingsManager(context).update { AppSettings(theme = AppTheme.DARK) }
    ActivityScenario.launch(MainActivity::class.java).use { scenario -> eventually(scenario) { it.isNight() } }
  }

  @Test
  fun aDamagedFileShowsAnErrorAndIsNotOverwritten() {
    val file = File(context.filesDir, "app_settings.json").apply { writeText("{broken") }
    ActivityScenario.launch(SettingsActivity::class.java).use { scenario ->
      eventually(scenario) {
        it.findViewById<View>(R.id.btnStateAction).isShown && !it.findViewById<View>(R.id.settingsPanels).isShown
      }
    }
    assertEquals("{broken", file.readText())
  }

  private fun isChecked(id: Int): Boolean = windowView<RadioButton>(id)?.let { it.isShown && it.isChecked } == true

  private fun Context.isNight(): Boolean =
    resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

  private fun shell(command: String): String =
    ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(command))
      .bufferedReader().use { it.readText() }
}
