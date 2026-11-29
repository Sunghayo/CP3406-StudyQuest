
package com.example.studyquest.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.studyquest.data.repository.LearningPreferences
import com.example.studyquest.data.repository.LearningPreferencesRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface LearningSettingsState {
    data object Loading : LearningSettingsState

    data class Ready(
        val preferences: LearningPreferences
    ) : LearningSettingsState
}

class LearningSettingsViewModel(
    private val repository: LearningPreferencesRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<LearningSettingsState>(
            LearningSettingsState.Loading
        )

    val uiState: StateFlow<LearningSettingsState> =
        _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.preferences.collect { preferences ->
                _uiState.value =
                    LearningSettingsState.Ready(preferences)
            }
        }
    }

    fun changeDifficulty(value: String) {
        val current =
            (_uiState.value as? LearningSettingsState.Ready)
                ?.preferences ?: return

        _uiState.value = LearningSettingsState.Ready(
            current.copy(difficulty = value)
        )

        viewModelScope.launch {
            try {
                repository.saveDifficulty(value)
            } catch (exception: IOException) {
                _uiState.value =
                    LearningSettingsState.Ready(current)
            }
        }
    }

    fun changeLargeText(enabled: Boolean) {
        val current =
            (_uiState.value as? LearningSettingsState.Ready)
                ?.preferences ?: return

        _uiState.value = LearningSettingsState.Ready(
            current.copy(largeTextEnabled = enabled)
        )

        viewModelScope.launch {
            try {
                repository.saveLargeText(enabled)
            } catch (exception: IOException) {
                _uiState.value =
                    LearningSettingsState.Ready(current)
            }
        }
    }

    class Factory(
        private val repository: LearningPreferencesRepository
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {
            if (
                modelClass.isAssignableFrom(
                    LearningSettingsViewModel::class.java
                )
            ) {
                return LearningSettingsViewModel(
                    repository
                ) as T
            }

            throw IllegalArgumentException(
                "Unknown ViewModel class."
            )
        }
    }
}
