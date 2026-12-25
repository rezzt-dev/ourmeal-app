package ourmeal.app

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ourmeal.app.model.AppSettings
import ourmeal.app.model.AppTheme
import ourmeal.app.model.TextCase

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
  fun settingsAreStoredWithStableNames() {
    assertEquals(
      """{"version":1,"theme":"dark","text_case":"upper","suggest_dishes":true,"warn_repeats":true,"keep_screen_on":false}""",
      gson.toJson(AppSettings(theme = AppTheme.DARK, textCase = TextCase.UPPER))
    )
  }

  @Test
  fun missingOrUnknownValuesFallBackToTheDefaults() {
    listOf("{}", """{"theme":null}""", """{"version":0,"theme":"sepia","text_case":"title"}""").forEach { json ->
      assertEquals(AppSettings(), read(json))
    }
  }

  /** Files saved before these options existed keep the behavior the app had then. */
  @Test
  fun olderFilesKeepSuggestionsAndWarnings() {
    val settings = read("""{"version":1,"theme":"light"}""")
    assertEquals(AppTheme.LIGHT, settings.theme)
    assertEquals(TextCase.NORMAL, settings.textCase)
    assertTrue(settings.isSuggestingDishes)
    assertTrue(settings.isWarningRepeats)
    assertFalse(settings.isKeepingScreenOn)
  }

  @Test
  fun everyChoiceSurvivesBeingSaved() {
    TextCase.entries.forEach { case ->
      val settings = AppSettings(textCase = case)
        .withSuggestions(false).withRepeatWarnings(false).withScreenKeptOn(true)
      val stored = read(gson.toJson(settings))
      assertEquals(settings, stored)
      assertFalse(stored.isSuggestingDishes)
      assertFalse(stored.isWarningRepeats)
      assertTrue(stored.isKeepingScreenOn)
    }
  }

  @Test
  fun onlyTheThemeLeavesOpenScreensAsTheyAre() {
    assertTrue(AppSettings().looksLike(AppSettings(theme = AppTheme.DARK)))
    assertFalse(AppSettings().looksLike(AppSettings(textCase = TextCase.LOWER)))
  }

  @Test
  fun lettersChangeCaseWithoutChangingTheLength() {
    val text = "Piñones y Açaí, 500 g ß €"
    assertEquals(text, TextCase.NORMAL.convert(text))
    assertEquals("piñones y açaí, 500 g ß €", TextCase.LOWER.convert(text))
    assertEquals("PIÑONES Y AÇAÍ, 500 G ß €", TextCase.UPPER.convert(text))
  }
}
