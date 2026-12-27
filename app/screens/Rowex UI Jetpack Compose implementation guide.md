# Rowex UI: Jetpack Compose implementation guide

This guide pairs with the [Rowex app screens](https://claude.ai/artifact/K4ACQoS8AopdLgvRBpGrCo) canvas. The goals are smooth motion and easy one-handed use. I haven’t looked at your repo, so adapt names to your code.

## Build order

1. Theme: colors, type, shapes.
2. Shared components: pill button, chip, stat card, list row, bottom bar.
3. Navigation and screen transitions.
4. Home, Workouts, Active Workout (the core loop).
5. Library, Routine Creator, History, Progress.
6. Onboarding, Profile, completion screen.

## Dependencies

Use the Compose BOM and the latest stable version of each library.

| Need | Library |
| --- | --- |
| UI | androidx.compose.material3 |
| Navigation | androidx.navigation:navigation-compose |
| Drag to reorder | sh.calvin.reorderable:reorderable |
| Confetti | nl.dionsegijn:konfetti-compose |
| Settings | androidx.datastore:datastore-preferences |
| Workout data | androidx.room |
| Backup | kotlinx-serialization-json |

Charts, calendar and glow are drawn with Compose itself, so they match the design exactly.

## Design tokens

```kotlin
object Rx {
    val Bg = Color(0xFF0F0F11)
    val Surface = Color(0xFF1A1A1D)
    val Field = Color(0xFF26262B)
    val Outline = Color(0xFF3A3A40)
    val Lime = Color(0xFFD8FF9F)
    val Pink = Color(0xFFF9CFFB)
    val Mint = Color(0xFFCFFDEB)
    val Muted = Color(0xFF9A9AA0)
    val Ink = Color(0xFF111111)
}

val RxColors = darkColorScheme(
    primary = Rx.Lime, onPrimary = Rx.Ink,
    background = Rx.Bg, onBackground = Color.White,
    surface = Rx.Surface, onSurface = Color.White,
    outline = Rx.Outline
)

val RxShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)
```

- Font: Inter in res/font (400, 500, 600, 700). Screen title 26sp bold, section title 15sp medium, body 14sp, caption 12sp.
- Spacing: 20dp screen padding, 12dp between cards, 48dp minimum touch target.
- The canvas is 390 px wide. Treat 1 px as 1 dp.
- Turn off dynamic color, or Android will replace your lime with wallpaper colors.
- For the Light theme option, design a second color scheme. The canvas covers dark only.
- Call enableEdgeToEdge() and apply window insets, so nothing sits under the status or gesture bars.

## Motion system

Keep all motion values in one place so the app feels consistent.

```kotlin
object Motion {
    fun <T> snappy() = spring<T>(dampingRatio = 0.8f, stiffness = 500f)
    fun <T> bouncy() = spring<T>(dampingRatio = 0.55f, stiffness = 400f)
    const val SCREEN_MS = 300
}

fun Modifier.pressable(onClick: () -> Unit) = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, Motion.snappy(), label = "press")
    graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(source, indication = ripple(), onClick = onClick)
}
```

| Moment | Animation |
| --- | --- |
| Tap on card or button | Scale to 0.96, spring back |
| Switching tabs | 200 ms fade |
| Opening a detail screen | Slide in 1/4 width with fade |
| List changes | Modifier.animateItem() |
| Numbers (volume, 1RM) | animateIntAsState count-up |
| Set completed | Check bounces, haptic tick |
| Chart appears | Bars grow from zero, 40 ms stagger |

## Navigation

```kotlin
NavHost(
    nav, startDestination = start,
    enterTransition = { fadeIn(tween(200)) },
    exitTransition = { fadeOut(tween(200)) }
) {
    composable(Screen.Home.route) { HomeScreen(nav) }
    composable(
        Screen.ActiveWorkout.route,
        enterTransition = { slideInVertically(tween(Motion.SCREEN_MS)) { it } + fadeIn() },
        popExitTransition = { slideOutVertically(tween(Motion.SCREEN_MS)) { it } + fadeOut() }
    ) { ActiveWorkoutScreen(nav) }
    // remaining destinations
}
```

- Bottom bar tabs: Home, Workouts, History, Progress, Profile. Use popUpTo with saveState, plus launchSingleTop and restoreState.
- Hide the bar on Onboarding, Active Workout, Routine Creator and the completion screen.
- For the routine card to Active Workout morph, wrap the NavHost in SharedTransitionLayout and use Modifier.sharedBounds.

## Shared components

Build these once. Every screen is assembled from them.

```kotlin
@Composable
fun RxChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) Rx.Lime else Color.Transparent, label = "bg")
    val fg by animateColorAsState(if (selected) Rx.Ink else Rx.Muted, label = "fg")
    Box(
        Modifier.height(48.dp).clip(CircleShape).background(bg)
            .border(1.dp, if (selected) Rx.Lime else Rx.Outline, CircleShape)
            .selectable(selected, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) { Text(text, color = fg, fontSize = 13.sp) }
}

@Composable
fun StartButton(onClick: () -> Unit) {
    val pulse by rememberInfiniteTransition(label = "glow").animateFloat(
        0.25f, 0.45f,
        infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "alpha"
    )
    Box(
        Modifier.size(200.dp).drawBehind {
            drawCircle(Brush.radialGradient(
                0.6f to Rx.Lime.copy(alpha = pulse), 1f to Color.Transparent
            ))
        },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.size(148.dp).clip(CircleShape).background(Rx.Lime).pressable(onClick),
            contentAlignment = Alignment.Center
        ) { Text("Start Workout", color = Rx.Ink, fontWeight = FontWeight.SemiBold) }
    }
}
```

## Screen by screen

### 1. Onboarding

- The canvas shows all choices on one screen, which is quickest for users. If you split it into steps, use HorizontalPager and fill the progress bar as they move.
- Selected goal cards scale to 1.02 and show a check.
- Save to DataStore, then navigate to Home and remove Onboarding from the back stack.

### 2. Home

- LazyColumn holding the start button, goal and streak cards, calendar and last workout.
- Calendar: a 7-column Row per week. Don’t nest a lazy grid inside the LazyColumn.
- Compute the first weekday with YearMonth and LocalDate. Swipe months with HorizontalPager.
- Tapping a marked day opens that session.

### 3. Workouts

- LazyVerticalGrid with 2 columns; headers and routine rows use a full-width span.
- Long press a custom routine for Edit, Duplicate and Delete.

### 4. Active Workout

This is used mid-set with tired hands, so speed matters most.

- Prefill weight and reps from the last session, so logging a set is one tap.
- Numeric keyboard for weight and reps, with Next moving between fields.
- Tap the set badge to cycle warm-up, working, drop, failure. The letter keeps it readable without color.
- Swipe a set to delete it (SwipeToDismissBox) and offer Undo in a Snackbar.
- Keep the screen on with view.keepScreenOn = true, and reset it in onDispose.
- The plate calculator and cardio timer open in a ModalBottomSheet.

Reordering:

```kotlin
val listState = rememberLazyListState()
val reorder = rememberReorderableLazyListState(listState) { from, to ->
    vm.move(from.key, to.key)
}
LazyColumn(state = listState) {
    items(exercises, key = { it.id }) { exercise ->
        ReorderableItem(reorder, key = exercise.id) { dragging ->
            val lift by animateDpAsState(if (dragging) 8.dp else 0.dp, label = "lift")
            ExerciseCard(
                exercise,
                elevation = lift,
                handle = Modifier.draggableHandle()
            )
        }
    }
}
```

Rest timer: store the end time, not a counter, so it stays right after the app is backgrounded.

```kotlin
val remaining by produceState(0L, endAt) {
    do {
        value = (endAt - SystemClock.elapsedRealtime()).coerceAtLeast(0)
        delay(200)
    } while (value > 0)
}
```

For the alert while the app is closed, show a countdown notification and schedule an alarm. Check canScheduleExactAlarms() on Android 12 and up.

### 4b. Good Job

Show confetti once, vibrate, then count the stats up.

```kotlin
KonfettiView(
    modifier = Modifier.fillMaxSize(),
    parties = remember {
        listOf(Party(
            spread = 360, speed = 0f, maxSpeed = 35f,
            colors = listOf(Rx.Lime, Rx.Pink, Rx.Mint).map { it.toArgb() },
            position = Position.Relative(0.5, 0.3),
            emitter = Emitter(100, TimeUnit.MILLISECONDS).max(120)
        ))
    }
)
```

### 5. Exercise Library

- Filter in the ViewModel by combining query, muscle and equipment flows. Debounce typing by about 150 ms.
- LazyColumn with stable keys and animateItem(). Chips sit in a LazyRow.
- The plus button opens the custom exercise ModalBottomSheet.
- Show an empty state with a Create exercise button.

### 6. Routine Creator

- Steppers for sets and reps, with the same reorder code as Active Workout.
- Disable Save until there is a name and one exercise.
- Ask before leaving with unsaved changes (BackHandler).

### 7. History

- Group sessions by month with stickyHeader.
- Tap a row to open the session breakdown: exercises, sets and volume, using sharedBounds.

### 8. Progress

Epley estimate:

```kotlin
fun oneRepMax(kg: Double, reps: Int) =
    if (reps <= 1) kg else kg * (1 + reps / 30.0)
```

Hatched bar, matching the design:

```kotlin
fun DrawScope.hatchedBar(left: Float, top: Float, w: Float, h: Float) {
    val path = Path().apply {
        addRoundRect(RoundRect(left, top, left + w, top + h, CornerRadius(w / 2)))
    }
    clipPath(path) {
        var x = left - h
        while (x < left + w) {
            drawLine(Color(0xFF8FAE6B), Offset(x, top + h), Offset(x + h, top), 4.dp.toPx())
            x += 10.dp.toPx()
        }
    }
}
```

The selected bar is solid Ink with a value bubble. Animate height with an Animatable per bar.

### 9. Profile

- Store unit, theme and notification switches in DataStore.
- Keep weights in kg in the database and convert only for display.
- Export with the CreateDocument contract and import with OpenDocument. No storage permission is needed.
- Validate an imported file before replacing data, and confirm with the user.
- Ask for POST\_NOTIFICATIONS on Android 13 and up, when a reminder is first switched on.

## Performance and usability checklist

- [ ] Test smoothness on a release build with R8; debug builds stutter.
- [ ] Give every lazy list item a stable key.
- [ ] Animate with graphicsLayer to avoid extra recomposition.
- [ ] Collect state with collectAsStateWithLifecycle().
- [ ] Add a Baseline Profile for faster startup and scrolling.
- [ ] Check with font size at 150% and with animations turned off.
- [ ] Add contentDescription to every icon-only button.
- [ ] Put empty states on Home, History and Progress for new users.
