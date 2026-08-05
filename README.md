# Sondra

AI voice recorder for Android that turns conversations into structured, searchable notes. Record meetings, lectures, or memos — Sondra transcribes every word, labels who is speaking, and extracts a summary, key points, and action items automatically.

[**Get it on Google Play**](https://play.google.com/store/apps/details?id=com.lowbattery.sondra)

## Features

- One-tap recording with live waveform, pause/resume, and timestamped marks
- Transcription with speaker diarization (Deepgram nova-3)
- AI-generated summaries, key points, and action items (Gemini)
- Full-text search across all transcripts, tags, PDF export
- Local-first: recordings and transcripts are stored on device (Room)

## Architecture

- **App:** Kotlin, Jetpack Compose, Hilt, Room (FTS4), clean architecture (data / domain / presentation)
- **Backend:** Firebase — Auth, Firestore, Cloud Functions (TypeScript). All third-party API keys live in Firebase Secret Manager and never ship with the app.

## Building

1. Create a Firebase project and add an Android app; place `google-services.json` in `app/`.
2. Deploy the backend:
   ```
   cd functions && npm install
   firebase functions:secrets:set DEEPGRAM_API_KEY
   firebase functions:secrets:set GEMINI_API_KEY
   firebase functions:secrets:set GOOGLE_PLAY_SERVICE_ACCOUNT_KEY   # only needed for Play billing
   firebase deploy --only functions,firestore
   ```
3. Open the project in Android Studio and run.

## License

[MIT](LICENSE)
