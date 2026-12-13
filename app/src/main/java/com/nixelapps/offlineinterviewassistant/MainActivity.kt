package com.nixelapps.offlineinterviewassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.nixelapps.offlineinterviewassistant.data.local.datastore.AppPreferences
import com.nixelapps.offlineinterviewassistant.data.local.db.AppDatabase
import com.nixelapps.offlineinterviewassistant.data.repository.StudyRepositoryImpl
import com.nixelapps.offlineinterviewassistant.ui.MainScreen
import com.nixelapps.offlineinterviewassistant.ui.onboarding.ImportSummaryScreen
import com.nixelapps.offlineinterviewassistant.ui.onboarding.IngestionErrorScreen
import com.nixelapps.offlineinterviewassistant.ui.onboarding.InitialImportScreen
import com.nixelapps.offlineinterviewassistant.ui.onboarding.OnboardingScreen
import com.nixelapps.offlineinterviewassistant.ui.onboarding.ParsingProgressScreen
import com.nixelapps.offlineinterviewassistant.ui.onboarding.WelcomeScreen
import com.nixelapps.offlineinterviewassistant.ui.splash.SplashScreen
import com.nixelapps.offlineinterviewassistant.ui.theme.OfflineInterviewAssistantTheme
import kotlinx.coroutines.launch

enum class AppDestination {
    SPLASH,               // Screen 01
    WELCOME,              // Screen 02
    ONBOARDING,           // 3-Page Onboarding
    INITIAL_IMPORT,       // Screen 03
    PARSING_PROGRESS,     // Screen 08
    IMPORT_SUMMARY,       // Screen 09
    INGESTION_ERROR,      // Screen 05
    MAIN_APP              // Screen 10 - 24
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appPreferences = AppPreferences(applicationContext)

        setContent {
            val appTheme by appPreferences.appTheme.collectAsState(initial = "SYSTEM")
            val isDarkTheme = when (appTheme) {
                "LIGHT" -> false
                "DARK" -> true
                else -> isSystemInDarkTheme()
            }

            OfflineInterviewAssistantTheme(darkTheme = isDarkTheme) {
                AppRootContent(appPreferences = appPreferences)
            }
        }
    }
}

@Composable
fun AppRootContent(appPreferences: AppPreferences) {
    var currentDestination by remember { mutableStateOf(AppDestination.SPLASH) }
    val coroutineScope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val database = remember { AppDatabase.getInstance(context) }
    val studyRepository = remember { StudyRepositoryImpl(context, database, appPreferences) }

    when (currentDestination) {
        AppDestination.SPLASH -> {
            SplashScreen(
                appPreferences = appPreferences,
                onSplashFinished = { isOnboardingCompleted ->
                    currentDestination = if (isOnboardingCompleted) {
                        AppDestination.MAIN_APP
                    } else {
                        AppDestination.WELCOME
                    }
                }
            )
        }

        AppDestination.WELCOME -> {
            WelcomeScreen(
                onContinueClick = {
                    currentDestination = AppDestination.ONBOARDING
                }
            )
        }

        AppDestination.ONBOARDING -> {
            OnboardingScreen(
                appPreferences = appPreferences,
                onOnboardingComplete = {
                    currentDestination = AppDestination.INITIAL_IMPORT
                }
            )
        }

        AppDestination.INITIAL_IMPORT -> {
            InitialImportScreen(
                onStartIngestionClick = {
                    currentDestination = AppDestination.PARSING_PROGRESS
                },
                onSimulateErrorClick = {
                    currentDestination = AppDestination.INGESTION_ERROR
                }
            )
        }

        AppDestination.PARSING_PROGRESS -> {
            ParsingProgressScreen(
                onProceedClick = {
                    coroutineScope.launch {
                        val success = studyRepository.importBundledStudyMemory()
                        if (success) {
                            currentDestination = AppDestination.IMPORT_SUMMARY
                        } else {
                            currentDestination = AppDestination.INGESTION_ERROR
                        }
                    }
                }
            )
        }

        AppDestination.IMPORT_SUMMARY -> {
            ImportSummaryScreen(
                onProceedToDashboardClick = {
                    coroutineScope.launch {
                        appPreferences.setOnboardingCompleted(true)
                        currentDestination = AppDestination.MAIN_APP
                    }
                }
            )
        }

        AppDestination.INGESTION_ERROR -> {
            IngestionErrorScreen(
                onRetryClick = {
                    currentDestination = AppDestination.INITIAL_IMPORT
                }
            )
        }

        AppDestination.MAIN_APP -> {
            MainScreen(
                onReopenOnboarding = {
                    currentDestination = AppDestination.WELCOME
                }
            )
        }
    }
}
