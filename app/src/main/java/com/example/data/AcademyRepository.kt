package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.Calendar

class AcademyRepository(private val dao: AcademyDao) {

    val userProgress: Flow<UserProgress?> = dao.getUserProgress()
    val completedLessons: Flow<List<CompletedLesson>> = dao.getCompletedLessons()
    val quizScores: Flow<List<QuizScore>> = dao.getQuizScores()
    val studyNotes: Flow<List<StudyNote>> = dao.getStudyNotes()

    fun getStudyNotesForCourse(courseId: String): Flow<List<StudyNote>> =
        dao.getStudyNotesForCourse(courseId)

    suspend fun addXpAndCheckStreak(xpReward: Int) {
        val currentProgress = dao.getUserProgress().firstOrNull() ?: UserProgress()
        val calendar = Calendar.getInstance()
        val today = calendar.get(Calendar.DAY_OF_YEAR) + (calendar.get(Calendar.YEAR) * 365)
        
        val lastActiveDay = if (currentProgress.lastActiveDate != 0L) {
            val lastCal = Calendar.getInstance().apply { timeInMillis = currentProgress.lastActiveDate }
            lastCal.get(Calendar.DAY_OF_YEAR) + (lastCal.get(Calendar.YEAR) * 365)
        } else {
            -1
        }

        val newStreak = when (today - lastActiveDay) {
            0 -> currentProgress.streak // Same day, keep streak
            1 -> currentProgress.streak + 1 // Consecutive day, increment
            else -> 1 // Streak broken or first run, set to 1
        }

        val updated = currentProgress.copy(
            streak = if (newStreak == 0) 1 else newStreak,
            totalXp = currentProgress.totalXp + xpReward,
            lastActiveDate = System.currentTimeMillis()
        )
        dao.insertUserProgress(updated)
    }

    suspend fun markLessonCompleted(lessonId: String, courseId: String) {
        dao.insertCompletedLesson(CompletedLesson(lessonId, courseId))
        // Award 15 XP for completing a lesson module
        addXpAndCheckStreak(15)
    }

    suspend fun saveQuizScore(courseId: String, score: Int, total: Int) {
        val existingScore = dao.getQuizScores().firstOrNull()?.find { it.courseId == courseId }
        val finalScore = if (existingScore != null) {
            maxOf(existingScore.highScore, score)
        } else {
            score
        }
        dao.insertQuizScore(QuizScore(courseId, highScore = finalScore, totalQuestions = total))
        
        // Award XP proportional to score (e.g., 20 XP per correct answer)
        if (score > 0) {
            addXpAndCheckStreak(score * 20)
        }
    }

    suspend fun addNote(courseId: String, title: String, content: String) {
        dao.insertStudyNote(StudyNote(courseId = courseId, title = title, content = content))
        // Award 5 XP for taking notes
        addXpAndCheckStreak(5)
    }

    suspend fun deleteNote(note: StudyNote) {
        dao.deleteStudyNote(note)
    }

    suspend fun initProgressIfNeeded() {
        val current = dao.getUserProgress().firstOrNull()
        if (current == null) {
            dao.insertUserProgress(UserProgress(streak = 1, totalXp = 0, lastActiveDate = System.currentTimeMillis()))
        }
    }
}
