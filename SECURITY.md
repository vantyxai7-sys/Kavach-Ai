# Security Policy

## Privacy & Security Principles

Kavach — Family Scam Shield is engineered around **local-first, privacy-by-default** principles:

- **No automatic background surveillance:** Kavach never reads SMS inboxes, intercepts phone calls, accesses contacts, or records audio in the background.
- **Optional runtime microphone access:** `RECORD_AUDIO` is requested **only** when the user explicitly taps the microphone button in **Emergency Voice Assistant** or **Start Voice Listening** in **Call Shield**. Listening is strictly foreground-only (stops immediately on match, Stop tap, or leaving the screen), never records or uploads audio files, and always includes a manual/typing fallback.
- **Zero raw message storage:** Suspicious messages and screenshots are inspected on-device. Optional Cloud Firestore history stores metadata only (risk category, indicator codes, source type, timestamp).
- **Explicit AI consent:** Gemini explanations via Firebase AI Logic + App Check require user opt-in and per-request confirmation before sending text, and safety guardrails prevent downgrading strong local warnings.
- **Zero-trust cloud rules:** Cloud Firestore access is protected by `firestore.rules` and gated behind verified Google Sign-In via Jetpack Credential Manager (no anonymous authentication).
- **Safe deletion order:** Account deletion checks Firebase Auth sign-in freshness **before** removing Firestore records so users do not lose data if re-authentication is required.

## Reporting a Vulnerability

If you discover a security vulnerability, privacy issue, or bypass in Kavach's detection or Firestore security rules, please **do not** open a public issue with sensitive details.

Instead, report it privately to the repository maintainer:
- **Contact:** `[OWNER_SUPPORT_EMAIL]` *(replace with your active security/support email before public launch)*

Please include steps to reproduce, affected version (`1.0.0`), and potential impact so the issue can be investigated and patched promptly.
