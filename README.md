# Kavach — Family Scam Shield

**Pause. Check. Stay Safe.** — *The Human Firewall.*

**Kavach** is a native Android digital safety companion built with **Kotlin** and **Jetpack Compose** for everyday smartphone users and Indian families. It helps users pause, recognize fraud warning patterns, verify independently, and act calmly during suspected cyber-fraud incidents—while staying **local-first** and **privacy-by-default**.

> **Important Disclaimer:** Kavach is an independent educational and decision-support application. It is **not** affiliated with the Government of India, I4C, RBI, cyber police, or any bank. Automated checks highlight potential warning patterns only and can never guarantee that any message, link, caller, or sender is 100% genuine or safe.

---

## Table of Contents

- [Key Features](#key-features)
- [Architecture & Project Structure](#architecture--project-structure)
- [Tech Stack](#tech-stack)
- [Privacy, Security & Permissions](#privacy-security--permissions)
- [Firebase Configuration & Security Rules](#firebase-configuration--security-rules)
- [Getting Started](#getting-started)
- [Testing](#testing)
- [Release Build & Play Store Readiness](#release-build--play-store-readiness)
- [Apple App Store (iOS) Note](#apple-app-store-ios-note)
- [Documentation](#documentation)

---

## Key Features

### Scam Detection & Inspection (Offline-First)
- **Message Checker:** Instant on-device deterministic analysis for SMS, WhatsApp, email, and chat messages across **English, Hinglish, Hindi (Devanagari), and Marathi (Devanagari)**. Raw message content stays on the device and is not stored in Firestore by default.
- **Scam DNA Breakdown:** Visual breakdown of each matched indicator (OTP/PIN requests, fake KYC/account-block threats, digital-arrest intimidation, APK/remote-access requests, secrecy pressure, urgent payments, lottery claims, authority impersonation, embedded links) with exact excerpts, why it is suspicious, what to verify, and what to avoid.
- **Consent-Gated Gemini AI Explainer:** Optional plain-language explanation powered by **Gemini via Firebase AI Logic + App Check** (`gemini-4-carbon` with `ThinkingLevel.HIGH` and automatic transient failover to `gemini-3.5-flash-lite` with `ThinkingLevel.MINIMAL`). Explicitly asks for user consent before sending text, sanitizes output, and never downgrades `STRONG_WARNING_SIGNS` to `NO_OBVIOUS_WARNING_SIGNS`.
- **Screenshot Intelligence (On-Device OCR):** Uses Android's zero-permission Photo Picker or incoming `image/*` Share Sheet intents with **ML Kit Text Recognition** (Latin & Devanagari), including memory-safe bitmap downsampling (max 1600px) and EXIF rotation handling.
- **Digital Trust Scanner:** Structural URL inspection without opening or fetching target pages—checks non-HTTPS, raw IP addresses, URL shorteners, obfuscated characters/punycode, suspicious subdomains/TLDs, `.apk` download links, domain-boundary brand impersonation (avoiding false positives like `thisbigstore.com` or `orbit.com`), and **`upi://pay` payment intent links**.
- **Manual Call Shield & Voice Panic Phrase Detection:** Calm 6-question checklist for suspicious or high-pressure phone calls, plus **foreground-only, user-initiated** voice panic phrase detection (built-in English/Hinglish/Hindi/Marathi triggers and custom discreet safe phrases). Stops immediately on match, Stop tap, or leaving the screen; never runs silently in the background or records/saves audio.

### Emergency Help & Family Protection
- **Emergency Response Centre:** Direct access to India's **1930** National Cyber Crime Helpline (confirmation dialog before opening the dialer via `ACTION_DIAL`) and `https://cybercrime.gov.in/`.
- **Emergency Voice Assistant:** Speak (with optional runtime `RECORD_AUDIO` requested **only** on microphone tap) or type what happened—or tap a quick scenario chip—to generate an instant offline **Incident Action Card**, evidence checklist, ready-to-read **1930 call script**, **shareable draft**, calm **Text-to-Speech** read-aloud, and optional consent-gated Gemini AI tailored guidance.
- **Offline Bank Fraud Helplines Directory:** Searchable offline reference list of major Indian banks' published customer-care/fraud-reporting numbers with confirmation before opening the dialer and official HTTPS links.
- **Consent-Based Family Circle:** Create a family circle, invite members using verified Google email + shareable invite codes (`familyId.invitationId`), independently toggle your own alert-sharing preferences (OFF by default), manage Trusted Contacts, and share consent-approved safety alerts without exposing private check histories.
- **Privacy-Safe Auto-Redactor:** Automatically masks OTP/PIN/CVV codes, card/account numbers, Aadhaar-like numbers, PAN, Indian phone numbers, and emails before sharing a "Second Opinion" summary with family.

### Learning, Accessibility & Personalization
- **Human Firewall Academy:** 12 offline learning modules and quick quizzes covering UPI/OTP safety, fake KYC, digital arrest scams, APK risks, job/investment traps, and family habits, synced with Firestore when signed in.
- **Multilingual UI:** Full support for **English**, **हिन्दी (Hindi)**, and **मराठी (Marathi)** with bundled Noto Sans Devanagari & Inter typography.
- **Senior-Friendly Simple Mode:** Optional 18% enlarged typography across the entire app, persisted locally via DataStore.
- **Voice Read-Aloud (TTS):** Calm `en-IN`, `hi-IN`, and `mr-IN` read-aloud buttons on Analysis Results, Learning Modules, and Emergency Voice guidance.
- **Direct Share Sheet Integration:** Share suspicious `text/plain` messages or `image/*` screenshots directly from WhatsApp/SMS into Kavach.
- **Adaptive UI:** Supports Light, Dark, and System theme modes with predictive back enabled and Navigation Bar / Navigation Rail switching at `600dp`.

---

## Architecture & Project Structure

Kavach follows **MVVM + Clean Modular Packages** with Jetpack Compose, Material 3, StateFlow, and repository isolation. All source files use `namespace = "com.example"` with `applicationId = "com.aistudio.kavach.mrxqvk"`.

```text
.
├── app/
│   ├── build.gradle.kts                  # App config, R8 release shrinking, dependencies
│   ├── proguard-rules.pro                # Production ProGuard / R8 keep rules
│   ├── google-services.json              # Firebase config (project-specific)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml       # Permissions, queries, ACTION_SEND text & image filters
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt       # App Check init, edge-to-edge, Share Sheet extraction
│       │   │   ├── KavachApp.kt          # Session-keyed ViewModels, Navigation Compose graph
│       │   │   ├── core/
│       │   │   │   ├── design/           # Color, Type (Simple Mode scaling), Theme, Components
│       │   │   │   ├── i18n/             # English, Hindi, Marathi string tables
│       │   │   │   ├── navigation/       # KavachRoutes constants
│       │   │   │   ├── network/          # ConnectivityObserver (validated internet check)
│       │   │   │   ├── security/         # AppCheckInit, FirestoreErrorHandler, PrivacyRedactor
│       │   │   │   ├── util/             # SafeIntentLauncher (dialer, HTTPS, share, clipboard)
│       │   │   │   └── voice/            # KavachTtsController & speech locale helper
│       │   │   ├── data/
│       │   │   │   ├── firebase/         # AuthManager, KavachAiExplainer, ScreenshotOcrEngine
│       │   │   │   └── repository/       # PreferencesRepository, UserRepository, FamilyRepository
│       │   │   ├── domain/
│       │   │   │   ├── model/            # AssessmentModels, FirestoreModels
│       │   │   │   └── usecase/          # DeterministicScamDetector, UrlTrustAnalyzer,
│       │   │   │                         # AiOutputValidator, AcademyCatalog,
│       │   │   │                         # BankHelplineDirectory, IncidentReportBuilder
│       │   │   └── feature/              # academy, auth, callshield, emergency, family,
│       │   │                             # home, privacy, profile, scanner, settings
│       │   └── res/                      # Fonts, adaptive launcher icons, strings, themes
│       └── test/java/com/example/
│           ├── KavachUnitTests.kt        # Domain, detection, URL, redactor, report, directory tests
│           └── ExampleRobolectricTest.kt # Robolectric Compose UI & flow tests
├── firestore.rules                       # Zero-trust Firestore Security Rules
├── firestore.test.js                     # Firestore Emulator security rules test suite
├── firebase.json                         # Named Firestore DB & emulator config
├── firebase-blueprint.json               # Firestore schema blueprint
├── gradle/libs.versions.toml             # Centralized version catalog
├── PLAY_STORE_RELEASE_CHECKLIST.md       # Play Store listing, Data Safety & launch checklist
├── CONTRIBUTING.md                       # Contribution & coding standards
├── SECURITY.md                           # Security policy & privacy commitments
└── CHANGELOG.md                          # Version history
```

---

## Tech Stack

| Layer | Technology / Library | Version |
| --- | --- | --- |
| Language & Runtime | Kotlin, Java 11 target, Coroutines/Flow | Kotlin `2.4.21`, Coroutines `1.10.2` |
| Build System | Gradle (Kotlin DSL), AGP | AGP `9.1.1`, `minSdk 24`, `targetSdk 36`, `compileSdk 36.1` |
| UI Framework | Jetpack Compose, Material Design 3, Navigation Compose | Compose BOM `2024.09.00`, Navigation `2.8.9` |
| Local Preferences | Jetpack DataStore (Preferences) | `1.1.7` |
| On-Device OCR | Google ML Kit Text Recognition (Latin & Devanagari) | `16.0.1` |
| Voice I/O | Android `SpeechRecognizer` & `TextToSpeech` | Platform APIs (`en-IN`, `hi-IN`, `mr-IN`) |
| Image Loading | Coil Compose | `2.7.0` |
| Cloud & Auth | Firebase BoM (Auth, Firestore, AI Logic, App Check) | Firebase BoM `35.1.0` |
| Sign-In | Google Sign-In via Jetpack Credential Manager | Credentials `1.5.0`, Google ID `1.1.1` |
| Testing | JUnit 4, Robolectric, Compose UI Test | JUnit `4.13.2`, Robolectric `4.16.1` |

---

## Privacy, Security & Permissions

Kavach declares only the permissions strictly needed for its user-initiated features:

| Permission | Type | Usage |
| --- | --- | --- |
| `INTERNET`, `ACCESS_NETWORK_STATE` | Normal (install-time) | Firebase Auth, Firestore sync, validated connectivity checks, optional Gemini AI explanations |
| `POST_NOTIFICATIONS` | Runtime (Android 13+, optional) | Notification preferences and reminders |
| `RECORD_AUDIO` | Runtime (optional) | Requested **only** when explicitly tapping the microphone button in **Emergency Voice Assistant** or **Start Voice Listening** in **Call Shield**. Strictly foreground-only; Kavach never stores, records, or uploads audio files. |

**Explicitly NOT requested:** `READ_SMS`, `RECEIVE_SMS`, `READ_CALL_LOG`, `CALL_PHONE`, `READ_CONTACTS`, `READ_MEDIA_IMAGES`, `READ_EXTERNAL_STORAGE`, `QUERY_ALL_PACKAGES`.

Additional safeguards:
- **Zero-trust Firestore Security Rules** (`firestore.rules`) enforced against authenticated Google Sign-In accounts only (no anonymous auth).
- **Privacy-by-default data model:** Only optional scan *metadata* (category, indicator codes, source type, timestamp) is synced—never raw messages or screenshot images.
- **Data portability & account deletion:** In-app JSON export (with ISO-8601 UTC timestamps) and account deletion that checks sign-in freshness **before** deleting cloud records.
- **Safe external Intents:** Dialer (`ACTION_DIAL`), verified `https://` links (`ACTION_VIEW`), and share sheets (`ACTION_SEND`) use safe fallbacks with clipboard copy to avoid `ActivityNotFoundException`.
- **R8 Release Shrinking:** `isMinifyEnabled = true` and `isShrinkResources = true` enabled on `release` with production ProGuard rules.

---

## Firebase Configuration & Security Rules

This project uses a **named Firestore database** configured in `firebase.json` and `R.string.firestore_database_id`:

- **Collections:**
  - `/users/{uid}` (private profile & preferences)
  - `/users/{uid}/settings/preferences`
  - `/users/{uid}/checks/{checkId}` (privacy-safe metadata only)
  - `/users/{uid}/trustedContacts/{contactId}`
  - `/users/{uid}/learningProgress/{moduleId}`
  - `/families/{familyId}` with `members`, `invitations`, and `alerts` subcollections

To set up your own Firebase project:
1. Create a Firebase project and enable **Authentication (Google Sign-In)**, **Cloud Firestore**, **App Check**, and **Firebase AI Logic**.
2. Register your Android package name (`com.aistudio.kavach.mrxqvk`) along with your debug/release SHA-1 & SHA-256 fingerprints.
3. Download your own `google-services.json` and place it in `app/google-services.json`.
4. Update the named database ID resource and `firebase.json` to match your Firestore database ID, then deploy `firestore.rules`.

---

## Getting Started

### Prerequisites
- **Android Studio** (supporting AGP `9.1.1` and Android SDK 36)
- **JDK 17+** (Gradle compiles with Java 11 source/target compatibility)
- An Android device or emulator running **API 24+ (Android 7.0+)**

### Clone & Build

```bash
git clone <YOUR_GITHUB_REPO_URL>
cd Kavach
./gradlew :app:assembleDebug
```

> **Secrets Note:** Copy `.env.example` to `.env` if you configure optional build-time environment keys via the Secrets Gradle Plugin. Do **not** commit `.env`, `local.properties`, or release keystores (`.jks`) to Git.

---

## Testing

### Unit & Robolectric Compose UI Tests (JVM)
No emulator or physical device is required to run the full test suite:

```bash
./gradlew :app:testDebugUnitTest --console=plain
```

Covers deterministic scam detection (English, Hinglish, Devanagari), URL trust analysis (including `upi://pay` and non-false-positive domain checks), `PanicPhraseDetector`, AI output validator guardrails, `PrivacyRedactor`, `IncidentReportBuilder`, `BankHelplineDirectory`, localization, and Compose UI flows (Message Checker → Scam DNA, Call Shield checklist & custom panic phrase, Emergency Centre, Emergency Voice Assistant, Family Invitations, and Language Settings).

### Firestore Security Rules Tests
With the Firebase CLI installed, run the emulator-backed rules test suite defined in `firestore.test.js` (configured on port `8085` in `firebase.json`).

---

## Release Build & Play Store Readiness

To build a signed Android App Bundle (`.aab`) for Google Play:

```bash
export KEYSTORE_PATH=/path/to/my-upload-key.jks
export STORE_PASSWORD=***
export KEY_PASSWORD=***
./gradlew :app:bundleRelease
```

Output: `app/build/outputs/bundle/release/app-release.aab`

Before publishing to production, complete every owner-specific step documented in [`PLAY_STORE_RELEASE_CHECKLIST.md`](PLAY_STORE_RELEASE_CHECKLIST.md), including:
- Replacing owner placeholders (`[OWNER_PRIVACY_POLICY_URL]`, `[OWNER_TERMS_URL]`, `[OWNER_ACCOUNT_DELETION_URL]`, `[OWNER_SUPPORT_EMAIL]`, `[OWNER_SUPPORT_URL]`).
- Registering your Play App Signing SHA-256 fingerprint and enabling **Play Integrity** in Firebase App Check.
- Completing Google Play's Data Safety form and closed testing track requirements (12 opted-in testers × 14 continuous days for personal developer accounts created after Nov 2023).
- Optionally enabling FCM + Cloud Functions for remote push alerts and server-side multi-admin deletion cascade.

---

## Apple App Store (iOS) Note

This repository contains the **native Android (Kotlin / Jetpack Compose)** application only. Distributing Kavach on the Apple App Store requires a separate **SwiftUI** or **Kotlin Multiplatform (KMP)** iOS project built with Xcode on macOS and an active Apple Developer Program account.

---

## Documentation

- [`PLAY_STORE_RELEASE_CHECKLIST.md`](PLAY_STORE_RELEASE_CHECKLIST.md) — Store listing draft, Data Safety matrix, permissions audit, and release checklist
- [`CONTRIBUTING.md`](CONTRIBUTING.md) — Code style, accessibility, privacy rules, and PR checklist
- [`SECURITY.md`](SECURITY.md) — Security architecture and vulnerability reporting policy
- [`CHANGELOG.md`](CHANGELOG.md) — Release notes and upgrade summary
