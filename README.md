# EventLens

**Your inbox, organized into events.**

EventLens is a modern Android application that intelligently manages meetings,
events, and reminders by integrating with the user's **Gmail**, **Google
Calendar**, the **device calendar**, and the Android **alarm/notification**
system. It reads recent email, uses an AI layer (Google Gemini) to extract
structured events from natural-language text, lets the user review and approve
them, syncs them to calendars, and schedules reliable reminders.

> Built as a Final Year Project. Clean Architecture · Jetpack Compose · Material 3
> · Hilt · Room · WorkManager · Coroutines/Flow.

---

## ✨ Features

| Requirement | Status | Where |
|---|---|---|
| Google OAuth sign-in (Gmail + Calendar scopes) | ✅ | `data/remote/auth/GoogleSignInManager` |
| Read emails from the last 7 days | ✅ | `data/remote/gmail/GmailDataSource` |
| AI/NLP event detection (meetings, interviews, webinars, travel, deadlines…) | ✅ | `data/remote/ai/GeminiEventDetector` (+ offline `HeuristicEventParser`) |
| Extract title, date, time, location, meeting link, organizer, notes | ✅ | `domain/model/Event`, AI prompt |
| Google Calendar sync | ✅ | `data/remote/calendar/GoogleCalendarDataSource` |
| Device calendar sync | ✅ | `data/remote/calendar/DeviceCalendarDataSource` |
| Duplicate prevention | ✅ | `Event.dedupeKey` + unique index |
| Review & approve before sync | ✅ | Email Scan screen |
| Reminders & alarms (5/15/30 min, 1h, 1d) | ✅ | `reminder/AlarmScheduler`, `NotificationHelper` |
| Configurable sound, priority, recurrence, snooze | ✅ | `domain/model/Reminder`, Settings |
| AI summaries + importance-based reminder suggestion | ✅ | `EventDetector.suggestReminderMinutes` |
| Material 3, light/dark, dynamic color, animations | ✅ | `ui/theme`, Compose screens |
| Dashboard / Scan / Calendar / Reminders / Settings / Profile | ✅ | `ui/screens/**` |
| Local-first, offline, Room DB | ✅ | `data/local/**` |
| Background sync via WorkManager | ✅ | `work/InboxScanWorker`, `SyncScheduler` |
| Encrypted token storage (Keystore) | ✅ | `core/security/SecureTokenStore` |
| Home screen widget | ✅ | `widget/UpcomingEventsWidgetProvider` |
| Multi-account Gmail | ✅ | `accounts` table, Profile screen |
| Search, categorize, priority tagging, quick join | ✅ | repositories + UI |

---

## 🏗️ Architecture

Clean Architecture with a unidirectional data flow (MVVM on the UI side):

```
ui (Compose screens + ViewModels)
        │  observes StateFlow
        ▼
domain (models · repository interfaces · use cases)   ← pure Kotlin, no Android
        ▲  implemented by
        │
data (Room · DataStore · Gmail/Calendar/Gemini · repository impls · mappers)
```

- **domain** has no Android dependencies and is fully unit-testable.
- **data** implements the domain interfaces; Hilt binds them in `di/RepositoryModule`.
- **ui** depends only on domain abstractions through ViewModels.

See [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) for a deeper walkthrough.

### Module map

```
app/src/main/java/com/fyp/eventlens/
├── core/            # security (encrypted tokens), util (date/intent helpers), constants
├── data/
│   ├── local/       # Room entities, DAOs, database, converters
│   ├── remote/
│   │   ├── auth/    # Google Sign-In
│   │   ├── gmail/   # Gmail REST client
│   │   ├── calendar/# Google + device calendar
│   │   └── ai/      # Gemini detector, prompt, offline heuristic parser
│   ├── mapper/      # entity ⇆ domain
│   └── repository/  # repository implementations
├── di/              # Hilt modules
├── domain/          # models, repository interfaces, use cases
├── reminder/        # AlarmScheduler, receivers, NotificationHelper
├── work/            # WorkManager worker + scheduler
├── widget/          # home screen widget
└── ui/              # theme, navigation, components, screens
```

---

## 🚀 Building the APK

### Prerequisites
- Android Studio (Koala or newer) / Android SDK 34
- JDK 17

### 1. Configure secrets
```bash
cp secrets.properties.example secrets.properties
```
Edit `secrets.properties` and add your **Gemini API key**
(<https://aistudio.google.com/app/apikey>). If you leave it blank, the app falls
back to the offline `HeuristicEventParser`, so it still runs and detects basic
events without any cloud AI.

### 2. Configure Google Sign-In (Gmail + Calendar)
1. Create a project in the [Google Cloud Console](https://console.cloud.google.com/).
2. Enable the **Gmail API** and **Google Calendar API**.
3. Configure the OAuth consent screen and add the scopes
   `.../auth/gmail.readonly` and `.../auth/calendar.events`.
4. Create an **OAuth 2.0 Android client ID** using your app's package name
   (`com.fyp.eventlens`) and your signing certificate's SHA-1.

> No `google-services.json` is required unless you opt into Firebase.

### 3. Build
```bash
./gradlew assembleDebug      # debug APK -> app/build/outputs/apk/debug/
./gradlew assembleRelease    # minified release APK
./gradlew testDebugUnitTest  # run unit tests
```

> If `gradle-wrapper.jar` is missing (it is a binary not committed here), run
> `gradle wrapper --gradle-version 8.9` once, or simply open the project in
> Android Studio which generates it automatically.

---

## 🔒 Privacy & Security
- OAuth tokens are stored in **EncryptedSharedPreferences** backed by the
  **Android Keystore** — never in Room or plain prefs, and excluded from backups.
- Events are stored **locally** in Room; the app is local-first and works offline.
- Email content leaves the device **only** to the configured AI provider, and
  **only** for event extraction. With no key configured, nothing is sent.
- No analytics, no third-party tracking.

---

## 🧪 Testing
Unit tests cover the domain model and the offline AI parser:
```bash
./gradlew testDebugUnitTest
```
- `EventTest` — dedupe key, sync flags, meeting-platform inference.
- `HeuristicEventParserTest` — keyword/time detection and categorization.

---

## 🗺️ Roadmap / Future expansion
The architecture is designed to scale. Natural next steps:
- Voice reminder creation (Speech-to-Text → `ApproveEventUseCase`).
- Export / backup-restore (Room → JSON).
- Firebase Cloud Messaging for cross-device reminder fan-out.
- Richer widget with a `RemoteViewsService`-backed list.

---

## 📄 License
For academic/educational use as a Final Year Project.
