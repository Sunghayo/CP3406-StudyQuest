
package com.example.studyquest.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.studyquest.ui.home.LandingScreen
import com.example.studyquest.ui.quiz.QuizScreen
import com.example.studyquest.ui.settings.SettingsScreen
import com.example.studyquest.ui.statistics.StatisticsScreen
import com.example.studyquest.ui.viewmodel.DictionaryViewModel
import com.example.studyquest.ui.viewmodel.LearningSettingsState
import com.example.studyquest.ui.viewmodel.LearningSettingsViewModel
import com.example.studyquest.ui.viewmodel.QuizHistoryViewModel

private object Routes {
    const val HOME = "home"
    const val QUIZ = "quiz"
    const val SETTINGS = "settings"
    const val STATISTICS = "statistics"
}

@Composable
fun StudyQuestNavHost(
    historyViewModel: QuizHistoryViewModel,
    dictionaryViewModel: DictionaryViewModel,
    settingsViewModel: LearningSettingsViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    val settingsState by settingsViewModel.uiState
        .collectAsState()

    val preferences = when (val state = settingsState) {
        is LearningSettingsState.Ready -> state.preferences

        LearningSettingsState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return
        }
    }

    val difficulty = preferences.difficulty
    val largeTextEnabled = preferences.largeTextEnabled

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier
    ) {
        composable(Routes.HOME) {
            LandingScreen(
                onStartLearning = {
                    navController.navigate(Routes.QUIZ) {
                        launchSingleTop = true
                    }
                },
                onOpenSettings = {
                    navController.navigate(Routes.SETTINGS) {
                        launchSingleTop = true
                    }
                },
                onOpenStatistics = {
                    navController.navigate(Routes.STATISTICS) {
                        launchSingleTop = true
                    }
                },
                largeTextEnabled = largeTextEnabled
            )
        }

        composable(Routes.QUIZ) {
            val dictionaryState by dictionaryViewModel
                .uiState.collectAsState()

            QuizScreen(
                difficulty = difficulty,
                largeTextEnabled = largeTextEnabled,
                saveStatus = historyViewModel.saveStatus,
                dictionaryState = dictionaryState,

                onStartQuiz = { sessionId ->
                    historyViewModel.startQuiz(sessionId)
                    dictionaryViewModel.clearLookup()
                },

                onQuizCompleted = {
                        sessionId, level, correct, total ->
                    historyViewModel.saveQuizResult(
                        sessionId = sessionId,
                        difficulty = level,
                        correctAnswers = correct,
                        totalQuestions = total
                    )
                },

                onLookupWord = { word ->
                    dictionaryViewModel.lookupWord(word)
                },

                onClearLookup = {
                    dictionaryViewModel.clearLookup()
                },

                onBack = {
                    dictionaryViewModel.clearLookup()
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                difficulty = difficulty,
                largeTextEnabled = largeTextEnabled,

                onDifficultyChange = { value ->
                    settingsViewModel.changeDifficulty(value)
                },

                onLargeTextChange = { enabled ->
                    settingsViewModel.changeLargeText(enabled)
                },

                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.STATISTICS) {
            val sessions by historyViewModel.sessions
                .collectAsState()

            StatisticsScreen(
                sessions = sessions,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
