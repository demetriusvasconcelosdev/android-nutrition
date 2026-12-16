# Tabela Nutricional 2.0

Unlock a local nutrition log and track energy totals for saved foods.

## Run locally

Open this directory in Android Studio with JDK 17, Gradle 8.11.1 and Android SDK 35. Sync the project and run the app module on API 26 or later.

Requires a device screen lock. Food entries remain in private preferences. This is a single-module implementation without remote synchronization.

## Project structure

The Android activity owns the screen and events. Meal lives in the domain package and isolates business behavior.

## Verification

Compile the app module with SDK 35 and exercise the screen on a device or emulator.
