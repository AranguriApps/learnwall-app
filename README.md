# LearnWall — Learn a little, every day

[![CI](https://github.com/AranguriApps/learnwall-app/actions/workflows/ci.yml/badge.svg)](https://github.com/AranguriApps/learnwall-app/actions/workflows/ci.yml)
![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?logo=android&logoColor=white)
![iOS](https://img.shields.io/badge/iOS-000000?logo=apple&logoColor=white)
![Desktop](https://img.shields.io/badge/Desktop-JVM-orange)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

LearnWall is a social learning journal for students. Write a short note about what you learned today,
keep your streak alive, recall older notes with spaced repetition and climb the leaderboard with classmates.

## The story

## Features

## Judge's walkthrough

## How to run

Requirements: JDK 17, Android Studio with the Kotlin Multiplatform plugin, Xcode for iOS.
No backend setup is needed: the app points to a deployed Supabase project and the publishable key is public by design
(data is protected by row level security).

- **Android:** `./gradlew :androidApp:installDebug` or Run in Android Studio.
- **iOS:** open `iosApp/iosApp.xcodeproj` in Xcode, pick a simulator and Run.
- **Desktop:** `./gradlew :desktopApp:run`.

## Architecture

## Code sharing

## Backend

The schema, row level security policies and RPC functions live in [`supabase/migrations`](supabase/migrations).
To use your own project: copy `.env.example` to `.env.local`, then `supabase link --project-ref <ref>` and `supabase db push`.

## Testing & quality

```bash
./gradlew spotlessCheck allTests
```

## Roadmap

## License

[MIT](LICENSE)
