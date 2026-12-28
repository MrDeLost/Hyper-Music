# Hyper Music

A music player for modern smartphones—the younger sibling of Crystal Music. Developed in collaboration with Google AI Studio and Gemini 4, this app is designed for devices running Android 13 through Android 17.
The application offers all the essential, beloved features of a music player, completely free from ads or any other annoying clutter. Its interface design utilizes dark color palettes with a dynamic gradient, and it includes support for a "liquid glass" effect (which can be enabled in the settings).
Screenshots will be added soon, once the author has sorted out the main issues with the projects.

## Release

```text
Hyper Music version v1.6.08 Release
```

## Features

- **Offline Music Library & Search** — Scans local audio files on your device and provides instant track search without requiring an internet connection or cloud account.
- **Album Artwork Support** — Displays embedded album artwork when available, falling back to a clean blue–violet–pink gradient cover with a centered music note.
- **Playlists** — Create, rename, and delete custom playlists, and easily add or remove tracks.
- **Local Profile & Monthly Top Tracks** — Customize your nickname and avatar (via Android's Photo Picker), and view monthly listening stats and top tracks locally.
- **Two UI Styles** — Switch between **Infinity** (clean dark HyperOS-inspired look) and **Morphism** (translucent "liquid glass" cards, bars, and controls) directly in Settings.
- **Dynamic Aurora Background** — Continuously shifting dark blue, violet, and pink ambient gradients paired with smooth, flagship-style transitions.
- **Vector Launch Animation** — Lightweight animated vector splash on startup (tap to skip).
- **Mini-Player & Full-Screen Curtain** — Floating mini-player above the navigation bar with quick controls; tap to open a touch-blocking full-screen player with swipe-down dismiss, seek bar, shuffle, repeat, favorites, and playlist actions.
- **System Controls & Floating Island Support** — Powered by Media3 `MediaSessionService` for lock screen, Control Center, and supported floating island / promoted media notifications.
- **Multilingual Interface** — Instant in-app language switching between **English**, **Russian (Русский)**, and **Ukrainian (Українська)**.
- **Themed Launcher Icon** — Adaptive icon with monochrome support for Android themed icon grids.
- **Portrait-Focused & Lightweight** — Locked portrait layout, smooth Jetpack Compose animations, no visualizers, no ads, and zero trackers.

## Tech Stack

- **Kotlin** & **Jetpack Compose** (Material 3)
- **Media3** (`ExoPlayer` & `MediaSessionService`)
- **Room** (local database for playlists, favorites, and listening stats)
- **DataStore Preferences** (settings, UI style, language, and profile)
- **Coil** (artwork loading)
- Target SDK: **37** | Designed for **Android 13 – Android 17** (`minSdk 24` for compatibility)

## License & Notes

This repository contains the source code for **Hyper Music** (`v1.6.08`). Screenshots and further repository updates will follow soon.
