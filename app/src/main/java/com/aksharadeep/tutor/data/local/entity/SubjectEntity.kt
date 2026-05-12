package com.aksharadeep.tutor.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconName: String,
    val isSelected: Boolean = false
)

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val name: String,
    val contentUrl: String? = null,
    val summary: String? = null,
    val isCompleted: Boolean = false
)

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: String,
    val chapterId: String,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String,
    val explanation: String
)

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey val id: String,
    val chapterId: String,
    val score: Int,
    val totalQuestions: Int,
    val timestamp: Long,
    val timeTakenSeconds: Int
)

@Entity(tableName = "daily_goals")
data class DailyGoalEntity(
    @PrimaryKey val date: String,
    val targetChapters: Int,
    val completedChapters: Int,
    val isGoalMet: Boolean = false
)