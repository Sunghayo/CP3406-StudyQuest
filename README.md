# StudyQuest — Academic English Vocabulary Learning App

**CP3406 Mobile Computing | Assessment 3 — Education App**

StudyQuest is an Android educational application designed for **university-level learners** who want to practise academic English vocabulary. Students answer short multiple-choice quizzes, receive immediate feedback, explore additional English definitions from an online dictionary, and review their learning progress over time.

The app is **English-only**, does not require an account, and supports core quizzes without an internet connection.

## Features

| Feature | Implementation |
| --- | --- |
| Three difficulty levels | Beginner, Intermediate, and Advanced vocabulary question banks |
| Interactive learning activity | Ten multiple-choice questions per quiz with progress tracking |
| Immediate feedback | Correct/incorrect messages, the correct word, and an explanation |
| Online dictionary insights | Retrofit requests to the [Free Dictionary API](https://dictionaryapi.dev/) for a definition, part of speech, and an example where available |
| Network error handling | Loading indicator, readable error message, and manual retry; quiz flow remains usable offline |
| Persistent learning statistics | Room database stores completed sessions, scores, and timestamps |
| Duplicate record prevention | A unique quiz session key and conflict handling prevent repeated inserts of the same session |
| Persistent settings | Preferences DataStore stores the selected difficulty and Larger Text setting |
| Accessibility | Larger Text option, vertically scrollable layouts, text-based correctness feedback, and manually checked TalkBack navigation |
| Privacy-conscious design | No sign-in or location permission is required |

## Screenshots

All screenshots were captured from the running Android app.

| Home | Vocabulary quiz | Dictionary insight |
| :---: | :---: | :---: |
| <img src="screenshots/01-home.png" alt="StudyQuest home screen with navigation buttons" width="250"> | <img src="screenshots/02-quiz.png" alt="Academic vocabulary quiz with four answers" width="250"> | <img src="screenshots/03-dictionary.png" alt="Correct-answer feedback and dictionary definition" width="250"> |

| Network error and retry | Quiz result | Learning progress |
| :---: | :---: | :---: |
| <img src="screenshots/04-network-error.png" alt="Dictionary network error with retry button" width="250"> | <img src="screenshots/05-results.png" alt="Completed quiz showing score and saved result" width="250"> | <img src="screenshots/06-progress.png" alt="Statistics for completed quizzes and accuracy" width="250"> |

| Learning settings |
| :---: |
| <img src="screenshots/07-settings.png" alt="Difficulty selection, larger text, and privacy information" width="250"> |

## Intended Learners and Learning Design

StudyQuest targets university students practising academic English terms. Each question presents an English definition and four possible words. Learners receive immediate feedback after selecting an answer, then move through a ten-question session. Explanations help reinforce understanding; optional dictionary insights provide a further example of how a word may be defined or used.

The dictionary's definition may differ from the meaning used in a particular quiz question. It is therefore displayed as **supplementary learning material**, not used to change the quiz answer or score.

## Core Screens

1. **Landing Page:** introduces the app and provides shortcuts to learning, statistics, and settings.
2. **Activity / Quiz:** presents vocabulary questions, answer feedback, online dictionary insights, and quiz results.
3. **Settings:** allows learners to select their difficulty and enable Larger Text.
4. **User Statistics:** displays completed quizzes, answered questions, overall accuracy, and recent learning activity.

The screens are connected using **Navigation Compose**.

## Technology Stack

- **Language and UI:** Kotlin, Jetpack Compose, Material Design 3.
- **Navigation:** Android Navigation Compose.
- **App architecture:** ViewModels, Repository pattern, Kotlin coroutines and Flow, and **manual dependency injection** through ViewModel factories.
- **Networking:** Retrofit and Gson; [Free Dictionary API](https://dictionaryapi.dev/).
- **Local storage:** Room for learning session history; Preferences DataStore for learning settings.
- **Testing:** JUnit, AndroidX Test, Espresso, and Compose UI Test.
- **Version control:** Git and GitHub.

## Architecture and Data Flow

```text
MainActivity
    |
    +-- StudyQuestNavHost (Navigation Compose)
    |       +-- LandingScreen
    |       +-- QuizScreen
    |       +-- SettingsScreen
    |       +-- StatisticsScreen
    |
    +-- QuizHistoryViewModel
    |       +-- QuizSessionRepository
    |               +-- QuizSessionDao
    |                       +-- Room database
    |
    +-- DictionaryViewModel
    |       +-- DictionaryRepository
    |               +-- DictionaryApi (Retrofit)
    |                       +-- Free Dictionary API
    |
    +-- LearningSettingsViewModel
            +-- LearningPreferencesRepository
                    +-- Preferences DataStore
```

UI composables display the current state and forward user actions. ViewModels manage screen-related state and coroutine work. Repositories isolate persistence and network operations from presentation logic. ViewModel factories provide the required repositories without a separate dependency-injection framework.

Quiz questions and scoring functions are defined separately from the UI in the quiz domain layer.

### Learning history and database migration

Completed quiz sessions are stored in Room. Each database row has an auto-generated internal ID, while an independent unique `sessionKey` identifies the quiz attempt and prevents a duplicate save. The database uses a version **1 → 2 migration** to preserve existing learning-history values while adding the session key.

The app displays aggregate counts, total questions answered, overall accuracy, and recent sessions from the stored records. Persistence was also checked manually by closing and reopening the app.

### Settings persistence

Difficulty and Larger Text preferences are read from and written to Preferences DataStore. These settings persist between app launches.

### Online and offline behaviour

Core quiz questions and answer explanations are available locally. After an answer is selected, the optional **View Dictionary Definition** action requests an English dictionary entry online. A loading state is shown during the request. If the request fails or the network is unavailable, a message and **Retry Dictionary Lookup** action are shown. Learners can continue to the next question without using the dictionary.

**The app does not implement offline caching of dictionary responses.**

## Build and Run

### Prerequisites

- Android Studio with an Android SDK installed.
- An Android emulator or compatible Android device (the app was tested on an API 37 emulator).
- Network access for online dictionary lookups; it is not needed for basic quizzes.

### Steps

1. Clone or download the repository:

   ```bash
   git clone https://github.com/Sunghayo/CP3406-StudyQuest.git
   ```

2. Open the **CP3406-StudyQuest** project folder in Android Studio.
3. Allow Gradle sync to finish and install any requested Android SDK components.
4. Select an emulator or connected Android device.
5. Run the **app** configuration.
6. Open **Learning Settings** to select a difficulty, or press **Start Learning** to begin a quiz.

No API key or account setup is required for the public dictionary endpoint used by the app.

## Testing and Verification

The following tests have been developed and executed:

| Test class | Tests | Main coverage |
| --- | ---: | --- |
| `QuizLogicTest` | 5 | Answer validation and scoring behaviour |
| `DictionaryRepositoryTest` | 5 | Valid dictionary responses, missing data, and network failures using a fake API |
| `StudyQuestNavigationTest` | 3 | Navigation to the quiz, selected difficulty, and progress screen |
| `QuizSessionDaoTest` | 9 | Session insertion, counts, ordering, deletion, generated IDs, and duplicate-session protection |
| **Total** | **22** | **Model, repository, navigation, and database** |

Run both JVM unit tests and connected-device tests from the project root:

```bash
./gradlew testDebugUnitTest connectedDebugAndroidTest
```

The combined Gradle test command completed with **`BUILD SUCCESSFUL`** on the configured Android emulator. Additional manual checks covered app restart/persistence, offline quiz use, network-error retry, large text, and TalkBack interactions.

> For connected tests, make sure the emulator has completed booting and is visible to `adb devices`. Test reports are available in the module's Gradle test output folders.

## Accessibility and Ethical Considerations

StudyQuest was designed with attention to user autonomy, privacy, and accessibility:

- **No mandatory account:** a learner can complete quizzes without registering or providing a name.
- **Minimal permissions:** the app declares the `INTERNET` permission for online dictionary lookups; it does not request location, camera, microphone, or contacts permissions in the app manifest.
- **Readable feedback:** correct and incorrect answers are identified by text, not colour alone.
- **Adjustable presentation:** Larger Text and vertically scrollable content make lengthy definitions and statistics more accessible.
- **Screen reader:** TalkBack interaction was manually checked with the quiz and settings controls.
- **User choice:** external dictionary requests occur when the learner explicitly requests a lookup; a network connection is not required for the core quiz.

**Data-handling note:** Quiz history and settings are stored locally in Room and DataStore. When a dictionary lookup is requested, the searched word is sent to the third-party Free Dictionary API. Android's configured backup behaviour may also affect whether app data is backed up; the app should not be described as guaranteeing that all data remains exclusively on the device in every configuration.

These decisions were informed by the topics of privacy and accessibility considered in Assessment 2.

## Limitations and Possible Improvements

- The question bank is included with the app rather than downloaded or managed remotely.
- Internet connectivity is required for new dictionary lookups; dictionary-response caching is not currently implemented.
- Dictionary entries can be unavailable or have meanings different from the specific quiz context.
- Further improvements could include broader vocabulary content, more device-size testing, automated accessibility checks, and additional persistence/migration tests.

## Repository and Assessment

This project was developed for **James Cook University Singapore — CP3406 Mobile Computing, Assessment 3 (Education App)**.

Repository: https://github.com/Sunghayo/CP3406-StudyQuest

The assessment's self-reflection and AI-use declaration are submitted separately as required. The project README documents observable functionality and testing; the submitted reflection addresses development decisions and ethical lessons learned.
