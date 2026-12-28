# Staffroom

An Android app for running the staff side of a university: leave requests that go through two approvals, payroll, a staff news feed, an employee directory and forms that admins build themselves. Built with Kotlin, Jetpack Compose and Room, with all data stored on the device.

Each user has one of four roles, and the app shows them different screens and actions:

- **Employee:** apply for leave and follow its status, fill in admission and payroll forms, read and react to news, search the employee directory.
- **HOD:** gives the first approval on leave requests and forwards them to the Dean.
- **Dean:** gives the final approval on leave, approves or rejects payroll one by one or all at once behind a PIN, posts news and manages employee profiles.
- **Acads admin:** builds the admission and payroll forms (text, number, date and dropdown fields), posts news and manages employee profiles.

Other features:

- A news feed with search, images, rich text, likes and dislikes, and threaded comments.
- An employee directory with search and filters by role and department. Employees cannot see each other's salaries.
- Employees are told at the bottom of the screen when a leave request is approved.

I built this with a teammate ([abhi-yeet](https://github.com/abhi-yeet)) for the Design and Analysis of Software Systems course at IIIT Hyderabad (Spring 2026). My part: the dashboard, the news feed (images, reactions, comments), role-based access, the employee profile fields, and most of the bug fixing after the first version.

## Setup

You need Android Studio with JDK 17 and an Android SDK for API 35. The app runs on Android 8.0 (API 26) and newer.

1. Clone the repo and open the folder in Android Studio.
2. Let Gradle sync.
3. Run the `app` configuration on an emulator or a phone.

From the command line:

```bash
./gradlew assembleDebug        # APK in app/build/outputs/apk/debug/
./gradlew installDebug         # install on a connected device
```

The database is filled with demo data on first launch. Demo accounts (password `password123` for all):

| Role | Email |
|---|---|
| Employee | employee@ims.com |
| HOD | hod@ims.com |
| Dean | dean@ims.com |
| Acads admin | admin@ims.com |

## Code layout

The app follows MVVM: screen, then ViewModel, then DAO, then the Room database.

```
app/src/main/java/com/ims/app/
  data/            Room database, DAOs and entities (users, leave, payroll, news, comments, reactions, forms)
  viewmodel/       one ViewModel per feature (auth, dashboard, leave, payroll, news, comments, forms, directory)
  ui/screens/      the 12 Compose screens
  ui/components/   form renderer, rich-text editor, status chips
  ui/navigation/   routes
```

## Design documents

- [UML class diagrams, sequence diagrams and state diagram](docs/uml-and-sequence-diagrams.pdf)
- [Design choices and usability principles](docs/design-and-usability.pdf)
- [Codebase guide](docs/codebase-guide.pdf)
