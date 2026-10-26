package org.mobile.resort

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.mobile.resort.navigation.AppNavHost
import org.mobile.resort.ui.theme.AndroidTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as ResortApplication).container
        setContent {
            AndroidTheme {
                AppNavHost(container)
            }
        }
    }
}
