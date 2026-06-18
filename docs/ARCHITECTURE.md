# Architecture

EventLens follows **Clean Architecture** with three layers and a strict
dependency rule: outer layers depend on inner layers, never the reverse.

```
            ┌─────────────────────────────────────────┐
            │                   UI                     │
            │  Compose screens + ViewModels (MVVM)     │
            │  observe StateFlow, emit user intents    │
            └───────────────────┬─────────────────────┘
                                │ depends on
            ┌───────────────────▼─────────────────────┐
            │                 DOMAIN                   │
            │  Pure Kotlin. No Android imports.        │
            │  • models (Event, Reminder, …)           │
            │  • repository interfaces                  │
            │  • use cases (ApproveEvent, ScanInbox…)  │
            └───────────────────▲─────────────────────┘
                                │ implemented by
            ┌───────────────────┴─────────────────────┐
            │                  DATA                    │
            │  Room · DataStore · Retrofit/Gemini ·    │
            │  Gmail/Calendar APIs · repository impls  │
            └─────────────────────────────────────────┘
```

Hilt wires the layers together: `RepositoryModule` binds each domain interface
to its `data` implementation, so the UI only ever sees abstractions.

## The end-to-end flow

1. **Sign in** — `GoogleSignInManager` requests Gmail + Calendar scopes.
   `AuthRepositoryImpl` persists the account in Room and marks it active.
2. **Scan** — `ScanInboxUseCase` → `EmailRepositoryImpl.scanInbox`:
   - `GmailDataSource` lists messages from the last 7 days (skipping already-seen ids).
   - Each message body is passed to `EventDetector`.
3. **Detect** — `GeminiEventDetector` builds a structured-JSON prompt
   (`EventPrompt`), calls Gemini, and parses the response into `Event`s.
   Relative dates ("next Tuesday") are resolved against the email timestamp.
   If there is no API key or the call fails, `HeuristicEventParser` provides a
   conservative offline fallback so the feature never hard-fails.
4. **Persist & dedupe** — events are stored with status `DETECTED`; the unique
   `Event.dedupeKey` (title + date + time) prevents duplicates across scans.
5. **Review** — the Email Scan screen shows detected events; the user
   **Approves** or **Dismisses**.
6. **Approve** — `ApproveEventUseCase` marks the event `APPROVED`, schedules a
   reminder via `ReminderRepository`, and (per settings) syncs to Google and/or
   the device calendar.
7. **Remind** — `AlarmScheduler` registers an exact alarm
   (`setAlarmClock`) → `ReminderAlarmReceiver` posts a high-priority
   notification with Snooze/Done actions. `BootCompletedReceiver` re-arms alarms
   after reboot.
8. **Background** — `InboxScanWorker` (WorkManager) repeats the scan on the
   user's chosen interval with network + battery constraints.

## Concurrency & state
- Repositories expose **`Flow`** for reads; ViewModels convert them to
  `StateFlow` with `stateIn(WhileSubscribed)`.
- All blocking work (network, DB writes, calendar provider) runs on
  `Dispatchers.IO`.
- `AppResult<T>` (`Loading/Success/Error`) carries outcomes to the UI without
  leaking exceptions.

## Data model (Room)

| Table | Purpose |
|---|---|
| `events` | detected/approved/synced events (unique `dedupeKey`) |
| `reminders` | alarms linked to an event (FK, cascade delete) |
| `scanned_emails` | record of every analysed Gmail message (unique `gmailMessageId`) |
| `accounts` | connected Google accounts (multi-account; one active) |

## Security
- `SecureTokenStore` uses `EncryptedSharedPreferences` (AES-256) with a Keystore
  master key. Backups exclude the token file (`data_extraction_rules.xml`).
- Only the AI provider receives email text, and only for extraction.

## Testability
The `domain` layer is plain Kotlin and unit-tested directly. `data`
implementations are isolated behind interfaces, so they can be faked/mocked in
ViewModel tests (MockK + Turbine are included).
