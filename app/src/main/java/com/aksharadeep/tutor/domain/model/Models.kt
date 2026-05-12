package com.aksharadeep.tutor.domain.model

data class Subject(
    val id: String,
    val name: String,
    val iconName: String,
    val isSelected: Boolean = false
)

data class Chapter(
    val id: String,
    val subjectId: String,
    val name: String,
    val contentUrl: String? = null,
    val summary: String? = null,
    val isCompleted: Boolean = false
)

data class Question(
    val id: String,
    val chapterId: String,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String,
    val explanation: String
)

data class QuizResult(
    val id: String,
    val chapterId: String,
    val score: Int,
    val totalQuestions: Int,
    val timestamp: Long,
    val timeTakenSeconds: Int
) {
    val percentage: Int get() = if (totalQuestions > 0) (score * 100) / totalQuestions else 0
}

data class DailyGoal(
    val date: String,
    val targetChapters: Int,
    val completedChapters: Int,
    val isGoalMet: Boolean = false
)