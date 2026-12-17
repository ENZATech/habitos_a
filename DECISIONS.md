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
