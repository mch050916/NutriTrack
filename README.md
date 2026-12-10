# NutriTrack

An Android app that scores how healthy a person's diet is and coaches them to improve it. Patients log in with an ID from their clinician, fill in a short eating-habits questionnaire, and see their HEIFA food-quality score broken down by food group. A coach screen looks up fruit nutrition and gives AI-generated tips, and a clinician dashboard compares averages across patients.

Started as a Monash University FIT2081 project, then refactored and redesigned.

<p>
  <img src="docs/screenshots/home.png" width="200" alt="Home screen with the food quality score ring">
  <img src="docs/screenshots/insights.png" width="200" alt="Insights screen with a score bar per food group">
  <img src="docs/screenshots/coach.png" width="200" alt="NutriCoach screen with a fruit lookup">
  <img src="docs/screenshots/questionnaire.png" width="200" alt="Questionnaire with food chips and persona cards">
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
./gradlew testDebugUnitTest    # unit tests (CSV parsing, password hashing)
```

The AI features need a Gemini API key, which you can get from [Google AI Studio](https://aistudio.google.com/apikey). Add it to `local.properties`, which git ignores:

```properties
GENAI_API_KEY=your-key-here
```

Without a key the app still builds and runs. The AI buttons then show a message asking for one.

**Demo data:** patient IDs and phone numbers are in `app/src/main/assets/patients.csv`. The clinician key is `dollar-entry-apples`. It's a demo value checked on the device, so treat it as a placeholder, not real access control.

## Tech

Kotlin · Jetpack Compose · Material 3 · Navigation Compose · Room (KSP) · Coroutines and Flow · Retrofit and Gson · Google Generative AI SDK
