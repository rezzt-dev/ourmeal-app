package ourmeal.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import app.ourmeat.R
import app.ourmeat.databinding.ActivitySettingsBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import ourmeal.app.controller.AppSettingsManager
import ourmeal.app.model.AppTheme
import java.io.IOException

/** Settings of the app, opened from the header of the menu: for now, its theme. */
class SettingsActivity : AppCompatActivity() {
  private lateinit var binding: ActivitySettingsBinding
  private lateinit var settingsManager: AppSettingsManager
  /** Quick taps are saved in the order they were made, so the last one wins. */
  private val saveMutex = Mutex()
  private var savedTheme = AppTheme.SYSTEM

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableThemedEdgeToEdge()
    binding = ActivitySettingsBinding.inflate(layoutInflater)
    setContentView(binding.root)
    binding.root.applyScreenInsets()
    settingsManager = AppSettingsManager(this)
    binding.btnBack.setOnClickListener { finish() }
    loadSettings()
  }

  private fun loadSettings() {
    lifecycleScope.launch {
      val settings = try {
        withContext(Dispatchers.IO) { settingsManager.load() }
      } catch (_: IOException) {
        null
      }
      binding.themePanel.isVisible = settings != null
      binding.statePanel.root.isVisible = settings == null
      if (settings == null) {
        showErrorState()
        return@launch
      }
      savedTheme = settings.theme
      showTheme(savedTheme)
    }
  }

  private fun showErrorState() {
    binding.statePanel.bindState(
      title = getString(R.string.settings_error_title),
      body = getString(R.string.settings_error_body),
      icon = R.drawable.ic_alert,
      actionLabel = getString(R.string.retry),
      onAction = ::loadSettings
    )
  }

  /** Marks [theme] without taking it for a choice of the user. */
  private fun showTheme(theme: AppTheme) {
    binding.rgTheme.setOnCheckedChangeListener(null)
    binding.rgTheme.check(
      when (theme) {
        AppTheme.SYSTEM -> R.id.rbThemeSystem
        AppTheme.LIGHT -> R.id.rbThemeLight
        AppTheme.DARK -> R.id.rbThemeDark
      }
    )
    binding.rgTheme.setOnCheckedChangeListener { _, checkedId ->
      chooseTheme(
        when (checkedId) {
          R.id.rbThemeLight -> AppTheme.LIGHT
          R.id.rbThemeDark -> AppTheme.DARK
          else -> AppTheme.SYSTEM
        }
      )
    }
  }

  /** Saved and applied together, even if the screen closes or is recreated meanwhile. */
  private fun chooseTheme(theme: AppTheme) {
    lifecycleScope.launch {
      val saved = withContext(NonCancellable + Dispatchers.IO) {
        saveMutex.withLock {
          settingsManager.update { it.copy(theme = theme) }?.also { applicationContext.applyTheme(it.theme) }
        }
      }
      if (saved != null) {
        savedTheme = saved.theme
      } else {
        showTheme(savedTheme)
        binding.root.showSnackbar(getString(R.string.settings_save_error))
      }
    }
  }
}
