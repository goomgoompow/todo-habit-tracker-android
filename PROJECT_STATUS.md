# ToDo / Habit Tracker (Android) - Project Status

Last updated: 2026-06-02 (Asia/Seoul)

Purpose: Keep a durable snapshot of what is implemented and what to do next, so work can continue even if chat history is lost.

## Goal (MVP)

- Kotlin + Jetpack Compose + Room + MVVM
- Bottom tabs: Today / Stats / Calendar
- Per-date todo list: create, edit, delete
- Toggle completion via checkbox
- Daily completion rate (%) = doneCount / totalCount * 100
- Stats screen: GitHub contributions style day blocks (colored by completion rate)
- Range switch: 1w / 1m / 1q / 1y
- Click a day block to open that date's todo list
- Calendar screen: monthly grid with day color by completion rate; click a day to open that date
- Persist data in Room

## Implemented (Current Code)

End-to-end MVP flow is implemented. `:app:assembleDebug` compiles successfully.

### Navigation / UI Shell

- Bottom tabs + NavHost: `AppRoot`
  - File: `app/src/main/java/com/example/todohabittracker/ui/AppRoot.kt`
  - Routes:
    - `today` (today's date)
    - `today/{epochDay}` (specific date)
    - `stats`
    - `calendar`
  - Day clicks from Stats/Calendar navigate to `today/{epochDay}`

### Today (Todos By Date)

- Screen: `TodosByDateScreen`
  - File: `app/src/main/java/com/example/todohabittracker/ui/screens/today/TodosByDateScreen.kt`
  - Features:
    - List for selected date
    - Add (dialog), Edit (dialog), Delete
    - Toggle done via checkbox
    - Top bar shows date + completion rate
- ViewModel: `TodosByDateViewModel`
  - File: `app/src/main/java/com/example/todohabittracker/ui/screens/today/TodosByDateViewModel.kt`
  - Completion rate: `done/total*100` (0 if total=0)

### Stats (Contribution Grid)

- Screen: `StatsScreen`
  - File: `app/src/main/java/com/example/todohabittracker/ui/screens/stats/StatsScreen.kt`
  - Features:
    - Range chips: 1w / 1m / 1q / 1y
    - GitHub-like weekly columns grid (7 rows)
    - Click day -> navigate to that date
- ViewModel: `StatsViewModel`
  - File: `app/src/main/java/com/example/todohabittracker/ui/screens/stats/StatsViewModel.kt`
  - Default range: `MONTH`
  - Range start computed by `DateUtils.rangeStartEpochDay(end, days)`
- Color mapping: `CompletionColors`
  - File: `app/src/main/java/com/example/todohabittracker/ui/common/CompletionColors.kt`
  - 0% or no todos: White
  - 1..25 / 26..50 / 51..75 / 76..99 / 100

### Calendar (Monthly)

- Screen: `CalendarScreen`
  - File: `app/src/main/java/com/example/todohabittracker/ui/screens/calendar/CalendarScreen.kt`
  - Features:
    - Prev/next month
    - Monthly 7-column grid + weekday header
    - Day color by completion rate
    - Click day -> navigate to that date
- ViewModel: `CalendarViewModel`
  - File: `app/src/main/java/com/example/todohabittracker/ui/screens/calendar/CalendarViewModel.kt`
  - Observes daily completion for the current `YearMonth` (1st to end)

## Data Layer (Room)

- Entity: `TodoEntity`
  - File: `app/src/main/java/com/example/todohabittracker/data/db/TodoEntity.kt`
  - Fields: `id (auto)`, `dateEpochDay (Long)`, `title`, `isDone`, `updatedAtMillis`
- DAO: `TodoDao`
  - File: `app/src/main/java/com/example/todohabittracker/data/db/TodoDao.kt`
  - `observeByDate(dateEpochDay): Flow<List<TodoEntity>>`
  - `insert / update / delete`
  - `observeDailySummary(start,end)` returns per-day `doneCount` and `totalCount` (group by day)
- DB: `AppDatabase`
  - File: `app/src/main/java/com/example/todohabittracker/data/db/AppDatabase.kt`
- Repository: `TodoRepository`
  - File: `app/src/main/java/com/example/todohabittracker/data/repo/TodoRepository.kt`
  - `observeTodosByDate`
  - `addTodo`, `updateTitle`, `toggleDone`, `delete`
  - `observeDailyCompletion(start,end): Flow<Map<Long, DailyCompletion>>`

## Models / Utils

- Models:
  - File: `app/src/main/java/com/example/todohabittracker/data/model/Models.kt`
  - `TodoItem`, `DailyCompletion(completionRatePercent)`
- Date utils:
  - File: `app/src/main/java/com/example/todohabittracker/util/DateUtils.kt`
  - `todayEpochDay()`, `formatEpochDay()`, `rangeStartEpochDay()`

## App Wiring

- Application: `TodoHabitApp`
  - File: `app/src/main/java/com/example/todohabittracker/TodoHabitApp.kt`
  - Creates Room database + repository
- Activity: `MainActivity`
  - File: `app/src/main/java/com/example/todohabittracker/MainActivity.kt`
  - Calls `AppRoot(repository = app.repository)`
- Manifest:
  - File: `app/src/main/AndroidManifest.xml`
  - Has `android:name=".TodoHabitApp"`

## Build / Run Notes (Windows + PowerShell)

If Gradle fails with a `JAVA_HOME is set to an invalid directory` error, set `JAVA_HOME` to a valid JDK 17+.
One easy option on Windows is to use IntelliJ's bundled `jbr`.

Example (current PowerShell session only):

```powershell
$env:JAVA_HOME="C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.1\jbr"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
.\gradlew :app:assembleDebug
```

## Next Steps

1. Today screen: date navigation (prev/next or date picker)
2. Stats screen: move the end date (shift range left/right), add legend/tooltip
3. Calendar screen: highlight today, tighten empty cells UX
4. Add Habit (recurring) model (currently only per-date todos)
5. Add tests + decide Room migration strategy before DB schema changes

