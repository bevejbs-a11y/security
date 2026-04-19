# Privacy Firewall Pro - Data Control & Permission Security System

An advanced, production-level Android application designed to give users unprecedented visibility and control over their privacy, while strictly adhering to Android's security boundaries and sandboxing mechanisms.

## 🌟 Advanced "Pro" Features
1. **Real-Time Permission Monitor**: Uses Android's `AccessibilityService` (specifically window state changes) combined with `PackageManager` data to detect when high-risk apps come into the foreground, logging inferred usage of sensitive permissions.
2. **Smart Notification Alerts**: Analyzes usage logs and issues high-priority notifications (e.g., *"Instagram accessed Camera 3 times recently"*). Uses smart throttling and grouping to prevent notification spam.
3. **Enhanced Privacy Dashboard**: Modern Jetpack Compose UI showcasing a "Today's Privacy Summary", live alerts, and top high-risk apps on a single screen.
4. **App Risk Engine**: Automatically calculates a Risk Score (0-100) based on permission weight (e.g., Location=25, Contacts=20), total permission count, and system app status.
5. **Secure Vault**: Manually store sensitive data (notes, contacts) via hardware-backed AES/GCM encryption. 100% offline.
6. **Permission Control Assistant**: Guides users to revoke access by linking directly into the Android OS Application Details screen, ensuring compliant and native control.
7. **Safe Data Mode (Simulation)**: A zero-trust demonstration mode that displays fake, mock contact data and empty storage to illustrate how isolated sandboxing looks from a malicious app's perspective, without requiring root or modifying the underlying OS.

## 🛠️ Architecture & Tech Stack
* **Language**: Kotlin
* **UI**: Jetpack Compose
* **Local Storage**: Room Database (with Live Flow updates)
* **Background Tasks**: `WorkManager` & `AccessibilityService`
* **Notifications**: Android 13+ Notification Channels
* **Security**: `AndroidKeyStore` (AES/GCM/NoPadding)
* **Architecture**: MVVM (Model-View-ViewModel)

## 🚀 How to Build & Run
1. Open **Android Studio** (Flamingo or newer).
2. Select **File > Open** and point to the `PrivacyFirewall` folder.
3. Sync Gradle.
4. Run on a physical Android device or Emulator (API 26+).
5. **IMPORTANT:** To test the Smart Alerts, you must manually enable the **Accessibility Service** (`PrivacyFirewall`) inside the Android Settings under *Settings > Accessibility*.

## 🛡️ Security Limitations & Compliance
This app is designed to be **100% compliant with Google Play Policies**.
- It **does not** claim to modify or intercept OS-level API calls (which requires Root or Xposed).
- It **does not** duplicate or hijack system contacts silently.
- It uses legitimate heuristics (Accessibility window focus + Manifest permissions) to warn users about potential risk.
- All "Safe Data" features operate strictly within the app's own sandbox context.
