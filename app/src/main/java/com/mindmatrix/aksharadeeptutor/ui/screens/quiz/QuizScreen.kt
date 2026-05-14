package com.mindmatrix.aksharadeeptutor.ui.screens.quiz

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.aksharadeeptutor.domain.model.Question
import com.mindmatrix.aksharadeeptutor.ui.components.EmptyState
import com.mindmatrix.aksharadeeptutor.ui.components.TimerIndicator
import com.mindmatrix.aksharadeeptutor.ui.theme.ErrorRed
import com.mindmatrix.aksharadeeptutor.ui.theme.GradientEnd
import com.mindmatrix.aksharadeeptutor.ui.theme.GradientStart
import com.mindmatrix.aksharadeeptutor.ui.theme.SuccessGreen
import com.mindmatrix.aksharadeeptutor.ui.theme.WarningAmber

@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (uiState.phase) {
            QuizPhase.NOT_STARTED -> {
                if (uiState.isEmpty) {
                    EmptyState(
                        emoji = "📝",
                        title = "No Questions Available",
                        subtitle = "Questions for this chapter haven't been added yet. Check back later!",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    EmptyState(
                        emoji = "✍️",
                        title = "Select a Chapter",
                        subtitle = "Go to the Syllabus tab and tap the play button on any chapter to start a quiz.",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            QuizPhase.IN_PROGRESS -> {
                QuizInProgress(
                    uiState = uiState,
                    onSelectAnswer = viewModel::selectAnswer,
                    onNext = viewModel::goToNextQuestion,
                    onPrevious = viewModel::goToPreviousQuestion,
                    onSubmit = viewModel::submitQuiz
                )
            }
            QuizPhase.REVIEW, QuizPhase.COMPLETED -> {
                QuizReview(
                    uiState = uiState,
                    onRetry = {
                        viewModel.startQuiz(uiState.chapterId, uiState.subjectId, uiState.chapterName)
                    },
                    onDone = {
                        viewModel.resetQuiz()
                        onBack()
                    }
                )
            }
        }
    }
}

@Composable
private fun QuizInProgress(
    uiState: QuizUiState,
    onSelectAnswer: (Int, Int) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        // Top bar: chapter name + timer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = uiState.chapterName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Question ${uiState.currentQuestionIndex + 1} of ${uiState.totalQuestions}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            TimerIndicator(
                timeRemainingSeconds = uiState.timerSeconds,
                progress = uiState.timerProgress
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Question progress dots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(uiState.totalQuestions) { index ->
                val isActive = index == uiState.currentQuestionIndex
                val isAnswered = uiState.selectedAnswers.containsKey(index)
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (isActive) 12.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isActive -> MaterialTheme.colorScheme.primary
                                isAnswered -> SuccessGreen
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Question content with animation
        AnimatedContent(
            targetState = uiState.currentQuestionIndex,
            transitionSpec = {
                (slideInHorizontally { it } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it } + fadeOut())
            },
            label = "question",
            modifier = Modifier.weight(1f)
        ) { questionIndex ->
            val question = uiState.questions.getOrNull(questionIndex) ?: return@AnimatedContent

            LazyColumn {
                item {
                    Text(
                        text = question.questionText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                }

                itemsIndexed(question.options) { optionIndex, option ->
                    OptionCard(
                        text = option,
                        optionLabel = ('A' + optionIndex).toString(),
                        isSelected = uiState.selectedAnswers[questionIndex] == optionIndex,
                        onClick = { onSelectAnswer(questionIndex, optionIndex) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        // Navigation buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onPrevious,
                enabled = uiState.currentQuestionIndex > 0
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Previous")
            }

            if (uiState.isLastQuestion) {
                Button(
                    onClick = onSubmit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SuccessGreen
                    )
                ) {
                    Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Submit")
                }
            } else {
                Button(onClick = onNext) {
                    Text("Next")
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun OptionCard(
    text: String,
    optionLabel: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected)
            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        else MaterialTheme.colorScheme.surface,
        animationSpec = tween(200),
        label = "optionBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected)
            MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(200),
        label = "optionBorder"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = optionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun QuizReview(
    uiState: QuizUiState,
    onRetry: () -> Unit,
    onDone: () -> Unit
) {
    val scorePercent = if (uiState.totalQuestions > 0)
        (uiState.score.toFloat() / uiState.totalQuestions * 100).toInt() else 0
    val passed = scorePercent >= 60

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Score header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (passed) SuccessGreen.copy(alpha = 0.1f)
                    else ErrorRed.copy(alpha = 0.1f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (passed) "🎉" else "💪",
                        fontSize = 48.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${uiState.score}/${uiState.totalQuestions}",
                        style = MaterialTheme.typography.displayLarge,
                        color = if (passed) SuccessGreen else ErrorRed,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$scorePercent% — ${if (passed) "Great job!" else "Keep practicing!"}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Gap area alerts
        if (uiState.gapAreas.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = WarningAmber.copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = null,
                            tint = WarningAmber,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Gap Area Detected",
                                style = MaterialTheme.typography.titleMedium,
                                color = WarningAmber,
                                fontWeight = FontWeight.Bold
                            )
                            uiState.gapAreas.forEach { gap ->
                                Text(
                                    text = gap.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }
            }
        }

        // Question review
        itemsIndexed(uiState.questions) { index, question ->
            ReviewQuestionCard(
                index = index,
                question = question,
                selectedAnswer = uiState.selectedAnswers[index]
            )
        }

        // Action buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDone,
                    modifier = Modifier.weight(1f)
                ) { Text("Done") }
                Button(
                    onClick = onRetry,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Retry")
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun ReviewQuestionCard(
    index: Int,
    question: Question,
    selectedAnswer: Int?
) {
    val isCorrect = selectedAnswer == question.correctOptionIndex

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                    contentDescription = null,
                    tint = if (isCorrect) SuccessGreen else ErrorRed,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Q${index + 1}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isCorrect) SuccessGreen else ErrorRed
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = question.questionText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(12.dp))

            question.options.forEachIndexed { optIdx, option ->
                val isSelectedOption = selectedAnswer == optIdx
                val isCorrectOption = question.correctOptionIndex == optIdx
                val optColor = when {
                    isCorrectOption -> SuccessGreen
                    isSelectedOption && !isCorrect -> ErrorRed
                    else -> Color.Transparent
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(optColor.copy(alpha = 0.1f))
                        .border(
                            width = if (isCorrectOption || isSelectedOption) 1.dp else 0.dp,
                            color = optColor.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${'A' + optIdx}.",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isCorrectOption) SuccessGreen
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "💡 ${question.explanation}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}
