# Rowex — Product Launch Readiness Checklist

This audit evaluates Rowex (`com.example.rowex`, `versionName = "1.0"`, `versionCode = 1`) as a publicly distributable Android product. Every item is marked as either a **Codebase finding** (directly verified in source/config) or **Manual testing required** (needs device/emulator/runtime verification).

## Priority Legend

- **P0 (Blocker):** Must fix before any public release; causes broken core features, data loss, build failure, or distribution/legal risk.
- **P1 (High):** Should fix before public launch; materially degrades trust, correctness, usability, or compatibility.
- **P2 (Medium):** Important polish, performance, or maintainability improvement for v1.x.
- **P3 (Low):** Nice-to-have enhancement or post-launch backlog item.

---

## Summary Snapshot

| Priority | Count | Highest-Impact Themes |
|---|---|---|
| **P0** | 8 | Broken routine creation, broken JSON/CSV import, synthetic Progress chart, unpersisted/no-op Settings, unsigned/unminified release build, local-path Gradle wrapper, missing LICENSE/privacy policy, zero real tests |
| **P1** | 13 | Incomplete JSON export, incomplete `resetAllData`, volume/1RM math inconsistencies, FGS 250ms spam & unit bugs, `themes.xml` light flash, dead code, missing screenshots, unconfigured Auto Backup |
| **P2** | 9 | N+1 DB queries, wall-clock timer drift, `ToneGenerator` leak, missing v1 Room schema, hardcoded strings/colors, missing History search, missing custom exercise edit/delete, accessibility checks |
| **P3** | 4 | Light/System theme wiring, configurable weekly goal, scheduled reminders, R8 optimization |

---

## 1. Core Functionality

| Status | Item | Source | Priority | Why It Matters | Recommended Solution | How to Verify |
|---|---|---|---|---|---|---|
| `[ ]` | **Routine creation & editing is not wired (`Screen.CreateEditPlan` missing in `RowexNavHost.kt`)** | Codebase finding | **P0** | Users tapping **New Routine** on `WorkoutPlansScreen` are sent to `ExerciseLibraryScreen` instead of a routine builder; there is no way to create or edit a routine in-app. | Implement a `CreateEditPlanScreen` + ViewModel calling `WorkoutPlanRepository.saveWorkoutPlan(...)`, register `Screen.CreateEditPlan` in `RowexNavHost.kt`, and wire **New Routine** and an edit action on saved plans. | Tap **New Routine**, add exercises with target sets/reps, save, restart app, confirm routine persists and launches correctly. |
| `[ ]` | **Progress 7-bar activity chart uses synthetic data** | Codebase finding | **P0** | `ProgressScreen.kt` computes `chartValues` as fixed fractions (`0.12f`–`0.28f`) of total sets instead of actual workout dates. Showing fabricated trend data damages user trust. | Aggregate real completed sessions by date (e.g., last 7 days or selected window) in `ProgressViewModel` and render actual values (or zero bars when inactive). | Log workouts on specific days only; verify chart bars match exact day counts/volume. |
| `[ ]` | **Settings rows are no-ops or unpersisted (`ProfileScreen.kt`)** | Codebase finding | **P0** | `keepAwake` and `soundHaptics` toggles use local `remember` state and never write to DataStore. `Rest Timer Defaults`, `Barbell & Plate Defaults`, `Warm-up & Auto-fill`, `Reset All Data`, `Support & Feedback`, and `Privacy Policy` have empty `onClick = {}` lambdas. | Bind toggles directly to `userProfile` and persist via `ProfileViewModel.saveUserProfile(...)`. Implement dialogs/sub-screens for each remaining row and connect `resetAllData()` behind a confirmation dialog. | Toggle each setting, force-stop and relaunch app, confirm state persists and affects `ActiveWorkoutScreen` / `WorkoutTimerManager`. |
| `[ ]` | **Volume and Epley 1RM calculations are inconsistent** | Codebase finding | **P1** | `ActiveWorkoutScreen` excludes `WARMUP` sets and applies `volumeMultiplier`; `HomeViewModel` applies `volumeMultiplier` but includes `WARMUP`; `ProgressViewModel` omits `volumeMultiplier`, includes `WARMUP`, groups by `exerciseName`, and computes 1RM even when `supports1RM == false`. | Extract a shared domain calculator for session volume and 1RM estimation. Exclude `WARMUP`, multiply by `volumeMultiplier`, group by `exerciseId`, and honor `supports1RM`. | Create a unit test comparing dumbbell (`mult=2`), barbell, warm-up, and non-1RM isolation sets across Home, Active, History, and Progress. |
| `[ ]` | **Hardcoded `kg` units in Progress & notification** | Codebase finding | **P1** | `ProgressScreen` prints `"Est. 1RM X kg"` and `ActiveWorkoutService` formats weights as `kg` regardless of `UserProfile.weightUnit`. | Pass `weightUnit` into `ProgressScreen` (converting via `kgToDisplayWeight`) and observe `userPreferencesRepository.userProfile` in `ActiveWorkoutService`. | Switch units to `lbs`; verify Progress 1RM and ongoing workout notification show `lbs`. |
| `[ ]` | **Typo in Progress muscle category label (`"Back & Posterio"`)** | Codebase finding | **P1** | Visible spelling error in `ProgressScreen.kt` line 118. | Fix to `"Back & Posterior"` (and ideally derive category from `Exercise.primaryMuscleGroup` rather than substring matching `exerciseName`). | Open Progress screen with a deadlift/row logged and inspect the label. |
| `[ ]` | **Custom exercise editing and deletion not wired** | Codebase finding | **P2** | `strings.xml` and `CustomExerciseBuilderScreen` define edit/delete labels, but `ExerciseLibraryScreen` only supports creating custom exercises. Users cannot fix typos or remove unwanted custom items. | Add `updateCustomExercise` and `deleteCustomExercise` to `ExerciseRepository` / `ExerciseLibraryViewModel` and wire edit/delete actions in `ExerciseDetailSheet` when `exercise.isCustom`. | Create, edit, and delete a custom exercise; verify historical sessions keep snapshot names intact. |
| `[ ]` | **Workout History has no search or filter** | Codebase finding | **P2** | Listed in the old README, absent in `HistoryScreen.kt`. Power users with dozens of logs cannot easily find past workouts. | Add search query (matching session name/exercise names) and date/muscle filter chips in `HistoryScreen` + `HistoryViewModel`. | Log 10+ workouts and search by workout name and exercise name. |
| `[ ]` | **Weekly goal is hardcoded to `4` workouts/week** | Codebase finding | **P3** | `HomeScreen.kt` passes `targetGoal = 4` even though onboarding collects `daysPerWeek`. | Persist `daysPerWeek` in `UserProfile` / DataStore and allow changing it in Settings. | Select 3 days in onboarding; confirm Home ring displays `X/3`. |
| `[ ]` | **Light/System theme mode is unimplemented** | Codebase finding | **P3** | `UserProfile.themeMode` exists, and `Theme.kt` defines `LightColorScheme`, but `MainActivity` always renders `darkTheme = true` and `ThemeSelectionScreen` shows only Dark Obsidian. | Either wire `themeMode` in `MainActivity` and verify contrast on every screen in Light mode, or remove dead light-theme options until supported. | Switch theme mode and inspect all screens for unreadable text. |

---

## 2. UX and Accessibility

| Status | Item | Source | Priority | Why It Matters | Recommended Solution | How to Verify |
|---|---|---|---|---|---|---|
| `[ ]` | **Light-theme XML splash/window background flash** | Codebase finding | **P1** | `themes.xml` inherits `android:Theme.Material.Light.NoActionBar` while Compose renders dark `#111111`, causing a white flash on cold start. | Change parent to `android:Theme.Material.NoActionBar` and set `android:windowBackground` to `#111111` (or adopt AndroidX SplashScreen API). | Cold-start app on a dark-room device and record screen to confirm no white frame. |
| `[ ]` | **Floating active workout bar uses leftover orange dot (`Color(0xFFF66C3F)`)** | Codebase finding | **P1** | Visual inconsistency with Rowex's Lime (`#D8FF9C`) design system; `CreateCustomExerciseSheet.kt` (unused) also references `#F66C3F`. | Replace hardcoded `#F66C3F` with `RowexAccent` or an intentional status token from `Color.kt`. | Minimize an active workout and verify the pulsing/status dot matches the theme palette. |
| `[ ]` | **Hardcoded English strings outside Custom Exercise Builder** | Codebase finding | **P2** | Only `CustomExerciseBuilder*` uses `strings.xml`; all other screens hardcode copy in Kotlin, blocking localization and copy review. | Gradually extract user-facing strings to `strings.xml` with proper plurals (`<plurals>`). | Run Android Lint `HardcodedText` / review `strings.xml`. |
| `[ ]` | **TalkBack, font scaling (200%), and contrast audit** | Manual testing required | **P2** | Dense workout rows (weight, reps, RPE, check button, rest button, drag handle) can clip text or lack meaningful accessibility labels and `48dp` touch targets. | Test with TalkBack enabled, largest system font size, and Accessibility Scanner. Add `contentDescription` / `semantics` where icons lack labels, and ensure drag-reorder has an accessible alternative action (Move Up / Move Down). | Run Android Accessibility Scanner across all main screens and complete one full workout using TalkBack. |
| `[ ]` | **Form factor & orientation verification** | Manual testing required | **P2** | Tablets, foldables, split-screen, and landscape mode may stretch `LazyColumn` cards or clip bottom sheets/floating nav bar. | Test small phone (360dp wide), large phone, foldable, and landscape split-screen. | Check layout visually with zero clipped buttons, overlapping nav bar, or hidden inputs behind the IME keyboard. |

---

## 3. Android Compatibility

| Status | Item | Source | Priority | Why It Matters | Recommended Solution | How to Verify |
|---|---|---|---|---|---|---|
| `[ ]` | **Validate `io.github.kyant0:backdrop` blur/lens on API 24–30** | Manual testing required | **P1** | `minSdk = 24`, while GPU `RenderEffect` blur natively requires API 31+. Verify fallback behavior and performance on Android 7–11 devices. | Test on API 24/26/29/30 emulators; guard or simplify blur effects on older APIs if rendering glitches, crashes, or frame drops occur. | Launch and switch tabs on an API 24 or API 29 emulator with `FloatingLiquidNavigationBar` and `FloatingActiveWorkoutBar` visible. |
| `[ ]` | **Verify `FOREGROUND_SERVICE_SPECIAL_USE` policy & API 34–37 behavior** | Codebase finding + Manual testing | **P1** | `AndroidManifest.xml` declares `foregroundServiceType="specialUse"`. Google Play requires explicit justification for `specialUse` and may request switching to another type (e.g. `health`) or providing a video justification. | Review Play Console FGS policy requirements for workout timers and test service startup when `POST_NOTIFICATIONS` is denied on Android 13–17. | Test starting a workout with notifications denied, app backgrounded, and screen locked on Android 14+. |
| `[ ]` | **Edge-to-edge system bar insets verification** | Manual testing required | **P2** | `MainActivity` enables `enableEdgeToEdge()`; verify 3-button nav bar and gesture nav bar padding on every screen and modal sheet (especially `ActiveWorkoutScreen`, `SaveWorkoutScreen`, `ProfileScreen`). | Audit `navigationBarsPadding()` / `imePadding()` / `statusBarsPadding()` across all screens. | Test on both 3-button and gesture navigation modes with keyboard open. |
| `[ ]` | **Verify `targetSdk = 37` and Gradle/AGP stability** | Codebase finding | **P1** | Project compiles against `compileSdk = 37` / `AGP 9.5.3` / `Gradle 9.6.0` / `daemon JVM 25`. Verify CI runners and Play Console accept the chosen AGP/targetSdk versions at release time. | Test clean build in a fresh CI environment and verify Android Play Console SDK acceptance. | Run a clean `./gradlew :app:bundleRelease` in CI. |

---

## 4. Performance and Stability

| Status | Item | Source | Priority | Why It Matters | Recommended Solution | How to Verify |
|---|---|---|---|---|---|---|
| `[ ]` | **Foreground service spam + full history reload every 250ms** | Codebase finding | **P1** | `ActiveWorkoutService` combines `sessionRepository.getAllSessions()` (loads all sessions + N+1 queries) with `timerManager.timerState` (emits every 250ms while any timer runs) and calls `startForeground(...)` on every emission. Wastes CPU/battery and risks notification throttling on Android 12+. | Observe only the single active session (`getActiveSessionFlow()`), debounce/distinct timer emissions to whole-second boundaries (`restRemainingSecs`), and update notification via `notificationManager.notify(...)` after the initial `startForeground(...)`. | Run an active workout with a running rest timer and inspect `adb shell dumpsys notification` / Android Studio Profiler CPU & battery usage. |
| `[ ]` | **N+1+1 Room queries in repositories** | Codebase finding | **P2** | `WorkoutSessionRepositoryImpl.getAllSessions()` executes separate DAO queries per session, per exercise (sets), and per exercise (catalog `volumeMultiplier`). Same pattern in `WorkoutPlanRepositoryImpl.getAllWorkoutPlans()`. | Use Room `@Transaction` relations (`@Relation`) or batch queries (`WHERE sessionId IN (...)`). | Seed 200+ historical sessions and measure History/Home load time with Android Studio Profiler / Perfetto. |
| `[ ]` | **`WorkoutTimerManager` uses wall clock (`System.currentTimeMillis()`)** | Codebase finding | **P2** | NTP time sync, timezone changes, or manual clock edits can cause rest/countdown/cardio timers to jump backward or finish instantly. | Track active timer elapsed time using `SystemClock.elapsedRealtime()` (monotonic clock) and only convert to epoch ms when persisting timestamps. | Start a rest timer, change device clock forward/backward by 5 minutes, verify countdown remains accurate. |
| `[ ]` | **`ToneGenerator` instance is never released** | Codebase finding | **P2** | In `WorkoutTimerManager.playAlertTone()`, the fallback `ToneGenerator` is allocated without calling `release()`, leaking native audio resources if invoked repeatedly. | Reuse a single instance or call `release()` after tone duration completes. | Trigger rest timer fallback alert repeatedly and inspect audio/memory logs. |
| `[ ]` | **Drag-and-drop stress test on variable-height cards** | Manual testing required | **P2** | `ActiveWorkoutScreen` drag reordering was updated to compensate residual offsets on drop using measured card heights. Needs verification with expanded notes, cardio cards, RPE columns, long lists, and rapid re-grabs. | Test dragging first-to-last, last-to-first, scrolling mid-list, and cancelling drags across mixed strength/cardio cards. | Screen-record at 60/120Hz and inspect frame drops with `dumpsys gfxinfo`. |

---

## 5. Data Integrity and Persistence

| Status | Item | Source | Priority | Why It Matters | Recommended Solution | How to Verify |
|---|---|---|---|---|---|---|
| `[ ]` | **JSON & Hevy CSV import corrupts session status and timestamps** | Codebase finding | **P0** | Both `ProfileViewModel` and `OnboardingViewModel` call `sessionRepository.startSession(...)`, forcing imported workouts to `status = IN_PROGRESS` with `startTimeEpochMs = System.currentTimeMillis()`, discarding `endTimeEpochMs`, `plans`, and `metrics`. | Add a dedicated `importSessions(sessions: List<WorkoutSession>)` (and plan/metric importers) preserving original IDs/timestamps/status inside a Room transaction, and deduplicate by ID or offer merge/replace options. Share importer logic instead of duplicating between `ProfileViewModel` and `OnboardingViewModel`. | Export a backup containing completed historical workouts, wipe app data, re-import, and verify History shows exact past dates, statuses, sets, plans, and body weights. |
| `[ ]` | **JSON export omits body metrics, cardio columns, custom exercises, and preferences** | Codebase finding | **P1** | `ProfileViewModel.getExportJsonString()` fetches `metrics` into an unused local variable and never writes it to JSON. It also omits 15+ cardio/extended columns on `workout_sets`, custom exercises, and `UserProfile`. | Export all tables and `UserProfile` with an explicit schema `version` field. Include unit tests for export→import round-trip fidelity. | Export JSON, inspect file contents, verify all tables and cardio metrics are present and re-import accurately. |
| `[ ]` | **`resetAllData()` leaves orphaned `body_metrics` and custom exercises** | Codebase finding | **P1** | `ProfileViewModel.resetAllData()` clears sessions, plans, and preferences, but omits `bodyMetricRepository.deleteAllMetrics()`, `exerciseDao.deleteCustomExercises()`, and `exerciseDao.resetExerciseUserFlags()`. | Wire `Reset All Data` in Settings with a destructive confirmation dialog and clear all user tables and preferences atomically. | Add body weight, custom exercise, favorite, plan, and session → run Reset All Data → verify app behaves like a clean install with 92 seeded exercises. |
| `[ ]` | **Missing Room schema `1.json` and migration tests** | Codebase finding | **P2** | `app/schemas/` contains `2.json` and `3.json`, but `1.json` is missing and no `MigrationTestHelper` tests exist. Broken migrations can crash existing users on update. | Add automated `MigrationTestHelper` tests covering v2→v3 (and future v3→v4 migrations). Reconstruct `1.json` if any v1 installs exist externally. | Run `./gradlew :app:connectedDebugAndroidTest` covering all schema migrations. |
| `[ ]` | **Seed JSON failure is silently swallowed** | Codebase finding | **P2** | `AppDatabase.seedDatabaseFromAssets` catches `Exception` and only calls `e.printStackTrace()`. Also runs on every cold start in `getDatabase` AND in `onCreate`. | Track seed version/completion in metadata or check count once; log errors cleanly and surface a retryable error state if catalog seeding fails. | Simulate missing/corrupt seed JSON in a test and verify graceful handling. |
| `[ ]` | **Generated usernames append hardcoded `"0012"`** | Codebase finding | **P2** | `UserPreferencesRepositoryImpl` and `OnboardingViewModel` append `"0012"` to every user's name to form `username`, looking like leftover placeholder code. | Store clean lowercase handle or remove auto-suffix `"0012"` entirely. | Complete onboarding as `"Alex"` and verify username is sensible. |

---

## 6. Security and Privacy

| Status | Item | Source | Priority | Why It Matters | Recommended Solution | How to Verify |
|---|---|---|---|---|---|---|
| `[ ]` | **No `LICENSE` file and no Privacy Policy URL/screen** | Codebase finding | **P0** | A public product requires a clear privacy policy (and Google Play mandates one for Play Store apps). Repositories without a `LICENSE` cannot legally be treated as open-source. | Choose a repository license (`[NEEDS CONFIRMATION]`) and add `LICENSE`. Host a plain-language privacy policy matching actual app behavior (local storage, optional Android Auto Backup, no analytics/network) and link it from the Settings **Privacy Policy** row. | Confirm `LICENSE` exists at repo root and tapping **Privacy Policy** opens the policy text/URL. |
| `[ ]` | **Unconfigured Android Auto Backup rules (`backup_rules.xml` / `data_extraction_rules.xml`)** | Codebase finding | **P1** | `android:allowBackup="true"` is enabled with default template XML comments. Without explicit rules, Android backs up unencrypted Room DB + DataStore to Google Drive, contradicting an unqualified `"zero data leaves your device"` claim in Settings. | Decide explicitly: either disable cloud backup (`allowBackup="false"` or exclude rules) OR configure explicit `<include>`/`<exclude>` rules for `rowex_database` and `user_preferences` and update privacy copy accurately. | Inspect backup XML and test `adb shell bmgr backupnow com.example.rowex`. |
| `[ ]` | **No secret/signing credentials check in CI** | Codebase finding | **P1** | Release signing is not configured yet. When added, ensure keystore files (`*.jks`, `*.keystore`) and passwords are never committed to Git. | Verify `.gitignore` excludes keystores and `keystore.properties`; pass signing credentials via environment variables or local untracked properties file. | Check `git status` and `.gitignore` after adding release signing config. |
| `[ ]` | **Verify `io.github.kyant0:backdrop` and font licenses** | Codebase finding | **P2** | Third-party dependencies and bundled TTFs (`Space Grotesk`, `Manrope`) must comply with attribution requirements. | Verify `io.github.kyant0:backdrop` license and include OFL/Apache notices in repo and/or Settings → Open-Source Licenses. | Review dependency POMs/repos and confirm license files are bundled or documented. |

---

## 7. Backup and Recovery

| Status | Item | Source | Priority | Why It Matters | Recommended Solution | How to Verify |
|---|---|---|---|---|---|---|
| `[ ]` | **Round-trip JSON backup/restore broken** | Codebase finding | **P0** | Covered in Section 5 — currently loses body metrics, cardio fields, custom exercises, plans, timestamps, and `COMPLETED` status. Users relying on backups will lose data integrity. | Implement schema-versioned full export/import with atomic validation before mutating DB. | Perform wipe → restore on device and compare all counts, dates, sets, and body weight entries. |
| `[ ]` | **Import runs without validation preview or conflict strategy** | Codebase finding | **P1** | Tapping import immediately appends duplicate sessions with no preview, no duplicate detection, and no confirmation before modifying local history. | Parse and validate first, show summary (`X sessions, Y plans, Z metrics`), and let user confirm (Skip duplicates / Import all / Cancel). | Import the same backup file twice and verify duplicates are not silently created. |
| `[ ]` | **Active workout recovery after process death** | Manual testing required | **P2** | Set values persist to Room, but `WorkoutTimerManager` state (rest timer, stopwatch, cardio running start timestamps) lives only in memory and resets on process kill. | Persist active timer start timestamps in DataStore if full timer survival across OS kills is desired. | Start a workout + rest timer, kill process via `adb shell am force-stop com.example.rowex` (or task killer / memory pressure), relaunch and verify sets are intact. |

---

## 8. Error Handling

| Status | Item | Source | Priority | Why It Matters | Recommended Solution | How to Verify |
|---|---|---|---|---|---|---|
| `[ ]` | **Silent exception swallowing in DB seeding, imports, and timers** | Codebase finding | **P1** | Multiple `catch` blocks call `e.printStackTrace()` or ignore exceptions (`AppDatabase`, `ProfileViewModel`, `OnboardingViewModel`, `WorkoutTimerManager`). Failures fail silently or show generic messages. | Return typed `Result` / sealed error states from repositories and ViewModels; show actionable Snackbar/dialog messages when import/export/save fails. | Try importing malformed JSON/CSV and exporting to an unwritable URI; verify clear user-facing error messages appear without crashes. |
| `[ ]` | **No input bounds/validation on numeric workout fields** | Manual testing required | **P2** | Typing extreme numbers (e.g., `999999` kg, negative values, multiple decimal points, non-numeric characters on hardware keyboards) or `0` values can skew volume/1RM or fail silently via `toDoubleOrNull()`. | Sanitize numeric inputs and enforce sane bounds in set rows, body weight logging, and plate calculator. | Enter `.`, `..`, `-5`, `100000`, and empty strings into weight, reps, RPE, and plate calculator inputs. |
| `[ ]` | **No global crash capture or offline error log export** | Codebase finding | **P2** | With no cloud crash reporter (by design for offline privacy), diagnosing user-reported crashes is difficult unless users share logs. | Optionally catch uncaught exceptions cleanly or provide a local "Copy Debug Info" (app version, Android SDK, device model) in Settings → Support. | Trigger support info copy and verify no personal workout data is included. |

---

## 9. Testing and Quality Assurance

| Status | Item | Source | Priority | Why It Matters | Recommended Solution | How to Verify |
|---|---|---|---|---|---|---|
| `[ ]` | **Zero real unit, migration, or UI tests** | Codebase finding | **P0** | Only template `ExampleUnitTest.kt` (`2 + 2 == 4`) and `ExampleInstrumentedTest.kt` (package name check) exist. Regressions in volume math, empty-set cleanup, unit conversion, migrations, or imports will ship undetected. | Add tests for: (1) `FormattingUtils` unit conversions & smart workout naming, (2) `WorkoutSet.hasEntryData` & `removeEmptyEntriesBeforeSave`, (3) shared volume/1RM math, (4) Room `MigrationTestHelper`, (5) JSON export/import round-trip, and (6) Compose UI tests for Active Workout + Unfinished Sets prompt. | Run `./gradlew :app:testDebugUnitTest :app:connectedDebugAndroidTest` and verify all suites pass. |
| `[ ]` | **No CI workflow (`.github/workflows/`)** | Codebase finding | **P1** | No automated build, lint, or test checks run on commits or PRs. | Add a GitHub Actions workflow running `compileDebugKotlin`, `testDebugUnitTest`, and `lintDebug` (once `gradle-wrapper.properties` is fixed). | Push a test PR and verify CI runs cleanly. |
| `[ ]` | **Manual end-to-end QA checklist not executed** | Manual testing required | **P1** | Needs full pass: onboarding → start template → add custom exercise → drag reorder → log strength/BW/duration/cardio sets → rest timer notification actions → finish with/without empty sets → history → progress → profile → export/import. | Run QA script on at least one physical device (Android 13+) and one older emulator (API 24–29). | Document pass/fail results before tagging v1.0. |

---

## 10. Release and Distribution

| Status | Item | Source | Priority | Why It Matters | Recommended Solution | How to Verify |
|---|---|---|---|---|---|---|
| `[ ]` | **Local Windows path in `gradle/wrapper/gradle-wrapper.properties`** | Codebase finding | **P0** | `distributionUrl=file\:///D\:/temp/gradle-9.6.0-bin.zip` breaks builds on every other machine and CI. | Replace with `https\://services.gradle.org/distributions/gradle-9.6.0-bin.zip` and verify SHA-256 checksum. | Clone repo into a fresh directory on another machine (or container) and run `./gradlew :app:assembleDebug`. |
| `[ ]` | **Unsigned release build, `isMinifyEnabled = false`, missing `proguard-rules.pro`** | Codebase finding | **P0** | `app/build.gradle.kts` has no `signingConfig`, disables R8 shrinking/obfuscation, and points to `proguard-rules.pro` which does not exist in `app/` (rules file is at `app/src/main/keepRules/rules.keep`). | Create a proper release keystore (stored outside Git), configure `signingConfigs.release` via env/local properties, reconcile `proguard-rules.pro` vs `keepRules/rules.keep`, enable `isMinifyEnabled = true` and `isShrinkResources = true`, and smoke-test the minified APK/AAB. | Run `./gradlew :app:bundleRelease` and `./gradlew :app:assembleRelease`; verify signature with `apksigner verify` and run full manual QA on the minified release build. |
| `[ ]` | **Version mismatch between Gradle and UI** | Codebase finding | **P1** | `app/build.gradle.kts` sets `versionName = "1.0"`, while `ProfileScreen.kt` hardcodes `"Rowex Version v1.0.0"`. | Enable `buildConfig = true` in `buildFeatures` (or read `PackageManager.getPackageInfo`) and display `BuildConfig.VERSION_NAME` dynamically. | Change `versionName` temporarily and verify Settings updates automatically. |
| `[ ]` | **No dead-code cleanup before release** | Codebase finding | **P2** | `CreateCustomExerciseSheet.kt` (203 lines) is unused; `OnboardingPreview.kt` is 0 bytes; `app/docs/` is empty. | Remove or archive unused files to keep repo clean and reduce maintenance confusion. | Build succeeds after removing unused files. |

---

## 11. Branding and Product Presentation

| Status | Item | Source | Priority | Why It Matters | Recommended Solution | How to Verify |
|---|---|---|---|---|---|---|
| `[ ]` | **No screenshots in `app/screenshots/`** | Codebase finding | **P1** | Previous README had broken image links; visitors and recruiters cannot see the actual app. | Capture clean screenshots of the 10 key screens listed in `README.md` and commit them under `app/screenshots/`. | Render `README.md` on GitHub and confirm every image loads cleanly. |
| `[ ]` | **Store listing assets & release notes** | Manual testing required | **P2** | Public launch requires feature graphic, icon verification, concise description, and changelog. | Prepare Play Store / GitHub Release description, `CHANGELOG.md`, and adaptive icon check across launcher shapes (circle, squircle, monochrome). | Inspect launcher icon on Android 13+ themed icons and GitHub Release draft. |

---

## 12. User Feedback and Support

| Status | Item | Source | Priority | Why It Matters | Recommended Solution | How to Verify |
|---|---|---|---|---|---|---|
| `[ ]` | **Support & Feedback row is a no-op** | Codebase finding | **P1** | Users have no way to report bugs or suggest features from inside the app. | Wire Settings **Support & Feedback** to open the GitHub Issues URL or a `mailto:` intent with a `[NEEDS CONFIRMATION]` support email. | Tap **Support & Feedback** on a device and verify it opens the expected destination cleanly (with fallback Toast if no email/browser app exists). |
| `[ ]` | **No GitHub issue templates or PR template** | Codebase finding | **P3** | Unstructured bug reports omit Android version, device model, and reproduction steps. | Add `.github/ISSUE_TEMPLATE/` (bug report + feature request) and `PULL_REQUEST_TEMPLATE.md`. | Open "New Issue" on GitHub to confirm templates appear. |

---

## Recommended Launch Sequencing

1. **Fix build & legal blockers:** `gradle-wrapper.properties` HTTPS URL, `LICENSE`, privacy policy text/URL, and release signing + R8 verification.
2. **Fix data-trust bugs:** JSON/CSV import status & timestamp preservation, complete JSON export, `resetAllData()`, real date-bucketed Progress chart, and consistent volume/1RM math.
3. **Complete half-wired core UX:** `CreateEditPlan` routine builder, persistent/wired Settings rows, unit-aware Progress & notification labels, and dark `themes.xml` window background.
4. **Harden stability & tests:** `ActiveWorkoutService` single-session + 1-second notification updates, monotonic timer clock, core unit/migration/UI tests, and API 24–30 blur check.
5. **Polish presentation:** Capture real `app/screenshots/`, remove dead files (`CreateCustomExerciseSheet.kt`, empty `OnboardingPreview.kt`), run manual end-to-end QA, and tag/publish signed v1.0 release.
