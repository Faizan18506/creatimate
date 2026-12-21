# Creatimate · Android

A Kotlin Android app exploring AI-assisted features with XML layouts. The project combines a fragment-based interface, a network layer, local storage and advertising integration.

## Code map

| Area | Source | What to inspect |
| --- | --- | --- |
| App entry | [MainActivity](app/src/main/java/com/ahelps/app/MainActivity.kt) · [BaseFragment](app/src/main/java/com/ahelps/app/BaseFragment.kt) | Activity and fragment setup |
| Interface | [UI](app/src/main/java/com/ahelps/app/ui) · [Resources](app/src/main/res) | Screen logic and XML layouts |
| Network | [API](app/src/main/java/com/ahelps/app/api) · [Models](app/src/main/java/com/ahelps/app/model) | Request definitions and data models |
| Storage | [Database](app/src/main/java/com/ahelps/app/db) | Local persistence with Room |
| Monetization | [Ads](app/src/main/java/com/ahelps/app/ads) | Advertising integration |

## Local setup

Open the project in Android Studio with SDK 35 installed. The [app module](app/build.gradle) sets a minimum of API 24 and targets API 34. Use development Firebase configuration and test services for network features. Use test ads and billing test accounts during development.

```sh
bash gradlew :app:assembleDebug
bash gradlew :app:testDebugUnitTest
```

## Suggested checks

Compare the UI during a successful request, an offline request and a retry. Rotate the device while a request is running and verify that the screen restores its state. Inspect the database before and after reopening the app to see which records persist.
