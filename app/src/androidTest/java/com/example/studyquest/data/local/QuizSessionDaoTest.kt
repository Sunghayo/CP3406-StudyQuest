
package com.example.studyquest.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.studyquest.data.repository.QuizSessionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QuizSessionDaoTest {

    private lateinit var database: StudyQuestDatabase
    private lateinit var dao: QuizSessionDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            StudyQuestDatabase::class.java
        ).build()

        dao = database.quizSessionDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertSessionStoresQuizResult() = runBlocking {
        val session = QuizSessionEntity(
            difficulty = "Beginner",
            correctAnswers = 8,
            totalQuestions = 10,
            completedAt = 1000L
        )

        dao.insertSession(session)

        val results = dao.observeAllSessions().first()

        assertEquals(1, results.size)
        assertEquals("Beginner", results[0].difficulty)
        assertEquals(8, results[0].correctAnswers)
        assertEquals(10, results[0].totalQuestions)
    }

    @Test
    fun multipleSessionsAreCounted() = runBlocking {
        dao.insertSession(
            QuizSessionEntity(
                difficulty = "Beginner",
                correctAnswers = 7,
                totalQuestions = 10
            )
        )

        dao.insertSession(
            QuizSessionEntity(
                difficulty = "Advanced",
                correctAnswers = 9,
                totalQuestions = 10
            )
        )

        assertEquals(2, dao.getSessionCount())
    }

    @Test
    fun sessionsAreOrderedByMostRecent() = runBlocking {
        dao.insertSession(
            QuizSessionEntity(
                difficulty = "Beginner",
                correctAnswers = 5,
                totalQuestions = 10,
                completedAt = 1000L
            )
        )

        dao.insertSession(
            QuizSessionEntity(
                difficulty = "Advanced",
                correctAnswers = 9,
                totalQuestions = 10,
                completedAt = 2000L
            )
        )

        val results = dao.observeAllSessions().first()

        assertEquals(2, results.size)
        assertEquals("Advanced", results[0].difficulty)
        assertEquals("Beginner", results[1].difficulty)
    }

    @Test
    fun deleteAllSessionsClearsHistory() = runBlocking {
        dao.insertSession(
            QuizSessionEntity(
                difficulty = "Intermediate",
                correctAnswers = 6,
                totalQuestions = 10
            )
        )

        assertEquals(1, dao.getSessionCount())

        dao.deleteAllSessions()

        assertEquals(0, dao.getSessionCount())
        assertTrue(
            dao.observeAllSessions().first().isEmpty()
        )
    }

    @Test
    fun sessionsHaveUniqueGeneratedIds() = runBlocking {
        dao.insertSession(
            QuizSessionEntity(
                difficulty = "Beginner",
                correctAnswers = 5,
                totalQuestions = 10
            )
        )

        dao.insertSession(
            QuizSessionEntity(
                difficulty = "Intermediate",
                correctAnswers = 8,
                totalQuestions = 10
            )
        )

        val results = dao.observeAllSessions().first()

        assertEquals(2, results.size)

        assertNotEquals(
            results[0].id,
            results[1].id
        )

        assertTrue(
            results.all { it.id > 0 }
        )
    }

    @Test
    fun duplicateSessionIdIsIgnored() = runBlocking {
        val sessionId = 50000001L

        val firstInsert = dao.insertSession(
            QuizSessionEntity(
                id = sessionId,
                difficulty = "Beginner",
                correctAnswers = 8,
                totalQuestions = 10
            )
        )

        val duplicateInsert = dao.insertSession(
            QuizSessionEntity(
                id = sessionId,
                difficulty = "Beginner",
                correctAnswers = 4,
                totalQuestions = 10
            )
        )

        val results = dao.observeAllSessions().first()

        assertNotEquals(-1L, firstInsert)
        assertEquals(-1L, duplicateInsert)
        assertEquals(1, results.size)
        assertEquals(8, results[0].correctAnswers)
    }

    @Test
    fun differentSessionIdsAreStoredSeparately() = runBlocking {
        dao.insertSession(
            QuizSessionEntity(
                id = 50000002L,
                difficulty = "Beginner",
                correctAnswers = 7,
                totalQuestions = 10
            )
        )

        dao.insertSession(
            QuizSessionEntity(
                id = 50000003L,
                difficulty = "Beginner",
                correctAnswers = 9,
                totalQuestions = 10
            )
        )

        val results = dao.observeAllSessions().first()

        assertEquals(2, results.size)

        assertEquals(
            setOf(50000002L, 50000003L),
            results.map { it.id }.toSet()
        )
    }

    @Test
    fun sameSessionKeyIsSavedOnlyOnce() = runBlocking {
        val repository = QuizSessionRepository(dao)

        val firstSave = repository.saveQuizResult(
            sessionId = 123456L,
            difficulty = "Beginner",
            correctAnswers = 8,
            totalQuestions = 10
        )

        val secondSave = repository.saveQuizResult(
            sessionId = 123456L,
            difficulty = "Beginner",
            correctAnswers = 4,
            totalQuestions = 10
        )

        val results = dao.observeAllSessions().first()

        assertTrue(firstSave)
        assertFalse(secondSave)

        assertEquals(1, results.size)
        assertEquals("123456", results[0].sessionKey)
        assertEquals(8, results[0].correctAnswers)
    }

    @Test
    fun databaseIdIsIndependentOfSessionKey() = runBlocking {
        val repository = QuizSessionRepository(dao)

        val largeSessionId = Long.MAX_VALUE - 100L

        val saved = repository.saveQuizResult(
            sessionId = largeSessionId,
            difficulty = "Advanced",
            correctAnswers = 9,
            totalQuestions = 10
        )

        val result = dao.observeAllSessions()
            .first()
            .single()

        assertTrue(saved)

        assertEquals(
            1L,
            result.id
        )

        assertEquals(
            largeSessionId.toString(),
            result.sessionKey
        )
    }
}
