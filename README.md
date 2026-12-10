# NutriTrack

[![CI](https://github.com/mch050916/NutriTrack/actions/workflows/ci.yml/badge.svg)](https://github.com/mch050916/NutriTrack/actions/workflows/ci.yml)
[![Download APK](https://img.shields.io/github/v/release/mch050916/NutriTrack?label=download%20APK)](https://github.com/mch050916/NutriTrack/releases/latest)
![License: MIT](https://img.shields.io/badge/license-MIT-green)

An Android app that scores how healthy a person's diet is and coaches them to improve it. Patients log in with an ID from their clinician, fill in a short eating-habits questionnaire, and see their HEIFA food-quality score broken down by food group. A coach screen looks up fruit nutrition and gives AI-generated tips, and a clinician dashboard compares averages across patients.

Started as a Monash University FIT2081 project, then refactored and redesigned (see [What changed and why](#what-changed-and-why)).

**Try it:** download the APK from [Releases](https://github.com/mch050916/NutriTrack/releases/latest), install it on an Android 8.0+ phone, and log in with ID `1` and password `secret1`.

<p align="center"><img src="docs/demo.gif" width="280" alt="Logging in, then moving through Home, Insights, NutriCoach and Settings"></p>

<p>
  <img src="docs/screenshots/home.png" width="200" alt="Home screen with the food quality score ring">
  <img src="docs/screenshots/insights.png" width="200" alt="Insights screen with a score bar per food group">
  <img src="docs/screenshots/coach.png" width="200" alt="NutriCoach screen with a fruit lookup">
  <img src="docs/screenshots/questionnaire.png" width="200" alt="Questionnaire with food chips and persona cards">
</p>

Dark theme:

<p>
  <img src="docs/screenshots/dark-home.png" width="200" alt="Home screen in dark theme">
  <img src="docs/screenshots/dark-insights.png" width="200" alt="Insights screen in dark theme">
  <img src="docs/screenshots/dark-nutricoach.png" width="200" alt="NutriCoach screen in dark theme">
</p>

## Features

- **Account claiming and login.** Patients are pre-loaded from a CSV. On a first visit a patient confirms their phone number and sets a password, which is stored as a salted PBKDF2 hash.
- **Questionnaire.** Covers the foods you eat, an eating persona, and meal and sleep times. Answers are saved per patient in Room.
- **Food quality score.** Shows the total HEIFA score out of 100, plus a breakdown across 12 food groups, and can be shared.
- **NutriCoach.** Looks up fruit nutrition through the [Fruityvice API](https://www.fruityvice.com/) and gives short tips from Gemini. Past tips are saved.
- **Clinician dashboard.** Shows the average score by sex and asks Gemini for patterns in the data. Only sex and scores are sent to Gemini, never names or phone numbers.
- Light and dark themes, plus clear error messages when the network or API key is missing.

## Architecture

The app uses MVVM with a single Activity and Jetpack Compose.

```mermaid
flowchart LR
  subgraph UI["UI (Jetpack Compose)"]
    NAV[NavGraph<br/>single Activity] --> SCR[Screens]
    SCR <--> VM[ViewModels<br/>StateFlow]
  end
  subgraph Data
    AR[AccountRepository]
    CR[CoachRepository]
    DAO[Room DAOs]
  end
  VM --> AR & CR & DAO
  AR --> DAO
  AR --> PREF[(SharedPreferences<br/>session)]
  CR --> DAO
  DAO --> DB[(Room / SQLite)]
  CSV[patients.csv] -. first run seed .-> DB
  CR --> FV[Fruityvice API<br/>Retrofit]
  CR --> GEM[Gemini API]
  APP[AppContainer<br/>manual DI] -. provides .-> AR & CR & DAO
```

```
app/src/main/java/com/chesterman/nutritrack/
├── NutriTrackApp.kt        Application + AppContainer (manual DI, seeds the DB on first run)
├── MainActivity.kt         the only Activity
├── data/
│   ├── Entities.kt         Room entities (Patient, Questionnaire, CoachTip) and the HeifaCategory enum
│   ├── Database.kt         Room database and DAOs (Flow-based)
│   ├── PatientCsv.kt       CSV → Patient, columns matched by header name and sex
│   ├── Passwords.kt        PBKDF2 hashing
│   ├── AccountRepository   login, account claiming, session
│   └── CoachRepository     Fruityvice (Retrofit) and Gemini
└── ui/
    ├── NavGraph.kt         Navigation Compose routes and the shared bottom bar
    ├── Components.kt       shared composables (score bar and ring, cards, dropdown…)
    ├── theme/
    └── auth/ home/ insights/ questionnaire/ coach/ settings/ clinician/
                            one file per feature: screen + its ViewModel
```

- Each ViewModel exposes `StateFlow`, and each screen collects it with `collectAsStateWithLifecycle`.
- ViewModels get their dependencies from `AppContainer` through the `appViewModel { }` helper, so the app needs no DI framework and no factory classes.
- `HeifaCategory` defines each food group in one place: its CSV columns, its maximum score, and its display label.

## Building

Requirements: Android Studio (or JDK 17+ and the Android SDK) and a device or emulator running Android 8.0 (API 26) or later.

```bash
./gradlew assembleDebug        # build
./gradlew testDebugUnitTest    # 16 JVM tests: CSV parsing, hashing, Room DAOs, accounts, login UI (Robolectric)
```

The AI features need a Gemini API key, which you can get from [Google AI Studio](https://aistudio.google.com/apikey). Add it to `local.properties`, which git ignores:

```properties
GENAI_API_KEY=your-key-here
```

Without a key the app still builds and runs. The AI buttons then show a message asking for one.

## Demo accounts

A fresh install creates two accounts that have the questionnaire done, so logging in goes straight to the main app:

| ID | Password | Name | Shows |
|----|----------|------|-------|
| `1` | `secret1` | Alex | Low score (43.8), fruit 0/10, so NutriCoach suggests eating more fruit |
| `2` | `secret2` | Sam | Higher score (47.3), fruit 7.5/10 |

To try each feature:

1. **Claim an account (first visit):** on the login screen tap *First visit? Claim your account*. Use any other ID with its phone number from `app/src/main/assets/patients.csv`, for example ID `4` with phone `61436567330`.
2. **Questionnaire:** a newly claimed account lands here. Logged-in users can reopen it with the pencil on Home or *Edit my questionnaire* in Settings.
3. **Home and Insights:** the total score, and the breakdown across 12 food groups. *Share* sends your score to another app.
4. **NutriCoach:** search a fruit (for example `banana`) for its nutrition facts. *New tip* needs a Gemini API key (see above).
5. **Clinician dashboard:** go to Settings, then *Clinician dashboard*, and enter the key `dollar-entry-apples`. It shows the average score by sex, and *Find patterns* (needs the API key) asks Gemini for patterns.

The clinician key is a demo value checked on the device, not real access control. The demo passwords are public, so don't reuse them anywhere.

## What changed and why

The original uni version worked, but had problems that would matter in a real app. The rebuild fixed them:

| Before | After | Why |
|---|---|---|
| Passwords stored in plain text | Salted PBKDF2 hashes, compared in constant time | A leaked database shouldn't leak passwords |
| CSV read by column position; grains, protein and dairy came from the wrong columns, and sex was ignored | Columns matched by header name and sex, with a test that every patient's food-group scores add up to their total | Scores shown to patients were wrong |
| 10 Activities passing data around | One Activity with Navigation Compose and a shared bottom bar | Simpler state handling and back navigation |
| Logic spread across screens and helper singletons | MVVM: repositories, ViewModels exposing `StateFlow`, manual DI through `AppContainer` | Each layer can be read and tested on its own |
| API key in source code | Key read from git-ignored `local.properties`; the app runs without one | Secrets stay out of git |
| Minimum Android 15 (API 35) | Android 8.0 (API 26) | Runs on almost every phone in use |
| kapt, no real tests, no CI | KSP, 16 JVM tests, GitHub Actions on every push | Faster builds and changes that can be checked |
| ~3,700 lines of Kotlin | ~1,800 lines, plus tests | Less code to maintain |

Then an accessibility pass made screen-reader labels, large-font layouts and landscape mode work properly.

## Tech

Kotlin · Jetpack Compose · Material 3 · Navigation Compose · Room (KSP) · Coroutines and Flow · Retrofit and Gson · Google Generative AI SDK · JUnit and Robolectric · GitHub Actions
