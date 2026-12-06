package com.android.demo.campusstart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.demo.campusstart.core.datastore.UserPreferences
import com.android.demo.campusstart.core.datastore.UserPreferencesManager
import com.android.demo.campusstart.data.local.dao.MultiCampusDao
import com.android.demo.campusstart.navigation.CampusStartNavigation
import com.android.demo.campusstart.ui.theme.CampusStartTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesManager: UserPreferencesManager

    @Inject
    lateinit var multiCampusDao: MultiCampusDao

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val activeUniFlow = preferencesManager.preferences
            .map { it.activeUniversityId }
            .distinctUntilChanged()
            .flatMapLatest { multiCampusDao.observeUniversity(it) }

        setContent {
            val prefs by preferencesManager.preferences.collectAsStateWithLifecycle(
                initialValue = UserPreferences()
            )
            val activeUniversity by activeUniFlow.collectAsStateWithLifecycle(initialValue = null)

            CampusStartTheme(
                themeMode = prefs.themeMode,
                highContrast = prefs.highContrast,
                fontScaleMultiplier = prefs.fontScaleMultiplier,
                brandPrimaryHex = activeUniversity?.brandPrimaryHex,
                brandSecondaryHex = activeUniversity?.brandSecondaryHex
            ) {
                CampusStartNavigation()
            }
        }
    }
}
