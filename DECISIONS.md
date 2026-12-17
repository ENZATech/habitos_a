# HabitOS Architecture & Build Decisions

## Phase 0: Skeleton and CI

- **Package & Namespace (`com.enzatech.habitos`)**: `PLAN.md` lists `com.enzatech.HabitOS` with "(change if you like)", while the repository directory skeleton was initialized with lowercase `com/enzatech/habitos`. Chose `com.enzatech.habitos` for `namespace` and `applicationId` to match the existing directory tree and standard Kotlin/Android lowercase package naming.
- **Version Catalog (`gradle/libs.versions.toml`)**:
  - `agp = "8.13.2"` and Gradle `8.13` (fixed in `PLAN.md` Part 3).
  - `kotlin = "2.3.21"` (latest stable Kotlin 2.3.x bug-fix release; AGP 8.13.2 officially supports Kotlin 2.3).
  - `composeBom = "2026.06.01"` (latest Compose BOM supporting `compileSdk = 36` and AGP `8.13.2`; `2026.08.00`+ requires `compileSdk = 37` and AGP `9.1+`).
  - `coreKtx = "1.18.0"`, `activityCompose = "1.13.0"`, `junit = "4.13.2"`.
- **Adaptive Icon**: Used vector drawables (`ic_launcher_background.xml` in `#4F5FC9` and `ic_launcher_foreground.xml` white checkmark) with `mipmap-anydpi-v26` adaptive icon XMLs (`minSdk = 26`, so adaptive icons are supported on all target devices without legacy bitmap densities).
- **Manifest Permissions**: Kept Phase 0 manifest minimal (launcher `MainActivity` only; no `INTERNET` permission). Notification/alarm/boot permissions (`POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `VIBRATE`) will be added in Phase 7 alongside `ReminderScheduler` and `BootReceiver`.

## Phase 1: Theme, Shared Components, Navigation

- **Dependencies (`gradle/libs.versions.toml`)**:
  - `navigationCompose = "2.9.8"` (latest `2.9.x` release supporting `compileSdk = 36` and AGP `8.13.2`; `2.10.x` requires `compileSdk = 37` and AGP `9.2.0`).
  - `lifecycle = "2.10.0"` (`lifecycle-runtime-compose`, `lifecycle-viewmodel-compose`).
  - `androidx.compose.material:material-icons-extended` managed by Compose BOM `2026.06.01` (`1.7.8`).
- **No-Red Material 3 Error Mapping (`ui/theme/Theme.kt`)**: Material 3 default `lightColorScheme` / `darkColorScheme` maps `error` slots to red. Overrode `error`, `onError`, `errorContainer`, and `onErrorContainer` to warm amber tones (`warning`) in both themes to honour "Never use red anywhere."
- **Life-Area Chip Text in Dark Mode (`ui/theme/Color.kt`)**: `PLAN.md` Part 6 gives light chip fills and light chip text shades for the 6 seeded life areas and states dark mode uses a light shade. Mapped the 6 seeded accents to their soft light fill tints in dark mode (and dark shades in light mode) on top of the 18%-opacity accent chip background so contrast stays well above 4.5:1.
- **Me Tab Screen Location (`ui/rewards/MeScreen.kt`)**: Part 4 lists `ui/rewards` and `ui/settings` while Phase 10 hosts Rewards inside the Me tab. Placed `MeScreen` in `ui/rewards/` so Rewards and Settings integrate naturally without creating an extra unreferenced package.

## Phase 2: Data Layer

- **Dependencies (`gradle/libs.versions.toml`)**: Added `ksp = "2.3.16"`, `room = "2.8.5"`, `datastore = "1.3.0"`, and `coroutines = "1.11.0"`.
- **Room Schema Export (`app/build.gradle.kts`)**: Passed `room.schemaLocation` via `ksp { arg("room.schemaLocation", "$projectDir/schemas") }` rather than adding the Room Gradle plugin to keep the plugin set strictly aligned with `PLAN.md` Part 3.
- **Life-Area Seeding (`AppDatabase.seedCallback`)**: Seeded the six default areas synchronously inside `RoomDatabase.Callback.onCreate` via `SQLiteDatabase.insert` so initial queries immediately observe seeded areas without coroutine race conditions.
- **Subtask Hierarchy (`TaskDao`)**: Top-level day/inbox/rollover queries filter `parentTaskId IS NULL`, while subtasks are observed via `observeSubtasks(parentTaskId)`. Deleting a parent task also deletes its direct subtasks (`WHERE id = :taskId OR parentTaskId = :taskId`) without cascading across unrelated queries.
- **Database Creation on Launch (`HabitOSApp`)**: Triggers a background `Dispatchers.IO` read (`container.areaRepository.getAreas()`) in `Application.onCreate` so SQLite creation and seeding run immediately without blocking the main thread.

## Phase 3: Inbox and Task Editor

- **Speech Recognizer Visibility (`AndroidManifest.xml`)**: Added `<queries>` for `android.speech.action.RECOGNIZE_SPEECH` so `resolveActivity` detects installed speech recognizers reliably on Android 11+ (`targetSdk = 36`), hiding the mic button only when no recognizer exists.
- **Keep Keyboard Open on Capture (`InboxCaptureBar.kt`)**: Configured `ImeAction.Send` + `onPreviewKeyEvent(Key.Enter)` without calling `defaultKeyboardAction`, refocusing the input and keeping the software keyboard visible for rapid brain-dump capture.
- **No-Red Swipe Backgrounds (`InboxTaskRow.kt`)**: Used soft `success` tint for swipe right ("Do today") and soft `warning` tint for swipe left ("Delete") to adhere strictly to "Never use red anywhere."
- **Task Status Transitions in Editor (`TaskEditorState.kt`)**: Scheduling an uncompleted task sets `status = PLANNED`; clearing its date clears `startMinute` and `isBig3` and returns `status = INBOX`. Picking a start time or starring Big 3 while unscheduled defaults the date to today.
- **Reusable Task Editor (`ui/components/taskeditor/`)**: Shared state model, reducer, pickers, subtasks editor, and modal sheet built for reuse in Phase 4 (Today) and Phase 5 (Plan).

## Phase 4: Today Screen

- **XP Reward Hook (`domain/XpHook.kt`)**: Added `TaskCompletionHook` interface with `NoOpTaskCompletionHook` in `AppContainer` so Phase 10 can plug in XP and streak awards on task completion without modifying `TodayViewModel`.
- **Now / Next / Later Selection (`TodaySectionPlanner.kt`)**: `Now` picks the earliest unfinished timed block covering the current minute, falling back to the first unfinished Big 3 task; `Next` picks the earliest upcoming unfinished scheduled block (`startMinute > currentMinuteOfDay`); `Later` holds all remaining non-skipped tasks for today (collapsed by default).
- **Timeline Unscheduled & Overlap Handling (`TimelineLayoutCalculator.kt`, `DayTimeline.kt`)**: Placed the reusable `06:00–23:00` (`64dp/hr`) timeline in `ui/components/timeline/` with column splitting for overlapping blocks and a top unscheduled-time chip strip so tasks scheduled for today without a start time remain visible and tappable in Timeline mode.
- **Pending Focus & Routine Launch (`TodayScreen.kt`)**: Tapping Start on a Big 3 card or Run on a Routine card shows a gentle pending-feature snackbar until Phases 6 (`focus/{taskId}`) and 8 (routine runner) wire those destinations.

## Phase 5: Plan Tab

- **Week Strip Pager (`PlanWeekStrip.kt`)**: Used `HorizontalPager` anchored at page 500 (1001-page range, Monday–Sunday per page) and observed a 3-week range (`weekStart - 7` to `weekStart + 13`) so task dots on neighboring weeks render immediately during swipes.
- **Unscheduled Section in Plan (`DayTimeline.kt`, `AreaChip.kt`)**: Reused `DayTimeline` from Phase 4 with optional `combinedClickable` long-press support on both timed blocks and unscheduled-time chips so every task on a planned day can be edited or moved via the long-press menu.
- **Next Free Slot (`NextFreeSlotFinder.kt`)**: Searches 5-minute aligned slots starting from `now` (if target is today) or `06:00` (if future day) up to `23:00`, ignoring `DONE` / `SKIPPED` tasks and the task being moved, and spilling cleanly into subsequent days (`06:00`) up to 14 days ahead if the current day has no remaining gap.
- **Move to Tomorrow (`PlanViewModel.kt`)**: Moves the task to `LocalDate.now().plusDays(1)` as `PLANNED` while preserving its `startMinute` (if set).

## Phase 6: Focus Mode

- **Session Persistence & Restore (`FocusViewModel.kt`, `FocusTimerCalculator.kt`)**: Stored `activeSessionId` and `isBreak` in `SavedStateHandle` backed by Room `FocusSessionEntity` (`endAtMillis` when `RUNNING`, `remainingMsWhenPaused` when `PAUSED`). Restoring after rotation or process death reads from Room and computes remaining time strictly from `System.currentTimeMillis()`.
- **Reusable Timer Ring (`FocusTimerRing.kt`)**: Built in `ui/components/` so Phase 8 Routine runner can reuse the exact `12dp` primary-on-track Canvas ring.
- **Done vs. Finish Screen (`FocusViewModel.kt`)**: Pressing `Done` mid-timer marks both the task (triggering `TaskCompletionHook`) and session `DONE` and navigates back; letting the timer reach `00:00` transitions the session to `DONE`, invokes `FocusCompletionHook`, and shows `'Nice. X minutes done.'` with `'Take a 5-minute break'` and `'Next task'`.
- **Stuck? Make it smaller (`FocusStuckSheet.kt`)**: Selecting a built-in suggestion (`2` or `5` min) or typing a custom step (`3` min) marks the active session `ABANDONED`, inserts a subtask linked to the root parent task, and navigates into focus on the new subtask.

## Phase 7: Reminders and Notifications

- **Automatic Reminder Sync (`TaskRepository.kt`, `AppContainer.kt`)**: Wired `onTaskChanged` / `onTaskDeleted` callbacks in `TaskRepository` to `ReminderScheduler` so every task creation, edit, reschedule, completion, or deletion updates `AlarmManager` consistently without circular dependencies.
- **Lead & Wrap-Up Edge Cases (`ReminderTimes.kt`)**: `LEAD` is skipped if `reminderLeadMin + travelMin == 0` so it never duplicates `START`, and `WRAP_UP` (`end - 10 min`) is omitted when `durationMin <= 10`.
- **Nudge Check (`ReminderReceiver.kt`)**: Before posting a `NUDGE`, verifies the task is still `PLANNED` and checks `FocusSessionDao.hasSessionForTaskSince` from midnight of the current day so starting focus suppresses the nudge.
- **Focus Finish Notification (`ReminderScheduler.kt`, `FocusViewModel.kt`)**: Scheduled a `focus`-channel alarm at `endAtMillis` on start/resume/`+5 min` and cancelled it on pause, Done, or smaller-step switch so focus completion alerts fire even when the app is backgrounded.
- **Notification Permission Rationale (`NotificationPermissionHost.kt`)**: Hosted once at `HabitOSNavHost` and triggered via `AppContainer` the first time any task with `reminderEnabled = true` is saved on API 33+.

## Phase 8: Routines

- **Empty State Templates (`RoutineEmptyTemplatesState.kt`, `RoutineReminderTimes.kt`)**: Morning (`Drink water`, `Wash up`, `Breakfast`, `Plan the day` 5 min) and Night (`Pack bag`, `Phone on charger`, `Brush teeth`) templates prefill all 7 days, `isEssential = true`, `startMinute = null` (so alarms only start if user chooses a start time), and match the seeded `Health` / `Rest` areas.
- **Routine START Reminder (`RoutineReminderTimes.kt`, `ReminderScheduler.kt`, `ReminderReceiver.kt`)**: Routines with a `startMinute` schedule their next active weekday occurrence through `ReminderScheduler` and automatically schedule the following weekday occurrence when fired.
- **Routine Runner Progress & Skip (`RoutineRunViewModel.kt`)**: Both `Done step` and `Skip` record the step ID in `RoutineLogEntity.completedStepIds` so leaving mid-routine resumes cleanly on the next unhandled step. Completing the final step marks `finished = true` and triggers `RoutineCompletionHook` (for Phase 10 XP). Re-launching an already-finished routine on the same day starts fresh from step 1.

## Phase 9: Recovery Tools

- **Quiet Rollover (`RolloverUseCase.kt`, `RolloverWorker.kt`, `HabitOSApp.kt`)**: `RolloverUseCase` runs on app launch and via a daily WorkManager `PeriodicWorkRequest` (`WorkScheduler`). Past-due top-level `PLANNED` tasks move to today, clear `startMinute`, increment `rolledOverCount`, and refresh reminders without overdue styling or red indicators.
- **Keeps Moving Chip (`TodayTaskCard.kt`, `TodayRecoverySheets.kt`, `TodayViewModel.kt`)**: Tasks with `rolledOverCount >= 3` display a soft amber `Keeps moving` chip offering `Make it smaller` (opens `FocusStuckSheet` and creates + launches a 2–5 min subtask in Focus), `Pick a fixed time` (`TaskTimePickerDialog`), or `Drop it` (marks `SKIPPED` quietly).
- **Bad Day Mode (`BadDayPlanner.kt`, `TodayHeader.kt`, `TodayViewModel.kt`)**: Tapping `Rough day?` opens `BadDayConfirmSheet`, keeps up to 3 top tasks (`Big 3` first, then earliest by time) plus `isEssential` routines for today, moves excess planned tasks to tomorrow (cancelling their today alarms), persists `StatsStore.badDayEpochDay`, and shows `Gentle day on. Finishing one thing counts.` with a `Show all` exit option.
- **Weekly Reset (`WeeklyResetWorker.kt`, `WeeklyResetScreen.kt`, `WeeklyResetViewModel.kt`)**: A WorkManager weekly notification timed for Sunday 18:00 local time deep-links to `WeeklyResetScreen` (also reachable from the `PlanWeekStrip` header `Weekly reset` chip), summarizing `This week: X done`, triaging still-open tasks (`Keep for next week` / `Drop`), and picking up to 3 Big 3 tasks for Monday.

## Phase 10: Gentle Rewards + Me Tab

- **Rewards Coordinator (`RewardsCoordinator.kt`, `AppContainer.kt`)**: Replaced the no-op completion hooks with `RewardsCoordinator`, guarded by a `Mutex` so concurrent completions (e.g., finishing Focus while marking a task Done) serialize cleanly when updating `StatsStore`. Task completion awards `+10 XP` (`+20 XP` for Big 3) and marks the day successful; routine completion awards `+25 XP` and marks the day successful; focus session completion awards `+15 XP` without counting alone toward streak success.
- **Across-Midnight Streak Sync (`StreakCalculator.kt`, `StatsStore.kt`, `HabitOSApp.kt`, `RolloverWorker.kt`)**: Added bounded `frozenEpochDays` and `freshStartEpochDay` in `StatsStore` so evaluating missed days day-by-day is idempotent across midnight, silently spends freeze tokens without double-charging on repeated app opens, awards 1 freeze token at streak multiples of 7 (capped at 3), and displays `"Fresh start. Day 1 is today."` on a reset.
- **Celebration States (`TodayViewModel.kt`, `TodayListContent.kt`, `MeScreen.kt`)**: Restricted Today confetti bursts strictly to Big 3 task completions (`completed.isBig3`), added an `"All done for today"` card when all Today tasks finish (or scheduled routines finish on a task-free day), and built the `Me` tab showing Level, XP progress bar, streak, freeze tokens, 7-day completion/freeze dots derived reactively from Room + `StatsStore`, and all 5 achievements.

## Phase 11: Settings and Reliability

- **Accent Presets & Immediate Theme Application (`Color.kt`, `Theme.kt`, `MainActivity.kt`)**: Added 6 WCAG-friendly light/dark accent pairs (`INDIGO`, `TEAL`, `ROSE`, `AMBER`, `SAGE`, `SLATE`) applied through `HabitOSTheme` directly from `SettingsStore.settings` in `MainActivity`, keeping Material 3 `primaryContainer` and system bar styles aligned with the selected theme mode.
- **Settings Navigation & Immediate Lead Resync (`HabitOSNavHost.kt`, `MeScreen.kt`, `SettingsViewModel.kt`)**: Placed the Settings entry in the `Me` header and navigated to full-screen `SETTINGS_ROUTE`; updating `reminderLeadMin` immediately reschedules all upcoming reminders via `ReminderScheduler.rescheduleAllFuture()`.
- **Transactional JSON Backup (`BackupModels.kt`, `BackupManager.kt`)**: Used `kotlinx-serialization-json` (`1.13.0`) with `@Serializable` DTOs covering all 6 Room tables plus `UserSettings` and `UserStats`. Import parses/validates first, prompts for confirmation with task/routine counts, cancels pre-import alarms, swaps all tables inside a single `AppDatabase.withTransaction` block (deleting child tables before parents), restores DataStore preferences, and reschedules future reminders.
- **Battery Optimization Intent (`SystemReliabilityHelper.kt`)**: Opens `Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS` directly without adding `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, preserving the calm permission footprint alongside exact-alarm and notification settings links and OEM guidance.

## Phase 12: Polish and Release

- **Custom Adaptive Icon Preserved (`ic_launcher.xml`, `ic_launcher_round.xml`, `PLAN.md`)**: Kept the user-provided `ic_launcher_background.xml` and `ic_launcher_foreground.xml` untouched, added `<monochrome android:drawable="@drawable/ic_launcher_foreground" />` for Android 13+ themed icons, verified `AndroidManifest.xml` mipmap attributes with no conflicting legacy PNG/WebP icons, and updated `PLAN.md` Phase 12 step 1 accordingly.
- **Zero-Flash First-Run Onboarding (`OnboardingScreen.kt`, `OnboardingViewModel.kt`, `MainActivity.kt`)**: Collected `SettingsStore.settings` with `null` initial value in `MainActivity` so returning users never see a one-frame onboarding flash before DataStore loads. First-run users see 3 scrollable `HorizontalPager` slides (`Capture`, `Plan`, `Start small`) with a `Skip` button, followed by a `POST_NOTIFICATIONS` permission prompt on API 33+.
- **Accessibility, Empty States, & Performance (`InboxScreen.kt`, `TodayHeader.kt`, `TodayScreen.kt`, `TodayRoutinesSection.kt`, `RoutineListCard.kt`, `HabitOSBottomBar.kt`, `DayTimeline.kt`)**: Wrapped Inbox's empty state in a vertical scroll container and added a gentle timeline hint on empty Today timelines, switched squeezed header/metadata rows to `FlowRow` for 200% font-scale resilience, added `TextOverflow.Ellipsis` alongside existing tab `contentDescription`s in the bottom bar, and added `key(...)` guards for non-lazy repeated task/routine/timeline lists.
