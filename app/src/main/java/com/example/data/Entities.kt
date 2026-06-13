package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey val id: Int = 1,
    val streak: Int = 0,
    val totalXp: Int = 0,
    val lastActiveDate: Long = 0L
)

@Entity(tableName = "completed_lessons")
data class CompletedLesson(
    @PrimaryKey val lessonId: String,
    val courseId: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_scores")
data class QuizScore(
    @PrimaryKey val courseId: String,
    val highScore: Int,
    val totalQuestions: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_notes")
data class StudyNote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: String,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)
