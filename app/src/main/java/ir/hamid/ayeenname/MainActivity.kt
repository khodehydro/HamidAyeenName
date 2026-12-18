package ir.hamid.ayeenname

import android.os.Bundle
import android.util.DisplayMetrics
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.Density
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import ir.hamid.ayeenname.ui.AyinNameApp
import ir.hamid.ayeenname.ui.theme.AyinNameTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferences = getSharedPreferences("app_preferences", MODE_PRIVATE)
        setContent {
            var darkTheme by remember { mutableStateOf(preferences.getBoolean(KEY_DARK_THEME, false)) }
            var textSize by remember { mutableIntStateOf(preferences.getInt(KEY_TEXT_SIZE, 1).coerceIn(0, 2)) }

            // Like the reference app: use the device's stable baseline density, then apply this app's own
            // text-size choice. Android's system font/display-size overrides do not control the app UI.
            val appDensity = (DisplayMetrics.DENSITY_DEVICE_STABLE / DisplayMetrics.DENSITY_DEFAULT.toFloat()) * .75f
            val appFontScale = listOf(.9f, 1f, 1.15f)[textSize]
            CompositionLocalProvider(LocalDensity provides Density(appDensity, appFontScale)) {
                AyinNameTheme(darkTheme = darkTheme) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        AyinNameApp(
                            darkTheme = darkTheme,
                            onDarkThemeChange = { enabled ->
                                darkTheme = enabled
                                preferences.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
                            },
                            textSize = textSize,
                            onTextSizeChange = { size ->
                                textSize = size.coerceIn(0, 2)
                                preferences.edit().putInt(KEY_TEXT_SIZE, textSize).apply()
                            },
                        )
                    }
                }
            }
        }
    }

    private companion object {
        const val KEY_DARK_THEME = "dark_theme"
        const val KEY_TEXT_SIZE = "text_size"
    }
}
