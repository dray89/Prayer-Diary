# Prayer Diary

A local-first Android prayer diary built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **SQLite**. Designed for quiet daily reflection, privacy, and clean mobile architecture.

## Features

- **Offline-first SQLite persistence** with cascading foreign keys for follow-up notes
- **Status workflow**: track entries across `Active`, `Answered`, and `Archived`
- **Topic categories**: Gratitude, Family, Guidance, Personal, Friends, and Other
- **Instant search & filtering** across titles, reflections, categories, and follow-up notes
- **Follow-up timeline** on each entry so you can record updates without overwriting the original
- **Native share sheet** to export or share any entry and its updates as plain text
- **Light & dark mode** styled with a warm terracotta, sage, ochre, blush, and teal palette

## Architecture

```text
app/src/main/java/com/example/diary/
├── data/
│   ├── PrayerModels.kt          # Domain models & enums
│   ├── DateFormatters.kt        # API 24-safe formatting helpers
│   ├── PrayerUiFilter.kt        # Pure filtering & stats logic (unit tested)
│   ├── PrayerRepository.kt      # Repository contract for UI & testing
│   └── SqlitePrayerRepository.kt # SQLiteOpenHelper + reactive StateFlow
├── ui/
│   ├── components/              # Reusable badges, stats card, empty state
│   ├── home/                    # Search, filters, summary strip, entry cards
│   ├── editor/                  # Create & edit entries with validation
│   ├── detail/                  # Full view, status actions, follow-up notes
│   ├── theme/                   # Material 3 colors, typography & dark/light theme
│   └── DiaryApp.kt              # State-driven navigation & transitions
└── MainActivity.kt
```

## SQLite Schema

- `entries`: `id`, `title`, `body`, `category`, `status`, `created_at`, `answered_at`
- `entry_updates`: `id`, `entry_id` (FK -> `entries.id ON DELETE CASCADE`), `note`, `created_at`

## Running Tests

```bash
./gradlew test
```

## Roadmap Ideas

- Daily check-in reminder notifications (`WorkManager`)
- Biometric / PIN app lock (`BiometricPrompt`)
- JSON backup import & export via Android Storage Access Framework
- Optional Room migration & Compose UI tests
