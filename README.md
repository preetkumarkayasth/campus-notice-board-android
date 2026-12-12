# Campus Notice Board (Android + Firebase)

Android app (**Java**) for *Programming in Mobile Devices* — Staff Graded Assignment 2. Staff publish notices and students read them.

## Features
- **Authentication** — `RegisterActivity` (Firebase email/password with a role spinner), `LoginActivity` (session saved in `SharedPreferences`), `WelcomeActivity` (shows role, logout).
- **Notices** — `NoticeBoardActivity` (publish form for Staff, `RecyclerView` list for everyone), `Notice`, `NoticeAdapter`, stored in **Firebase Realtime Database**.
- **Background notifications** — `NotificationService` posts a periodic notification.
- `NetworkUtils` — connectivity check before Firebase calls.

## Setup (required — Firebase config is not included)
1. Create a Firebase project and add an Android app with package name `com.example.campusnoticeboard`.
2. Enable **Authentication → Email/Password** and **Realtime Database**.
3. Download your own `google-services.json` and place it at `app/google-services.json`. A redacted template is provided as `app/google-services.json.example`.
4. Open the folder in Android Studio, sync Gradle and run (`minSdk 23`, `compileSdk 34`).

`google-services.json` is listed in `.gitignore` so the real file is never committed.

## Folder guide
- Screenshots containing personal student and account details were excluded from this public copy.

## Verification status
The original notes (`docs/ORIGINAL_README.txt`) say the project was written without access to Android Studio, an emulator or a live Firebase project. Build it and run it once with your own Firebase project, and confirm that the screenshots match your real app, before presenting it as tested.

## Contents
```text
06_PMD-Campus-Notice-Board/
├── app/
│   ├── src/
│   │       … (17 files)
│   ├── build.gradle
│   └── google-services.json.example
├── screenshots/
│   ├── earlier-draft/
│   │       … (1 files)
│   ├── firebase_notices_screen.png
│   ├── login_screen.png
│   ├── notice_creation_screen.png
│   ├── notification_screen.png
│   ├── register_screen.png
│   └── welcome_screen.png
├── build.gradle
├── gradle.properties
└── settings.gradle
```

---
*Author: Preetkumar Kayasth · BSc Computer Science coursework*
