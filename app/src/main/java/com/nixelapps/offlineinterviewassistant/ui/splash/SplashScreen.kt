package com.nixelapps.offlineinterviewassistant.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nixelapps.offlineinterviewassistant.data.local.datastore.AppPreferences
import com.nixelapps.offlineinterviewassistant.ui.theme.OfflineInterviewAssistantTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    appPreferences: AppPreferences,
    onSplashFinished: (isOnboardingCompleted: Boolean) -> Unit
) {
    val isOnboardingCompleted by appPreferences.isOnboardingCompleted.collectAsState(initial = false)

    LaunchedEffect(Unit) {
        delay(1200) // 1.2 second smooth splash initialization delay
        onSplashFinished(isOnboardingCompleted)
    }

    SplashScreenContent()
}

@Composable
fun SplashScreenContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoStories,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(80.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Offline Interview Assistant",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Offline Technical Interview Preparation",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(48.dp))
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

@Preview(name = "Splash Screen Light", showBackground = true)
@Composable
fun SplashScreenPreviewLight() {
    OfflineInterviewAssistantTheme(darkTheme = false) {
        Surface {
            SplashScreenContent()
        }
    }
}

@Preview(name = "Splash Screen Dark", showBackground = true)
@Composable
fun SplashScreenPreviewDark() {
    OfflineInterviewAssistantTheme(darkTheme = true) {
        Surface {
            SplashScreenContent()
        }
    }
}
