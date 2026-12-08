# StudyMate – a study planner for teenagers

StudyMate is a simple Android app for students aged 13–19 who struggle to keep track of homework, assignments and exam dates. It turns the phone from a distraction into a study assistant.

> Product developed for **Unit 3: Professional Practice** (Pearson BTEC Level 5 HND in Computing) – Nguyen Dang Khoi, BH02893.

## Features

| Feature | What it does |
|---|---|
| **Smart deadline list** | Tasks are grouped into *Overdue*, *Today*, *Tomorrow*, *Later* and *Completed*, each with a colour per subject. Filter chips show All / Today / Upcoming / Done. Tap a task to tick it off, long-press to delete. |
| **Today at a glance** | A greeting for the time of day and a summary card with a progress ring: tasks done today, deadlines in the next 24 hours and minutes focused. |
| **Fast task entry** | One-tap subject chips, quick deadlines (Today, Tomorrow, In 3 days, Next week or any date) and a reminder of 1 hour, 1 day or 2 days before. The app tells you exactly when it will remind you. |
| **Reminders** | A notification appears before the deadline, even when the app is closed. |
| **Focus timer (Pomodoro)** | 25 minutes of focus and a 5-minute break, with an animated ring, pause / reset / skip controls, session dots for a 4-session cycle and a gentle vibration at the end. |
| **Weekly progress** | Tasks done, focus time and a day streak, two 7-day bar charts and a short personal insight. |
| **Light and dark mode** | Follows the phone setting and draws edge-to-edge on Android 15/16. |

All data is stored on the phone in a local SQLite database – no account and no internet connection are needed.

## Screenshots

| Home | New task | Focus timer | Weekly progress |
|---|---|---|---|
| ![](docs/screenshots/home.png) | ![](docs/screenshots/add_task.png) | ![](docs/screenshots/focus.png) | ![](docs/screenshots/progress.png) |

_Tested on a Samsung Galaxy A07 (Android 16)._

## Technology

- **Language:** Java 11 (Android framework APIs only – no third-party libraries)
- **Android:** minimum Android 8.0 (API 26), target Android 15 (API 35)
- **Storage:** SQLite (`SQLiteOpenHelper`)
- **Reminders:** `AlarmManager` + `BroadcastReceiver` + notification channel
- **UI:** custom `View` classes drawn on a `Canvas` (charts, progress rings), vector icons, light/dark colour resources and edge-to-edge window insets

## Project structure

```
app/src/main/
├── AndroidManifest.xml
├── java/com/khoi/studymate/
│   ├── MainActivity.java       – home screen and deadline list
│   ├── AddTaskActivity.java    – form to add a task and its reminder
│   ├── FocusActivity.java      – Pomodoro focus timer
│   ├── ProgressActivity.java   – weekly charts and summary
│   ├── Db.java                 – SQLite database (tasks, focus sessions)
│   ├── Task.java               – task model and deadline text
│   ├── Reminders.java          – schedules / cancels reminder alarms
│   ├── ReminderReceiver.java   – shows the reminder notification
│   ├── RingView.java           – animated circular progress ring
│   ├── Ui.java                 – edge-to-edge insets, chips, subject colours
│   ├── Nav.java                – bottom navigation
│   └── WeekChartView.java      – 7-day bar chart
└── res/                        – layouts, colours, styles, launcher icon
```

## Build

The project builds **offline** with only the Android SDK build-tools and a JDK (no Gradle download needed):

```powershell
powershell -ExecutionPolicy Bypass -File build.ps1
```

The signed APK is written to `build/StudyMate.apk`. Install it on a phone with:

```powershell
adb install -r build/StudyMate.apk
```

`build.ps1` uses `ANDROID_HOME` and `JAVA_HOME` if they are set (JDK 17+ and Android SDK platform 35 + build-tools 36 are required).

## Roadmap

- Sync tasks between devices
- Referral links for StudyMate ambassadors
- Vietnamese language option
