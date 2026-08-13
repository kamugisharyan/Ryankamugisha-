package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffects
import com.example.data.database.AppDatabase
import com.example.data.database.CustomQuizEntity
import com.example.data.database.ScoreRecord
import com.example.data.model.GameMode
import com.example.data.model.Question
import com.example.data.model.QuizCategory
import com.example.data.model.QuizResult
import com.example.data.repository.QuizRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ScreenState {
    HOME,
    CATEGORY_SELECT,
    PLAYING,
    RESULTS,
    REVIEW,
    LEADERBOARD,
    CUSTOM_CREATOR
}

data class QuizUiState(
    val currentScreen: ScreenState = ScreenState.HOME,
    val playerName: String = "Tumwesigye Sharon",
    val selectedCategory: QuizCategory? = null,
    val gameMode: GameMode = GameMode.CLASSIC,
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isAnswerSubmitted: Boolean = false,
    val isAnswerCorrect: Boolean = false,
    val score: Int = 0,
    val correctAnswersCount: Int = 0,
    val wrongAnswersCount: Int = 0,
    val skippedCount: Int = 0,
    val currentStreak: Int = 0,
    val maxStreak: Int = 0,
    val heartsRemaining: Int = 3,
    val timeRemainingSeconds: Int = 20,
    val maxTimeSeconds: Int = 20,
    val fiftyFiftyUsed: Boolean = false,
    val skipUsed: Boolean = false,
    val extraTimeUsed: Boolean = false,
    val disabledOptionIndices: Set<Int> = emptySet(),
    val userAnswers: List<Pair<Question, Int?>> = emptyList(),
    val topScores: List<ScoreRecord> = emptyList(),
    val customQuizzes: List<CustomQuizEntity> = emptyList(),
    val categories: List<QuizCategory> = emptyList(),
    val lastResult: QuizResult? = null,
    val isSoundEnabled: Boolean = true
)

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = QuizRepository(database.quizDao())
    private val soundEffects = SoundEffects()

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        _uiState.update { it.copy(categories = repository.getCategories()) }

        viewModelScope.launch {
            repository.topScores.collect { scores ->
                _uiState.update { it.copy(topScores = scores) }
            }
        }

        viewModelScope.launch {
            repository.customQuizzes.collect { custom ->
                _uiState.update { it.copy(customQuizzes = custom) }
            }
        }
    }

    fun setPlayerName(name: String) {
        _uiState.update { it.copy(playerName = name.ifBlank { "Tumwesigye Sharon" }) }
    }

    fun navigateTo(screen: ScreenState) {
        stopTimer()
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun selectCategoryAndStart(category: QuizCategory, mode: GameMode = GameMode.CLASSIC) {
        val questions = repository.getQuestionsForCategory(category.id)
        val initialTime = if (mode == GameMode.BLITZ) 15 else 25

        _uiState.update {
            it.copy(
                selectedCategory = category,
                gameMode = mode,
                questions = questions,
                currentIndex = 0,
                selectedOptionIndex = null,
                isAnswerSubmitted = false,
                isAnswerCorrect = false,
                score = 0,
                correctAnswersCount = 0,
                wrongAnswersCount = 0,
                skippedCount = 0,
                currentStreak = 0,
                maxStreak = 0,
                heartsRemaining = 3,
                timeRemainingSeconds = initialTime,
                maxTimeSeconds = initialTime,
                fiftyFiftyUsed = false,
                skipUsed = false,
                extraTimeUsed = false,
                disabledOptionIndices = emptySet(),
                userAnswers = emptyList(),
                currentScreen = ScreenState.PLAYING
            )
        }
        startTimer()
    }

    fun selectOption(index: Int) {
        if (_uiState.value.isAnswerSubmitted) return
        if (_uiState.value.disabledOptionIndices.contains(index)) return
        _uiState.update { it.copy(selectedOptionIndex = index) }
    }

    fun submitAnswer() {
        val state = _uiState.value
        if (state.isAnswerSubmitted) return
        stopTimer()

        val currentQuestion = state.questions.getOrNull(state.currentIndex) ?: return
        val selectedIndex = state.selectedOptionIndex

        if (selectedIndex == null) {
            // Unanswered or skipped
            handleTimeOutOrSkip(isSkip = false)
            return
        }

        val isCorrect = (selectedIndex == currentQuestion.correctOptionIndex)
        val newStreak = if (isCorrect) state.currentStreak + 1 else 0
        val maxStreak = maxOf(state.maxStreak, newStreak)

        // XP calculation with streak multiplier
        val basePoints = if (isCorrect) 100 else 0
        val streakBonus = if (isCorrect) (newStreak * 20) else 0
        val timeBonus = if (isCorrect) state.timeRemainingSeconds * 5 else 0
        val totalPoints = basePoints + streakBonus + timeBonus

        var newHearts = state.heartsRemaining
        if (!isCorrect && state.gameMode == GameMode.SURVIVAL) {
            newHearts -= 1
        }

        if (isCorrect) {
            if (state.isSoundEnabled) soundEffects.playCorrect()
        } else {
            if (state.isSoundEnabled) soundEffects.playWrong()
        }

        val updatedUserAnswers = state.userAnswers + (currentQuestion to selectedIndex)

        _uiState.update {
            it.copy(
                isAnswerSubmitted = true,
                isAnswerCorrect = isCorrect,
                score = it.score + totalPoints,
                correctAnswersCount = it.correctAnswersCount + (if (isCorrect) 1 else 0),
                wrongAnswersCount = it.wrongAnswersCount + (if (isCorrect) 0 else 1),
                currentStreak = newStreak,
                maxStreak = maxStreak,
                heartsRemaining = newHearts,
                userAnswers = updatedUserAnswers
            )
        }
    }

    fun nextQuestion() {
        val state = _uiState.value
        val nextIndex = state.currentIndex + 1

        val isGameOver = if (state.gameMode == GameMode.SURVIVAL) {
            state.heartsRemaining <= 0 || nextIndex >= state.questions.size
        } else {
            nextIndex >= state.questions.size
        }

        if (isGameOver) {
            finishGame()
        } else {
            val initialTime = if (state.gameMode == GameMode.BLITZ) 15 else 25
            _uiState.update {
                it.copy(
                    currentIndex = nextIndex,
                    selectedOptionIndex = null,
                    isAnswerSubmitted = false,
                    isAnswerCorrect = false,
                    timeRemainingSeconds = initialTime,
                    maxTimeSeconds = initialTime,
                    disabledOptionIndices = emptySet()
                )
            }
            startTimer()
        }
    }

    fun useFiftyFifty() {
        val state = _uiState.value
        if (state.fiftyFiftyUsed || state.isAnswerSubmitted) return

        val currentQuestion = state.questions.getOrNull(state.currentIndex) ?: return
        val correctIndex = currentQuestion.correctOptionIndex

        val wrongIndices = (0..3).filter { it != correctIndex }.shuffled().take(2)
        _uiState.update {
            it.copy(
                fiftyFiftyUsed = true,
                disabledOptionIndices = wrongIndices.toSet()
            )
        }
    }

    fun useSkip() {
        val state = _uiState.value
        if (state.skipUsed || state.isAnswerSubmitted) return

        stopTimer()
        val currentQuestion = state.questions.getOrNull(state.currentIndex) ?: return
        val updatedAnswers = state.userAnswers + (currentQuestion to null)

        _uiState.update {
            it.copy(
                skipUsed = true,
                skippedCount = it.skippedCount + 1,
                userAnswers = updatedAnswers
            )
        }
        nextQuestion()
    }

    fun useExtraTime() {
        val state = _uiState.value
        if (state.extraTimeUsed || state.isAnswerSubmitted) return

        _uiState.update {
            it.copy(
                extraTimeUsed = true,
                timeRemainingSeconds = it.timeRemainingSeconds + 10,
                maxTimeSeconds = it.maxTimeSeconds + 10
            )
        }
    }

    private fun handleTimeOutOrSkip(isSkip: Boolean) {
        val state = _uiState.value
        val currentQuestion = state.questions.getOrNull(state.currentIndex) ?: return
        val updatedUserAnswers = state.userAnswers + (currentQuestion to null)

        var newHearts = state.heartsRemaining
        if (state.gameMode == GameMode.SURVIVAL) {
            newHearts -= 1
        }

        if (state.isSoundEnabled) soundEffects.playWrong()

        _uiState.update {
            it.copy(
                isAnswerSubmitted = true,
                isAnswerCorrect = false,
                wrongAnswersCount = it.wrongAnswersCount + 1,
                currentStreak = 0,
                heartsRemaining = newHearts,
                userAnswers = updatedUserAnswers
            )
        }
    }

    private fun startTimer() {
        stopTimer()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val currentTime = _uiState.value.timeRemainingSeconds
                if (currentTime > 1) {
                    _uiState.update { it.copy(timeRemainingSeconds = currentTime - 1) }
                } else {
                    // Time out
                    _uiState.update { it.copy(timeRemainingSeconds = 0) }
                    handleTimeOutOrSkip(isSkip = false)
                    break
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun finishGame() {
        stopTimer()
        val state = _uiState.value
        val total = state.userAnswers.size
        val correct = state.correctAnswersCount
        val accuracy = if (total > 0) (correct.toFloat() / total) * 100f else 0f

        val result = QuizResult(
            score = state.score,
            totalQuestions = total,
            correctAnswers = correct,
            wrongAnswers = state.wrongAnswersCount,
            skippedAnswers = state.skippedCount,
            maxStreak = state.maxStreak,
            accuracyPercentage = accuracy,
            gameMode = state.gameMode,
            categoryName = state.selectedCategory?.title ?: "Custom",
            xpEarned = state.score / 2
        )

        if (state.isSoundEnabled) soundEffects.playVictory()

        viewModelScope.launch {
            repository.saveScore(
                playerName = state.playerName,
                category = result.categoryName,
                score = result.score,
                totalQuestions = result.totalQuestions,
                accuracyPercentage = result.accuracyPercentage,
                mode = result.gameMode.name
            )
        }

        _uiState.update {
            it.copy(
                lastResult = result,
                currentScreen = ScreenState.RESULTS
            )
        }
    }

    fun createCustomQuiz(title: String, description: String, questions: List<Question>) {
        viewModelScope.launch {
            repository.createCustomQuiz(title, description, questions)
            _uiState.update { it.copy(currentScreen = ScreenState.HOME) }
        }
    }

    fun toggleSound() {
        _uiState.update { it.copy(isSoundEnabled = !it.isSoundEnabled) }
    }

    override fun onCleared() {
        super.onCleared()
        soundEffects.release()
    }
}
