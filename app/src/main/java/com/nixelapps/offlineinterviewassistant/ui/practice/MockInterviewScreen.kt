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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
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
fun MockInterviewScreen(
    viewModel: PracticeViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToProgress: () -> Unit
) {
    val sessionState by viewModel.mockSessionState.collectAsState()
    val questions = sessionState.questions
    val index = sessionState.currentIndex

    // Exit Confirmation Dialog (QA & PO Verified)
    if (sessionState.showExitConfirmationDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissExitDialog() },
            title = { Text("Exit Mock Interview?") },
            text = { Text("Unsaved draft response for the current question will be discarded, but all previously rated question attempts remain saved in history.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.confirmExitMockSession()
                    onNavigateBack()
                }) {
                    Text("Exit Session")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissExitDialog() }) {
                    Text("Continue Interview")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Basic Mock Interview") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.requestExitMockSession() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back"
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
            if (questions.isEmpty()) {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.height(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No confirmed practice questions available for mock interview.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else if (sessionState.isSessionComplete) {
                // Mock Session Summary Screen (DEC-012)
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large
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
                        Text("Mock Session Completed!", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        val total = sessionState.ratedAttempts.size
                        val correct = sessionState.ratedAttempts.count { it.selfReviewResult == "CORRECT" }
                        val needsReview = sessionState.ratedAttempts.count { it.selfReviewResult == "NEEDS_REVIEW" }
                        Text("Total Questions Answered: $total", style = MaterialTheme.typography.bodyLarge)
                        Text("Correct: $correct | Needs Review: $needsReview", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onNavigateToProgress) {
                            Text("View Progress")
                        }
                    }
                }
            } else {
                val currentQuestion = questions[index]

                // Answer Mode Toggle Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = sessionState.answerMode == MockAnswerMode.TYPE_AND_COMPARE,
                        onClick = { viewModel.setMockAnswerMode(MockAnswerMode.TYPE_AND_COMPARE) },
                        label = { Text("Type & Compare") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = sessionState.answerMode == MockAnswerMode.MENTAL_REVIEW,
                        onClick = { viewModel.setMockAnswerMode(MockAnswerMode.MENTAL_REVIEW) },
                        label = { Text("Mental Review") },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Sequential Mock Question Card
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Mock Question ${index + 1} of ${questions.size}", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(currentQuestion.questionText, style = MaterialTheme.typography.titleMedium)

                        if (sessionState.answerMode == MockAnswerMode.TYPE_AND_COMPARE) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = sessionState.userTypedResponse,
                                onValueChange = { viewModel.updateTypedResponse(it) },
                                label = { Text("Type your answer here...") },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !sessionState.isSubmitted
                            )
                            if (!sessionState.isSubmitted) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { viewModel.submitMockAnswer() },
                                    enabled = sessionState.userTypedResponse.isNotBlank()
                                ) {
                                    Text("Submit & Compare")
                                }
                            }
                        } else {
                            if (!sessionState.isAnswerRevealed) {
                                Spacer(modifier = Modifier.height(12.dp))
                                TextButton(onClick = { viewModel.revealMockAnswer() }) {
                                    Text("View Reference Answer")
                                }
                            }
                        }

                        if (sessionState.isAnswerRevealed) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Reference Answer:", style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(currentQuestion.referenceAnswer, style = MaterialTheme.typography.bodyMedium)

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Rate Your Response:", style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { viewModel.rateMockQuestion("CORRECT") }) {
                                    Text("Correct")
                                }
                                OutlinedButton(onClick = { viewModel.rateMockQuestion("NEEDS_REVIEW") }) {
                                    Text("Needs Review")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
