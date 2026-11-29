
package com.example.studyquest.data.repository

import com.example.studyquest.data.local.QuizSessionDao
import com.example.studyquest.data.local.QuizSessionEntity
import kotlinx.coroutines.flow.Flow

class QuizSessionRepository(
    private val dao: QuizSessionDao
) {

    val sessions: Flow<List<QuizSessionEntity>> =
        dao.observeAllSessions()

    suspend fun saveQuizResult(
        sessionId: Long,
        difficulty: String,
        correctAnswers: Int,
        totalQuestions: Int
    ): Boolean {
        require(sessionId > 0L) {
            "Session ID must be positive."
        }

        require(totalQuestions > 0) {
            "Total questions must be greater than zero."
        }

        require(correctAnswers in 0..totalQuestions) {
            "Correct answers must be within the valid range."
        }

        val session = QuizSessionEntity(
            id = sessionId,
            difficulty = difficulty,
            correctAnswers = correctAnswers,
            totalQuestions = totalQuestions
        )

        val insertedId = dao.insertSession(session)

        return insertedId != -1L
    }
}
