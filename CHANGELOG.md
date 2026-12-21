# Changelog

All notable changes to **Kavach — Family Scam Shield** (`com.aistudio.kavach.mrxqvk`) are documented here.

## [1.0.0] — 2026-12-20

### Added
- **Core App & 36+ Screens:** Native Android app built with Kotlin, Jetpack Compose, Material Design 3, adaptive Navigation Bar / Navigation Rail, Light/Dark/System themes, and English/Hindi/Marathi localization.
- **Message Checker & Scam DNA:** Offline deterministic scam detector with regional **Hinglish & Devanagari (Hindi/Marathi)** fraud rules and detailed indicator breakdown.
- **Optional Gemini AI Explainer:** Consent-gated explanations via Firebase AI Logic + App Check (`gemini-4-carbon` with failover to `gemini-3.5-flash-lite`) and output validation/category-floor guardrails.
- **Screenshot Intelligence:** Zero-permission Photo Picker + direct `image/*` Share Sheet support using on-device ML Kit OCR (Latin & Devanagari) with bitmap downsampling (max 1600px) and EXIF rotation.
- **Digital Trust Scanner:** Offline structural URL analyzer including `upi://pay` payment intent link inspection and domain-label boundary matching.
- **Manual Call Shield:** 6-question calm checklist for suspicious calls.
- **Emergency Response Centre & Emergency Voice Assistant:** Confirmed 1930 dialer handoff, `cybercrime.gov.in` HTTPS link, searchable **Offline Bank Fraud Helplines Directory**, optional voice capture (`RECORD_AUDIO` on mic tap only) with typing fallback, instant offline Incident Action Card & 1930 call script, shareable draft, and optional consent-gated Gemini AI guidance.
- **Consent-Based Family Circle:** Google Sign-In via Credential Manager, family creation, dot/colon invite code lookup, Copy/Share invite codes, per-member sharing consent toggles (OFF by default), Trusted Contacts, and consent-approved alerts.
- **Human Firewall Academy:** 12 offline learning modules and quick quizzes with progress sync.
- **Accessibility & Sharing:** **Senior-Friendly Simple Mode** (18% larger typography persisted in DataStore), **Voice Read-Aloud (`TextToSpeech`)** on Analysis Results / Learning Modules / Emergency Voice, and **PrivacyRedactor** for sharing redacted summaries with family.
- **Release Readiness:** R8 code shrinking (`isMinifyEnabled = true`), resource shrinking (`isShrinkResources = true`), production `proguard-rules.pro`, predictive back support, safe external intent launcher, and updated `PLAY_STORE_RELEASE_CHECKLIST.md`.

### Fixed
- Family Invite Code separator mismatch (`.` vs `:`) and stale member/invitation loading after creating a family.
- Account deletion order so sign-in freshness is verified **before** deleting Firestore user data.
- Data Export JSON formatting (preserves native JSON types and formats timestamps as ISO-8601 UTC).
- Lookalike domain false positives on legitimate substrings (e.g., `thisbigstore.com`, `orbit.com`).
- Connectivity observer requiring both `NET_CAPABILITY_INTERNET` and `NET_CAPABILITY_VALIDATED` to avoid captive-portal false positives.
- Unprotected `startActivity()` calls replaced with `SafeIntentLauncher` clipboard fallback.
- Home profile avatar touch target enlarged to meet the `48.dp` minimum accessibility target.
- Hoisted splash screen state above session key to avoid re-flashing the splash screen on sign-in/sign-out.
