package com.example.sondra

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.sondra.domain.model.ThemeMode
import com.example.sondra.data.billing.BillingClientWrapper
import com.example.sondra.domain.repository.AuthRepository
import com.example.sondra.domain.repository.UserPreferencesRepository
import com.example.sondra.presentation.navigation.AppNavigation
import com.example.sondra.presentation.navigation.Screen
import com.example.sondra.presentation.theme.SondraTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var billingClientWrapper: BillingClientWrapper

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by userPreferencesRepository.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
            val systemDark = isSystemInDarkTheme()
            val isDark = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> systemDark
            }
            SondraTheme(darkTheme = isDark) {
                val currentUser by authRepository.currentUser.collectAsState(initial = authRepository.getCurrentUser())
                val startDestination = if (currentUser != null) Screen.Home.route else Screen.Auth.route

                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(startDestination = startDestination)
                }
            }
        }
    }
}
