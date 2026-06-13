package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Course
import com.example.data.Curriculum
import com.example.data.Lesson
import com.example.data.StudyNote
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.DeepSpaceBackground
import com.example.ui.theme.PrimaryCyan
import com.example.ui.theme.SecondaryIndigo
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.BorderSlate

@Composable
fun AcademyApp(viewModel: AcademyViewModel) {
    val userProgress by viewModel.userProgress.collectAsState()
    val completedLessons by viewModel.completedLessons.collectAsState()
    val quizScores by viewModel.quizScores.collectAsState()
    val studyNotes by viewModel.studyNotes.collectAsState()

    val selectedCourse by viewModel.selectedCourse.collectAsState()
    val selectedLesson by viewModel.selectedLesson.collectAsState()
    val quizState by viewModel.quizState.collectAsState()
    val tutorState by viewModel.tutorState.collectAsState()

    var activeTab by remember { mutableStateOf("curriculum") } // curriculum, notes, copilot

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DeepSpaceBackground,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // --- TOP TELEMETRY STRIP (Header) ---
            TelemetryHeader(
                streak = userProgress?.streak ?: 0,
                totalXp = userProgress?.totalXp ?: 100, // Default to 100 for attractive starting point
                completedCount = completedLessons.size
            )

            // --- COURSE SELECTOR CAROUSEL ---
            CourseSelector(
                courses = Curriculum.courses,
                selectedCourse = selectedCourse,
                completedLessons = completedLessons,
                quizScores = quizScores,
                onCourseSelected = { course ->
                    viewModel.selectCourse(course)
                    activeTab = "curriculum" // Switch back to curriculum when changing courses
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // --- DECK TAB NAVIGATOR WITH CYAN ACCENT PILLS ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
                    .padding(4.dp)
            ) {
                TabButton(
                    title = "Curriculum",
                    active = activeTab == "curriculum",
                    badgeText = "${selectedCourse.lessons.size} Modules",
                    testTag = "tab_curriculum",
                    onClick = { activeTab = "curriculum" }
                )
                TabButton(
                    title = "Flight Notes",
                    active = activeTab == "notes",
                    badgeText = "${studyNotes.filter { it.courseId == selectedCourse.id }.size} Saved",
                    testTag = "tab_notes",
                    onClick = { activeTab = "notes" }
                )
                TabButton(
                    title = "AERO-AI",
                    active = activeTab == "copilot",
                    badgeText = "Auto-Pilot",
                    testTag = "tab_copilot",
                    onClick = { activeTab = "copilot" }
                )
            }

            // --- ACTIVE MISSION PANEL DECK ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                when {
                    // 1. LESSON DETAILS OVERLAY VIEWER
                    selectedLesson != null -> {
                        LessonDetailedView(
                            lesson = selectedLesson!!,
                            isCompleted = completedLessons.any { it.lessonId == selectedLesson!!.id },
                            courseAccent = hexToColor(selectedCourse.accentColorHex),
                            onBack = { viewModel.selectLesson(null) },
                            onMarkCompleted = {
                                viewModel.markLessonCompleted(selectedLesson!!.id, selectedCourse.id)
                            }
                        )
                    }

                    // 2. QUIZ RUNNER INTERACTION VIEW
                    quizState != null -> {
                        QuizRunnerView(
                            state = quizState!!,
                            selectedCourse = selectedCourse,
                            onOptionSelected = { idx -> viewModel.selectQuizOption(idx) },
                            onSubmitAnswer = { viewModel.submitQuizAnswer() },
                            onNextQuestion = { viewModel.nextQuizQuestion() },
                            onExitQuiz = { viewModel.exitQuiz() }
                        )
                    }

                    // 3. BASE NAVIGATIONAL MODULE STATES BASED ON ACTIVE TAB
                    else -> {
                        when (activeTab) {
                            "curriculum" -> {
                                DynamicCurriculumDeck(
                                    selectedCourse = selectedCourse,
                                    completedLessons = completedLessons,
                                    quizScores = quizScores,
                                    onLessonSelect = { lesson -> viewModel.selectLesson(lesson) },
                                    onStartQuiz = { viewModel.startQuiz(selectedCourse) }
                                )
                            }
                            "notes" -> {
                                DynamicNotesDeck(
                                    courseId = selectedCourse.id,
                                    notes = studyNotes.filter { it.courseId == selectedCourse.id },
                                    onSaveNote = { title, content ->
                                        viewModel.saveNote(selectedCourse.id, title, content)
                                    },
                                    onDeleteNote = { note ->
                                        viewModel.deleteNote(note)
                                    }
                                )
                            }
                            "copilot" -> {
                                DynamicTutorDeck(
                                    courseTitle = selectedCourse.title,
                                    tutorState = tutorState,
                                    onAskQuestion = { query -> viewModel.askTutor(query) },
                                    onReset = { viewModel.resetTutor() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// COMPONENT: TELEMETRY HEADER STATUS STRIP
// ==========================================
@Composable
fun TelemetryHeader(
    streak: Int,
    totalXp: Int,
    completedCount: Int
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val strokeWidth = 2.dp.toPx()
                drawLine(
                    color = PrimaryCyan.copy(alpha = 0.5f),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = strokeWidth
                )
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Aero flight systems",
                        tint = PrimaryCyan,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "FUTURE FLY",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }
                Text(
                    text = "AERO-SPACE ACADEMY",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = PrimaryCyan,
                    letterSpacing = 1.5.sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                // Streak telemetry
                Row(
                    modifier = Modifier
                        .background(AccentOrange.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .border(1.dp, AccentOrange.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔥",
                        fontSize = 14.sp,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text(
                        text = "$streak DAY",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentOrange
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // XP counter
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier
                        .background(PrimaryCyan.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                        .border(1.dp, PrimaryCyan.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$totalXp XP",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryCyan
                    )
                    Text(
                        text = "$completedCount MODULES",
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateTextSecondary,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

// ==========================================
// COMPONENT: HORIZONTAL COURSE CHOICE CAROUSEL
// ==========================================
@Composable
fun CourseSelector(
    courses: List<Course>,
    selectedCourse: Course,
    completedLessons: List<com.example.data.CompletedLesson>,
    quizScores: List<com.example.data.QuizScore>,
    onCourseSelected: (Course) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
    ) {
        items(courses) { course ->
            val isSelected = course.id == selectedCourse.id
            val accentColor = hexToColor(course.accentColorHex)

            val totalLessons = course.lessons.size
            val doneLessons = completedLessons.filter { l -> l.courseId == course.id }.size
            val quizScore = quizScores.firstOrNull { it.courseId == course.id }

            Box(
                modifier = Modifier
                    .width(190.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) accentColor else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { onCourseSelected(course) }
                    .padding(12.dp)
                    .testTag("course_card_${course.id}")
            ) {
                Column {
                    Text(
                        text = course.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = course.difficulty.uppercase(),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp,
                        color = accentColor,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val progressFactor = if (totalLessons > 0) doneLessons.toFloat() / totalLessons else 0f
                    LinearProgressIndicator(
                        progress = progressFactor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = accentColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$doneLessons/$totalLessons completed",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = SlateTextSecondary
                        )

                        if (quizScore != null) {
                            Box(
                                modifier = Modifier
                                    .background(SuccessGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Quiz: ${quizScore.highScore}/${quizScore.totalQuestions}",
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// COMPONENT: DECK NAVIGATION TAB BUTTON PIN
// ==========================================
@Composable
fun RowScope.TabButton(
    title: String,
    active: Boolean,
    badgeText: String,
    testTag: String,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (active) PrimaryCyan.copy(alpha = 0.15f) else Color.Transparent,
        label = "tab_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (active) PrimaryCyan else SlateTextSecondary,
        label = "tab_color"
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 4.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Bold,
                fontSize = 12.sp,
                color = contentColor
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = badgeText,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
                color = if (active) PrimaryCyan.copy(alpha = 0.8f) else SlateTextSecondary.copy(alpha = 0.6f),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ==========================================
// DECK: MODULES & LESSONS LIST
// ==========================================
@Composable
fun DynamicCurriculumDeck(
    selectedCourse: Course,
    completedLessons: List<com.example.data.CompletedLesson>,
    quizScores: List<com.example.data.QuizScore>,
    onLessonSelect: (Lesson) -> Unit,
    onStartQuiz: () -> Unit
) {
    val accentColor = hexToColor(selectedCourse.accentColorHex)

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "MISSION OBJECTIVE",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = selectedCourse.description,
                    fontSize = 12.sp,
                    color = SlateTextPrimary,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "FLIGHT RUN MODULE DIAGRAM",
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = SlateTextSecondary,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Box(modifier = Modifier.weight(1f)) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(selectedCourse.lessons) { lesson ->
                    val isDone = completedLessons.any { it.lessonId == lesson.id }
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                1.dp,
                                if (isDone) SuccessGreen.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onLessonSelect(lesson) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isDone) SuccessGreen.copy(alpha = 0.15f) else accentColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Default.Check else Icons.Default.PlayArrow,
                                contentDescription = "Active simulation module",
                                tint = if (isDone) SuccessGreen else accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lesson.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                            Text(
                                text = lesson.shortDescription,
                                fontSize = 10.sp,
                                color = SlateTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = lesson.duration,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                color = accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                item {
                    val finishedQuiz = quizScores.firstOrNull { it.courseId == selectedCourse.id }
                    
                    Card(
                        colors = CardDefaults.cardColors(containerColor = accentColor.copy(alpha = 0.12f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "EVALUATION MATRIX",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Flight Launch Sim Quiz",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Run simulation challenges to test your core aerospace knowledge variables.",
                                    fontSize = 10.sp,
                                    color = SlateTextSecondary,
                                    lineHeight = 14.sp
                                )
                                if (finishedQuiz != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "LAST RECORDED XP SCORE: ${finishedQuiz.highScore} / ${finishedQuiz.totalQuestions} CORRECT",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Button(
                                onClick = onStartQuiz,
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .testTag("start_quiz_button")
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Begin telemetry evaluation"
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (finishedQuiz != null) "Re-Run" else "Launch",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// COMPONENT: FULL HUD LESSON DETAIL READER
// ==========================================
@Composable
fun LessonDetailedView(
    lesson: Lesson,
    isCompleted: Boolean,
    courseAccent: Color,
    onBack: () -> Unit,
    onMarkCompleted: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, courseAccent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background, CircleShape)
                    .size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Review dynamic curriculum overview",
                    tint = SlateTextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MODULE LEARNING DATASTREAM",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = courseAccent,
                    letterSpacing = 1.sp
                )
                Text(
                    text = lesson.title,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(end = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "ESTIMATED BURN TIME: ${lesson.duration}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = courseAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "REWARD FACTOR: +15 XP",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = PrimaryCyan,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val paragraphs = lesson.content.split("\n\n")
            paragraphs.forEach { paragraph ->
                if (paragraph.startsWith("###")) {
                    Text(
                        text = paragraph.replace("###", "").trim(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = PrimaryCyan,
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                    )
                } else if (paragraph.startsWith("####")) {
                    Text(
                        text = paragraph.replace("####", "").trim(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentOrange,
                        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                    )
                } else if (paragraph.startsWith("-")) {
                    val bullets = paragraph.split("\n")
                    bullets.forEach { bullet ->
                        Row(modifier = Modifier.padding(vertical = 2.dp, horizontal = 6.dp)) {
                            Text(text = "🛡️", fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp, end = 6.dp))
                            Text(
                                text = bullet.replace("-", "").trim(),
                                fontSize = 11.sp,
                                color = SlateTextPrimary,
                                lineHeight = 16.sp
                            )
                        }
                    }
                } else {
                    Text(
                        text = paragraph.trim(),
                        fontSize = 11.sp,
                        color = SlateTextPrimary,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isCompleted) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SuccessGreen.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Success tick",
                    tint = SuccessGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "MODULE COMPLETED & XP COMMITTED",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = SuccessGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Button(
                onClick = onMarkCompleted,
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_lesson_complete")
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Commit lessons state to system db",
                    tint = DeepSpaceBackground
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "MARK AS COMPLETED",
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = DeepSpaceBackground
                )
            }
        }
    }
}

// ==========================================
// DECK: MISSION QUIZ RUNNER COMPONENT
// ==========================================
@Composable
fun QuizRunnerView(
    state: QuizSessionState,
    selectedCourse: Course,
    onOptionSelected: (Int) -> Unit,
    onSubmitAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    onExitQuiz: () -> Unit
) {
    val courseAccent = hexToColor(selectedCourse.accentColorHex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, courseAccent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onExitQuiz,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background, CircleShape)
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Exit telemetry test quiz",
                        tint = SlateTextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "TELEMETRY EXAM STATE",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = courseAccent,
                    letterSpacing = 1.sp
                )
            }

            Text(
                text = "${state.score}/${state.questions.size} SCORE",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryCyan
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (state.isFinished) {
            val xpGain = state.score * 20
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "🏆",
                    fontSize = 48.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Text(
                    text = "MISSION ACCOMPLISHED",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = SuccessGreen,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Evaluation completed successfully for ${selectedCourse.title}.",
                    fontSize = 12.sp,
                    color = SlateTextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.width(220.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "OFFICIAL SCORE",
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            color = SlateTextSecondary
                        )
                        Text(
                            text = "${state.score} / ${state.questions.size} CORRECT",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "TOTAL GAINED",
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            color = SlateTextSecondary
                        )
                        Text(
                            text = "+$xpGain XP",
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            color = PrimaryCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onExitQuiz,
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    modifier = Modifier
                        .testTag("exit_quiz_complete")
                        .height(48.dp)
                        .fillMaxWidth(0.8f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "RETURN TO FLIGHT DECK",
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = DeepSpaceBackground
                    )
                }
            }
        } else {
            val activeQuestion = state.questions[state.currentIndex]
            
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "QUESTION ${state.currentIndex + 1} OF ${state.questions.size}",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = SlateTextSecondary
                    )
                }

                LinearProgressIndicator(
                    progress = (state.currentIndex).toFloat() / state.questions.size,
                    color = courseAccent,
                    trackColor = MaterialTheme.colorScheme.background,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(1.dp))
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = activeQuestion.question,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeQuestion.options.forEachIndexed { index, option ->
                        val isSelected = state.selectedOptionIndex == index
                        val isCorrectAns = activeQuestion.correctIndex == index
                        val cardBg = if (state.isAnswerSubmitted) {
                            if (isCorrectAns) SuccessGreen.copy(alpha = 0.15f) 
                            else if (isSelected) MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                            else MaterialTheme.colorScheme.background
                        } else {
                            if (isSelected) courseAccent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.background
                        }
                        val borderColor = if (state.isAnswerSubmitted) {
                            if (isCorrectAns) SuccessGreen else if (isSelected) MaterialTheme.colorScheme.error else BorderSlate
                        } else {
                            if (isSelected) courseAccent else BorderSlate
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(cardBg)
                                .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                                .clickable(enabled = !state.isAnswerSubmitted) { onOptionSelected(index) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { if (!state.isAnswerSubmitted) onOptionSelected(index) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = courseAccent,
                                    unselectedColor = SlateTextSecondary.copy(alpha = 0.5f)
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = option,
                                fontSize = 12.sp,
                                color = SlateTextPrimary,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    if (state.isAnswerSubmitted) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (state.selectedOptionIndex == activeQuestion.correctIndex) 
                                    SuccessGreen.copy(alpha = 0.1f) 
                                else MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (state.selectedOptionIndex == activeQuestion.correctIndex) 
                                        "✓ CORRECT PARAMETER EXPLANATION" 
                                    else "✗ CONFLICT WARNING WARNING",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (state.selectedOptionIndex == activeQuestion.correctIndex) SuccessGreen else MaterialTheme.colorScheme.error,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = activeQuestion.explanation,
                                    fontSize = 11.sp,
                                    color = SlateTextPrimary,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val buttonText = if (!state.isAnswerSubmitted) "SUBMIT ANSWER" else "NEXT QUESTION"
                val buttonColor = if (!state.isAnswerSubmitted) courseAccent else SuccessGreen
                val buttonEnabled = state.selectedOptionIndex != -1

                Button(
                    onClick = {
                        if (!state.isAnswerSubmitted) {
                            onSubmitAnswer()
                        } else {
                            onNextQuestion()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonColor,
                        disabledContainerColor = buttonColor.copy(alpha = 0.2f)
                    ),
                    enabled = buttonEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_submit_action")
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = buttonText,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = if (buttonEnabled) DeepSpaceBackground else SlateTextSecondary
                    )
                }
            }
        }
    }
}

// ==========================================
// DECK: DYNAMIC LOGS AND LOCAL STUDY NOTES
// ==========================================
@Composable
fun DynamicNotesDeck(
    courseId: String,
    notes: List<StudyNote>,
    onSaveNote: (String, String) -> Unit,
    onDeleteNote: (StudyNote) -> Unit
) {
    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "AEROSYNC FLIGHT JOURNAL RECORD",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryCyan,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = noteTitle,
                    onValueChange = { noteTitle = it },
                    label = { Text("Log Title", fontSize = 11.sp) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 12.sp, color = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryCyan,
                        unfocusedBorderColor = BorderSlate,
                        focusedLabelColor = PrimaryCyan,
                        unfocusedLabelColor = SlateTextSecondary
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = noteContent,
                    onValueChange = { noteContent = it },
                    label = { Text("Flight Observations / Key Formulas", fontSize = 11.sp) },
                    textStyle = TextStyle(fontSize = 12.sp, color = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(85.dp)
                        .testTag("note_content_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryCyan,
                        unfocusedBorderColor = BorderSlate,
                        focusedLabelColor = PrimaryCyan,
                        unfocusedLabelColor = SlateTextSecondary
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        if (noteTitle.isNotBlank() && noteContent.isNotBlank()) {
                            onSaveNote(noteTitle.trim(), noteContent.trim())
                            noteTitle = ""
                            noteContent = ""
                            focusManager.clearFocus()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan),
                    modifier = Modifier
                        .testTag("save_note_button")
                        .align(Alignment.End)
                        .height(38.dp),
                    enabled = noteTitle.isNotBlank() && noteContent.isNotBlank(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add node entry", modifier = Modifier.size(14.dp), tint = DeepSpaceBackground)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Record Entry (+5 XP)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = DeepSpaceBackground)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "PREVIOUS MISSION ENTRIES",
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = SlateTextSecondary,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Box(modifier = Modifier.weight(1f)) {
            if (notes.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Journal storage clean",
                        tint = SlateTextSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "FLIGHT JOURNAL INERT",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = SlateTextSecondary,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "No custom records captured for this course. Log aerodynamics or rocket thrust formulas above to review them offline!",
                        fontSize = 10.sp,
                        color = SlateTextSecondary.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        lineHeight = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(notes) { note ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, BorderSlate, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = note.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = note.content,
                                    fontSize = 11.sp,
                                    color = SlateTextPrimary,
                                    lineHeight = 15.sp
                                )
                            }
                            IconButton(
                                onClick = { onDeleteNote(note) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Erase note",
                                    tint = MaterialTheme.colorScheme.error,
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

// ==========================================
// DECK: INTERACTIVE AERO-AI FLIGHT COPILOT
// ==========================================
@Composable
fun DynamicTutorDeck(
    courseTitle: String,
    tutorState: TutorUiState,
    onAskQuestion: (String) -> Unit,
    onReset: () -> Unit
) {
    var queryText by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    val prebuiltQuestions = listOf(
        "Explain Bernoulli's lift profile simply",
        "Explain difference of Liquid vs Solid fuels",
        "How are Orbital apogees calculated?"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "AERO-AI SPECTRUM CONNECTIVITY COMMS",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = AccentOrange,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "AERO-AI flight copilot is synchronizing with satellite arrays. Pose aerospace mechanics questions or select a direct frequency channel query below.",
                    fontSize = 11.sp,
                    color = SlateTextSecondary,
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = queryText,
                onValueChange = { queryText = it },
                label = { Text("Ask your flight instructor...", fontSize = 11.sp) },
                singleLine = true,
                textStyle = TextStyle(fontSize = 12.sp, color = Color.White),
                modifier = Modifier
                    .weight(1f)
                    .testTag("tutor_query_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentOrange,
                    unfocusedBorderColor = BorderSlate,
                    focusedLabelColor = AccentOrange,
                    unfocusedLabelColor = SlateTextSecondary
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (queryText.isNotBlank()) {
                        onAskQuestion(queryText.trim())
                        queryText = ""
                        focusManager.clearFocus()
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentOrange)
                    .testTag("ask_tutor_button"),
                enabled = queryText.isNotBlank()
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send frequencies",
                    tint = DeepSpaceBackground,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (tutorState) {
                TutorUiState.Idle -> {
                    Column {
                        Text(
                            text = "PRE-FORMATTED QUERY SUGGESTION CHANNELS",
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = SlateTextSecondary,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            prebuiltQuestions.forEach { suggestion ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
                                        .clickable { onAskQuestion(suggestion) }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "Tutor template channel",
                                        tint = AccentOrange,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = suggestion,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SlateTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
                TutorUiState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "⚡",
                            fontSize = 32.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                        Text(
                            text = "DECODING TELEMETRY TRANSMISSION",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentOrange,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Query bouncing between ground stations... Please stand by.",
                            fontSize = 10.sp,
                            color = SlateTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            color = AccentOrange,
                            trackColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .width(140.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(1.dp))
                        )
                    }
                }
                is TutorUiState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, AccentOrange.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "🤖",
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(end = 6.dp)
                                )
                                Text(
                                    text = "AERO-AI DECODED TRANSMISSION",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AccentOrange,
                                    letterSpacing = 1.sp
                                )
                            }
                            IconButton(onClick = onReset, modifier = Modifier.size(24.dp)) {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Query again", tint = SlateTextSecondary, modifier = Modifier.size(14.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = (tutorState as TutorUiState.Success).response,
                                fontSize = 11.sp,
                                color = SlateTextPrimary,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
                is TutorUiState.Error -> {
                    val isKeyMissing = (tutorState as TutorUiState.Error).code == "API_KEY_MISSING"
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Warning, contentDescription = "Error state alert", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "TRANSMISSION FAILURE",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                                letterSpacing = 1.sp
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = (tutorState as TutorUiState.Error).message,
                                fontSize = 11.sp,
                                color = SlateTextPrimary,
                                lineHeight = 16.sp
                            )

                            if (isKeyMissing) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "⚙️ HOW TO CONFIGURE:",
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = AccentOrange,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "1. Locate the Secrets panel in your Google AI Studio workspace (on the left side).\n" +
                                                   "2. Add a secret key named: GEMINI_API_KEY\n" +
                                                   "3. Paste your Gemini developer API key into it.\n" +
                                                   "4. Re-run or refresh the application to synchronize the satellite copilot arrays completely!",
                                            fontSize = 10.sp,
                                            color = SlateTextSecondary,
                                            lineHeight = 14.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = onReset,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth().height(38.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("ACKNOWLEDGE & DISCONNECT", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// UTILITY FUNCTIONS
// ==========================================
fun hexToColor(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        PrimaryCyan
    }
}
