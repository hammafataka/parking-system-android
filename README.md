# Parking System Android Application

A modern Android application designed to manage parking reservations, explore available spots, and manage user profiles. Built with Jetpack Compose and following modern Android development practices.

## 🚀 Features

- **User Authentication**: Secure login and registration system with encrypted token storage.
- **Explore Parking**: Search and find available parking spots in various garages.
- **Reservations**: Easy-to-use interface for booking and managing parking slots.
- **User Profile**: Personalize your experience with preferences for notifications and preferred locations.
- **Real-time Updates**: (Implicit) Status tracking for parking availability.

## 🛠 Tech Stack

- **Language**: [Kotlin](https://kotlinlang.org/)
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material Design 3
- **Networking**: [Retrofit](https://square.github.io/retrofit/) & [OkHttp](https://square.github.io/okhttp/)
- **Architecture**: MVVM (Model-View-ViewModel)
- **Dependency Injection**: Manual injection (initialized in `ParkingApp`)
- **Navigation**: [Jetpack Compose Navigation](https://developer.android.com/jetpack/compose/navigation)
- **Concurrency**: Kotlin Coroutines & Flow
- **Data Serialization**: Jackson / Gson
- **Security**: Encrypted Shared Preferences for token storage

## 📁 Project Structure

```text
app/src/main/java/dev/mfataka/parkingsystem/
├── api/            # Networking layer (Retrofit, API clients, Token management)
├── components/     # Reusable UI components
├── dto/            # Data Transfer Objects (Request/Response models)
├── repository/     # Data source abstraction
├── view/           # Compose Screens (Home, Explore, Reserve, Profile)
├── viewmodel/      # Business logic and UI state management
├── state/          # UI state definitions (e.g., UiState)
├── utils/          # Helper classes and utilities
└── ParkingApp.kt   # Application class for global initialization
```

## 🚦 Getting Started

### Prerequisites

- Android Studio Ladybug or newer
- JDK 17+
- Android SDK 34+

### Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/parkingsystem2.git
   ```
2. Open the project in Android Studio.
3. Sync the project with Gradle files.
4. Run the application on an emulator or a physical device.

## 🏗 Key Components

- **`ProfileScreen.kt`**: Handles user login, registration, and preference settings like notifications and preferred garages.
- **`EncryptedTokenStore`**: Ensures user authentication tokens are stored securely using Android's Security library.
- **`UiState`**: A sealed class pattern used across ViewModels to handle Loading, Success, and Error states consistently.

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.
