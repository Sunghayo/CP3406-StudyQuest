
package com.example.studyquest

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StudyQuestNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun startLearningOpensQuizAndReturnsHome() {
        composeRule
            .onNodeWithText("Start Learning")
            .performClick()

        composeRule
            .onNodeWithText("Vocabulary Quiz")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Back to Home")
            .performClick()

        composeRule
            .onNodeWithText("Build Your Vocabulary")
            .assertIsDisplayed()
    }

    @Test
    fun selectedDifficultyAppearsOnQuizScreen() {
        composeRule
            .onNodeWithText("Learning Settings")
            .performClick()

        composeRule
            .onNodeWithText("Advanced")
            .performScrollTo()
            .performClick()

        composeRule
            .onNodeWithText("Back to Home")
            .performScrollTo()
            .performClick()

        composeRule
            .onNodeWithText("Start Learning")
            .performClick()

        composeRule
            .onNodeWithText("Difficulty: Advanced")
            .assertIsDisplayed()
    }

    @Test
    fun progressScreenShowsStatistics() {
        composeRule
            .onNodeWithText("My Progress")
            .performClick()

        composeRule
            .onNodeWithText("My Learning Progress")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Quizzes Completed")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Back to Home")
            .performScrollTo()
            .performClick()

        composeRule
            .onNodeWithText("Build Your Vocabulary")
            .assertIsDisplayed()
    }
}
