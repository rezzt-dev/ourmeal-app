package ourmeal.app

import android.os.Bundle
import android.view.ViewTreeObserver
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.LayoutInflaterCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import ourmeal.app.model.TextCase

/** Base of every screen: it is drawn with the chosen settings and rebuilt when they change. */
abstract class OurmealActivity : AppCompatActivity() {
  /** False in a screen that shows the changes by itself. */
  protected open val isRebuiltOnChanges = true

  override fun onCreate(savedInstanceState: Bundle?) {
    LayoutInflaterCompat.setFactory2(layoutInflater, TextCaseFactory(delegate))
    super.onCreate(savedInstanceState)
    val known = AppPreferences.settings.value
    if (known == null) holdFirstFrame()
    lifecycleScope.launch {
      val shown = known ?: AppPreferences.loadOrDefaults(applicationContext).also {
        if (it.textCase != TextCase.NORMAL) {
          window.decorView.applyTextCase(it.textCase)
          // A calendar restored with the screen was also created before the settings were read.
          applyTextCaseToWindows(it.textCase)
        }
        isReady = true
      }
      if (!isRebuiltOnChanges) return@launch
      AppPreferences.settings.filterNotNull().collect { if (!it.looksLike(shown)) recreate() }
    }
  }

  private var isReady = false

  /** Only when the app starts: nothing is drawn until the settings are read, so no text flickers. */
  private fun holdFirstFrame() {
    val content = window.decorView
    content.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
      override fun onPreDraw(): Boolean {
        if (isReady) content.viewTreeObserver.removeOnPreDrawListener(this)
        return isReady
      }
    })
  }
}
