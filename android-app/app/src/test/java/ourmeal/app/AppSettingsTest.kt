package ourmeal.app

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test
import ourmeal.app.model.AppSettings
import ourmeal.app.model.AppTheme

class AppSettingsTest {
  private val gson = Gson()

  private fun read(json: String): AppSettings = gson.fromJson(json, AppSettings::class.java).sanitized()

  @Test
  fun followsThePhoneByDefault() {
    assertEquals(AppTheme.SYSTEM, AppSettings().theme)
  }

  @Test
  fun everyThemeSurvivesBeingSaved() {
    AppTheme.entries.forEach { theme ->
      val settings = AppSettings(theme = theme)
      assertEquals(settings, read(gson.toJson(settings)))
    }
  }

  @Test
  fun themesAreStoredWithStableNames() {
    assertEquals("""{"version":1,"theme":"dark"}""", gson.toJson(AppSettings(theme = AppTheme.DARK)))
  }

  @Test
  fun missingOrUnknownValuesFallBackToTheDefaults() {
    listOf("{}", """{"theme":null}""", """{"version":0,"theme":"sepia"}""").forEach { json ->
      assertEquals(AppSettings(), read(json))
    }
  }
}
