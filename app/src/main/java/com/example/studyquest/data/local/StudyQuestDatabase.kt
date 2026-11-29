
package com.example.studyquest.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

private val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(connection: SQLiteConnection) {

        connection.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `quiz_sessions_new` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `difficulty` TEXT NOT NULL,
                `correctAnswers` INTEGER NOT NULL,
                `totalQuestions` INTEGER NOT NULL,
                `completedAt` INTEGER NOT NULL,
                `sessionKey` TEXT
            )
            """.trimIndent()
        )

        // Copy existing quiz history.
        // Database IDs are generated again automatically.
        connection.execSQL(
            """
            INSERT INTO `quiz_sessions_new`
                (`difficulty`, `correctAnswers`,
                 `totalQuestions`, `completedAt`)
            SELECT
                `difficulty`, `correctAnswers`,
                `totalQuestions`, `completedAt`
            FROM `quiz_sessions`
            ORDER BY `completedAt` ASC, `id` ASC
            """.trimIndent()
        )

        connection.execSQL(
            "DROP TABLE `quiz_sessions`"
        )

        connection.execSQL(
            """
            ALTER TABLE `quiz_sessions_new`
            RENAME TO `quiz_sessions`
            """.trimIndent()
        )

        connection.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS
                `index_quiz_sessions_sessionKey`
            ON `quiz_sessions` (`sessionKey`)
            """.trimIndent()
        )
    }
}

@Database(
    entities = [QuizSessionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class StudyQuestDatabase : RoomDatabase() {

    abstract fun quizSessionDao(): QuizSessionDao

    companion object {

        @Volatile
        private var INSTANCE: StudyQuestDatabase? = null

        fun getDatabase(context: Context): StudyQuestDatabase {
            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudyQuestDatabase::class.java,
                    "studyquest_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}
