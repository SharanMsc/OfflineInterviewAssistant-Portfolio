package com.nixelapps.offlineinterviewassistant.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.nixelapps.offlineinterviewassistant.data.local.datastore.AppPreferences
import com.nixelapps.offlineinterviewassistant.data.local.db.AppDatabase
import com.nixelapps.offlineinterviewassistant.data.repository.PracticeRepositoryImpl
import com.nixelapps.offlineinterviewassistant.data.repository.SettingsRepositoryImpl
import com.nixelapps.offlineinterviewassistant.data.repository.StudyRepositoryImpl
import com.nixelapps.offlineinterviewassistant.ui.home.HomeScreen
import com.nixelapps.offlineinterviewassistant.ui.home.HomeViewModel
import com.nixelapps.offlineinterviewassistant.ui.navigation.Screen
import com.nixelapps.offlineinterviewassistant.ui.practice.MockInterviewScreen
import com.nixelapps.offlineinterviewassistant.ui.practice.PracticeViewModel
import com.nixelapps.offlineinterviewassistant.ui.practice.TopicPracticeScreen
import com.nixelapps.offlineinterviewassistant.ui.progress.ProgressScreen
import com.nixelapps.offlineinterviewassistant.ui.progress.ProgressViewModel
import com.nixelapps.offlineinterviewassistant.ui.settings.SettingsScreen
import com.nixelapps.offlineinterviewassistant.ui.settings.SettingsViewModel
import com.nixelapps.offlineinterviewassistant.ui.study.DocumentVersionHistoryScreen
import com.nixelapps.offlineinterviewassistant.ui.study.StudyScreen
import com.nixelapps.offlineinterviewassistant.ui.study.StudyViewModel
import com.nixelapps.offlineinterviewassistant.ui.study.TopicDetailScreen

data class NavItem(
    val screen: Screen,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: String
)

@Composable
fun MainScreen(
    onReopenOnboarding: () -> Unit = {}
) {
    val context = LocalContext.current
    val database = remember { AppDatabase.getInstance(context) }
    val appPreferences = remember { AppPreferences(context) }

    val studyRepository = remember { StudyRepositoryImpl(context, database, appPreferences) }
    val practiceRepository = remember { PracticeRepositoryImpl(database) }
    val settingsRepository = remember { SettingsRepositoryImpl(appPreferences) }

    val homeViewModel = remember { HomeViewModel(studyRepository, practiceRepository) }
    val studyViewModel = remember { StudyViewModel(studyRepository) }
    val practiceViewModel = remember { PracticeViewModel(studyRepository, practiceRepository) }
    val progressViewModel = remember { ProgressViewModel(practiceRepository) }
    val settingsViewModel = remember { SettingsViewModel(settingsRepository) }

    // First-launch bundled import trigger (DEC-003)
    val isFirstLaunchCompleted by appPreferences.isFirstLaunchCompleted.collectAsState(initial = null)
    LaunchedEffect(isFirstLaunchCompleted) {
        if (isFirstLaunchCompleted == false) {
            studyRepository.importBundledStudyMemory()
        }
    }

    var currentTab by remember { mutableStateOf<Screen>(Screen.Home) }
    var selectedDocumentId by remember { mutableStateOf<Long?>(null) }
    var selectedDocumentName by remember { mutableStateOf<String?>(null) }
    var showVersionHistory by remember { mutableStateOf(false) }
    var isMockModeActive by remember { mutableStateOf(false) }

    val navItems = listOf(
        NavItem(Screen.Home, Icons.Filled.Home, Icons.Outlined.Home, Screen.Home.title),
        NavItem(Screen.Study, Icons.Filled.AutoStories, Icons.Outlined.AutoStories, Screen.Study.title),
        NavItem(Screen.Practice, Icons.Filled.HelpOutline, Icons.Outlined.HelpOutline, Screen.Practice.title),
        NavItem(Screen.Progress, Icons.Filled.BarChart, Icons.Outlined.BarChart, Screen.Progress.title)
    )

    Scaffold(
        bottomBar = {
            if (currentTab != Screen.Settings && selectedDocumentId == null && !showVersionHistory && !isMockModeActive) {
                NavigationBar {
                    navItems.forEach { item ->
                        val isSelected = currentTab == item.screen
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                currentTab = item.screen
                                selectedDocumentId = null
                                showVersionHistory = false
                                isMockModeActive = false
                            },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Modifier.padding(innerPadding)
        if (currentTab == Screen.Settings) {
            SettingsScreen(
                viewModel = settingsViewModel,
                onBackClick = { currentTab = Screen.Home },
                onReopenOnboardingClick = onReopenOnboarding
            )
        } else if (showVersionHistory && selectedDocumentName != null) {
            val versions by studyRepository.getDocumentVersions(selectedDocumentName!!).collectAsState(initial = emptyList())
            DocumentVersionHistoryScreen(
                fileName = selectedDocumentName!!,
                versions = versions,
                onBackClick = { showVersionHistory = false },
                onVersionClick = { selectedDoc ->
                    selectedDocumentId = selectedDoc.id
                    showVersionHistory = false
                }
            )
        } else if (selectedDocumentId != null) {
            val sections by studyRepository.getSectionsForDocument(selectedDocumentId!!).collectAsState(initial = emptyList())
            TopicDetailScreen(
                title = selectedDocumentName ?: "Topic Details",
                sections = sections,
                onBackClick = { selectedDocumentId = null },
                onVersionHistoryClick = { showVersionHistory = true }
            )
        } else if (isMockModeActive) {
            MockInterviewScreen(
                viewModel = practiceViewModel,
                onNavigateBack = { isMockModeActive = false },
                onNavigateToProgress = {
                    isMockModeActive = false
                    currentTab = Screen.Progress
                }
            )
        } else {
            when (currentTab) {
                Screen.Home -> HomeScreen(
                    viewModel = homeViewModel,
                    onNavigateToStudy = { currentTab = Screen.Study },
                    onNavigateToPractice = {
                        currentTab = Screen.Practice
                        isMockModeActive = false
                    },
                    onNavigateToMock = {
                        currentTab = Screen.Practice
                        isMockModeActive = true
                    },
                    onNavigateToSettings = { currentTab = Screen.Settings }
                )
                Screen.Study -> StudyScreen(
                    viewModel = studyViewModel,
                    onTopicClick = { doc ->
                        selectedDocumentId = doc.id
                        selectedDocumentName = doc.fileName
                    }
                )
                Screen.Practice -> TopicPracticeScreen(
                    viewModel = practiceViewModel,
                    onNavigateToMock = { isMockModeActive = true }
                )
                Screen.Progress -> ProgressScreen(
                    viewModel = progressViewModel
                )
                else -> HomeScreen(
                    viewModel = homeViewModel,
                    onNavigateToStudy = { currentTab = Screen.Study },
                    onNavigateToPractice = { currentTab = Screen.Practice },
                    onNavigateToMock = { isMockModeActive = true },
                    onNavigateToSettings = { currentTab = Screen.Settings }
                )
            }
        }
    }
}
