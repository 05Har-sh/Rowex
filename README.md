# Rowex

**Local-first strength and cardio workout tracker for Android.**
Log sets with live persistence, manage rest timers from the notification shade, build custom exercises, and review training history without creating an account or requiring an internet connection.

> **Project status:** Pre-release (`versionName = "1.0.0"`, `versionCode = 1`). Not yet published on Google Play or GitHub Releases.
> **License:** Proprietary / All Rights Reserved. See [License and Credits](#license-and-credits).

---

## Table of Contents

- [Product Overview](#product-overview)
- [Product Preview](#product-preview)
- [Features](#features)
  - [Implemented and Working](#implemented-and-working)
  - [Partially Implemented or Known Limitations](#partially-implemented-or-known-limitations)
  - [Planned / Not Implemented](#planned--not-implemented)
- [Technology Stack](#technology-stack)
- [Architecture and Engineering Decisions](#architecture-and-engineering-decisions)
- [Database Design](#database-design)
- [Getting Started](#getting-started)
- [Project Structure](#project-structure)
- [Development Guide](#development-guide)
- [Privacy and Data Handling](#privacy-and-data-handling)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [Download and Installation](#download-and-installation)
- [License and Credits](#license-and-credits)
- [Project Status and Contact](#project-status-and-contact)

---

## Product Overview

**Problem:** Many mobile workout trackers require accounts, subscriptions, or cloud sync before a user can log a single set, or hide timers and plate math behind multiple screens during a gym session.

**What Rowex does:** Rowex is a native Android application built with Kotlin and Jetpack Compose that keeps all workout logs, routines, custom exercises, body weight entries, and preferences on the device using Room and Preferences DataStore. It declares no `INTERNET` permission.

**What distinguishes Rowex from a bare-bones notepad or basic logger:**

- **Structured, type-aware logging:** Twelve `TrackingType` modes cover barbell/machine lifting, per-side dumbbells, bodyweight, assisted bodyweight, timed holds, weighted distance, and six cardio modalities.
- **Live session persistence:** Set values are written to Room on input change, and an active workout stays recoverable via a floating mini-bar and a foreground notification.
- **In-session utilities:** Integrated rest timer with `-15s` / `+15s` / `Skip` notification actions, stopwatch, countdown timer, barbell plate calculator, drag-and-drop exercise reordering, and automatic empty-set validation on finish.
- **Seeded exercise library + custom builder:** 92 bundled exercises with muscle/equipment filtering, form cues, alternatives, favorites, and a multi-section custom exercise builder.
- **Progress tracking:** Daily activity uses real workout dates, and shared volume/1RM calculations respect warm-up set types, exercise support, and the user's weight units.

**Target audience:** Lifters and gym-goers on Android (API 24+) who want fast, distraction-free workout logging with local data storage and no account onboarding.

---

## Product Preview

> **Screenshots not yet committed.** The previous `README.md` referenced `app/screenshots/*.jpeg`, which do not exist in the repository. No images are fabricated here.

| Screen | Status | Preview |
|---|---|---|
| Home Dashboard (Calendar & Weekly Goal) | Missing | `<!-- Add app/screenshots/home.png -->` |
| Workouts & Starter Templates | Missing | `<!-- Add app/screenshots/workouts.png -->` |
| Active Workout Session (Sets, Drag Reorder & Timers) | Missing | `<!-- Add app/screenshots/active-workout.png -->` |
| Unfinished Sets Confirmation Sheet | Missing | `<!-- Add app/screenshots/unfinished-sets-sheet.png -->` |
| Plate Calculator Sheet | Missing | `<!-- Add app/screenshots/plate-calculator.png -->` |
| Exercise Library & Filters | Missing | `<!-- Add app/screenshots/exercise-library.png -->` |
| Custom Exercise Builder | Missing | `<!-- Add app/screenshots/custom-exercise-builder.png -->` |
| Workout History & Session Drill-Down | Missing | `<!-- Add app/screenshots/history.png -->` |
| Progress & Estimated 1RM | Missing | `<!-- Add app/screenshots/progress.png -->` |
| Profile & Settings | Missing | `<!-- Add app/screenshots/profile.png -->` |

### Screenshots to Capture

When preparing the repository for public release, capture light-glare-free emulator or device screenshots (recommended 1080×2400 or consistent aspect ratio) under `app/screenshots/` for the 10 screens listed above. Avoid capturing personal data (real name, body weight, or private notes).

---

## Features

All capabilities below were verified directly against the current Kotlin source code.

### Implemented and Working

**Onboarding & Profile**
- Multi-step onboarding flow (`OnboardingScreen`) capturing name, unit system (metric/imperial), age, optional sex, height, weight, top goal, experience/schedule preferences, default rest timer, and notification toggles.
- Option during onboarding to import an existing JSON or Hevy CSV file (see caveat under [Partially Implemented or Known Limitations](#partially-implemented-or-known-limitations)).
- Body weight logging (`BodyMetricEntity`) with trend chart and deletion on the Profile screen.

**Active Workout Logging**
- Start an empty workout or launch from a saved routine or one of four built-in starter templates (`Push Day`, `Pull Day`, `Legs & Core`, `Upper Body`).
- Supports `SetType` cycling (`WORKING`, `WARMUP`, `DROP`, `FAILURE`), optional RPE column, exercise notes, and tap-to-autofill from previous completed session values.
- Immediate persistence of set edits and completion toggles to Room (`WorkoutSessionRepositoryImpl`).
- Drag-and-drop exercise reordering using measured `LazyColumn` item heights and smooth spring settle compensation without card jump/repel artifacts.
- Automatic empty-entry handling: clicking **Finish** detects empty sets or exercises (accounting for running cardio timers) and opens a non-blocking **Unfinished sets** confirmation bottom sheet (`UnfinishedSetsBottomSheet`). Workouts with no empty entries skip the prompt. Saving/finishing strips empty sets and empty exercises from the database and renumbers remaining sets and exercise `orderIndex` values.
- Screen keep-awake support (`view.keepScreenOn = profile.keepScreenAwake`) while on `ActiveWorkoutScreen`.
- Smart workout name generation on the Save screen (`generateSmartWorkoutName`) and a completion celebration screen with confetti animation.
- Minimizable active workout: a floating bar (`FloatingActiveWorkoutBar`) lets users switch tabs and return to their in-progress session.

**Timers & Utilities**
- `WorkoutTimerManager` singleton managing rest timer, stopwatch, countdown timer, and per-exercise cardio timers via `StateFlow`.
- Foreground service (`ActiveWorkoutService`) displaying an ongoing workout notification with active exercise/set details and `-15s`, `+15s`, and `Skip` rest actions handled by `WorkoutNotificationReceiver`.
- Completion alert sound/vibration (respects `soundAndHapticsEnabled`) and notification (respects `POST_NOTIFICATIONS` and user notification toggles).
- Barbell plate calculator (`PlateCalculatorSheet`) supporting `kg` (20/15/10 kg bars; 25–1.25 kg plates) and `lbs` (45/35/25 lb bars; 45–2.5 lb plates).

**Exercise Library & Custom Builder**
- 92 pre-seeded exercises loaded from `app/src/main/assets/exercises_seed.json` into Room (`AppDatabase`).
- Search by name or muscle group, favorites filter, muscle category filter, and equipment filter with live cross-filtered counts.
- Exercise detail sheet showing instructions (`howTo`), common mistakes, breathing cue, muscles, equipment, and alternatives.
- Full-screen `CustomExerciseBuilderScreen` modal dialog supporting weighted, bodyweight (pure / added / assisted), timed, distance, assisted, and other exercise types, custom metric tags, primary/secondary muscle groups, equipment selection, and unilateral flag.
- Custom exercises can be edited and deleted; historical workouts retain their exercise-name snapshots.
- Multi-select mode when adding exercises to an active workout.

**Workouts, History & Home**
- Monthly workout calendar with per-day badges, configurable weekly-goal progress ring, and consecutive-week streak counter.
- Create, edit, duplicate, and delete saved routines.
- Workout history with search, date filtering, completed-session details, and deletion.
- JSON backup export/import and Hevy CSV import via Android Storage Access Framework.
- Settings for units, Dark/Light/System theme, workout defaults, keep-awake, sound/haptics, data reset, support, and privacy information.

### Partially Implemented or Known Limitations

- **Backup restore atomicity and conflicts:** JSON restore preserves session IDs, timestamps, status, notes, plans, body metrics, custom exercises, profile settings, and extended set fields. Restore is not a single all-or-nothing transaction; importing data with conflicting IDs may overwrite existing records or leave a partial restore if an error occurs.
- **Hevy CSV scope:** Import validates workout timestamps and maps known exercises using catalog names/aliases, with inferred metadata for unknown exercises. CSV files do not contain Rowex-only profile, plan, and body-metric data.
- **Localization:** Localization has begun, including settings, backup, onboarding, and selected workout copy; some screens still contain hardcoded English.
- **Notification refresh:** The foreground service observes only the active session and refreshes timer display at second-level changes rather than loading all workout history every 250 ms. Special-use foreground-service Play Console review is still required.
- **Release signing:** Release builds are minified and can be signed using local credentials, but remain unsigned until the maintainer configures a keystore.

### Planned / Not Implemented

- Atomic backup restore with an explicit merge/replace policy for ID conflicts.
- Broader localization and Compose UI test coverage.
- Signed release build and GitHub Releases distribution (requires maintainer signing credentials).
- Publicly hosted privacy policy and Play Console special-use foreground-service declaration.
- Manual accessibility, form-factor, and release-device verification.

---

## Technology Stack

Versions are sourced directly from `gradle/libs.versions.toml` and `app/build.gradle.kts`.

| Category | Technology | Version | Why It Was Chosen |
|---|---|---|---|
| Language | Kotlin | `2.1.10` | Null safety, coroutines, expressive data modeling, and first-party Jetpack Compose support. |
| Platform | Android SDK | min `24` (Android 7.0), compile/target `37` | Broad device compatibility while compiling against the latest Android APIs. |
| UI | Jetpack Compose + Material 3 | BOM `2026.02.01` | Declarative UI with reactive state binding for live workout inputs, drag animations, and custom charts. |
| Typography | Space Grotesk & Manrope | Bundled TTF (`res/font/`) | Distinct geometric display font paired with a readable sans-serif body font (`tnum` tabular numerals for weights/timers). |
| Liquid Glass UI | `io.github.kyant0:backdrop` | `2.0.0` | Blur/lens backdrop effects for `FloatingLiquidNavigationBar` and `FloatingActiveWorkoutBar`. |
| Architecture | MVVM + Repository pattern | — | Separates Compose screens from Room/DataStore access and centralizes state in Hilt-injected `ViewModel`s. |
| Local Database | Room (SQLite) | `2.8.5` | Compile-time verified SQL queries, relational foreign-key cascades, Flow observability, and explicit migrations. |
| Preferences | DataStore Preferences | `1.3.0` | Asynchronous, coroutine-friendly key-value storage replacing `SharedPreferences`. |
| Dependency Injection | Hilt + KSP | Hilt `2.61`, KSP `2.1.10-1.0.31` | Lifecycle-scoped ViewModel injection and singletons for database, repositories, and `WorkoutTimerManager`. |
| Navigation | Navigation Compose | `2.10.2` | Single-activity Compose navigation with typed route arguments and `SavedStateHandle` result passing. |
| Async & State | Kotlin Coroutines & Flow / `StateFlow` | Bundled with Kotlin/Lifecycle | Structured concurrency for DB queries, timer ticks, and unidirectional UI state streams. |
| Background Work | Foreground Service + `BroadcastReceiver` | Android Framework | Keeps active workout progress and rest-timer controls accessible when the app is backgrounded. |
| Build System | Gradle + AGP | AGP `9.5.3`, Gradle `9.6.0` | Kotlin DSL (`build.gradle.kts`) with version catalog (`libs.versions.toml`). |
| Testing | JUnit 4, Room Testing | JUnit `4.13.2` | Focused JVM unit tests and a Room migration instrumentation test are present; Compose UI tests and broader device coverage remain future work. |

*Not used in this repository:* Retrofit/OkHttp, Firebase, Crashlytics, Play Services, Compose Multiplatform, WorkManager, Coil/Glide, or Google Play Billing.

---

## Architecture and Engineering Decisions

Rowex is a **single-module (`:app`), single-activity (`MainActivity`) Android application** following MVVM with a repository layer and unidirectional data flow (UDF).


### Key Trade-offs

- **Local-first simplicity over sync complexity:** Avoiding a backend eliminates authentication, server costs, and sync conflicts, but prevents cross-device sync or cloud recovery beyond Android Auto Backup and manual JSON export.
- **Immediate DB writes on edit:** Typing weight or reps persists immediately to Room, protecting active sessions from process death at the cost of frequent small SQLite writes.
- **Single `:app` module:** Keeps build configuration simple for a solo developer; modularization would only pay off if build times or team size grow.
- **Denormalized name/type snapshots on `workout_exercises` and `template_exercises`:** Preserves historical workout labels even if catalog metadata changes later; repository reads use batched DAO queries to avoid per-session/per-exercise lookup loops.

---

## Database Design

Rowex uses **Room (`AppDatabase`, schema version 3)** stored locally as `rowex_database`. Exported JSON schemas for versions `1`, `2`, and `3` are in `app/schemas/com.example.rowex.data.local.AppDatabase/`.


### Representation Notes

- **Sessions, exercises, and sets:** A `workout_sessions` row has one-to-many `workout_exercises` ordered by `orderIndex`, and each `workout_exercises` row has one-to-many `workout_sets` ordered by `setNumber`. Foreign keys use `ON DELETE CASCADE` so deleting a session or exercise automatically removes child rows.
- **Cardio and extended fields:** `workout_sets` stores nullable columns for `elevationMeters`, `inclinePct`, `resistanceLevel`, `avgHr`, `cadence`, `avgWatts`, `poolLengthMeters`, `laps`, `strokeType`, `damper`, `floors`, `jumps`, `rounds`, `restSec`, and `cardioMode` in the same table rather than separate subtype tables.
- **History and previous-set retrieval:** `WorkoutSessionDao.getAllSessions()` returns sessions sorted newest-first (`ORDER BY startTimeEpochMs DESC`). Previous completed sets for auto-fill are queried using a correlated SQL subquery (`getLastCompletedSetsForExercise`) targeting the most recent `COMPLETED` session containing that `exerciseId`.
- **No foreign key from `workout_exercises.exerciseId` to `exercises.id`:** Intentionally avoids cascading deletes of historical workouts if an exercise ID changes or is removed (e.g., imported Hevy CSV exercises).
- **Preferences:** User profile fields, units, notification toggles, and workout defaults live in Preferences DataStore (`user_preferences`), not in Room.

### Migrations and Schema Evolution

- **`MIGRATION_1_2`:** Added metadata/guide columns to `exercises` (`aliases`, `primaryMuscles`, `mechanics`, `difficulty`, `isUnilateral`, `volumeMultiplier`, `supports1RM`, `defaultRestSec`, `howTo`, `commonMistakes`, `breathingCue`, `alternativeIds`, `isCustom`) and RPE/cardio metric columns to `workout_sets`.
- **`MIGRATION_2_3`:** Added `primaryMuscleGroup` and `trackingType` columns to `template_exercises`.
- **Migration coverage:** An instrumented `MigrationTestHelper` test migrates a populated v1 database to v3 and verifies records, timestamps, status, and migration defaults are preserved.

---

## Getting Started

### Prerequisites

- **Android Studio** supporting AGP `9.5.3` and Gradle `9.6.0` (e.g., Android Studio Canary/latest stable matching AGP 9.x).
- **Java / JDK:** Bytecode target is **Java 17** (`compileOptions` in `app/build.gradle.kts`). The Gradle daemon JVM toolchain is configured for **JDK 25** (`gradle/gradle-daemon-jvm.properties`).
- **Android SDK:** Compile/Target SDK `37`, Min SDK `24`.
- **Device or Emulator:** Android 7.0 (API 24) or higher.

### Important Setup Note (`gradle-wrapper.properties`)

The Gradle wrapper uses the official HTTPS distribution URL and a pinned SHA-256 checksum:

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-9.6.0-bin.zip
```

No machine-specific wrapper edits are required.

### Setup & Build Steps

1. Clone the repository:
   ```bash
   git clone https://github.com/05Har-sh/Rowex.git
   cd Rowex
   ```
2. Open the project in Android Studio and let Gradle sync (it will download SDK dependencies and run KSP for Room and Hilt).
3. Build a debug APK from the command line:
   ```bash
   ./gradlew :app:assembleDebug
   ```
   On Windows PowerShell:
   ```powershell
   .\gradlew.bat :app:assembleDebug
   ```
4. Install and run via Android Studio's **Run (`app`)** button, or via Gradle with a connected device/emulator:
   ```bash
   ./gradlew :app:installDebug
   ```

[//]: # (### Release Signing)

[//]: # ()
[//]: # (Release builds are minified. To produce a signed release, provide the absolute)

[//]: # (keystore path and credentials through environment variables or your user-level)

[//]: # (`$HOME/.gradle/gradle.properties` &#40;not the repository's `gradle.properties`&#41; named)

[//]: # (`ROWEX_RELEASE_STORE_FILE`, `ROWEX_RELEASE_STORE_PASSWORD`,)

[//]: # (`ROWEX_RELEASE_KEY_ALIAS`, and `ROWEX_RELEASE_KEY_PASSWORD`. The build remains)

[//]: # (unsigned when these values are absent; do not commit keystores or credentials.)

---

## Project Structure

```text
Rowex/
├── app/
│   ├── build.gradle.kts              # Android module config, SDKs, Compose/Room/Hilt deps
│   ├── schemas/                      # Exported Room schemas (v1.json, v2.json, v3.json)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml   # Permissions, MainActivity, FGS & BroadcastReceiver
│       │   ├── assets/
│       │   │   └── exercises_seed.json  # 92 built-in exercises seeded into Room
│       │   ├── keepRules/rules.keep  # Placeholder R8 keep rules
│       │   ├── res/                  # Fonts, icons, localized strings, backup XML, themes
│       │   └── java/com/example/rowex/
│       │       ├── MainActivity.kt          # Single Activity, edge-to-edge, notif permission
│       │       ├── RowexApplication.kt      # @HiltAndroidApp entry point
│       │       ├── data/
│       │       │   ├── local/               # AppDatabase, DAOs, entities, converters
│       │       │   ├── repository/          # Room & DataStore repository implementations
│       │       │   └── timer/               # WorkoutTimerManager singleton
│       │       ├── di/                      # Hilt DatabaseModule & RepositoryModule
│       │       ├── domain/
│       │       │   ├── model/               # Core domain data classes & enums
│       │       │   └── repository/          # Repository interfaces
│       │       ├── service/                 # ActiveWorkoutService & notification receiver
│       │       └── ui/
│       │           ├── active/              # ActiveWorkoutScreen/VM, PlateCalculatorSheet
│       │           ├── components/          # Shared cards, dialogs, charts, loading states
│       │           ├── exercises/           # Library, detail sheet & custom builder/
│       │           ├── history/             # Completed workouts list & detail sheet
│       │           ├── home/                # Calendar, weekly goal ring, streak card
│       │           ├── navigation/          # NavRoutes, RowexNavHost, floating nav bar
│       │           ├── onboarding/          # 8-step onboarding & backup restore UI
│       │           ├── plans/               # Saved routines & starter templates
│       │           ├── profile/             # Profile, settings, theme, backup/import
│       │           ├── progress/            # Volume summary, chart & Epley 1RM list
│       │           ├── theme/               # Colors, Space Grotesk/Manrope Type, Shapes, Glass
│       │           └── utils/               # Unit conversion, date/timer formatting
│       ├── test/                     # Focused JVM unit tests
│       └── androidTest/              # Room migration test
├── gradle/
│   ├── libs.versions.toml            # Centralized dependency version catalog
│   ├── gradle-daemon-jvm.properties  # Daemon JDK toolchain (version 25)
│   └── wrapper/                      # Gradle wrapper jar & properties
├── build.gradle.kts                  # Root plugin declarations
└── settings.gradle.kts               # Repository & module configuration
```

---

## Development Guide

### Common Commands

| Task | Command (macOS/Linux) | Command (Windows PowerShell) |
|---|---|---|
| Compile Kotlin (debug) | `./gradlew :app:compileDebugKotlin` | `.\gradlew.bat :app:compileDebugKotlin` |
| Build debug APK | `./gradlew :app:assembleDebug` | `.\gradlew.bat :app:assembleDebug` |
| Run unit tests | `./gradlew :app:testDebugUnitTest` | `.\gradlew.bat :app:testDebugUnitTest` |
| Run instrumented tests | `./gradlew :app:connectedDebugAndroidTest` | `.\gradlew.bat :app:connectedDebugAndroidTest` |
| Run debug lint | `./gradlew :app:lintDebug` | `.\gradlew.bat :app:lintDebug` |
| Build release APK | `./gradlew :app:assembleRelease` | `.\gradlew.bat :app:assembleRelease` |

> **Release build note:** R8 minification uses `app/src/main/keepRules/rules.keep`. Release signing accepts environment variables or user-level Gradle properties; without those private credentials, the APK is unsigned and must not be distributed.

The migration test requires a connected Android device or emulator. The current suite includes focused unit and migration coverage; broader UI and device compatibility tests are still needed.

### Inspecting Logs

```bash
adb logcat --pid=$(adb shell pidof -s com.example.rowex)
```

On Windows PowerShell:

```powershell
$pid_ = adb shell pidof -s com.example.rowex
adb logcat --pid=$pid_
```

### Adding a New Exercise Tracking Type

1. Add the enum value to `domain/model/TrackingType.kt`.
2. Update `RoomTypeConverters.kt` only if special serialization is required (currently uses `Enum.name`).
3. If the new type needs new set fields, add nullable columns to `WorkoutSetEntity`, `WorkoutSet`, `WorkoutSessionRepositoryImpl` mappers, and create an explicit Room `Migration` in `AppDatabase.kt` (incrementing `version`).
4. Update `WorkoutSet.hasEntryData(trackingType)` in `ActiveWorkoutViewModel.kt` so empty-set detection and save cleanup handle the new fields.
5. Add the rendering branch in `ActiveExerciseCard` (`ActiveWorkoutScreen.kt`) and update `SaveWorkoutScreen` summary formatting.
6. Update `ExerciseLibraryViewModel.createCustomExercise(...)` if custom exercises should map to the new type.

---

## Privacy and Data Handling

### Verified Against Code

- **Permissions (`AndroidManifest.xml`):**
  - `POST_NOTIFICATIONS` (runtime permission on Android 13+)
  - `FOREGROUND_SERVICE`
  - `FOREGROUND_SERVICE_SPECIAL_USE` (user-started workout timer; Play Console justification/review still required)
  - `VIBRATE`
  - **No `INTERNET` permission** is declared.
- **What is stored:** User profile info (name, age, gender, birthday, height, body weight, bio, link, goal), workout plans, completed and in-progress workout sessions/exercises/sets, custom exercises, and body metric logs.
- **Where it is stored:** Locally on the device in Room SQLite (`rowex_database`) and Preferences DataStore (`user_preferences`).
- **Does data leave the device?** The app has no `INTERNET` permission, account service, analytics, advertising, or crash-reporting SDK. Automatic Android cloud backup and device transfer are disabled. Users can explicitly export unencrypted JSON backups to a location selected through Android's document picker; that provider may sync the file.
- **Encryption:** Neither the Room database nor DataStore nor exported JSON files are encrypted at the application layer; data relies on Android's OS-level file-based encryption.
- **Privacy Policy:** A draft is available in `PRIVACY_POLICY.md` and Settings. It still needs a stable hosted URL and a private contact before app-store publication.

---

## Contributing

Rowex is proprietary software under the repository's All Rights Reserved license. Contact the maintainer before proposing or submitting code changes.

- **Bug reports:** Open a GitHub issue with device model, Android version, app version/commit hash, reproduction steps, and relevant `logcat` output.

---

## Download and Installation

Rowex is **not currently published on Google Play** and **no official release APK exists yet**.

- Official GitHub Releases link: `[NEEDS CONFIRMATION — https://github.com/05Har-sh/Rowex/releases]`

Once signed APKs are published under GitHub Releases:
1. Download the latest `rowex-*.apk` from the Releases page on your Android device (Android 7.0+).
2. Open the APK and allow "Install unknown apps" for your browser/file manager if prompted.
3. Verify the release SHA-256 checksum listed in the release notes before installing.


---

## License and Credits

- **License:** Proprietary / All Rights Reserved. See [`LICENSE`](LICENSE). This repository is not offered under an open-source license.
- **Third-party libraries and assets:**
  - AndroidX Jetpack libraries (Compose, Material 3, Room, DataStore, Navigation, Lifecycle) — Apache 2.0.
  - Dagger Hilt — Apache 2.0.
  - `io.github.kyant0:backdrop` — `[NEEDS CONFIRMATION — verify upstream license before public release]`.
  - Space Grotesk and Manrope typefaces (bundled in `app/src/main/res/font/`) — SIL Open Font License 1.1 (`[NEEDS CONFIRMATION — add license text in repo/app notices]`).

---

## Project Status and Contact

- **Status:** Active early development (pre-release)
- **Version:** `versionName = "1.0.0"` (`versionCode = 1`) in `app/build.gradle.kts`; Settings displays the generated `BuildConfig.VERSION_NAME`.
- **Repository:** https://github.com/05Har-sh/Rowex
- **Issue Tracker:** https://github.com/05Har-sh/Rowex/issues
- **Maintainer:** Harsh Pardeshi ([@05Har-sh](https://github.com/05Har-sh))
- **Privacy Policy:** A draft is available in [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md) and Settings. Host it at a stable public URL and add a private contact before app-store publication.
