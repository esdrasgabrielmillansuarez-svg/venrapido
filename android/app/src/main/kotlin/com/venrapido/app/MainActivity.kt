package com.venrapido.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.venrapido.app.ui.theme.VenRapidoTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    enableEdgeToEdge()
    setContent { VenRapidoApp() }
  }
}

private const val PREFS_NAME = "venrapido_prefs"
private const val KEY_DARK_THEME = "dark_theme"

private fun Context.findActivity(): ComponentActivity? {
  var current: Context = this
  while (current is android.content.ContextWrapper) {
    if (current is ComponentActivity) return current
    current = current.baseContext
  }
  return null
}

@Composable
private fun VenRapidoApp() {
  val systemDark = isSystemInDarkTheme()
  val context = LocalView.current.context
  val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
  var darkTheme by rememberSaveable {
    mutableStateOf(prefs.getBoolean(KEY_DARK_THEME, systemDark))
  }

  val view = LocalView.current
  val activity = LocalContext.current.findActivity()
  SideEffect {
    val window = activity?.window ?: return@SideEffect
    val controller = WindowCompat.getInsetsController(window, view)
    controller.isAppearanceLightStatusBars = !darkTheme
    controller.isAppearanceLightNavigationBars = !darkTheme
  }

  VenRapidoTheme(
    darkTheme = darkTheme,
    onToggleTheme = {
      darkTheme = !darkTheme
      prefs.edit().putBoolean(KEY_DARK_THEME, darkTheme).apply()
    },
  ) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      MainNavigation()
    }
  }
}
