# Privacy Policy

**Sondra**
Last updated: March 19, 2026

---

## 1. Introduction

Sondra ("we", "our", or "us") is a privacy-first AI recording application for Android. This Privacy Policy explains what data we collect, how we use it, and what rights you have over it.

We built Sondra with a local-first philosophy: your audio recordings, transcripts, summaries, and action items are stored on your device and are never uploaded to our servers. Only the minimum data required for authentication, billing, and AI quota enforcement is stored remotely.

---

## 2. Information We Collect

### 2.1 Data Stored Locally on Your Device

The following is stored exclusively in the app's private local database (Room) and private files directory on your device. It never leaves your device except when you explicitly choose to export or share it.

| Data | Description |
|------|-------------|
| Audio recordings | Raw PCM audio files captured via your device's microphone, stored in the app's private files directory |
| Transcript segments | Text output from AI transcription, including speaker identifiers and timestamps |
| AI summaries | Text summaries generated from your transcripts |
| Key points | AI-extracted highlights from your recordings |
| Action items | AI-extracted tasks and follow-ups |
| Recording metadata | Title, duration, creation date, recording status, speaker count |
| Tags and categories | User-created labels for organizing recordings |
| Recording marks | User-set bookmarks with timestamps and labels |
| Theme preference | Your selected app theme (light, dark, or system) |

### 2.2 Account Data (Stored Remotely via Firebase)

To provide authentication and keep your account secure, we store the following in Firebase Authentication:

- Email address
- Authentication credentials (hashed/managed by Firebase; we never see your password)
- Firebase User ID (UID)

### 2.3 Subscription and Usage Data (Stored Remotely via Firestore)

To enforce plan limits and manage billing, we store the following in Firebase Firestore:

- Subscription tier (Free or Pro)
- Google Play product ID and purchase token
- Subscription expiration date
- AI usage count and monthly quota limit
- AI usage reset month reference

This data is cached locally on your device in a DataStore preferences file and synced to Firestore on session start and purchase events.

### 2.4 Issue Reports (Stored Remotely via Firestore)

If you choose to submit a report about a transcript or summary quality issue, we store:

- Your user ID
- The recording ID associated with the report
- Report type (TRANSCRIPT, SUMMARY, or OTHER)
- Your written notes (optional)
- Submission timestamp

Submitting a report is entirely voluntary.

### 2.5 Data Processed by Third-Party Services

When you use AI features, audio and transcript data is temporarily transmitted to third-party APIs for processing. See Section 4 for details.

---

## 3. How We Use Your Information

| Purpose | Data Used |
|---------|-----------|
| Authentication | Email, Firebase UID |
| Transcription | Audio recording (sent to Deepgram via a secure server-side call) |
| AI summarization & action item extraction | Transcript text (sent to Google Gemini via a secure server-side Cloud Function) |
| Billing and quota enforcement | Subscription tier, usage count, Google Play purchase token |
| Purchase validation | Google Play purchase token (validated against Google Play's API server-side) |
| Bug reports | Issue report contents if voluntarily submitted |
| App functionality | All locally stored recording data |

We do not use your data for advertising, profiling, or any purpose not listed above.

---

## 4. Third-Party Services

### 4.1 Firebase (Google)
We use Firebase Authentication and Firebase Cloud Firestore for account management and data sync. Firebase is operated by Google LLC. See: [Firebase Privacy Policy](https://firebase.google.com/support/privacy)

### 4.2 Deepgram
Audio recordings are transmitted to Deepgram's speech-to-text API (nova-3 model with speaker diarization) for transcription. The Deepgram API key is stored securely in Firebase Cloud Secret Manager and is never stored on your device. Transcript results are returned to your device and stored locally. We do not retain audio or transcripts on Deepgram's servers beyond the duration of the API request. See: [Deepgram Privacy Policy](https://deepgram.com/privacy)

### 4.3 Google Gemini
Transcript text is sent to Google's Gemini API (gemini-2.0-flash model) server-side to generate summaries, key points, and action items. The API key is stored in Firebase Cloud Secret Manager. AI-generated content is returned to your device and stored locally. See: [Google Privacy Policy](https://policies.google.com/privacy)

### 4.4 Google Play Billing
Subscription purchases are processed by Google Play. Purchase tokens are validated server-side against Google's androidpublisher API. We receive and store subscription status and expiry data but do not have access to your payment card details. See: [Google Play Privacy Policy](https://policies.google.com/privacy)

---

## 5. Android Permissions

The app requests the following permissions:

| Permission | Why |
|-----------|-----|
| `RECORD_AUDIO` | Core app functionality — capturing audio recordings |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_MICROPHONE` | Allows recording to continue while the app is in the background with a visible notification |
| `MODIFY_AUDIO_SETTINGS` | Routing audio to earpiece or speaker based on proximity sensor and connected headsets |
| `READ_MEDIA_AUDIO` | Access to audio files on your device |
| `INTERNET` | Connecting to Firebase, Deepgram, Gemini, and Google Play |
| `POST_NOTIFICATIONS` | Displaying recording-in-progress and completion notifications |
| `WAKE_LOCK` | Keeping the device awake during transcription processing |

---

## 6. Data Security

- All network communication uses HTTPS/TLS.
- API keys for Deepgram and Gemini are stored in Firebase Cloud Secret Manager and are never transmitted to or stored on your device.
- Audio files are stored in the app's private files directory, which is inaccessible to other apps on non-rooted devices.
- Local Room database and DataStore preferences are protected by Android's standard app sandbox.
- Firebase Authentication manages credential security; we never handle raw passwords.

---

## 7. Data Retention

| Data | Retention |
|------|-----------|
| Local recordings, transcripts, summaries | Until you delete them or uninstall the app |
| Firebase Auth account | Until you delete your account |
| Firestore subscription and quota data | Until you request account deletion |
| Issue reports | Until you request deletion or we purge them during account deletion |

Monthly AI usage counts are reset on the 1st of each month by an automated server-side process.

---

## 8. Your Rights and Choices

**Delete your account and data.** You can delete your account from the app's Settings screen. This triggers a server-side process (`deleteUserData`) that removes all Firestore documents associated with your user ID, followed by deletion of your Firebase Authentication record. Local data (recordings, database) is cleared when you uninstall the app.

**Export your data.** You can export individual recording transcripts and summaries as PDF files using the in-app export feature.

**Opt out of AI features.** Transcription and summarization are triggered explicitly by user action. You can use the recording and playback features without using any AI features.

**Issue report control.** Submitting issue reports is fully optional. No data is sent automatically without your input.

If you are located in the European Economic Area (EEA) or United Kingdom, you may have additional rights under GDPR, including the right to access, rectify, restrict, or object to the processing of your personal data. To exercise these rights, contact us at the address in Section 11.

---

## 9. Children's Privacy

Sondra is not directed to children under 13 (or 16 in the EEA). We do not knowingly collect personal information from children. If you believe a child has provided us with personal information, contact us and we will delete it.

---

## 10. Changes to This Policy

We may update this Privacy Policy from time to time. We will notify you of material changes by updating the "Last updated" date at the top of this document and, where appropriate, through an in-app notice. Continued use of the app after changes constitutes acceptance of the updated policy.

---

## 11. Contact

For privacy questions or data requests, contact us at:

**[your-email@example.com]**

---

*This Privacy Policy was written to accurately reflect the technical implementation of Sondra as of March 19, 2026. It should be reviewed by a qualified legal professional before public distribution.*
