package ourmeal.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import ourmeal.app.controller.AppSettingsManager
import ourmeal.app.model.AppSettings
import ourmeal.app.model.TextCase
import java.io.IOException

/**
 * The settings in memory, shared by every screen, so that views can be drawn with them without
 * reading a file. Null until the first screen reads `app_settings.json`, or if it is damaged.
 */
internal object AppPreferences {
  private val state = MutableStateFlow<AppSettings?>(null)
  private val mutex = Mutex()

  val settings: StateFlow<AppSettings?> = state.asStateFlow()
  val textCase: TextCase get() = state.value?.textCase ?: TextCase.NORMAL

  /** Reads the file only the first time; IOException when it cannot be read. */
  @Throws(IOException::class)
  suspend fun load(context: Context): AppSettings = state.value ?: mutex.withLock {
    state.value ?: withContext(Dispatchers.IO) { AppSettingsManager(context).load() }.also { state.value = it }
  }

  /** The defaults stand in for a file that cannot be read. */
  suspend fun loadOrDefaults(context: Context): AppSettings = try {
    load(context)
  } catch (_: IOException) {
    AppSettings()
  }

  /**
   * Saves and applies [change] everywhere, even if the screen closes meanwhile. Quick changes are
   * written in the order they were made. Null when it could not be saved; nothing changes then.
   */
  suspend fun update(context: Context, change: (AppSettings) -> AppSettings): AppSettings? {
    val app = context.applicationContext
    return withContext(NonCancellable) {
      mutex.withLock {
        val previousCase = textCase
        val saved = withContext(Dispatchers.IO) { AppSettingsManager(app).update(change) } ?: return@withLock null
        state.value = saved
        app.applyTheme(saved.theme)
        if (saved.textCase != previousCase) TodayMenuWidget.requestRefresh(app)
        saved
      }
    }
  }

  /** Tests replace the file behind the app. */
  @androidx.annotation.VisibleForTesting
  fun forget() {
    state.value = null
  }
}
