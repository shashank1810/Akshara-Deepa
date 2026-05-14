package com.mindmatrix.aksharadeeptutor.ui.screens.syllabus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.aksharadeeptutor.domain.model.Chapter
import com.mindmatrix.aksharadeeptutor.domain.model.Subject
import com.mindmatrix.aksharadeeptutor.ui.components.AnimatedProgressBar
import com.mindmatrix.aksharadeeptutor.ui.components.EmptyState
import com.mindmatrix.aksharadeeptutor.ui.theme.GradientEnd
import com.mindmatrix.aksharadeeptutor.ui.theme.GradientStart
import com.mindmatrix.aksharadeeptutor.ui.theme.MathColor
import com.mindmatrix.aksharadeeptutor.ui.theme.ScienceColor
import com.mindmatrix.aksharadeeptutor.ui.theme.SocialColor
import com.mindmatrix.aksharadeeptutor.ui.theme.SuccessGreen

@Composable
fun SyllabusScreen(
    viewModel: SyllabusViewModel,
    onStartQuiz: (chapterId: Int, subjectId: Int, chapterName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            GradientStart.copy(alpha = 0.15f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column {
                Text(
                    text = "📚 Syllabus Tracker",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Track your progress across all subjects",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }

        when {
            uiState.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            uiState.subjects.isEmpty() -> {
                EmptyState(
                    emoji = "📖",
                    title = "No Subjects Yet",
                    subtitle = "Your syllabus will appear here once data is loaded."
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 16.dp, vertical = 8.dp
                    )
                ) {
                    items(uiState.subjects, key = { it.id }) { subject ->
                        SubjectCard(
                            subject = subject,
                            isExpanded = uiState.expandedSubjectId == subject.id,
                            units = uiState.unitsMap[subject.id] ?: emptyList(),
                            expandedUnitIds = uiState.expandedUnitIds,
                            onToggleExpand = { viewModel.toggleSubjectExpanded(subject.id) },
                            onToggleUnit = { viewModel.toggleUnitExpanded(it) },
                            onToggleChapter = { id, completed ->
                                viewModel.toggleChapterCompleted(id, completed)
                            },
                            onStartQuiz = onStartQuiz
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SubjectCard(
    subject: Subject,
    isExpanded: Boolean,
    units: List<com.mindmatrix.aksharadeeptutor.domain.model.Unit>,
    expandedUnitIds: Set<Int>,
    onToggleExpand: () -> Unit,
    onToggleUnit: (Int) -> Unit,
    onToggleChapter: (Int, Boolean) -> Unit,
    onStartQuiz: (Int, Int, String) -> Unit
) {
    val subjectColor = when (subject.id) {
        1 -> ScienceColor
        2 -> MathColor
        3 -> SocialColor
        else -> GradientStart
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Subject header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Emoji icon
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(subjectColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = subject.iconEmoji, fontSize = 24.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnimatedProgressBar(
                            progress = subject.progressVelocity,
                            modifier = Modifier.weight(1f),
                            gradientColors = listOf(subjectColor, subjectColor.copy(alpha = 0.6f))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${subject.progressVelocity.toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = subjectColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                val rotation by animateFloatAsState(
                    targetValue = if (isExpanded) 180f else 0f,
                    label = "expand"
                )
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    modifier = Modifier.rotate(rotation),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            // Expanded units list
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    units.forEach { unit ->
                        UnitSection(
                            unit = unit,
                            subjectId = subject.id,
                            isExpanded = expandedUnitIds.contains(unit.id),
                            onToggleExpand = { onToggleUnit(unit.id) },
                            onToggleChapter = onToggleChapter,
                            onStartQuiz = onStartQuiz
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitSection(
    unit: com.mindmatrix.aksharadeeptutor.domain.model.Unit,
    subjectId: Int,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleChapter: (Int, Boolean) -> Unit,
    onStartQuiz: (Int, Int, String) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { onToggleExpand() }
                .padding(vertical = 8.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = unit.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${unit.chapters.count { it.isCompleted }}/${unit.chapters.size}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.padding(start = 28.dp)) {
                unit.chapters.forEach { chapter ->
                    ChapterRow(
                        chapter = chapter,
                        subjectId = subjectId,
                        onToggle = { onToggleChapter(chapter.id, !chapter.isCompleted) },
                        onStartQuiz = { onStartQuiz(chapter.id, subjectId, chapter.name) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChapterRow(
    chapter: Chapter,
    subjectId: Int,
    onToggle: () -> Unit,
    onStartQuiz: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = chapter.isCompleted,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = SuccessGreen,
                uncheckedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            )
        )
        Text(
            text = chapter.name,
            style = MaterialTheme.typography.bodyMedium,
            color = if (chapter.isCompleted)
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onStartQuiz,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = "Start Quiz",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
