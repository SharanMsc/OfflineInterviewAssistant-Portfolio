package com.nixelapps.offlineinterviewassistant.ui.study

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.History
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nixelapps.offlineinterviewassistant.data.local.db.entity.SectionEntity
import com.nixelapps.offlineinterviewassistant.ui.theme.CodeTextStyle
import com.nixelapps.offlineinterviewassistant.ui.theme.OfflineInterviewAssistantTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicDetailScreen(
    title: String,
    sections: List<SectionEntity>,
    onBackClick: () -> Unit,
    onVersionHistoryClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onVersionHistoryClick) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = "Version History"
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            items(sections) { section ->
                Column(modifier = Modifier.padding(bottom = 16.dp)) {
                    val headingStyle = when (section.headingLevel) {
                        1 -> MaterialTheme.typography.headlineMedium
                        2 -> MaterialTheme.typography.titleLarge
                        else -> MaterialTheme.typography.titleMedium
                    }
                    Text(section.headingTitle, style = headingStyle)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Markdown Rendering Specification: Code Blocks vs Tables vs Text
                    if (section.contentBody.contains("```")) {
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = section.contentBody,
                                modifier = Modifier.padding(12.dp),
                                style = CodeTextStyle
                            )
                        }
                    } else if (section.contentBody.contains("|")) {
                        OutlinedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            shape = MaterialTheme.shapes.large // DEC-007
                        ) {
                            Text(
                                text = section.contentBody,
                                modifier = Modifier.padding(12.dp),
                                style = CodeTextStyle
                            )
                        }
                    } else {
                        Text(
                            text = section.contentBody,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Topic Detail Screen Light", showBackground = true)
@Composable
fun TopicDetailScreenPreview() {
    OfflineInterviewAssistantTheme(darkTheme = false) {
        Surface {
            TopicDetailScreen(
                title = "Android Fundamental Concepts",
                sections = listOf(
                    SectionEntity(documentId = 1L, headingTitle = "1. Activity Lifecycle", headingLevel = 1, contentBody = "An Activity represents a single screen with a user interface...", sectionOrder = 1),
                    SectionEntity(documentId = 1L, headingTitle = "Q: What is onStart vs onResume?", headingLevel = 2, contentBody = "onStart makes activity visible. onResume makes activity interactive.", sectionOrder = 2)
                ),
                onBackClick = {},
                onVersionHistoryClick = {}
            )
        }
    }
}
