# Tabela Nutricional 2.0

Unlock a local nutrition log and track energy totals for saved foods.

## Run locally

Open this directory in Android Studio with JDK 17, Gradle 8.11.1 and Android SDK 35. Sync the project and run the app module on API 26 or later.

Requires a device screen lock. Food entries remain in private preferences. This is a single-module implementation without remote synchronization.

## Project structure

Meal validates food names and energy values. MealLog owns the preference format. The activity presents the log after device credential confirmation. Android 11 and later use BiometricPrompt. Android 8–10 use the Keyguard compatibility path.

## Verification

Compile with SDK 35 and verify cancellation and successful unlock on both sides of API 30. Add a meal, reopen the app and confirm the saved total.
