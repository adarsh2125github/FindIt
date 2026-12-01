# FindIt – Campus Lost & Found Android App

A complete, offline-first Android application built with **Kotlin**, **Jetpack Compose (Material 3)**, **MVVM**, **Room**, **Coroutines & Flow**, **Navigation Compose**, and **Coil**.

## Features
- **9 Complete Screens**: Splash, Home Dashboard, Search & Filter, Add Lost Item, Add Found Item (+ Edit Post mode), Item Details, My Posts, Saved Items, and Profile.
- **Offline-First Room Database**: Full CRUD persistence (`Item`, `ItemDao`, `AppDatabase`, `ItemRepository`) with Kotlin `Flow` reactive updates and automatic demo data seeding on first launch.
- **Gallery Photo Picker**: Selects images via Android Photo Picker (`PickVisualMedia`) and copies them into app-private storage so photos persist reliably across app restarts.
- **Dynamic Search & Multi-Filtering**: Search by item name, description, location, or notes; filter by 8 categories, Lost/Found status, active-only, 9 predefined campus locations, and sort by newest/oldest.
- **Campus Location Tagging**: Predefined campus zones with zone codes and latitude/longitude coordinates ready for Google Maps SDK integration.
- **Firebase-Ready Architecture**: `RemoteSyncDataSource` interface inside `AppContainer` allows plugging in Firebase Firestore & Storage later without changing ViewModels or Compose screens.

## How to Open & Run in Android Studio
1. Extract `FindIt-Campus-Lost-Found.zip`.
2. Open **Android Studio** (Ladybug / Meerkat or newer recommended, JDK 17).
3. Click **Open** and select the extracted `FindIt/` folder.
4. Wait for **Gradle Sync** to finish downloading dependencies.
5. Run on any Android 8.0+ (API 26+) emulator or physical device.
