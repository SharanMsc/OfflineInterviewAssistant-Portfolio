package com.nixelapps.offlineinterviewassistant.ui.practice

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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicPracticeScreen(
    viewModel: PracticeViewModel,
    onNavigateToMock: () -> Unit
) {
    val practiceState by viewModel.topicPracticeState.collectAsState()
    val questions = practiceState.questions
    val index = practiceState.currentIndex

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Interview Practice") },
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
            // Segmented Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = {}, modifier = Modifier.weight(1f)) {
                    Text("Topic Practice")
                }
                OutlinedButton(onClick = onNavigateToMock, modifier = Modifier.weight(1f)) {
                    Text("Basic Mock Interview")
                }
            }

            if (questions.isEmpty()) {
                // Empty / Unavailable State (DEC-011)
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.HelpOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.height(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "This topic contains no confirmed questions. Possible questions must be reviewed and confirmed in the Study Library before practicing.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else if (practiceState.isCompleted) {
                // Completion Summary Card
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large // DEC-007: 16dp
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.height(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Topic Practice Complete!", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Total Questions Reviewed: ${practiceState.sessionReviewedCount}", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.restartTopicPractice() }) {
                            Text("Practice Again")
                        }
                    }
                }
            } else {
                val currentQuestion = questions[index]

                // Question Card
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Question ${index + 1} of ${questions.size}", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(currentQuestion.questionText, style = MaterialTheme.typography.titleMedium)

                        if (!practiceState.isAnswerRevealed) {
                            Spacer(modifier = Modifier.height(12.dp))
                            TextButton(onClick = { viewModel.revealTopicAnswer() }) {
                                Text("Reveal Reference Answer")
                            }
                        } else {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Reference Answer:", style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(currentQuestion.referenceAnswer, style = MaterialTheme.typography.bodyMedium)

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Self-Review Rating:", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = practiceState.currentRating == "CORRECT",
                                    onClick = { viewModel.rateTopicQuestion("CORRECT") },
                                    label = { Text("Correct") },
                                    leadingIcon = if (practiceState.currentRating == "CORRECT") {
                                        { Icon(imageVector = Icons.Outlined.CheckCircle, contentDescription = null) }
                                    } else null
                                )
                                FilterChip(
                                    selected = practiceState.currentRating == "NEEDS_REVIEW",
                                    onClick = { viewModel.rateTopicQuestion("NEEDS_REVIEW") },
                                    label = { Text("Needs Review") },
                                    leadingIcon = if (practiceState.currentRating == "NEEDS_REVIEW") {
                                        { Icon(imageVector = Icons.Outlined.Refresh, contentDescription = null) }
                                    } else null
                                )
                            }
                        }
                    }
                }

                // Previous / Next Navigation Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { viewModel.previousTopicQuestion() },
                        enabled = index > 0
                    ) {
                        Text("Previous")
                    }
                    Button(
                        onClick = { viewModel.nextTopicQuestion() },
                        enabled = practiceState.currentRating != null || practiceState.isAnswerRevealed
                    ) {
                        Text(if (index == questions.size - 1) "Complete Practice" else "Next")
                    }
                }
            }
        }
    }
}
