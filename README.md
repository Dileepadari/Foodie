<div align="center">
  
# 🍔 Foodie App

**A simple, easy-to-use food delivery app built entirely with Kotlin and Jetpack Compose on the principle of MVVM with Modern Android Architecture Components.**

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/kotlin-%237F52FF.svg?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
<br>
![DataStore](https://img.shields.io/badge/DataStore-4285F4?style=for-the-badge&logo=android&logoColor=white)
![Dagger Hilt](https://img.shields.io/badge/Dagger%20Hilt-000000?style=for-the-badge&logo=android&logoColor=white)

</div>

---

## 📌 Overview

This project serves as a showcase for modern Android development practices, following an **MVVM** architecture and utilizing the latest Jetpack libraries. It features food item browsing, restaurant tracking, an interactive cart, and a fully customizable user interface.

---
## ✨ Features

- **Restaurant & Food Browsing**: Browse through a curated list of restaurants and food items.
- **Detailed Menus**: View detailed menus for each restaurant and track vegetarian/non-vegetarian options.
- **Cart Management**: Add, remove, and track items in your cart with a dynamic price calculation.
- **Order History**: View your past orders and easily reorder your favorite items.
- **Search Logic**: Real-time filtering logic to easily search and find specific dishes and restaurants.
- **Dynamic User Profile**: Register and log in securely, with your profile state persisted using DataStore.

## 📸 Application Previews

Here is a glimpse of the app in action:

| Onboarding | Login | Profile |
| :---: | :---: | :---: |
| <img src="screenshots/onboarding.png" width="250"/> | <img src="screenshots/login.png" width="250"/> | <img src="screenshots/profile.png" width="250"/> |

| Home | Details | Cart |
| :---: | :---: | :---: |
| <img src="screenshots/home.png" width="250"/> | <img src="screenshots/details.png" width="250"/> | <img src="screenshots/cart.png" width="250"/> |

## 🛠️ Architecture & Tech Stack

This project leverages the **MVVM (Model-View-ViewModel)** architecture for great scalability and separation of concerns:
* `presentation`: UI code and navigation setup for each individual page (Home, Search, Cart, Profile, etc.).
* `domain`: Business logic, use cases, and repository interfaces.
* `data`: Data sources, repository implementations, and local persistence.

### Technologies Used
* **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose)
* **Local Persistence**: [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
* **Concurrency**: [Coroutines & Flow](https://kotlinlang.org/docs/reference/coroutines-overview.html)
* **Dependency Injection**: [Dagger Hilt](https://dagger.dev/hilt/)
* **Navigation**: [Jetpack Compose Navigation](https://developer.android.com/jetpack/compose/navigation)
* **Splash Screen**: [Splash API](https://developer.android.com/develop/ui/views/launch/splash-screen)

## 🚀 How to Run

1. **Clone the repository:**
   ```bash
   git clone https://github.com/Dileepadari/Foodie.git
   ```
2. **Open in Android Studio:**
   Open Android Studio Beta 3 or above and select `File > Open`, then choose the cloned directory.
3. **Build and Run:**
   - Wait for Gradle to finish syncing.
   - Select an emulator or connect a physical device.
   - Click the **Run** ▶️ button in Android Studio, or run `./gradlew assembleDebug` from the command line.

## 📞 Contact

Wanna reach out to me? DM me at 👇

- Drop a mail to: adaridileep@gmail.com
- My Portfolio: dileepadari.dev

## 📄 License

This project is distributed under the terms of the **MIT License**. See the [LICENSE](LICENSE.md) file for more information.
