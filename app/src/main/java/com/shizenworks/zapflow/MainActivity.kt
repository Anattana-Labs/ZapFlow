package com.shizenworks.zapflow

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.shizenworks.zapflow.data.preferences.ThemeMode
import com.shizenworks.zapflow.data.preferences.UserSettings
import com.shizenworks.zapflow.ui.navigation.ZapFlowNavShell
import com.shizenworks.zapflow.ui.theme.ZapFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContainer = (application as ZapFlowApplication).container
        val systemBarStyle = SystemBarStyle.auto(
            android.graphics.Color.TRANSPARENT,
            android.graphics.Color.TRANSPARENT,
        ) { resources ->
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        }
        enableEdgeToEdge(statusBarStyle = systemBarStyle, navigationBarStyle = systemBarStyle)
        setContent {
            val settings by appContainer.settingsRepository.settings.collectAsState(initial = UserSettings())
            val systemDark = isSystemInDarkTheme()
            val isDark = when (settings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            ZapFlowTheme(
                isDark = isDark,
                reduceTransparency = settings.reduceTransparency,
            ) {
                ZapFlowNavShell(container = appContainer)
            }
        }
    }
}
