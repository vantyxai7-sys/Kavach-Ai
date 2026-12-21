# Kavach — Family Scam Shield: Google Play Release Preparation Guide

This guide covers all practical requirements to take **Kavach — Family Scam Shield** (`com.aistudio.kavach.mrxqvk`) from verified build to a compliant Google Play Store release.

---

## 1. Play Store Listing Draft

- **App Name (<= 30 chars):** `Kavach — Family Scam Shield` (27 chars)
- **Short Description (<= 80 chars):** `Pause. Check. Stay Safe. Spot scam warning signs in messages, links & calls.` (76 chars)
- **Full Description Draft:**
  > Kavach — Family Scam Shield is your family's Human Firewall against digital scams. Designed for everyday smartphone users and Indian families, Kavach helps you pause, understand warning patterns, and verify calmly before you tap, share an OTP, or send money.
  >
  > **Key Features**
  > • **Message Checker (Offline-First):** Paste suspicious SMS, WhatsApp, or email text for instant on-device scam pattern inspection—no raw messages stored in the cloud by default.
  > • **Scam DNA Breakdown:** See the exact red flags detected (OTP/PIN requests, fake KYC threats, digital-arrest pressure, APK install tricks, secrecy demands) with clear verification steps.
  > • **Optional Gemini AI Plain-Language Explainer:** Request a calm, plain-language explanation powered by Gemini via Firebase AI Logic—always gated behind your explicit consent.
  > • **Screenshot Intelligence (On-Device OCR):** Pick a screenshot using Android's zero-permission Photo Picker and extract text locally with ML Kit OCR (Latin & Devanagari).
  > • **Digital Trust Scanner:** Inspect link domains, subdomains, shortened URLs, IP addresses, and HTTPS safely without opening the webpage.
  > • **Manual Call Shield & Voice Panic Phrase Detection:** A calm 6-question checklist for suspicious calls plus optional, foreground-only voice panic phrase detection (stops when you leave the screen; never records or saves audio).
  > • **Consent-Based Family Circle:** Invite family members with verified consent, control your own alert-sharing toggles, and protect loved ones without spying on private check histories.
  > • **Human Firewall Academy:** 12 offline lessons and quick quizzes covering UPI/OTP safety, fake KYC, digital arrest scams, APK risks, and safe family habits.
  > • **Emergency Response Centre & Emergency Voice Assistant:** Quick access to India's **1930** National Cyber Crime Helpline (with confirmation before opening the dialer), `cybercrime.gov.in`, a searchable offline directory of major Indian bank fraud helplines, and a calm **Emergency Voice Assistant** that creates an instant offline incident draft, evidence checklist, read-aloud guidance, and 1930 call script.
  > • **Senior-Friendly Simple Mode & Voice Read-Aloud:** Optional 18% larger text across the app plus one-tap calm voice readout on Analysis Results, Learning Modules, and Emergency guidance.
  > • **Direct Share Sheet Integration:** Share suspicious text OR screenshots (`image/*`) straight from WhatsApp/SMS into Kavach for on-device analysis.
  > • **Multilingual:** Full English, हिन्दी (Hindi), and मराठी (Marathi) support (including Hinglish and Devanagari scam rules) in Light and Dark mode.
  >
  > *Important Disclaimer: Kavach highlights potential warning patterns for educational and decision-support purposes. No automated tool can guarantee that any message, link, or caller is 100% genuine or safe.*

---

## 2. Store Graphics & Screenshot Plan

1. **App Icon (512x512 PNG):** Export from Kavach adaptive shield launcher artwork.
2. **Feature Graphic (1024x500 PNG):** Midnight `#0B1220` to Navy `#0F172A` backdrop with Kavach Shield Logo + `"Pause. Check. Stay Safe."`.
3. **Phone Screenshots (at least 4–8 screenshots, 1080x1920+):**
   - Home Dashboard (Light Mode)
   - Message Checker & Analysis Result (`STRONG WARNING SIGNS`)
   - Scam DNA visual breakdown
   - Screenshot Intelligence & Digital Trust Scanner
   - Manual Call Shield checklist
   - Consent-Based Family Circle
   - Human Firewall Academy (12 offline modules)
   - Emergency Response Centre (1930) & Hindi/Marathi language toggle

---

## 3. Google Play Data Safety Form Notes

| Data Type | Collected? | Shared with Third Parties? | Purpose & User Control |
| --- | --- | --- | --- |
| Name & Email Address | Yes (when signed in with Google) | No | Account authentication, cloud sync, Family Circle invitations |
| App Activity (privacy-safe scan metadata) | Optional (user-controlled toggle) | No | Activity history (risk category & indicator codes only; **no raw message text or screenshots stored**) |
| User-submitted text for Gemini AI Explainer | Ephemeral (explicit per-request user consent) | Processed via Firebase AI Logic | Generates plain-language explanation on request; not persisted in Firestore |
| Photos / Screenshots | **No** | No | Processed strictly on-device via Android Photo Picker + ML Kit OCR |
| Audio / Voice Input (Optional) | **No** (processed transiently by device speech recognizer) | No | `RECORD_AUDIO` requested **only** when the user taps the mic inside **Emergency Voice Assistant** or **Start Voice Listening** inside **Call Shield**. Strictly foreground-only; no recordings are stored or uploaded by Kavach. |
| Contacts / Call Logs / SMS | **No** | No | App requests **zero** `READ_SMS`, `READ_CONTACTS`, `CALL_PHONE`, or broad storage permissions |

- **Encryption in Transit:** Yes (HTTPS / TLS via Firebase SDKs).
- **In-App Account Deletion:** Implemented (`Profile → Privacy Centre → Delete Account`).
- **Web Account Deletion URL (REQUIRED by Play Policy):** Host a public deletion request page at `[OWNER_ACCOUNT_DELETION_URL]` and enter it in Play Console → App Content → Data Safety.

---

## 4. Content Rating & Sensitive Policy Declarations

- **IARC Content Rating:** Expected **Everyone / 3+** (educational digital safety utility, no user-generated public feeds, no ads, no gambling).
- **Permissions Audit:**
  - `INTERNET`, `ACCESS_NETWORK_STATE` (Normal)
  - `POST_NOTIFICATIONS` (Runtime prompt on Android 13+, optional)
  - `RECORD_AUDIO` (Runtime prompt **only** when tapping the Emergency Voice mic button or Call Shield Start Voice Listening button; foreground-only, optional with manual/typing fallback)
  - Zero restricted/high-risk Play permissions (`READ_SMS`, `RECEIVE_SMS`, `READ_CALL_LOG`, `CALL_PHONE`, `READ_MEDIA_IMAGES`, `QUERY_ALL_PACKAGES` are all **NOT** declared).
- **Government Disclaimer:** Clearly state in Play listing and in-app that Kavach is an independent safety companion and is **not** affiliated with the Government of India, I4C, RBI, or any bank.
- **Release Optimization:** R8 code shrinking (`isMinifyEnabled = true`) and resource shrinking (`isShrinkResources = true`) are enabled on the `release` build type with production ProGuard rules.
- **Apple App Store (iOS) Note:** This workspace produces the native Android app only. Publishing on the Apple App Store requires a separate SwiftUI or Kotlin Multiplatform (KMP) iOS project built on macOS/Xcode with an Apple Developer Program account.

---

## 5. Owner-Supplied Placeholders Required Before Release

Replace these placeholders before submitting to Google Play:
- `[OWNER_PRIVACY_POLICY_URL]` — Public HTTPS Privacy Policy URL
- `[OWNER_TERMS_URL]` — Public HTTPS Terms of Service URL
- `[OWNER_ACCOUNT_DELETION_URL]` — Public HTTPS Account Deletion Request URL
- `[OWNER_SUPPORT_EMAIL]` — Active developer support email
- `[OWNER_SUPPORT_URL]` — Public support webpage
- **Optional Firebase Console Services (Not Auto-Provisioned):**
  1. **Email/Password Authentication:** Firebase Console → Authentication → Sign-in method → Enable Email/Password (if desired alongside Google Sign-In).
  2. **Firebase Cloud Messaging (FCM):** Add `firebase-messaging` + Cloud Functions trigger for push delivery of Family Circle alerts/invitations.
  3. **Firebase Crashlytics & Performance Monitoring:** Add SDKs + Gradle plugins after configuring privacy consent.
  4. **Server-Side Account Deletion Cascade Cloud Function:** Recommended for automatic cleanup if a multi-member Family Circle admin deletes their account.
  5. **Production App Check (Play Integrity):** Enable Play Integrity attestation in Firebase Console → App Check and register your Play App Signing SHA-256 certificate fingerprint.

---

## 6. Building & Signing Release App Bundle (`.aab`)

1. Ensure Play App Signing upload keystore environment variables are configured (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`).
2. Add your Play App Signing SHA-1 & SHA-256 fingerprints to Firebase Console → Project Settings → Android App, and download the updated `google-services.json`.
3. Build the signed release Android App Bundle:
   ```bash
   ./gradlew :app:bundleRelease
   ```
   Output: `app/build/outputs/bundle/release/app-release.aab`
4. Verify internal test track on physical Android devices (Android 10–15) covering:
   - Offline guest mode, Google Sign-In, silent auto sign-in, sign-out
   - Message Checker, Scam DNA, Gemini AI consent dialog + response
   - Screenshot Photo Picker + on-device OCR (English + Hindi/Marathi)
   - Digital Trust Scanner & Manual Call Shield
   - Family Circle create/invite/accept/consent/remove across two test Google accounts
   - Emergency 1930 confirmation dialog + dialer handoff, Emergency Voice Assistant (mic + typing fallback + TTS), searchable Bank Directory & `cybercrime.gov.in`
   - Incoming `ACTION_SEND` `text/plain` and `image/*` sharing from WhatsApp/SMS
   - Senior-Friendly Simple Mode toggle & Data Export JSON / Account Deletion flow
5. **Play Console Track Requirements:** For personal Google Play developer accounts created after Nov 2023, Google requires a **Closed Test** with at least **12 opted-in testers for 14 continuous days** before applying for Production access.
