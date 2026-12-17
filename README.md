# HabitOS

**HabitOS** is an offline-only, ADHD-friendly Android planner built with Kotlin, Jetpack Compose, and Material 3. It helps one person capture thoughts quickly, anchor priorities on a visible daily timeline, start focus sessions without overwhelm, and recover gently when plans change.

> Your data never leaves your phone — zero accounts, zero network requests, zero `INTERNET` permission.

## Features

- **Inbox (2-tap capture)**: Capture tasks fast via keyboard or offline speech input, swipe right to plan for today, or swipe left to delete with Undo.
- **Today (Big 3, Now/Next/Later & Timeline)**: Focus on at most three Big 3 tasks, switch between List and 06:00–23:00 Timeline views with a moving coral "now" line, and break down stuck or frequently postponed tasks (`Keeps moving`) into 2–5 minute steps.
- **Plan**: Swipeable 7-day week strip, day timeline with overlap layout, long-press rescheduling (`Move to tomorrow`, `Move to next free slot`), and direct link to Weekly Reset.
- **Focus mode**: Full-screen countdown ring with `+5 min`, `Pause/Resume`, `'I'm stuck'` micro-step splitter, 5-minute break timer, and state restoration across pause and rotation.
- **Routines**: Reusable step-by-step routines (`Morning` and `Night` templates included), optional weekday reminders, and resumable runner.
- **Recovery tools**: Quiet daily rollover at startup and via WorkManager (no overdue red lists), `Rough day?` Bad Day mode keeping up to 3 essentials + essential routines, and a Sunday 18:00 Weekly Reset flow.
- **Gentle rewards & Me tab**: XP (+10 task, +20 Big 3, +15 focus, +25 routine), levels (`1 + xp / 200`), streaks with automatic freeze tokens (earned every 7 streak days, up to 3), 7-day activity dots, and 5 milestones.
- **Settings & backup**: System/Light/Dark themes, 6 accent presets, adjustable time buffer (`1.0x–2.0x`), default reminder lead time, Reliable Reminders system links, and full-database + preferences JSON Export/Import via Android Storage Access Framework.
- **First-run onboarding**: 3 calm intro slides (`Capture`, `Plan`, `Start small`) with Skip and notification permission request.

## Tech Stack

- **Language & Build**: Kotlin 2.3, Android Gradle Plugin `8.13.2`, Gradle `8.13`, JDK 17 (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`).
- **UI**: Jetpack Compose + Material 3 (`Compose BOM 2026.06.01`).
- **Architecture**: Single Activity (`MainActivity`), MVVM + `StateFlow`, manual `AppContainer`.
- **Persistence & Background**: Room (KSP, `exportSchema = true`), Preferences DataStore, WorkManager (`2.12.0`), `AlarmManager`, `kotlinx-serialization-json` (`1.13.0`).

## How to Build

### Option 1: GitHub Actions (Recommended)

Every push to `main` (and pull request) runs `.github/workflows/build-apk.yml` on `ubuntu-latest`:

```bash
./gradlew testDebugUnitTest --stacktrace
./gradlew assembleDebug --stacktrace
```

### Option 2: Local Build (Android Studio / CLI)

Requires JDK 17 and the Android SDK (`compileSdk 36`).

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The generated debug APK is written to:

`app/build/outputs/apk/debug/app-debug.apk`

All builds use the committed fixed `app/debug.keystore` so later APK builds install smoothly over earlier installs while preserving your existing data.

## How to Install the APK

1. Open the GitHub repository **Actions** tab and click the latest green **Build APK** run.
2. Scroll to **Artifacts** and download **`HabitOS-debug-apk`**.
3. Unzip the archive on your computer or phone and transfer the `.apk` file to your Android phone.
4. Open the `.apk` file on your phone and allow **"Install unknown apps"** for your file manager if prompted.
5. *(Recommended for Xiaomi / Redmi / Oppo / Vivo devices)* Open **Me -> Settings -> Reliable reminders** inside HabitOS to grant Exact Alarms and set Battery optimization to **Unrestricted / No restrictions** and enable **Autostart** in Android app settings.
