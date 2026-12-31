# Rowex — Engineering Overview

A candid technical overview of **Rowex** (`com.example.rowex`), an Android workout-tracking application built with Kotlin, Jetpack Compose, Room, DataStore, Hilt, and Navigation Compose.

This document is written for engineers, hiring managers, and technical reviewers evaluating the actual implementation — including both well-executed design choices and real shortcomings discovered during audit.

---

## Codebase Snapshot

- **Structure:** Single-module (`:app`), single-activity (`MainActivity`) Android app.
- **Scale:** 77 main Kotlin source files, 1 template JVM unit test, 1 template instrumented test.
- **Persistence:** Room v3 (`rowex_database`, 7 entities, 4 DAOs, 2 explicit migrations) + Preferences DataStore (`user_preferences`).
- **Pre-seeded catalog:** 92 exercises in `app/src/main/assets/exercises_seed.json`.
- **Network surface:** Zero `INTERNET` permission; zero external analytics, crash reporting, or backend SDKs.
- **UI:** Jetpack Compose (BOM `2026.02.01`), Material 3, custom `RowexTheme` (Space Grotesk + Manrope with `tnum` tabular numerals), and `io.github.kyant0:backdrop:2.0.0` for floating navigation blur/lens effects.

---

## Architectural Decisions & Design Patterns

### 1. Unidirectional Data Flow (MVVM + Repository)
Each feature screen consumes a single immutable `StateFlow<*UiState>` produced by a Hilt-injected `@HiltViewModel` using `combine(...)` + `stateIn(..., SharingStarted.WhileSubscribed(5000), ...)`:
- `ActiveWorkoutViewModel` merges local `_sessionState`, loading/finished flags, `WorkoutTimerManager.timerState`, previous completed sets map, and `userPreferencesRepository.userProfile`.
- `ExerciseLibraryViewModel` combines the full exercise catalog flow with four independent filter flows (`_searchQuery`, `_favoritesOnly`, `_selectedMuscleGroup`, `_selectedEquipment`) and computes **cross-filtered facet counts** in memory (e.g., muscle counts apply search/favorites/equipment filters while ignoring the active muscle filter so users see accurate counts for switching categories).
- `HomeViewModel` derives weekly counts, weekly volume, and consecutive-week streaks reactively from completed sessions.

**Boundary caveat:** While repositories sit behind interfaces in `domain/repository/`, `BodyMetricRepository` returns `BodyMetricEntity` and `ExerciseRepository.insertExercise` accepts `ExerciseEntity`, leaking Room entity types into the domain package.

### 2. Dependency Injection with Hilt
- `DatabaseModule` (`@InstallIn(SingletonComponent::class)`) provides an application-scoped `CoroutineScope(SupervisorJob())`, the singleton `AppDatabase`, and individual DAOs.
- `RepositoryModule` uses `@Binds` to wire all five repository interfaces to their implementations as `@Singleton`s.
- `ActiveWorkoutService` and `WorkoutNotificationReceiver` use `@AndroidEntryPoint` to share the exact same `WorkoutTimerManager` singleton and `WorkoutSessionRepository` as the UI layer.

### 3. Single-Activity Compose Navigation with Cross-Screen Result Passing
`RowexNavHost` manages routes (`Onboarding`, `Home`, `Workouts`, `History`, `Progress`, `Profile`, `ExerciseLibrary`, `ActiveWorkout`) inside a shared `Box` layered behind `FloatingLiquidNavigationBar` and `FloatingActiveWorkoutBar`.
- Adding exercises to an active workout navigates to `ExerciseLibraryScreen(selectForWorkout = true)` and returns selected IDs via `previousBackStackEntry?.savedStateHandle?.set("selectedExerciseIds", ArrayList(ids))`, which `ActiveWorkoutViewModel` consumes and immediately clears.
- **Known gap:** `Screen.CreateEditPlan` is declared in `NavRoutes.kt` but not wired into `NavHost`.

### 4. Local-First Persistence Strategy
- Set inputs write directly to Room on edit (`updateSetValues` / `toggleSetCompletion`), avoiding an unsaved-changes state machine and preserving in-progress workouts across crashes or app backgrounding.
- In-flight `WorkoutSession` updates also mutate `_sessionState` immediately alongside the Room write so rapid typing does not wait on a full session re-query.

---

## Data Modelling & Database Design

### Schema & Relationships
- **Catalog:** `exercises` (92 seeded + user-created custom rows distinguished by `isCustom = true`).
- **Templates:** `workout_plans` 1→N `template_exercises` (`ON DELETE CASCADE`, plus FK to `exercises.id`).
- **Execution logs:** `workout_sessions` 1→N `workout_exercises` 1→N `workout_sets` (`ON DELETE CASCADE`).
- **Body metrics:** standalone `body_metrics` table storing timestamped measurements.

### Notable Modeling Choices
1. **Snapshot fields over strict historical FK:** `workout_exercises` stores `exerciseNameSnapshot`, `primaryMuscleGroup`, and `trackingType` and intentionally does **not** hold a cascading FK to `exercises.id`. Deleting or modifying a catalog exercise (or importing external CSV exercises) cannot wipe historical workout records.
2. **Wide nullable `workout_sets` table:** Strength (`weightKg`, `reps`, `rpe`) and modality-specific cardio columns (`elevationMeters`, `inclinePct`, `resistanceLevel`, `avgHr`, `cadence`, `avgWatts`, `poolLengthMeters`, `laps`, `strokeType`, `damper`, `floors`, `jumps`, `rounds`, `restSec`, `cardioMode`) coexist in one table, simplifying queries and migrations at the expense of nullable columns.
3. **Unilateral volume multiplier:** `exercises.volumeMultiplier` (`1` or `2`) distinguishes per-dumbbell/per-side logging (`WEIGHT_REPS_EACH`) from barbell/total-load movements so volume calculations reflect both sides accurately when applied.
4. **Type-safe enum mapping with defensive fallbacks:** `RoomTypeConverters` serializes enums by name and falls back gracefully on unknown strings rather than throwing during deserialization.
5. **Previous-session auto-fill query:** `WorkoutSessionDao.getLastCompletedSetsForExercise` uses a correlated SQL subquery finding the latest `COMPLETED` session (excluding the active session ID) that has at least one completed set for that exercise.

### Schema Evolution
- `MIGRATION_1_2` added 13 exercise metadata columns and 16 RPE/cardio set columns via `ALTER TABLE`.
- `MIGRATION_2_3` added `primaryMuscleGroup` and `trackingType` snapshots to `template_exercises`.
- Exported schemas exist for v2 and v3 (`app/schemas/`); v1 schema JSON is missing.

---

## Complex Business Logic & Edge Cases

### 1. Drag-and-Drop Reordering with Zero-Jump Drop Compensation (`ActiveWorkoutScreen.kt`)
Standard `LazyColumn` reordering with `animateFloatAsState` suffers from a classic visual artifact: when a dragged card is released and the backing list mutates, the item's new layout position and its leftover `translationY` combine for a frame, making the dragged and displaced cards visually repel each other before snapping back.

Rowex solves this without a third-party drag library by:
- Reading real card heights from `listState.layoutInfo.visibleItemsInfo` (cached in `itemHeights`, with a `300.dp` fallback only for offscreen items) plus the exact `16.dp` item spacing.
- Computing each affected card's residual offset (`visualBeforeDrop - layoutDelta`) synchronously in the same snapshot write that reorders `itemsList` and clears `draggingId`.
- Animating a shared `dropProgress` scalar (`0f → 1f`) with `spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)` while keeping the dropped card elevated (`zIndex = 5f`) during settle.
- Preserving residual offset if a user immediately grabs a card mid-settle.
- Calling `listState.requestScrollToItem(savedFirstIndex, savedFirstOffset)` when reordering involves the first visible item so `LazyColumn` does not jump to track its key.

### 2. Type-Aware Empty-Entry Detection & Non-Blocking Finish Prompt
- `internal fun WorkoutSet.hasEntryData(trackingType: TrackingType)` defines "non-empty" per modality (crucially checking `weightKg > 0 || distanceMeters > 0` for `WEIGHTED_DISTANCE` because its default `reps` value is initialized to `1`).
- The Finish button checks `emptySetsCount` and `emptyExercisesCount` (also crediting active, unflushed cardio timers).
  - Zero valid completed sets → existing blocking `Empty Workout` dialog.
  - Has empty sets/exercises → non-blocking `UnfinishedSetsBottomSheet` built with Rowex's design tokens (`GlassTokens.Overlay`, `RowexApricot`, `RowexTypography`, `RowexThemeTokens.spacing`), letting users either finish or go back.
  - All entries filled → skips the prompt and opens `SaveWorkoutScreen`.
- `removeEmptyEntriesBeforeSave` runs **only at final Save/Finish** (never while browsing back from the Save screen), flushing running cardio timers first, removing empty sets/exercises, renumbering remaining `setNumber`s from `1`, and re-indexing remaining exercises' `orderIndex`.

### 3. Cross-Process Timer & Foreground Service Architecture
- `WorkoutTimerManager` runs a single 250ms loop tracking rest timer, stopwatch, countdown timer, and per-exercise cardio timers in a `StateFlow<GlobalTimerState>`.
- `ActiveWorkoutService` observes sessions + timers and attaches `PendingIntent` broadcast actions (`-15s`, `+15s`, `Skip`) handled by `WorkoutNotificationReceiver` so users can adjust rest timers directly from the lock screen or notification shade.
- **Known limitation:** Uses `System.currentTimeMillis()` instead of monotonic `SystemClock.elapsedRealtime()`, and pushes foreground notification updates every 250ms while loading all historical sessions.

### 4. Barbell Plate Calculator (`PlateCalculatorSheet.kt`)
- Supports both metric (`25 → 1.25 kg` plates; `20/15/10 kg` bars) and imperial (`45 → 2.5 lb` plates; `45/35/25 lb` bars).
- Converts `initialTargetKg` to display units rounded to the nearest `5 lb` (imperial) or `1 kg` (metric) and runs a greedy per-side plate breakdown with a `1e-6` epsilon guard against floating-point subtraction drift (e.g., `1.25` plate remainder issues).

### 5. Exercise Library Cross-Filtered Facets
- Computes muscle chip counts under the current search + favorites + equipment filters (excluding the muscle filter itself), and symmetrically computes equipment counts excluding the equipment filter itself — preventing misleading `0` counts on alternative filter options.

### 6. Custom Exercise Builder (`ui/exercises/builder/`)
- Models exercise creation across 6 types (`Weighted`, `Bodyweight` with pure/added/assisted modes, `Timed`, `Distance`, `Assisted`, `Other`), user-defined custom metric tags, primary/secondary muscles with optional subgroup refinement, custom equipment, and unilateral toggle.
- Uses `res/values/strings.xml` for localization readiness, unlike earlier screens.

---

## Performance Considerations & Technical Challenges

### Current Bottlenecks Discovered
1. **N+1+1 repository queries:** `WorkoutSessionRepositoryImpl.getAllSessions()` queries exercises per session, sets per exercise, and catalog `ExerciseEntity` per exercise (to resolve `volumeMultiplier`). With large histories, this increases read latency and GC churn.
2. **Notification update frequency:** `ActiveWorkoutService` observes `getAllSessions()` and `timerState` (250ms tick), calling `startForeground()` four times per second while a timer runs rather than updating once per whole-second change via `NotificationManager.notify()`.
3. **In-memory aggregation:** `HomeViewModel`, `HistoryViewModel`, and `ProgressViewModel` each re-collect and aggregate all sessions in memory whenever any set is updated.
4. **Wall-clock timer sensitivity:** `WorkoutTimerManager` uses `System.currentTimeMillis()`, making active timers sensitive to system clock changes.
5. **Audio resource cleanup:** The fallback `ToneGenerator` inside `WorkoutTimerManager.playAlertTone()` is never explicitly released.
6. **File size:** `ActiveWorkoutScreen.kt` (2,836 lines), `OnboardingScreen.kt` (1,748 lines), and `ProfileScreen.kt` (1,560 lines) combine many sub-screens and dialogs in single files, increasing review and recomposition-scoping friction.

### Positive Performance Choices
- Stable `key = { it.id }` on `LazyColumn` items during drag-and-drop and list rendering.
- `remember`/`derived` calculations for filter counts, plate breakdowns, and workout summaries.
- `graphicsLayer` transforms (`translationY`, `scaleX`, `scaleY`) during drag-and-drop to avoid triggering layout passes on every drag frame.
- `SharingStarted.WhileSubscribed(5000)` on most ViewModels so streams pause cleanly when screens move to the background.

---

## Testing Strategy (Current vs. Recommended)

### Current State (Honest Assessment)
- `app/src/test/.../ExampleUnitTest.kt` — unmodified template (`assertEquals(4, 2 + 2)`).
- `app/src/androidTest/.../ExampleInstrumentedTest.kt` — unmodified template (package name check).
- `androidx.room:room-testing` and `compose-ui-test-junit4` are already configured in `app/build.gradle.kts`, so infrastructure exists, but **zero product behavior is currently covered by automated tests**.

### Recommended Test Pyramid
1. **JVM Unit Tests (highest ROI first):**
   - `FormattingUtils`: kg↔lbs, m↔km/mi, duration formatting, `generateSmartWorkoutName`.
   - `hasEntryData(trackingType)`: verify every `TrackingType`, especially `WEIGHTED_DISTANCE` default `reps = 1`.
   - Shared volume & Epley 1RM calculator (once extracted): warm-up exclusion, `volumeMultiplier = 2`, `supports1RM = false`.
   - `PlateCalculator` greedy algorithm (extract from Composable to pure Kotlin): floating-point edge cases, target < bar weight.
   - `HomeViewModel.calculateWeekStreak`: year-boundary rollover, current-week inactive grace period.
2. **Database & Migration Tests (`androidTest`):**
   - `MigrationTestHelper` tests for v2→v3 and future migrations.
   - DAO tests for `getLastCompletedSetsForExercise`, cascade deletes, and `reorderExercises`.
3. **Compose UI Tests:**
   - `ActiveWorkoutScreen`: complete set, trigger **Finish** with empty sets → verify `UnfinishedSetsBottomSheet` appears → tap **Go back** (no data deleted) vs **Finish workout** (navigates to save screen).
   - `ExerciseLibraryScreen`: cross-filtered counts and selection mode result handoff.

---

## Scalability & Maintainability Improvements

1. **Extract domain use cases / calculators:** Centralize volume/1RM math and JSON/CSV import/export (currently duplicated between `ProfileViewModel` and `OnboardingViewModel`).
2. **Replace N+1 queries with Room `@Relation` + `@Transaction`:** Add a dedicated `getActiveSessionFlow()` query for `ActiveWorkoutService` and `FloatingActiveWorkoutBar`.
3. **Clean up domain boundaries:** Remove Room entity imports (`BodyMetricEntity`, `ExerciseEntity`) from `domain/repository/` interfaces.
4. **Split monolithic screen files:** Decompose `ActiveWorkoutScreen.kt`, `ProfileScreen.kt`, and `OnboardingScreen.kt` into focused screen/component files.
5. **Finish incomplete wiring:** Implement `CreateEditPlan`, persist Settings toggles, fix import status/timestamps, and replace synthetic Progress chart values with real date-bucketed SQL/domain aggregation.
6. **Modularize only when justified:** A single `:app` module is appropriate at current scale; if growth warrants it, split `:core:database`, `:core:designsystem`, and `:feature:*` modules once test coverage is in place.

---

## 8 Engineering Details Worth Discussing in a Technical Interview

1. **Zero-jump drag-and-drop compensation in `LazyColumn`** (`ActiveWorkoutScreen.kt`): Diagnosing why combining list reordering with `animateFloatAsState` causes cards to "repel," measuring actual item heights from `layoutInfo.visibleItemsInfo`, applying same-snapshot residual offset compensation, and anchoring `firstVisibleItemIndex` via `requestScrollToItem`.
2. **Snapshot vs. foreign-key schema design** (`WorkoutExerciseEntity.kt`, `WorkoutSessionDao.kt`): Explaining why `workout_exercises` snapshots name/muscle/tracking type without a cascading FK to `exercises`, and how `getLastCompletedSetsForExercise` uses a correlated subquery while excluding the in-progress session.
3. **Cross-filtered facet counting in reactive Flows** (`ExerciseLibraryViewModel.kt`): Computing muscle and equipment counts using Kotlin Flow `combine` where each facet intentionally ignores its own filter predicate.
4. **Domain-aware empty-entry cleanup & non-blocking prompt** (`ActiveWorkoutViewModel.kt`, `ActiveWorkoutScreen.kt`): Sharing a single `hasEntryData(trackingType)` predicate between UI confirmation and DB cleanup, handling subtle edge cases like `WEIGHTED_DISTANCE` default `reps = 1` and unflushed active cardio timers.
5. **Single-source timer architecture across UI & foreground notification** (`WorkoutTimerManager.kt`, `ActiveWorkoutService.kt`, `WorkoutNotificationReceiver.kt`): Coordinating Hilt singleton `StateFlow` updates with `BroadcastReceiver` notification actions — and candidly explaining the improvements needed (monotonic clock, 1-second debouncing, active-session-only Flow).
6. **Floating-point-safe greedy plate calculator** (`PlateCalculatorSheet.kt`): Unit-aware bar/plate rounding with an epsilon guard against binary floating-point subtraction drift.
7. **Defensive Room evolution & schema export** (`AppDatabase.kt`, `RoomTypeConverters.kt`, `app/schemas/`): Writing additive `ALTER TABLE` migrations preserving existing data, defensive enum converters, and acknowledging the missing v1 schema and migration tests.
8. **Honest self-audit of technical debt & launch readiness** (`PRODUCT_LAUNCH_CHECKLIST.md`): Being able to walk through real bugs found in your own codebase (duplicated importer writing `IN_PROGRESS` sessions, synthetic Progress chart, unpersisted Settings toggles, N+1 queries, unconfigured backup rules) and prioritize them pragmatically by user risk (P0–P3).
