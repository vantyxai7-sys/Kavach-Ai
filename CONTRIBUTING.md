# Contributing to Kavach — Family Scam Shield

Thank you for helping strengthen the Human Firewall for families!

## Development Standards

- **Language & UI:** Kotlin exclusively with Jetpack Compose and Material Design 3. Avoid XML layouts unless required by Android platform configuration.
- **Architecture:** Follow MVVM (`ViewModel` + `StateFlow` / `collectAsStateWithLifecycle`) with clear separation across `core/`, `data/`, `domain/`, and `feature/`.
- **Theming & Localization:** Never hardcode hex colors inside Composables—use `MaterialTheme.colorScheme` and `LocalKavachColors`. Keep all user-facing strings localized across English, Hindi (`hi`), and Marathi (`mr`) in `core/i18n/KavachStrings.kt` and `res/values/strings.xml`.
- **Accessibility:**
  - Every `Image` or `IconButton` must have a meaningful `contentDescription` (or `null` only if purely decorative).
  - Enforce a minimum **`48.dp x 48.dp`** interactive touch target on all clickable elements.
  - Add `Modifier.testTag("snake_case_name")` to primary interactive controls.
- **Privacy & Play Policy:**
  - Never add broad or restricted permissions (`READ_SMS`, `READ_CALL_LOG`, `CALL_PHONE`, `READ_CONTACTS`, `READ_MEDIA_IMAGES`, `QUERY_ALL_PACKAGES`).
  - Keep `RECORD_AUDIO` strictly optional and requested at runtime only when the user taps the Emergency Voice microphone button.
  - Never upload or persist raw user messages, OTPs, or screenshots to Cloud Firestore by default.
  - Do not commit `.env`, `local.properties`, keystores (`.jks`, `debug.keystore`), or private credentials.
- **Honest Messaging:** Never claim Kavach guarantees a message/link/caller is "100% safe" or that Kavach is affiliated with any government agency or bank.

## Before Opening a Pull Request

1. Keep files focused and modular (ideally under 500 lines).
2. Add or update unit tests in `app/src/test/java/com/example/KavachUnitTests.kt` and Compose UI tests in `app/src/test/java/com/example/ExampleRobolectricTest.kt`.
3. Run the local JVM test suite and confirm everything passes:
   ```bash
   ./gradlew :app:testDebugUnitTest --console=plain
   ```
4. If modifying `firestore.rules`, validate rule changes against the Firestore Emulator test suite (`firestore.test.js`).
