# Notification Listener

A proof-of-concept Android app that captures all notifications sent to your phone, stores them locally, and provides statistics and charts to help you understand which apps are sending the most notifications and what data they contain.

## Purpose

This POC serves as the foundation for a future **personal finance app** — the idea is to capture bank notifications (from apps like Nubank, Itau, etc.), send them to an AI for parsing, and automatically create spending/earning records for me and my wife by analyzing the notification content.

## Screenshots

<!-- TODO: Add screenshots -->

## Features

- **Notification Capture** — Runs a foreground service that intercepts all system notifications in real-time, extracting text, metadata, images, and actions
- **Local Storage** — Stores everything in a Room (SQLite) database with indexed queries for fast lookups
- **Search & Filter** — Full-text search across notification title, text, and app name, plus filter chips to isolate specific apps
- **Notification Detail** — Drill into any notification to see all metadata, images, actions, and raw extras as JSON
- **Charts & Statistics** — Pie chart and horizontal bar chart showing notification distribution by app
- **Settings** — Auto-delete old notifications (configurable 0–90 days), view stats, and bulk-delete all data
- **Removal Tracking** — Tracks when notifications are dismissed from the system

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin 2.1.0 |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM with StateFlow |
| DI | Hilt 2.53.1 |
| Database | Room 2.6.1 (SQLite) |
| Preferences | DataStore |
| Navigation | Navigation Compose 2.8.5 (type-safe with Kotlin Serialization) |
| Async | Coroutines 1.9.0 |
| JSON | Gson 2.11.0 |

## Project Structure

```
app/src/main/java/com/notificationlistener/
├── data/
│   ├── local/          # Room database, DAO, type converters
│   ├── model/          # NotificationEntity, NotificationAction
│   └── repository/     # Repository interface and implementation
├── service/
│   ├── NotificationCaptureService.kt   # Foreground listener service
│   └── NotificationExtractor.kt        # Extracts all data from notifications
├── ui/
│   ├── navigation/     # Bottom tab navigation setup
│   ├── screens/
│   │   ├── notificationlist/   # Main list with search and filters
│   │   ├── notificationdetail/ # Full notification details view
│   │   ├── charts/             # Pie and bar charts
│   │   └── settings/           # Auto-delete config, stats, bulk delete
│   ├── components/     # Reusable UI (empty state, permission prompt)
│   └── theme/          # Material 3 theme, colors, typography
├── di/                 # Hilt modules (database, preferences)
├── util/               # Date formatting, preferences manager
├── MainActivity.kt
└── NotificationListenerApp.kt
```

## How It Works

1. The user grants **Notification Listener** permission via Android settings
2. `NotificationCaptureService` runs as a foreground service and intercepts every notification via `onNotificationPosted()`
3. `NotificationExtractor` pulls out all content — title, text, big text, images (compressed to PNG bytes), actions, extras, and metadata
4. The extracted data is saved to the Room database as a `NotificationEntity`
5. The UI reactively displays notifications via Flow/StateFlow from the repository
6. Charts aggregate the data to show which apps send the most notifications

## Requirements

- Android 10+ (API 29)
- Notification Listener permission (prompted in-app)

## Building

```bash
# Clone the repo
git clone https://github.com/<your-username>/notification-listener.git

# Open in Android Studio and sync Gradle, or build from CLI:
./gradlew assembleDebug
```

## Future Plans

- Integrate AI (LLM) to parse bank notification content into structured transactions
- Categorize expenses automatically
- Shared household finance dashboard for couples
- Export data to CSV/spreadsheet

## License

This project is a personal POC and is not licensed for distribution.
