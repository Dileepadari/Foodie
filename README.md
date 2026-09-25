<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="./docs/assets/adk_dev_logo_light.png">
  <img src="./docs/assets/adk_dev_logo_dark.png" width="150" alt="ADK DEV" loading="lazy">
</picture>

# Foodie

**A food delivery app built entirely in Kotlin and Jetpack Compose, on MVVM with modern Android architecture components.**

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin_1.9-%237F52FF.svg?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
<br>
![DataStore](https://img.shields.io/badge/DataStore-4285F4?style=for-the-badge&logo=android&logoColor=white)
![Dagger Hilt](https://img.shields.io/badge/Dagger%20Hilt-000000?style=for-the-badge&logo=android&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-3DA639?style=for-the-badge)

<br>

[![CI](https://github.com/Dileepadari/Foodie/actions/workflows/ci.yml/badge.svg)](https://github.com/Dileepadari/Foodie/actions/workflows/ci.yml)

**[Developer documentation](./DEVDOC.md)** &middot; [Screens](#screens) &middot; [Getting started](#getting-started)

</div>

---

## Overview

A showcase of modern Android practices: MVVM, Jetpack libraries throughout, and no XML layouts.
It browses restaurants and dishes, tracks a cart with live pricing, keeps an order history, and
persists the signed-in profile locally with DataStore.

The app ships a single light palette. There is no dark theme, so there is one set of screenshots
rather than the usual pair.

## Features

- **Restaurant and food browsing**: a curated list of restaurants and dishes.
- **Detailed menus**: per-restaurant menus, with vegetarian and non-vegetarian marked.
- **Cart management**: add, remove and track items, with the bill recalculated as you go.
- **Order history**: past orders, and reordering from them.
- **Search**: real-time filtering across dishes and restaurants.
- **Local profile**: register and sign in, with the session persisted in DataStore. The password
  is stored as a salted PBKDF2 hash, never the password itself.

## Screens

| Onboarding | Login | Profile |
| :---: | :---: | :---: |
| <img src="screenshots/onboarding.png" width="250" alt="Onboarding" loading="lazy"/> | <img src="screenshots/login.png" width="250" alt="Login" loading="lazy"/> | <img src="screenshots/profile.png" width="250" alt="Profile" loading="lazy"/> |

| Home | Details | Cart |
| :---: | :---: | :---: |
| <img src="screenshots/home.png" width="250" alt="Home" loading="lazy"/> | <img src="screenshots/details.png" width="250" alt="Restaurant details" loading="lazy"/> | <img src="screenshots/cart.png" width="250" alt="Cart" loading="lazy"/> |

## Architecture and tech stack

MVVM, in three source sets:

* `presentation`: Compose UI and navigation, one package per screen.
* `domain`: models and repository interfaces.
* `data`: repository implementations, the fake data source, and local persistence.

### Built with

* **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose)
* **Local persistence**: [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
* **Concurrency**: [Coroutines and Flow](https://kotlinlang.org/docs/reference/coroutines-overview.html)
* **Dependency injection**: [Dagger Hilt](https://dagger.dev/hilt/)
* **Navigation**: [Compose Navigation](https://developer.android.com/jetpack/compose/navigation)
* **Splash**: [Core SplashScreen](https://developer.android.com/develop/ui/views/launch/splash-screen)

## Getting started

**You need a JDK 17 or newer.** Android Gradle Plugin 8.5 will not run on anything older, and
the build no longer pins a JDK path, so Gradle uses whatever `JAVA_HOME` points at.

```bash
git clone https://github.com/Dileepadari/Foodie.git
cd Foodie
./gradlew assembleDebug
```

Or open the directory in Android Studio, let Gradle sync, pick an emulator or device, and run.

Full setup, the data model and the known gaps are in [DEVDOC.md](./DEVDOC.md).

## Contact

- Email: adaridileep@gmail.com
- Portfolio: [dileepadari.dev](https://dileepadari.dev)

## License

MIT. See [LICENSE.md](./LICENSE.md).
