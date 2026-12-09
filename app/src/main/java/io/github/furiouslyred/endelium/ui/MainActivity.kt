package io.github.furiouslyred.endelium.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import io.github.furiouslyred.endelium.core.PrefKeys
import io.github.furiouslyred.endelium.ui.screens.SettingsScreen
import io.github.furiouslyred.endelium.ui.theme.EndeliumTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(PrefKeys.PREFS_NAME, MODE_PRIVATE)
        val state = SettingsState(prefs)

        setContent {
            // Re-read the theme fields so appearance changes apply immediately.
            val themeMode = state.themeMode
            val dynamicColor = state.dynamicColor
            val amoled = state.amoled

            EndeliumTheme(
                themeMode = themeMode,
                dynamicColor = dynamicColor,
                amoled = amoled,
            ) {
                SettingsScreen(state = state)
            }
        }
    }
}
