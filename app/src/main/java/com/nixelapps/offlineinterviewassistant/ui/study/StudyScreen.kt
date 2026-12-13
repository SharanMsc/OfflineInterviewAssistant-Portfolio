package com.nixelapps.offlineinterviewassistant.ui.study

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.DocumentEntity
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.SectionEntity
import com.nixelapps.offlineinterviewassistant.ui.theme.OfflineInterviewAssistantTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    viewModel: StudyViewModel,
    onTopicClick: (DocumentEntity) -> Unit
) {
    val context = LocalContext.current
    val safFileManager = remember { SafFileManager(context) }
    val activeDocuments by viewModel.activeDocuments.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val importMessage by viewModel.importMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val safLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val filePair = safFileManager.readTextFromUri(uri)
        if (filePair != null) {
            viewModel.importMarkdownFile(filePair.first, filePair.second)
        }
    }

    LaunchedEffect(importMessage) {
        importMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearImportMessage()
        }
    }

    StudyScreenContent(
        documents = activeDocuments,
        searchQuery = searchQuery,
        searchResults = searchResults,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onTopicClick = onTopicClick,
        onImportClick = { safLauncher.launch(arrayOf("text/markdown", "text/plain", "*/*")) },
        snackbarHostState = snackbarHostState
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreenContent(
    documents: List<DocumentEntity>,
    searchQuery: String = "",
    searchResults: List<SectionEntity> = emptyList(),
    onSearchQueryChange: (String) -> Unit = {},
    onTopicClick: (DocumentEntity) -> Unit = {},
    onImportClick: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Study Library") },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onImportClick) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Import Document"
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // M3 Offline Search Bar (Screen 11, 12, 13)
            OfflineSearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                activeSearchResults = searchResults,
                onResultClick = { /* Click search result item */ }
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("Study Materials", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))

            if (documents.isEmpty()) {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.height(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No study materials found. Tap + to import Markdown notes.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(documents) { doc ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTopicClick(doc) },
                            shape = MaterialTheme.shapes.large // DEC-007: 16dp radius
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(doc.fileName, style = MaterialTheme.typography.titleMedium)
                                    Text("Active Version ${doc.versionNumber}", style = MaterialTheme.typography.labelSmall)
                                }
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Study Screen Light", showBackground = true)
@Composable
fun StudyScreenPreviewNormal() {
    OfflineInterviewAssistantTheme(darkTheme = false) {
        Surface {
            StudyScreenContent(
                documents = listOf(
                    DocumentEntity(id = 1L, fileName = "study_memory.md", sha256Hash = "h1", versionNumber = 1, isActive = true, rawMarkdownText = ""),
                    DocumentEntity(id = 2L, fileName = "kotlin_coroutines.md", sha256Hash = "h2", versionNumber = 2, isActive = true, rawMarkdownText = "")
                ),
                onTopicClick = {},
                onImportClick = {}
            )
        }
    }
}
