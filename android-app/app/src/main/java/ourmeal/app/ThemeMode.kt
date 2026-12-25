package ourmeal.app

import android.app.UiModeManager
import android.content.Context
import ourmeal.app.model.AppTheme

/**
 * Hands [theme] to the system, which keeps it for this app, draws the launch screen with it and
 * recreates the open screens only when their colors change.
 */
internal fun Context.applyTheme(theme: AppTheme) {
  getSystemService(UiModeManager::class.java).setApplicationNightMode(
    when (theme) {
      AppTheme.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
      AppTheme.LIGHT -> UiModeManager.MODE_NIGHT_NO
      AppTheme.DARK -> UiModeManager.MODE_NIGHT_YES
    }
  )
}
