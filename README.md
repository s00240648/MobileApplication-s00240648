PlayTest Tracker

An Android app for tracking bugs during game playtesting sessions. Built with Kotlin and Jetpack Compose for the Mobile App Development module.


Features

- Project Management - Create, edit and delete playtesting projects
- Bug Tracking - Log bugs with title, steps to reproduce, severity and status
- Photo Capture - Attach photos to bug reports using CameraX
- Shake to Report - Shake the device to quickly open a new bug report
- Auto Dark Mode - Uses the light sensor to switch between light and dark themes
- Bug Digest - Daily notification summary of open high-severity bugs via WorkManager


Tech Stack

- Kotlin
- Jetpack Compose (Material 3)
- Room Database
- Navigation Compose
- CameraX
- WorkManager
- Android Sensors (Accelerometer, Light)


Architecture

MVVM pattern with Repository layer. Uses an AppContainer for dependency injection following the approach from the Android Basics with Compose course.

Screens

Projects - List of playtesting projects with add/edit/delete
Project Detail - Bug list for a project with severity filter chips
Bug Detail - View bug info, photo, severity and status
Add/Edit Bug - Form to create or update a bug report
Camera - CameraX viewfinder to capture bug screenshots
Settings - Theme mode, shake toggle, digest toggle


Navigation

The app uses a single-activity architecture with Navigation Compose. See the forward and backward app flow diagrams in the Addidtional Workings folder.


Building

1. Open in Android Studio
2. Sync Gradle
3. Run on emulator or device (API 26+)


Testing

Run unit tests with:
./gradlew testDebugUnitTest

Tests cover bug validation, shake detection and light sensor logic.
