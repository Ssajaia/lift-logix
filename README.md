# Lift Logix

An offline Android fitness tracking app built with Kotlin and Jetpack Compose.

## Features

- 🏋️ **PR Tracking** — log personal records per exercise, track progression over time, attach photos
- 🔥 **Streak System** — daily check-in with CUT / MAINTAIN / BULK mode and optional photo
- 🍽️ **Calorie Tracking** — daily calorie log with BMI, maintenance, cut and bulk targets
- 📅 **Calendar** — visual monthly overview of streak and calorie data
- 📊 **Statistics** — progress charts for calories and PR progression per exercise

## Tech Stack

- Kotlin
- Jetpack Compose
- Room (local database)
- MPAndroidChart (charts)
- Coil (image loading)
- Compose Navigation
- Single Activity architecture

## Architecture

No backend. No internet. No DI framework. No repository or use case layers.  
ViewModels talk directly to Room DAOs. Kept intentionally simple and readable.

## Getting Started

1. Clone the repo
```bash
   git clone https://github.com/ssajaia/lift-logix.git
```
2. Open in Android Studio
3. Let Gradle sync
4. Run on a device or emulator (min SDK 24)

## Roadmap

- ⏱️ Sports timers — rest timer, HIIT, countdown

## License

MIT
