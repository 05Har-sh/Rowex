# Rowex

**An offline-first workout tracker for Android.** Log sets as you lift, rest on time and watch your strength climb. No account and no internet connection needed.

![Platform](https://img.shields.io/badge/platform-Android%207.0%2B-3DDC84)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1.10-7F52FF)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4)

| Home | Workouts | Live logging | Exercises | Plate calculator |
|:---:|:---:|:---:|:---:|:---:|
| <img src="app/screenshots/home.jpeg" width="160" alt="Home dashboard"> | <img src="app/screenshots/workouts.jpeg" width="160" alt="Workouts screen"> | <img src="app/screenshots/log-workout.jpeg" width="160" alt="Logging a workout"> | <img src="app/screenshots/exercises.jpeg" width="160" alt="Exercise library"> | <img src="app/screenshots/plate-calculator.jpeg" width="160" alt="Plate calculator"> |

## Features

**Training**
- Live logging with working, warm-up, drop and failure sets
- Weight and reps saved as you type (with immediate database persistence)
- Long-press and drag to reorder exercises
- Rest timer with -15s, +15s and skip, also available from the ongoing notification
- Stopwatch, countdown timer and cardio tracking
- Plate calculator for barbell loading
- Exercise notes, smart workout names and a celebratory confetti finish screen

**Exercises and routines**
- 92 built-in exercises, searchable and filterable by muscle and equipment
- Custom exercises with their own tracking type
- Routines you can create, edit and duplicate
- Starter templates: Push, Pull, Legs & Core, Upper Body

**Progress & History**
- Home calendar and weekly goal streaks
- Searchable workout history with detailed session drill-downs
- Estimated 1RM (Epley formula) and volume progress charts
- Body weight logging, in kg or lbs

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Database | Room |
| Preferences | DataStore |
| Dependency injection | Hilt |
| Navigation | Navigation Compose |
| Background work | Foreground service and notifications |
| SDK | min 24, target 37 |

## Project structure

```
app/src/main/java/com/example/rowex/
├── data/       # Room database, DAOs, repositories, timers
├── di/         # Hilt modules
├── domain/     # Models and repository interfaces
├── service/    # Ongoing workout notification
└── ui/         # Compose screens, components, theme
```

## Getting started

1. Clone the repository:
   ```bash
   git clone https://github.com/05Har-sh/Rowex.git
   ```
2. In `gradle/wrapper/gradle-wrapper.properties`, set:
   ```properties
   distributionUrl=https\://services.gradle.org/distributions/gradle-9.6.0-bin.zIndex
   ```
3. Open the project in a recent version of Android Studio and let Gradle sync.
4. Run the `app` configuration on a device or emulator with Android 7.0 or later.

## Roadmap
- [ ] Signed APK under GitHub Releases

## Author

**Harsh Pardeshi** · [GitHub](https://github.com/05Har-sh)
