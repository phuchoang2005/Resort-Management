package org.mobile.resort

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import java.util.Locale
import org.mobile.resort.navigation.AppNavHost
import org.mobile.resort.ui.theme.AndroidTheme

class MainActivity : ComponentActivity() {
    // The UI text is Vietnamese only, so system widgets like the date picker must match.
    override fun attachBaseContext(newBase: Context) {
        val config = Configuration(newBase.resources.configuration).apply { setLocale(Locale.forLanguageTag("vi-VN")) }
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        val container = (application as ResortApplication).container
        setContent {
            AndroidTheme {
                AppNavHost(container)
            }
        }
    }
}
