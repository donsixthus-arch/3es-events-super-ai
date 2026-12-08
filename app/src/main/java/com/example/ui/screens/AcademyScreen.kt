package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.academy.AcademyCurriculum
import com.example.data.local.AcademyProgressEntity
import com.example.data.local.UserPreferences
import com.example.ui.components.BrandModuleTopBar
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySectionHeader
import com.example.ui.theme.ImperialGold

@Composable
fun AcademyScreen(
    userPrefs: UserPreferences,
    progressList: List<AcademyProgressEntity>,
    onOpenCourse: (String) -> Unit,
) {
    val progressMap = progressList.associateBy { it.courseId }
    val courses = AcademyCurriculum.courses
    val certifiedCount = courses.count { progressMap[it.id]?.certificateIssued == true }

    Column(modifier = Modifier.fillMaxSize()) {
        BrandModuleTopBar(
            title = "AI Training Academy",
            subtitle = "Module 8 • 3ES Events School, Moniya",
            userPrefs = userPrefs
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Image(
                    painter = painterResource(id = R.drawable.img_academy_banner),
                    contentDescription = "3ES Events Academy Workshop Studio",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                        .clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Crop
                )
            }

            item {
                LuxuryCard(containerColor = MaterialTheme.colorScheme.primary) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "CERTIFICATION PROGRESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImperialGold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "$certifiedCount of ${courses.size} Courses Certified",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { certifiedCount.toFloat() / courses.size.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = ImperialGold,
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Complete lessons, submit practical assignment & score 70%+ on quiz to unlock official 3ES certificates.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            item {
                LuxurySectionHeader(
                    eyebrow = "8 Professional Tracks",
                    title = "Academy Curriculum"
                )
            }

            items(courses, key = { it.id }) { course ->
                val prog = progressMap[course.id]
                val completedLessons = prog?.completedLessonsCsv
                    ?.split(",")
                    ?.mapNotNull { it.trim().toIntOrNull() }
                    ?.size ?: 0
                val totalLessons = course.lessons.size
                val isCertified = prog?.certificateIssued == true

                LuxuryCard(
                    modifier = Modifier
                        .clickable { onOpenCourse(course.id) }
                        .testTag("academy_course_${course.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "COURSE ${course.number} • ${course.badge.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (isCertified) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Verified,
                                        contentDescription = "Certified",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Certified",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Text(text = course.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = course.introduction,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Lessons: $completedLessons/$totalLessons • Quiz: ${if (prog?.quizAttempted == true) "${prog.quizScorePercent}%" else "Pending"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Open ${course.title}",
                                    tint = ImperialGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
