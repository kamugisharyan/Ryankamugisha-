package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.GameMode
import com.example.ui.screens.CategorySelectScreen
import com.example.ui.screens.CustomQuizCreatorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.QuizPlayScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.ReviewScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.QuizViewModel
import com.example.ui.viewmodel.ScreenState

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          QuizApp(modifier = Modifier.padding(innerPadding))
        }
      }
    }
  }
}

@Composable
fun QuizApp(
  modifier: Modifier = Modifier,
  viewModel: QuizViewModel = viewModel()
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  when (uiState.currentScreen) {
    ScreenState.HOME -> {
      HomeScreen(
        uiState = uiState,
        onPlayerNameChange = { viewModel.setPlayerName(it) },
        onNavigate = { viewModel.navigateTo(it) },
        onSelectModeAndPlay = { mode ->
          val firstCategory = uiState.categories.firstOrNull()
          if (firstCategory != null) {
            viewModel.selectCategoryAndStart(firstCategory, mode)
          } else {
            viewModel.navigateTo(ScreenState.CATEGORY_SELECT)
          }
        },
        onToggleSound = { viewModel.toggleSound() },
        modifier = modifier
      )
    }

    ScreenState.CATEGORY_SELECT -> {
      CategorySelectScreen(
        categories = uiState.categories,
        onCategorySelected = { category, mode ->
          viewModel.selectCategoryAndStart(category, mode)
        },
        onBack = { viewModel.navigateTo(ScreenState.HOME) },
        modifier = modifier
      )
    }

    ScreenState.PLAYING -> {
      QuizPlayScreen(
        uiState = uiState,
        onSelectOption = { viewModel.selectOption(it) },
        onSubmitAnswer = { viewModel.submitAnswer() },
        onNextQuestion = { viewModel.nextQuestion() },
        onUseFiftyFifty = { viewModel.useFiftyFifty() },
        onUseSkip = { viewModel.useSkip() },
        onUseExtraTime = { viewModel.useExtraTime() },
        onExit = { viewModel.navigateTo(ScreenState.HOME) },
        modifier = modifier
      )
    }

    ScreenState.RESULTS -> {
      ResultsScreen(
        result = uiState.lastResult,
        playerName = uiState.playerName,
        onNavigate = { viewModel.navigateTo(it) },
        onPlayAgain = {
          val cat = uiState.selectedCategory ?: uiState.categories.first()
          viewModel.selectCategoryAndStart(cat, uiState.gameMode)
        },
        modifier = modifier
      )
    }

    ScreenState.REVIEW -> {
      ReviewScreen(
        userAnswers = uiState.userAnswers,
        onBack = { viewModel.navigateTo(ScreenState.RESULTS) },
        modifier = modifier
      )
    }

    ScreenState.LEADERBOARD -> {
      LeaderboardScreen(
        scores = uiState.topScores,
        onBack = { viewModel.navigateTo(ScreenState.HOME) },
        modifier = modifier
      )
    }

    ScreenState.CUSTOM_CREATOR -> {
      CustomQuizCreatorScreen(
        onSaveQuiz = { title, desc, questions ->
          viewModel.createCustomQuiz(title, desc, questions)
        },
        onBack = { viewModel.navigateTo(ScreenState.HOME) },
        modifier = modifier
      )
    }
  }
}

