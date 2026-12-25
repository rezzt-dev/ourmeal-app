package ourmeal.app.model

import com.google.gson.annotations.SerializedName

const val APP_SETTINGS_VERSION = 1

/** The theme picked in the settings; [SYSTEM] follows the light or dark theme of the phone. */
enum class AppTheme {
  @SerializedName("system") SYSTEM,
  @SerializedName("light") LIGHT,
  @SerializedName("dark") DARK
}

/**
 * How every text of the app is drawn. It only changes what is seen: names are stored, compared
 * and shared as they were written. Letters are replaced one by one, so a text keeps its length.
 */
enum class TextCase {
  @SerializedName("normal") NORMAL,
  @SerializedName("lower") LOWER,
  @SerializedName("upper") UPPER;

  fun convert(letter: Char): Char = when (this) {
    NORMAL -> letter
    LOWER -> letter.lowercaseChar()
    UPPER -> letter.uppercaseChar()
  }

  fun convert(text: String): String =
    if (this == NORMAL) text else String(CharArray(text.length) { convert(text[it]) })
}

/** The switches are nullable because Gson leaves a missing one as null; read the `is` properties. */
data class AppSettings(
  @SerializedName("version") val version: Int = APP_SETTINGS_VERSION,
  @SerializedName("theme") val theme: AppTheme = AppTheme.SYSTEM,
  @SerializedName("text_case") val textCase: TextCase = TextCase.NORMAL,
  @SerializedName("suggest_dishes") private val suggestDishes: Boolean? = true,
  @SerializedName("warn_repeats") private val warnRepeats: Boolean? = true,
  @SerializedName("keep_screen_on") private val keepScreenOn: Boolean? = false
) {
  /** Offer dishes of other weeks while a meal is typed. */
  val isSuggestingDishes: Boolean get() = suggestDishes ?: true

  /** Say under a dish that it is repeated. */
  val isWarningRepeats: Boolean get() = warnRepeats ?: true

  /** Keep the screen on while a shopping list is open. */
  val isKeepingScreenOn: Boolean get() = keepScreenOn ?: false

  fun withSuggestions(enabled: Boolean): AppSettings = copy(suggestDishes = enabled)
  fun withRepeatWarnings(enabled: Boolean): AppSettings = copy(warnRepeats = enabled)
  fun withScreenKeptOn(enabled: Boolean): AppSettings = copy(keepScreenOn = enabled)

  /** Whether an open screen built with these settings is still right with [other]; the system handles the theme. */
  fun looksLike(other: AppSettings): Boolean = copy(theme = other.theme) == other

  /** Gson leaves a missing or unknown value as null here, whatever its Kotlin type says. */
  fun sanitized(): AppSettings {
    val storedTheme: AppTheme? = theme
    val storedCase: TextCase? = textCase
    return AppSettings(
      version = if (version > 0) version else APP_SETTINGS_VERSION,
      theme = storedTheme ?: AppTheme.SYSTEM,
      textCase = storedCase ?: TextCase.NORMAL,
      suggestDishes = isSuggestingDishes,
      warnRepeats = isWarningRepeats,
      keepScreenOn = isKeepingScreenOn
    )
  }
}
