package ourmeal.app.model

import com.google.gson.annotations.SerializedName

const val APP_SETTINGS_VERSION = 1

/** The theme picked in the settings; [SYSTEM] follows the light or dark theme of the phone. */
enum class AppTheme {
  @SerializedName("system") SYSTEM,
  @SerializedName("light") LIGHT,
  @SerializedName("dark") DARK
}

data class AppSettings(
  @SerializedName("version") val version: Int = APP_SETTINGS_VERSION,
  @SerializedName("theme") val theme: AppTheme = AppTheme.SYSTEM
) {
  /** Gson leaves a missing or unknown theme as null here, whatever its Kotlin type says. */
  fun sanitized(): AppSettings {
    val stored: AppTheme? = theme
    return AppSettings(
      version = if (version > 0) version else APP_SETTINGS_VERSION,
      theme = stored ?: AppTheme.SYSTEM
    )
  }
}
