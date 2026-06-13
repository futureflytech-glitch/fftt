package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface TutorUiState {
    object Idle : TutorUiState
    object Loading : TutorUiState
    data class Success(val response: String) : TutorUiState
    data class Error(val message: String, val code: String) : TutorUiState
}

data class QuizSessionState(
    val courseId: String = "",
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int = -1,
    val isAnswerSubmitted: Boolean = false,
    val score: Int = 0,
    val isFinished: Boolean = false
)

class AcademyViewModel(private val repository: AcademyRepository) : ViewModel() {

    // --- Database Observables ---
    val userProgress: StateFlow<UserProgress?> = repository.userProgress
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val completedLessons: StateFlow<List<CompletedLesson>> = repository.completedLessons
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val quizScores: StateFlow<List<QuizScore>> = repository.quizScores
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val studyNotes: StateFlow<List<StudyNote>> = repository.studyNotes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Interactive UI States ---
    private val _selectedCourse = MutableStateFlow<Course>(Curriculum.courses.first())
    val selectedCourse: StateFlow<Course> = _selectedCourse.asStateFlow()

    private val _selectedLesson = MutableStateFlow<Lesson?>(null)
    val selectedLesson: StateFlow<Lesson?> = _selectedLesson.asStateFlow()

    private val _quizState = MutableStateFlow<QuizSessionState?>(null)
    val quizState: StateFlow<QuizSessionState?> = _quizState.asStateFlow()

    private val _tutorState = MutableStateFlow<TutorUiState>(TutorUiState.Idle)
    val tutorState: StateFlow<TutorUiState> = _tutorState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initProgressIfNeeded()
        }
    }

    // --- Actions ---
    fun selectCourse(course: Course) {
        _selectedCourse.value = course
        _selectedLesson.value = null
        _quizState.value = null
    }

    fun selectLesson(lesson: Lesson?) {
        _selectedLesson.value = lesson
        _quizState.value = null
    }

    fun markLessonCompleted(lessonId: String, courseId: String) {
        viewModelScope.launch {
            repository.markLessonCompleted(lessonId, courseId)
        }
    }

    // --- Quiz Actions ---
    fun startQuiz(course: Course) {
        if (course.quizQuestions.isNotEmpty()) {
            _selectedLesson.value = null
            _quizState.value = QuizSessionState(
                courseId = course.id,
                questions = course.quizQuestions,
                currentIndex = 0,
                selectedOptionIndex = -1,
                isAnswerSubmitted = false,
                score = 0,
                isFinished = false
            )
        }
    }

    fun selectQuizOption(index: Int) {
        val current = _quizState.value ?: return
        if (!current.isAnswerSubmitted) {
            _quizState.value = current.copy(selectedOptionIndex = index)
        }
    }

    fun submitQuizAnswer() {
        val current = _quizState.value ?: return
        if (current.selectedOptionIndex == -1 || current.isAnswerSubmitted) return

        val question = current.questions[current.currentIndex]
        val isCorrect = current.selectedOptionIndex == question.correctIndex
        val newScore = if (isCorrect) current.score + 1 else current.score

        _quizState.value = current.copy(
            isAnswerSubmitted = true,
            score = newScore
        )
    }

    fun nextQuizQuestion() {
        val current = _quizState.value ?: return
        if (!current.isAnswerSubmitted) return

        val nextIndex = current.currentIndex + 1
        if (nextIndex < current.questions.size) {
            _quizState.value = current.copy(
                currentIndex = nextIndex,
                selectedOptionIndex = -1,
                isAnswerSubmitted = false
            )
        } else {
            // Save quiz high score to Database!
            viewModelScope.launch {
                repository.saveQuizScore(current.courseId, current.score, current.questions.size)
            }
            _quizState.value = current.copy(isFinished = true)
        }
    }

    fun exitQuiz() {
        _quizState.value = null
    }

    // --- Study Notes Actions ---
    fun saveNote(courseId: String, title: String, content: String) {
        viewModelScope.launch {
            repository.addNote(courseId, title, content)
        }
    }

    fun deleteNote(note: StudyNote) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    // --- AI Tutor Actions ---
    fun askTutor(question: String) {
        if (question.isBlank()) return
        _tutorState.value = TutorUiState.Loading

        viewModelScope.launch {
            val contextText = "Selected Course: ${_selectedCourse.value.title}"
            val result = GeminiClient.getTutorResponse(question, contextText)
            
            result.onSuccess { text ->
                _tutorState.value = TutorUiState.Success(text)
                // Award 10 XP for engaging with the tutor
                repository.addXpAndCheckStreak(10)
            }.onFailure { exception ->
                if (exception.message == "API_KEY_MISSING") {
                    _tutorState.value = TutorUiState.Error(
                        message = "Your dynamic AI flight copilot is ready, but a Gemini API Key is missing. Follow the steps below to configure it easily!",
                        code = "API_KEY_MISSING"
                    )
                } else {
                    _tutorState.value = TutorUiState.Error(
                        message = exception.message ?: "A telemetry failure occurred. Please verify your connection and try again.",
                        code = "NETWORK_ERROR"
                    )
                }
            }
        }
    }

    fun resetTutor() {
        _tutorState.value = TutorUiState.Idle
    }
}

class AcademyViewModelFactory(private val repository: AcademyRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AcademyViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AcademyViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
