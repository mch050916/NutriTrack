A mobile prototype for tracking daily nutrition and promoting healthier eating habits. Built with **Kotlin** and **MVVM architecture** to demonstrate clean, scalable Android development.

## Overview
NutriTrack helps users log meals, monitor nutritional intake (calories, macros), and track progress toward personal health goals. Developed as part of Monash University's IT curriculum to apply software engineering principles, user-centered design, and mobile app development skills.

Key goals:
- Provide an intuitive interface for food logging and visualization.
- Use MVVM for separation of concerns, testability, and maintainable code.
- Handle local data persistence for offline use.

## Key Features
- **Meal Logging** – Add foods/meals with calorie and nutrient estimates.
- **Daily Tracking** – View total calories consumed/burned, macronutrient breakdown (proteins, carbs, fats).
- **Progress Dashboard** – Simple visualizations (charts or summaries) of daily/weekly intake.
- **Goal Setting** – Set personal targets (e.g., daily calorie limit) and track adherence.
- **Offline Support** – Local storage for data persistence (using Room database).
- **User-Friendly UI** – Material Design components, responsive layouts.

## Technologies & Architecture
- **Language**: Kotlin 
- **Architecture**: MVVM (Model-View-ViewModel) with Jetpack components
- **Core Libraries**:
  1. Android Jetpack: ViewModel, LiveData/Flow, Room (local database), Navigation Component
  2. UI: Material Design 3, ConstraintLayout, RecyclerView
  3. Other: Coroutines for async operations, View Binding / Data Binding
    
- **Build Tools**: Gradle (Kotlin DSL)

## Learnings & Outcomes
- Mastered MVVM for clean separation of UI logic from data/business rules.
- Implemented Room database for persistent local storage of user meals and goals.
- Practiced Kotlin coroutines for smooth async data loading.
- Focused on user-centric design: intuitive navigation and feedback for better engagement.
- Tied to BIS skills: Translating user requirements (nutrition tracking needs) into technical mobile solutions.
