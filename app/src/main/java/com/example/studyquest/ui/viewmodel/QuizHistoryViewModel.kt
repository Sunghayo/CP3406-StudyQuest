
package com.example.studyquest.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.studyquest.data.repository.QuizSessionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SaveStatus {
    IDLE,
    SAVING,
    SAVED,
    ERROR
}

class QuizHistoryViewModel(
    private val repository: QuizSessionRepository
) : ViewModel() {

    val sessions = repository.sessions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    var saveStatus by mutableStateOf(SaveStatus.IDLE)
        private set

    private var activeSessionId: Long? = null

    fun startQuiz(sessionId: Long) {
        require(sessionId > 0L)

        activeSessionId = sessionId
        saveStatus = SaveStatus.IDLE
    }

    fun saveQuizResult(
        sessionId: Long,
        difficulty: String,
        correctAnswers: Int,
        totalQuestions: Int
    ) {
        require(sessionId > 0L)

        if (activeSessionId != sessionId) {
            activeSessionId = sessionId
            saveStatus = SaveStatus.IDLE
        }

        if (
            saveStatus == SaveStatus.SAVING ||
            saveStatus == SaveStatus.SAVED
        ) {
            return
        }

        saveStatus = SaveStatus.SAVING

        viewModelScope.launch {
            try {
                repository.saveQuizResult(
                    sessionId = sessionId,
                    difficulty = difficulty,
                    correctAnswers = correctAnswers,
                    totalQuestions = totalQuestions
                )

                if (activeSessionId == sessionId) {
                    saveStatus = SaveStatus.SAVED
                }
            } catch (exception: Exception) {
                if (activeSessionId == sessionId) {
                    saveStatus = SaveStatus.ERROR
                }
            }
        }
    }

    class Factory(
        private val repository: QuizSessionRepository
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            if (
                modelClass.isAssignableFrom(
                    QuizHistoryViewModel::class.java
                )
            ) {
                return QuizHistoryViewModel(repository) as T
            }

            throw IllegalArgumentException(
                "Unknown ViewModel class."
            )
        }
    }
}
