package com.example.ecotracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ecotracker.data.ThemeMode
import com.example.ecotracker.ui.navigation.EcoTrackApp
import com.example.ecotracker.ui.onboarding.OnboardingScreen
import com.example.ecotracker.ui.theme.EcoTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val settingsFlow = (application as EcoTrackerApplication).container.settingsRepository.settings

        setContent {
            val settings by settingsFlow.collectAsStateWithLifecycle(initialValue = null)

            val darkTheme = when (settings?.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                else -> isSystemInDarkTheme()
            }

            EcoTrackerTheme(
                darkTheme = darkTheme,
                dynamicColor = settings?.dynamicColor ?: true,
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    // Wait for the first DataStore emission to avoid an onboarding flash.
                    val current = settings ?: return@Surface
                    if (current.onboardingDone) {
                        EcoTrackApp()
                    } else {
                        OnboardingScreen(onFinish = {})
                    }
                }
            }
        }
    }
}
