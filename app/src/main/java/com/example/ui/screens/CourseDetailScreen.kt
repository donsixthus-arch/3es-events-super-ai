package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.academy.AcademyCurriculum
import com.example.data.ai.AiGenerationState
import com.example.data.local.AcademyProgressEntity
import com.example.data.local.UserPreferences
import com.example.ui.components.AiOutputPanel
import com.example.ui.components.BrandModuleTopBar
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PrimaryGenerateButton
import com.example.ui.theme.ImperialGold

@Composable
fun CourseDetailScreen(
    courseId: String,
    progress: AcademyProgressEntity?,
    aiState: AiGenerationState,
    userPrefs: UserPreferences,
    onBack: () -> Unit,
    onToggleLesson: (Int) -> Unit,
    onSubmitAssignment: (String) -> Unit,
    onSubmitQuiz: (Int) -> Unit,
    onGenerateAiTutor: (prompt: String, forceRefresh: Boolean) -> Unit,
    onRetryAi: () -> Unit,
    onSaveAiNote: (title: String, subtitle: String, content: String) -> Unit,
    onIssueCertificate: () -> Unit,
    onOpenDocuments: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val course = AcademyCurriculum.courses.find { it.id == courseId }
        ?: AcademyCurriculum.courses.first()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val completedSet = remember(progress) {
        progress?.completedLessonsCsv
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.toSet() ?: emptySet()
    }
    var assignmentDraft by rememberSaveable(course.id) {
        mutableStateOf(progress?.assignmentText.orEmpty())
    }
    val selectedAnswers = remember(course.id) { mutableStateMapOf<Int, Int>() }
    var quizGraded by rememberSaveable(course.id) { mutableStateOf(false) }

    val allLessonsDone = completedSet.size >= course.lessons.size
    val assignmentDone = progress?.assignmentSubmitted == true
    val quizPassed = (progress?.quizScorePercent ?: 0) >= 70
    val isCertEligible = allLessonsDone && assignmentDone && quizPassed

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = course.title,
            subtitle = "Course ${course.number} • ${course.badge}",
            onBack = onBack,
            userPrefs = userPrefs
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            listOf("Lessons", "Practice", "Quiz", "Cert").forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item {
                        LuxuryCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "COURSE INTRODUCTION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ImperialGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(course.introduction, style = MaterialTheme.typography.bodyMedium)
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Text(
                                    "LEARNING OBJECTIVES",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ImperialGold,
                                    fontWeight = FontWeight.Bold
                                )
                                course.objectives.forEach { obj ->
                                    Text("• $obj", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    itemsIndexed(course.lessons) { idx, lesson ->
                        val isDone = completedSet.contains(idx)
                        LuxuryCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Lesson ${idx + 1} • ${lesson.durationMinutes} min",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ImperialGold
                                    )
                                    OutlinedButton(
                                        onClick = { onToggleLesson(idx) },
                                        modifier = Modifier.testTag("lesson_toggle_$idx")
                                    ) {
                                        Icon(
                                            imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (isDone) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (isDone) "Completed" else "Mark Done")
                                    }
                                }
                                Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                                Text(lesson.lessonContent, style = MaterialTheme.typography.bodyMedium)
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Text(
                                    "PRACTICAL DEMONSTRATION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ImperialGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(lesson.practicalDemo, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "EXERCISE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(lesson.exercise, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    item {
                        PrimaryGenerateButton(
                            label = "Ask AI Instructor for Deeper Coaching",
                            isLoading = aiState is AiGenerationState.Loading || aiState is AiGenerationState.Streaming,
                            icon = Icons.Filled.School,
                            onClick = {
                                onGenerateAiTutor(
                                    "Teach an advanced masterclass supplement for '${course.title}' at 3ES Events Palace & School (Moniya, Ibadan). Include 2 real Nigerian case studies, practical industry standards, and common beginner mistakes to avoid.",
                                    false
                                )
                            }
                        )
                        AiOutputPanel(
                            state = aiState,
                            title = "AI Instructor Masterclass — ${course.title}",
                            onRetry = onRetryAi,
                            onRegenerateFresh = {
                                onGenerateAiTutor(
                                    "Provide fresh Nigerian industry case studies and step-by-step mastery tips for '${course.title}'.",
                                    true
                                )
                            },
                            onSaveProject = { content ->
                                onSaveAiNote("Academy — ${course.title}", "Masterclass Notes", content)
                            },
                            onCopiedMessage = onMessage
                        )
                    }
                }

                1 -> {
                    item {
                        LuxuryCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    "PRACTICAL ASSIGNMENT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ImperialGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(course.assignmentTitle, style = MaterialTheme.typography.titleLarge)
                                Text(course.assignmentBrief, style = MaterialTheme.typography.bodyMedium)

                                OutlinedTextField(
                                    value = assignmentDraft,
                                    onValueChange = { assignmentDraft = it },
                                    label = { Text("Write Your Assignment Solution") },
                                    modifier = Modifier.fillMaxWidth().testTag("academy_assignment_input"),
                                    minLines = 5
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { onSubmitAssignment(assignmentDraft) },
                                        enabled = assignmentDraft.isNotBlank(),
                                        modifier = Modifier.weight(1f).testTag("academy_submit_assignment"),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Text(if (assignmentDone) "Update Submission" else "Submit Assignment")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            if (assignmentDraft.isNotBlank()) {
                                                onGenerateAiTutor(
                                                    "Review and grade this 3ES Academy student's assignment for '${course.title}' (${course.assignmentBrief}):\n\n$assignmentDraft\n\nGive constructive hospitality mentor feedback, strengths, improvements, and an estimated score out of 100.",
                                                    true
                                                )
                                            }
                                        },
                                        enabled = assignmentDraft.isNotBlank(),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("AI Feedback")
                                    }
                                }
                            }
                        }

                        AiOutputPanel(
                            state = aiState,
                            title = "Instructor Feedback",
                            onRetry = onRetryAi,
                            onRegenerateFresh = {
                                if (assignmentDraft.isNotBlank()) {
                                    onGenerateAiTutor(
                                        "Review and grade this 3ES Academy student's assignment for '${course.title}' (${course.assignmentBrief}):\n\n$assignmentDraft\n\nGive constructive hospitality mentor feedback, strengths, improvements, and an estimated score out of 100.",
                                        true
                                    )
                                }
                            },
                            onSaveProject = { content ->
                                onSaveAiNote("Feedback — ${course.title}", "Assignment Review", content)
                            },
                            onCopiedMessage = onMessage
                        )
                    }
                }

                2 -> {
                    itemsIndexed(course.quiz) { qIndex, q ->
                        val chosen = selectedAnswers[qIndex]
                        LuxuryCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    "Question ${qIndex + 1} of ${course.quiz.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ImperialGold
                                )
                                Text(q.question, style = MaterialTheme.typography.titleSmall)
                                q.options.forEachIndexed { optIndex, optText ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = !quizGraded) {
                                                selectedAnswers[qIndex] = optIndex
                                            }
                                            .padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = chosen == optIndex,
                                            onClick = { if (!quizGraded) selectedAnswers[qIndex] = optIndex }
                                        )
                                        Text(optText, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                                if (quizGraded) {
                                    val isCorrect = chosen == q.correctIndex
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isCorrect) MaterialTheme.colorScheme.tertiaryContainer
                                            else MaterialTheme.colorScheme.errorContainer
                                        )
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = if (isCorrect) "Correct Answer!" else "Answer: ${q.options[q.correctIndex]}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val correctCount = course.quiz.indices.count { selectedAnswers[it] == course.quiz[it].correctIndex }
                                    val score = if (course.quiz.isNotEmpty()) (correctCount * 100) / course.quiz.size else 100
                                    quizGraded = true
                                    onSubmitQuiz(score)
                                },
                                modifier = Modifier.weight(1f).testTag("academy_grade_quiz"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Grade Quiz & View Explanations")
                            }
                            if (quizGraded) {
                                OutlinedButton(
                                    onClick = {
                                        selectedAnswers.clear()
                                        quizGraded = false
                                    }
                                ) {
                                    Text("Retake")
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        LuxuryCard {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Verified,
                                        contentDescription = null,
                                        tint = if (isCertEligible) MaterialTheme.colorScheme.tertiary else ImperialGold
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isCertEligible) "Eligible for Official Certificate!" else "Certification Requirements",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                EligibilityRow("All ${course.lessons.size} Lessons Completed (${completedSet.size}/${course.lessons.size})", allLessonsDone)
                                EligibilityRow("Practical Assignment Submitted", assignmentDone)
                                EligibilityRow("Quiz Passed >= 70% (Best: ${progress?.quizScorePercent ?: 0}%)", quizPassed)

                                Spacer(Modifier.height(6.dp))
                                Button(
                                    onClick = {
                                        onIssueCertificate()
                                        onOpenDocuments()
                                    },
                                    enabled = isCertEligible,
                                    modifier = Modifier.fillMaxWidth().testTag("issue_certificate_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text(
                                        if (isCertEligible) "Issue Certificate & Open PDF Vault"
                                        else "Complete All Requirements to Unlock"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EligibilityRow(label: String, met: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (met) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (met) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}
