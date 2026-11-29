# StudyQuest — Academic English Vocabulary App

**CP3406 Mobile Computing | Assessment 3: Education App**

## About the app

StudyQuest is an Android app for university students who want to practise academic English vocabulary. It uses short multiple-choice quizzes to help learners recognise words from their English definitions. After each answer, the app shows feedback and an explanation. Learners can also look up the correct word using an online dictionary and check their progress after finishing a quiz.

The app is in English and does not require an account. The main quiz works offline, while dictionary lookups need an internet connection.

## Features

| Feature | What it does |
| --- | --- |
| Three difficulty levels | Beginner, Intermediate and Advanced question sets |
| Vocabulary quiz | Ten multiple-choice questions per session, with a progress indicator |
| Answer feedback | Shows whether the answer is correct, the correct word and an explanation |
| Dictionary lookup | Uses the Free Dictionary API to show a definition, part of speech and an example when available |
| Network error handling | Shows loading and error states, with a retry button; the quiz continues without internet |
| Learning statistics | Saves completed quizzes and displays total quizzes, questions answered, accuracy and recent results |
| Duplicate save protection | Uses a unique session key to avoid saving the same quiz attempt twice |
| Saved settings | Remembers the chosen difficulty and Larger Text setting after the app is restarted |
| Accessibility | Supports larger text, scrolling on smaller screens and text-based correct/incorrect feedback |

## Screenshots

These screenshots were taken from the running app on an Android emulator.

| Home | Quiz question | Dictionary lookup |
| :---: | :---: | :---: |
| <img src="screenshots/01-home.png" alt="Home screen" width="250"> | <img src="screenshots/02-quiz.png" alt="Vocabulary question and answer choices" width="250"> | <img src="screenshots/03-dictionary.png" alt="Answer feedback and dictionary definition" width="250"> |

| Network error and retry | Quiz result | Learning progress |
| :---: | :---: | :---: |
| <img src="screenshots/04-networkerror.png" alt="Dictionary network error and retry button" width="250"> | <img src="screenshots/05-results.png" alt="Completed quiz and saved score" width="250"> | <img src="screenshots/06-progress.png" alt="Quiz history and learning statistics" width="250"> |

| Learning settings |
| :---: |
| <img src="screenshots/07-settings.png" alt="Difficulty and Larger Text settings" width="250"> |

## Learning approach

StudyQuest is intended for university-level learners. Instead of showing a word and asking for its meaning, each question gives an English definition and asks the learner to choose the matching word. This encourages learners to recall vocabulary rather than only read it.

The correct answer and a short explanation appear immediately, so learners can check what they understood. Each quiz has ten questions, which makes it easy to practise in a short session. The progress screen helps learners see their previous results and identify whether they are improving.

The dictionary feature is optional. Sometimes the external dictionary gives a different meaning of the same word, so its response is shown as extra learning material and **does not affect the quiz score**.

## Main screens

1. **Home:** introduces StudyQuest and links to the quiz, learning progress and settings.
2. **Quiz:** presents questions, answer feedback, optional dictionary definitions and the final result.
3. **Learning Settings:** lets the learner choose a difficulty and turn on Larger Text.
4. **My Learning Progress:** shows saved quiz statistics and recent completed sessions.

The screens use Jetpack Compose, Material 3 and Navigation Compose.

## Technologies and implementation

| Area | Technology | How it is used |
| --- | --- | --- |
| Language and UI | Kotlin, Jetpack Compose, Material 3 | Builds the app's screens and interactions |
| Navigation | Navigation Compose | Moves between the four screens |
| Architecture | ViewModel, Repository, coroutines, Flow | Separates UI state, quiz data and storage/network operations |
| Dependency injection | Manual ViewModel factories | Passes repositories to ViewModels |
| Online dictionary | Retrofit, Gson, [Free Dictionary API](https://dictionaryapi.dev/) | Loads English dictionary entries |
| Learning history | Room | Stores completed quiz sessions and statistics |
| User preferences | Preferences DataStore | Saves difficulty and Larger Text settings |
| Testing | JUnit, AndroidX Test, Espresso, Compose UI Test | Checks quiz logic, data handling and screen navigation |

### How the app is organised

```text
MainActivity
    ├── StudyQuestNavHost
    │   ├── LandingScreen
    │   ├── QuizScreen
    │   ├── SettingsScreen
    │   └── StatisticsScreen
    │
    ├── QuizHistoryViewModel
    │   └── QuizSessionRepository → QuizSessionDao → Room
    │
    ├── DictionaryViewModel
    │   └── DictionaryRepository → DictionaryApi → Free Dictionary API
    │
    └── LearningSettingsViewModel
        └── LearningPreferencesRepository → DataStore
```

I kept the quiz questions and scoring logic separate from the UI. The screens display the state from ViewModels, and the repositories handle data storage and API calls. Repositories are passed through ViewModel factories rather than using a dependency-injection framework such as Hilt.

### Main source files

These are the main files for checking how the features work:

| File | Purpose |
| --- | --- |
| [`MainActivity.kt`](app/src/main/java/com/example/studyquest/MainActivity.kt) | Sets up the repositories and ViewModels |
| [`StudyQuestNavHost.kt`](app/src/main/java/com/example/studyquest/ui/navigation/StudyQuestNavHost.kt) | Navigation between screens |
| [`QuizScreen.kt`](app/src/main/java/com/example/studyquest/ui/quiz/QuizScreen.kt) | Questions, answer feedback and results |
| [`QuizLogic.kt`](app/src/main/java/com/example/studyquest/domain/quiz/QuizLogic.kt) | Vocabulary questions and scoring logic |
| [`DictionaryRepository.kt`](app/src/main/java/com/example/studyquest/data/repository/DictionaryRepository.kt) | Processes dictionary API responses |
| [`QuizSessionRepository.kt`](app/src/main/java/com/example/studyquest/data/repository/QuizSessionRepository.kt) | Saves quiz attempts and prevents duplicates |
| [`StudyQuestDatabase.kt`](app/src/main/java/com/example/studyquest/data/local/StudyQuestDatabase.kt) | Room database and migration |
| [`LearningPreferencesRepository.kt`](app/src/main/java/com/example/studyquest/data/repository/LearningPreferencesRepository.kt) | Saves learning settings in DataStore |

### Saving quiz results

Completed quiz attempts are saved in Room with their difficulty, score, total questions and completion time. Room generates an internal database ID. A separate unique `sessionKey` identifies each quiz attempt, so saving the same attempt again does not create another record.

The database includes a **version 1 to version 2 migration** that adds the session key while keeping existing learning-history data. I also checked that quiz history was still available after closing and reopening the app.

### Dictionary API and offline use

After selecting an answer, the learner can press **View Dictionary Definition**. Retrofit requests the correct word from the Free Dictionary API and the app displays the response when available. The app also provides loading, error and retry states.

If the internet is disconnected, learners can still answer questions, read the built-in explanations and finish the quiz. New dictionary lookups require internet access. **Dictionary responses are not cached for offline use.**

## How to run StudyQuest

1. Clone the repository:

   ```bash
   git clone https://github.com/Sunghayo/CP3406-StudyQuest.git
   ```

2. Open the project folder in **Android Studio**.
3. Let Gradle sync and install any missing Android SDK components.
4. Start an Android emulator or connect an Android device.
5. Select the **app** configuration and press **Run**.
6. Choose a difficulty in **Learning Settings**, or select **Start Learning** to begin.

The app was developed and tested with an **Android API 37 emulator**. No API key is needed for the dictionary service.

## Testing

I tested the app using both automated tests and manual checks on the emulator.

| Test class | Tests | What it checks |
| --- | ---: | --- |
| `QuizLogicTest` | 5 | Answer checking and score calculations |
| `DictionaryRepositoryTest` | 5 | Valid data, missing definitions and simulated network failures |
| `StudyQuestNavigationTest` | 3 | Screen navigation and difficulty selection |
| `QuizSessionDaoTest` | 9 | Insert, count, ordering, deletion, generated IDs and duplicate-save handling |
| **Total** | **22** | **Quiz logic, API handling, navigation and Room** |

### Test result screenshots

These are screenshots from two of the automated test runs in Android Studio. The navigation tests passed **3/3**, and the dictionary repository tests passed **5/5**. The other tests are included in the project and can be run with the command below.

| Navigation tests (3 passed) | Dictionary repository tests (5 passed) |
| :---: | :---: |
| <img src="screenshots/08-test1.png" alt="Android Studio showing three successful navigation tests" width="420"> | <img src="screenshots/09-test2.png" alt="Android Studio showing five successful dictionary repository tests" width="420"> |

To run the automated tests from the project folder, use:

```bash
./gradlew testDebugUnitTest connectedDebugAndroidTest
```

The combined command finished with **`BUILD SUCCESSFUL`** after the emulator had fully booted. I also tested the quiz and dictionary lookup manually, including disconnecting the internet, retrying a lookup, restarting the app, changing the text size and using TalkBack.

The connected tests require a running emulator or Android device. The Gradle report contains the individual test results.

## Accessibility, privacy and ethical design

I considered the privacy and accessibility issues covered in Assessment 2 while designing the app.

- **No account required:** learners can use StudyQuest without signing up or entering personal details.
- **Limited permissions:** the app declares the `INTERNET` permission for dictionary requests. It does not declare location, camera, microphone or contacts permissions in its app manifest.
- **Accessible feedback:** correct and incorrect answers are written in text instead of relying only on colours.
- **Larger Text:** learners can increase the size of selected text. Scrollable screens allow the user to reach content that does not fit on one screen.
- **TalkBack:** I manually checked reading and navigation on the quiz and settings screens.
- **User choice:** online dictionary requests only happen when the learner chooses to look up a word. The quiz itself does not require an internet connection.

**Data handling:** Quiz history is stored using Room, and learning preferences are stored using DataStore. A dictionary lookup sends the requested word to the third-party Free Dictionary API. The app also has Android backup settings enabled, so I cannot claim that data will always remain only on the device in every backup configuration.

## Limitations and future improvements

- The question bank is built into the app, so adding more vocabulary requires updating the code.
- Online dictionary results are not cached, and some words may not have an available entry.
- A dictionary definition may not exactly match the context of a quiz question.
- In a future version, I would like to add more vocabulary, improve support for different screen sizes and add more automated accessibility and migration tests.

## Project information

**James Cook University Singapore**  
**CP3406 Mobile Computing — Assessment 3: Education App**

GitHub repository: https://github.com/Sunghayo/CP3406-StudyQuest

The self-reflection and Declaration of AI-Generated Material are prepared separately for the assignment submission.
