package com.example.data.model

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD
}

enum class GameMode {
    CLASSIC,  // 10 questions, standard timing
    BLITZ,    // 15 seconds per question with streak multipliers
    SURVIVAL, // 3 lives, game ends on 3 wrong answers
    CUSTOM    // User created custom quiz
}

data class Question(
    val id: String,
    val text: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val category: String,
    val explanation: String,
    val difficulty: Difficulty = Difficulty.MEDIUM
)

data class QuizCategory(
    val id: String,
    val title: String,
    val description: String,
    val colorHex: Long,
    val iconName: String,
    val questionCount: Int
)

data class QuizResult(
    val score: Int,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val wrongAnswers: Int,
    val skippedAnswers: Int,
    val maxStreak: Int,
    val accuracyPercentage: Float,
    val gameMode: GameMode,
    val categoryName: String,
    val xpEarned: Int
)
