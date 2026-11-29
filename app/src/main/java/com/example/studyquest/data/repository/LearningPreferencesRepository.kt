
package com.example.studyquest.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.learningDataStore by preferencesDataStore(
    name = "studyquest_learning_settings"
)

data class LearningPreferences(
    val difficulty: String = "Intermediate",
    val largeTextEnabled: Boolean = false
)

class LearningPreferencesRepository(
    context: Context
) {
    private val dataStore =
        context.applicationContext.learningDataStore

    private object Keys {
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
    }

    val preferences: Flow<LearningPreferences> =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { stored ->
                val savedDifficulty =
                    stored[Keys.DIFFICULTY]

                LearningPreferences(
                    difficulty = savedDifficulty
                        ?.takeIf {
                            it in listOf(
                                "Beginner",
                                "Intermediate",
                                "Advanced"
                            )
                        } ?: "Intermediate",
                    largeTextEnabled =
                        stored[Keys.LARGE_TEXT] ?: false
                )
            }

    suspend fun saveDifficulty(difficulty: String) {
        require(
            difficulty in listOf(
                "Beginner",
                "Intermediate",
                "Advanced"
            )
        )

        dataStore.edit { preferences ->
            preferences[Keys.DIFFICULTY] = difficulty
        }
    }

    suspend fun saveLargeText(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.LARGE_TEXT] = enabled
        }
    }
}
