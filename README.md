# StudyMate – a study planner for teenagers

StudyMate is a simple Android app for students aged 13–19 who struggle to keep track of homework, assignments and exam dates. It turns the phone from a distraction into a study assistant.

> Product developed for **Unit 3: Professional Practice** (Pearson BTEC Level 5 HND in Computing) – Nguyen Dang Khoi, BH02893.

## Features

| Feature | What it does |
|---|---|
| **Deadline list** | Add homework, assignments and exams with a subject and a deadline. Open tasks are sorted by the nearest deadline; tasks due within 24 hours are shown in red. Tick a task to complete it, long-press to delete it. |
| **Reminders** | Choose to be reminded 1 hour, 1 day or 2 days before the deadline. A notification appears even if the app is closed. |
| **Focus timer (Pomodoro)** | 25 minutes of focused study followed by a 5-minute break, with a progress ring and a count of today’s sessions. |
| **Weekly progress** | Bar charts of tasks completed and focus minutes for the last 7 days, plus a short summary of the week. |

All data is stored on the phone in a local SQLite database – no account and no internet connection are needed.

## Screenshots

_Add screenshots to `docs/screenshots/` and they will show here._

| Home | New task | Focus timer | Weekly progress |
|---|---|---|---|
| ![](docs/screenshots/home.png) | ![](docs/screenshots/add_task.png) | ![](docs/screenshots/focus.png) | ![](docs/screenshots/progress.png) |

## Technology

- **Language:** Java 11 (Android framework APIs only – no third-party libraries)
- **Android:** minimum Android 8.0 (API 26), target Android 15 (API 35)
- **Storage:** SQLite (`SQLiteOpenHelper`)
- **Reminders:** `AlarmManager` + `BroadcastReceiver` + notification channel
- **Charts and timer ring:** custom `View` classes drawn on a `Canvas`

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
│   ├── RingView.java           – circular progress ring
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
