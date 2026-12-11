# HisabKitab 360 — Android app

HisabKitab 360 is a native Android personal-finance and small-business bookkeeping app built with Kotlin, Jetpack Compose, Room, and Material 3.

## Included modules

- Home dashboard with income, expense, balance, and Munim mascot insights
- Cashbook with transaction entry and spreadsheet-style browsing
- Udhar Khata for receivables, payables, contacts, and payment history
- Reports and analytics
- Savings goals and bill reminders data models
- Quick-add transaction, voice-entry, and receipt-scanning UI flows
- Persona, language, and currency settings

## Open and run

1. Install the latest stable Android Studio.
2. Extract this project folder.
3. In Android Studio, choose **Open** and select the extracted `HisabKitab360` folder (the folder containing `settings.gradle.kts`).
4. Allow Gradle sync to finish. Android Studio may prompt you to install the Android SDK platform required by this project (compile SDK 36, minor API level 1).
5. Select an Android emulator or connect an Android device with USB debugging enabled.
6. Select the `app` run configuration and press **Run**.

The app uses a local Room database for bookkeeping data. No Gemini API key is required for the currently implemented local Munim assistant logic.

## Build an APK in Android Studio

Use **Build → Build Bundle(s) / APK(s) → Build APK(s)**. The debug APK is normally written to `app/build/outputs/apk/debug/app-debug.apk`.

## Notes

- The project is an Android Studio source project, not an installable APK.
- A successful APK build requires Android Studio/Android SDK and a working Gradle environment.
- The current debug signing configuration expects `debug.keystore` at the project root. If it is absent, remove the custom `signingConfig = signingConfigs.getByName("debugConfig")` line from the `debug` build type and let Android Gradle Plugin use its standard debug signing key.
- Before publishing, configure a private release keystore and review app ID, privacy policy, backup behavior, database migration strategy, and production data handling.
