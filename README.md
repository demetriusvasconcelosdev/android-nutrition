# Tabela Nutricional 2.0

Unlock a local nutrition log and track energy totals for saved foods.

## Run locally

Open this directory in Android Studio with JDK 17, Gradle 8.11.1 and Android SDK 35. Sync the project and run the app module on API 26 or later.

Requires a device screen lock. Food entries remain in private preferences. This is a single-module implementation without remote synchronization.

## Project structure

Meal validates food names and energy values. MealLog owns the preference format. The activity presents the log after device credential confirmation. Android 11 and later use BiometricPrompt. Android 8–10 use the Keyguard compatibility path.

## Verification

Compile with SDK 35 and verify cancellation and successful unlock on both sides of API 30. Add a meal, reopen the app and confirm the saved total.

<!-- fluxo -->
## Fluxo da aplicação

A tabela começa bloqueada. O teste simulou o retorno de sucesso da confirmação de credenciais do Android. Ao salvar Banana com 90 kcal, a lista e a soma foram atualizadas.

_Capturas da Activity com Robolectric em modo gráfico nativo, API 34._

| Tabela bloqueada | Registro alimentar e total de energia |
| --- | --- |
| <img src="docs/fluxo/1.png" width="310" alt="Tabela bloqueada"> | <img src="docs/fluxo/2.png" width="310" alt="Registro alimentar e total de energia"> |
<!-- /fluxo -->
