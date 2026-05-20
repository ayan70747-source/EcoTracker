# EcoTrack — Personal Sustainability Assistant

EcoTrack is an Android app that helps users track their daily carbon footprint by logging
**transport, diet and energy** use, visualises their impact on a rich dashboard, and keeps them
motivated with gamified **Green Challenges**, achievements, streaks and weekly goals.

This is the implementation of the CS6051 project proposal (Student ID 22079479).

## Feature highlights

- **Activity logging** — log transport (km), diet (meals) and energy (kWh); CO2 is calculated
  automatically with a live preview as you type. Edit any log, or delete with **undo**.
- **Sustainability dashboard** — today/this-week totals, an **animated weekly-goal progress
  ring**, a **weekly bar chart**, a **category donut chart**, and a category breakdown.
- **Gamification** — **Eco-Points**, **Levels** (Seedling → Forest Guardian), a daily **logging
  streak**, and an **Achievements** screen with unlockable badges.
- **Green Challenges** — complete challenges (confirmed via an AlertDialog) to bank CO2 savings.
- **Smart Insights** — a context-aware tip generated from your own weekly data.
- **Real-world equivalencies** — your footprint expressed as trees, km driven, phone charges, etc.
- **Weekly goal** — set a target and track progress against it.
- **Settings (DataStore)** — name, theme (System/Light/Dark), Material You toggle, weekly goal,
  daily reminder toggle, **CSV export**, and clear-data.
- **Daily reminder notification** — scheduled with **WorkManager** (7 PM).
- **First-run onboarding** — collects name + weekly goal.

## Tech stack

| Concern | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3 / Material You dynamic colour) |
| Architecture | MVVM (UI → ViewModel → Repository → data sources) |
| Relational persistence | Room (SQLite) — activity logs & challenges |
| Key/value persistence | Jetpack DataStore (Preferences) — user settings |
| Background work | WorkManager — daily reminder notification |
| Navigation | Navigation Compose (bottom bar + top app bar) |
| Async | Kotlin Coroutines + Flow / StateFlow |
| Charts | Custom `Canvas` drawing (no third-party chart library) |
| File sharing | FileProvider + ACTION_SEND (CSV export) |
| Dependency injection | Manual `AppContainer` owned by the `Application` |

## Architecture overview

```
ui/ (Compose screens + ViewModels)
  ├─ home/         Dashboard (greeting, goal ring, charts, insights, equivalencies)
  ├─ logs/         Activity list (edit/undo) + Add/Edit form (picker, dropdown, date picker)
  ├─ challenges/   Green Challenges with AlertDialog confirmation
  ├─ achievements/ Levels, points, streak and badge grid
  ├─ settings/     DataStore-backed settings, CSV export, theme, reminders
  ├─ onboarding/   First-run name + goal
  ├─ navigation/   Scaffold (top app bar + bottom bar) + NavHost
  └─ components/   Reusable charts (bar, donut, progress ring) + category visuals
data/ (model layer)
  ├─ ActivityLog / Challenge          Room @Entity tables
  ├─ ActivityLogDao / ChallengeDao    Room DAOs (Flow-based)
  ├─ EcoTrackDatabase                 RoomDatabase
  ├─ *Repository                      Single source of truth for the UI layer
  ├─ SettingsRepository               DataStore Preferences
  ├─ CarbonCalculator                 Domain logic: activity → kg CO2
  ├─ EquivalenciesCalculator          kg CO2 → relatable comparisons
  ├─ InsightGenerator                 context-aware weekly tip
  └─ gamification/Gamification        points, levels, streak, achievements (pure logic)
work/ReminderWorker + ReminderScheduler   WorkManager daily notification
di/AppContainer                       Builds DB, DataStore and repositories
util/DateUtils, CsvExporter           Date bucketing + CSV/share intent
```

The three bottom-navigation destinations match the proposal: **Home, Logs and Challenges**.
Achievements and Settings are reached from the top app bar.

## How to open and run

1. Open **Android Studio** → *Open* → select this `EcoTracker` folder.
2. Let Gradle sync finish (it downloads the dependencies in `gradle/libs.versions.toml`).
3. Pick an emulator or a device (min SDK 24, Android 7.0+).
4. Press **Run ▶**.

On first launch you'll see a short onboarding screen. Use the **Logs** tab and the **+** button to
add an activity — the dashboard, charts, points and streak update automatically.

## Tests

JVM unit tests live in `app/src/test/java/...`:
- `CarbonCalculatorTest` — emission maths and validation
- `GamificationCalculatorTest` — points, levels, streaks, achievements
- `EquivalenciesCalculatorTest` — real-world comparisons

Run with `./gradlew test` or from Android Studio.

## Carbon emission factors

Approximate averages based on UK DEFRA 2023 conversion factors (e.g. petrol car
0.171 kg CO2/km, grid electricity 0.233 kg CO2/kWh). See `data/CarbonCalculator.kt`.
