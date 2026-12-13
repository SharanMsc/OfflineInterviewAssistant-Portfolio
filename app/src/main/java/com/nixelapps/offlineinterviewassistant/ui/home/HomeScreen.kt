package com.nixelapps.offlineinterviewassistant.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nixelapps.offlineinterviewassistant.ui.theme.OfflineInterviewAssistantTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToStudy: () -> Unit,
    onNavigateToPractice: () -> Unit,
    onNavigateToMock: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    HomeScreenContent(
        lastTopic = uiState.lastStudiedTopic,
        questionsReviewed = uiState.questionsReviewed,
        correctCount = uiState.correctCount,
        needsReviewCount = uiState.needsReviewCount,
        onNavigateToStudy = onNavigateToStudy,
        onNavigateToPractice = onNavigateToPractice,
        onNavigateToMock = onNavigateToMock,
        onNavigateToSettings = onNavigateToSettings
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    lastTopic: String,
    questionsReviewed: Int,
    correctCount: Int,
    needsReviewCount: Int,
    onNavigateToStudy: () -> Unit,
    onNavigateToPractice: () -> Unit,
    onNavigateToMock: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Offline Interview Assistant") },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings"
                        )
                    }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Welcome Back!", style = MaterialTheme.typography.headlineMedium)

            // Continue Learning Hero Card (DEC-005: Progress bar & % removed)
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large // DEC-007: 16dp radius
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Continue Learning", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(lastTopic, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onNavigateToStudy) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Text("Resume Study")
                    }
                }
            }

            // Quick Actions Grid
            Text("Quick Actions", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedCard(
                    onClick = onNavigateToStudy,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Study Library", style = MaterialTheme.typography.labelMedium)
                    }
                }
                OutlinedCard(
                    onClick = onNavigateToPractice,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HelpOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Practice", style = MaterialTheme.typography.labelMedium)
                    }
                }
                OutlinedCard(
                    onClick = onNavigateToMock,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Mock Interview", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Recently Studied Topics List (DEC-006: No completion checkmarks)
            Text("Recently Studied Topics", style = MaterialTheme.typography.titleMedium)
            ElevatedCard(
                onClick = onNavigateToStudy,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Article,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Column {
                        Text("Android Architecture Components", style = MaterialTheme.typography.titleMedium)
                        Text("Active V1 • Last studied 2 hours ago", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            ElevatedCard(
                onClick = onNavigateToStudy,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Article,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Column {
                        Text("Kotlin Coroutines & Flow", style = MaterialTheme.typography.titleMedium)
                        Text("Active V2 • Last studied Yesterday", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // Learning Progress Card (DEC-009, DEC-013)
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Questions Reviewed Overview", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Total Questions Reviewed: $questionsReviewed", style = MaterialTheme.typography.bodyLarge)
                    Text("Correct: $correctCount | Needs Review: $needsReviewCount", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Preview(name = "Home Screen Light", showBackground = true)
@Composable
fun HomeScreenPreviewLight() {
    OfflineInterviewAssistantTheme(darkTheme = false) {
        Surface {
            HomeScreenContent(
                lastTopic = "Android Fundamental Concepts",
                questionsReviewed = 12,
                correctCount = 9,
                needsReviewCount = 3,
                onNavigateToStudy = {},
                onNavigateToPractice = {},
                onNavigateToMock = {},
                onNavigateToSettings = {}
            )
        }
    }
}

@Preview(name = "Home Screen Dark", showBackground = true)
@Composable
fun HomeScreenPreviewDark() {
    OfflineInterviewAssistantTheme(darkTheme = true) {
        Surface {
            HomeScreenContent(
                lastTopic = "Android Fundamental Concepts",
                questionsReviewed = 12,
                correctCount = 9,
                needsReviewCount = 3,
                onNavigateToStudy = {},
                onNavigateToPractice = {},
                onNavigateToMock = {},
                onNavigateToSettings = {}
            )
        }
    }
}
