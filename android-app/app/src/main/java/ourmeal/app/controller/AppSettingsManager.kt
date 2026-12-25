package ourmeal.app.controller

import android.content.Context
import ourmeal.app.model.AppSettings

/** `app_settings.json`: what the user picks in the settings screen. */
class AppSettingsManager(context: Context) {
  private val document = JsonDocument(
    context, "app_settings.json", AppSettings::class.java, ::AppSettings, AppSettings::sanitized
  )

  /** The default settings when the file does not exist; IOException when it cannot be read. */
  fun load(): AppSettings = document.load()

  /** Read-modify-write under the file lock. Null when reading or writing fails. */
  fun update(change: (AppSettings) -> AppSettings): AppSettings? = document.update(change)
}
