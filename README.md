# GoJourney AI – Day 1 Foundation Build

A production-quality native Android application designed with modern Jetpack Compose, Kotlin, and Material Design 3 guidelines. This project serves as the foundational architecture for **GoJourney AI**, a smart AI-powered travel planning companion.

---

## 🛠️ Technology Stack & Architecture

As per the native container runtime requirements, this project is built entirely as a high-fidelity **Native Android Application** using standard Kotlin and Jetpack Compose:

*   **Language**: Kotlin (100% Type-safe)
*   **Build System**: Gradle Kotlin DSL (`build.gradle.kts`) with Centrally Managed Version Catalogs (`libs.versions.toml`)
*   **UI Framework**: Jetpack Compose with strict Material Design 3 (M3) guidelines
*   **Navigation**: Jetpack Navigation Compose with dedicated screen routes
*   **Local State Persistence**: Android standard SharedPreferences (configured via custom `PrefsManager`)
*   **Design Pattern**: Clean MVVM (Model-View-ViewModel) state-driven architecture

---

## 🚀 Day 1 Accomplished Milestones

### 1. Brand Theming (`Color.kt` & `Theme.kt`)
Enforced a custom **Slate-Tech Premium Aesthetic** adhering to specified brand colors:
*   **Primary**: Royal Blue `#2563EB`
*   **Secondary**: Emerald Green `#10B981`
*   **Accent**: Amber Gold `#F59E0B`
*   **Backgrounds**: Rich Dark Slate (`#0F172A`) for premium dark mode and Soft Slate (`#F8FAFC`) for light mode.
*   **Dynamic Theme Toggle**: Fully configurable in the settings screen with live-swapping support.

### 2. Custom Adaptive Launcher Icon
Replaced the default Android icon with a beautiful custom adaptive design:
*   **Foreground Layer**: Layered vector silhouette of a high-contrast digital paper airplane representing swift smart travel.
*   **Background Layer**: Sophisticated diagonal linear gradient transitioning from our brand primary Blue to deep Slate.

### 3. Animated Splash Screen (`SplashScreen.kt`)
*   Displays **GoJourney AI** header paired with the tagline: *"Plan Smarter. Travel Better."*
*   Features a smooth 1500ms fade-in cinematic entry animation.
*   Automatically checks state via `PrefsManager` after 3 seconds to route the user dynamically (Onboarding ➔ Login ➔ Home).

### 4. Interactive Onboarding Pager (`OnboardingScreen.kt`)
*   Implemented a horizontal swipe pager with 3 beautiful, information-rich slides:
    1.  **AI Travel Planner**: *"Plan trips with artificial intelligence."*
    2.  **Budget Friendly**: *"Travel smarter without overspending."*
    3.  **Explore the World**: *"Discover amazing destinations effortlessly."*
*   Includes page indicator dots, an easy-to-tap **Skip** button, a responsive **Next** slide driver, and a vibrant **Get Started** button on the final page.

### 5. Multi-Screen Navigation & Bottom Scaffold
Configured central orchestration with clean routing:
*   **Splash Screen**
*   **Onboarding Slides**
*   **Login Experience (Placeholder)**: Features filled inputs, login simulations, and an accessible guest escape button.
*   **Home Dashboard (Placeholder)**: Rich layout optimizing search textareas for the upcoming AI prompt planner, a dynamic categories horizontal scroller, and detailed destination itinerary cards with rating star indicators and budget badges.
*   **Profile Explorer**: Detailed statistics cards ("Planned Trips", "Visited Locations", "Calculated Savings") and a series of custom preference lists.
*   **Settings Controller**: Live dark mode switch triggers, currency preferences, and a live integration validation grid.

---

## 📁 Folder Structure Reference

The codebase is organized following a **Clean Modular Feature-by-Feature** approach:

```text
/app/src/main/java/com/example/
├── core/
│   ├── navigation/
│   │   └── Screen.kt           # Centralized type-safe route keys
│   └── preferences/
│       └── PrefsManager.kt     # SharedPreferences local cache manager
├── features/
│   ├── auth/
│   │   └── LoginScreen.kt      # Modern authentication experience
│   ├── home/
│   │   └── HomeScreen.kt       # Travel search, filters, and cards
│   ├── onboarding/
│   │   └── OnboardingScreen.kt # Multi-slide horizontal pager flow
│   ├── profile/
│   │   └── ProfileScreen.kt    # Travel stats and badges explorer
│   ├── settings/
│   │   └── SettingsScreen.kt   # System preferences and Firebase check
│   └── splash/
│       └── SplashScreen.kt     # Animated cinematic entry
├── ui/
│   └── theme/
│       ├── Color.kt            # Custom color palette definitions
│       ├── Theme.kt            # Light/Dark scheme configurations
│       └── Type.kt             # Material typography profiles
└── MainActivity.kt             # Main entrypoint and navigation setup
```

---

## 📦 Required Dependencies

The core libraries are centralized inside `gradle/libs.versions.toml` and declared in `app/build.gradle.kts`:

```kotlin
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  
  // Navigation & Local Cache
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.datastore.preferences)
  
  // Prepared Firebase Services Modules (BOM Managed)
  implementation("com.google.firebase:firebase-auth")
  implementation("com.google.firebase:firebase-firestore")
  implementation("com.google.firebase:firebase-storage")
  implementation("com.google.firebase:firebase-messaging")
  
  // Room Database & Coroutines
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
}
```

---

## ⚙️ Setup & Running Instructions

### Prerequisites
1.  **Android Studio** (Koala or newer recommended).
2.  **JDK 11** or higher configured in your environment.
3.  An Android Device or Android Virtual Device (AVD) running API Level 24 (Android 7.0) or higher.

### Run on Local Machine
1.  **Clone / Import**: Open Android Studio, select **File > New > Import Project** and choose the root directory.
2.  **Gradle Sync**: Android Studio will automatically resolve all dependencies via the standard `libs.versions.toml` catalog and synchronize.
3.  **Deploy**: Connect your physical Android device or launch your emulator, then click the **Run** button (green arrow) in the toolbar.

---

## 🚀 Day 2 Accomplished Milestones

### 1. Robust Authentication Service (`AuthService.kt`)
*   Designed a clean repository and service wrapper `AuthService` handling **Firebase Authentication** (`FirebaseAuth`) and **Cloud Firestore** (`FirebaseFirestore`) synchronization.
*   Supports full-featured **Simulation Fallback Mode**: If the app runs without an active `google-services.json` in local or AI Studio runtimes, the app gracefully falls back to local preference simulation. This guarantees **100% build reliability and testability** while keeping the app entirely interactive.

### 2. Multi-Method Authentication Gateways
*   **Email & Password Login**: Fully interactive with password reveal controls, form validation checking, and feedback alert messages.
*   **Email & Password Sign-Up (`SignUpScreen.kt`)**: Interactive screen capturing user's Full Name, Email, Password, and Confirm Password. Integrates robust client validations (empty checks, email regex, minimum 6-character length, mismatch detection) and syncs user profiles inside Firestore's `users` collection upon successful registration.
*   **Google Sign-In**: A modern outline button utilizing beautiful gradient strokes representing automated authentication with Google. Integrates profile document creation (uid, name, email, avatar, login method, createdAt) in Cloud Firestore.
*   **Forgot Password (`ForgotPasswordScreen.kt`)**: Safe recovery route sending password reset instructions via Firebase Auth or simulated alerts.
*   **Explore as Guest**: Escape gate that allows users to bypass authorization and marks accounts as "Guest" locally, limiting premium cloud-backed traits.

### 3. State-Driven Profile Experience (`ProfileScreen.kt`)
*   Retrieves and renders the current user's profile details.
*   Generates a beautifully animated dynamic circle avatar with the first letter of the user's name.
*   Includes statistics badges reflecting the account type (Registered vs Guest), sync status, and saved travel cards.
*   Provides a highly responsive **Sign Out** option that clears the local preference cache, logs out of Firebase, and re-locks navigation behind the authentication gate.

### 4. Smart Session Management
*   Splash screen queries `AuthService.getCurrentUser()`. If an active Firebase or simulated session is detected, the app automatically skips the login screen and boots straight to the home dashboard.

---

## 🔥 Firebase Setup & Integration Guide

To connect **GoJourney AI** to your live Firebase project, follow these instructions:

### Step 1: Create a Firebase Project
1.  Go to the [Firebase Console](https://console.firebase.google.com/).
2.  Click **Add Project** and name it **GoJourney AI**.
3.  Choose whether to enable Google Analytics (optional).

### Step 2: Register the Android App
1.  Inside your Firebase Project overview, click the **Android icon** to add an app.
2.  Enter the package name/applicationId exactly as configured in `app/build.gradle.kts` under `android.defaultConfig.applicationId`:
    ```kotlin
    com.aistudio.gojourneyai.fwyqug
    ```
3.  (Optional) Enter an app nickname (e.g., `GoJourney AI`).
4.  Enter your **SHA-1 certificate fingerprint**. (Run `./gradlew signingReport` or the Gradle `signingReport` task in Android Studio to retrieve it. This is required for Google Sign-In support).
5.  Click **Register App**.

### Step 3: Download and Place Configuration File
1.  Download the generated `google-services.json` file.
2.  Copy/paste or drag the `google-services.json` file into the `/app/` directory of your project (e.g. `/app/google-services.json`).

### Step 4: Enable Authentication Methods
1.  In the Firebase console sidebar, navigate to **Build > Authentication**.
2.  Click **Get Started**.
3.  Under the **Sign-in method** tab, enable:
    *   **Email/Password** (Enable both Email/Password and Passwordless Sign-In if desired).
    *   **Google** (Configure the web SDK client ID and client secret, which are automatically generated for you).

### Step 5: Configure Cloud Firestore Database
1.  Navigate to **Build > Firestore Database**.
2.  Click **Create Database**.
3.  Choose your database location and click Next.
4.  Select **Start in test mode** (for rapid development) or configure security rules as follows:
    ```javascript
    rules_version = '2';
    service cloud.firestore {
      match /databases/{database}/documents {
        match /users/{userId} {
          allow read, write: if request.auth != null && request.auth.uid == userId;
        }
      }
    }
    ```
5.  Click **Enable**.

---

## 🔮 Future Roadmap (Day 3 Prep)
The authentication gateways are 100% complete. In Day 3, we will implement:
*   **AI Trip Planner**: Integrating Gemini API to construct customized travel routes.
*   **Dynamic Firestore Sync**: Storing planned routes to Firestore in real-time under user documents.
