# Jarvis Lock

Lightweight native Kotlin Android app for Samsung Galaxy A15.

## Function
Say **"Jarvis, lock my phone"** (or a natural variation containing `Jarvis` and `lock`) and the app calls the legitimate Android `DevicePolicyManager.lockNow()` API.

## Requirements
- Android Studio with JDK 17
- compileSdk 35 / targetSdk 35 / minSdk 26
- Samsung Galaxy A15 or compatible Android device

## First setup
1. Install the debug APK or run from Android Studio.
2. Open Jarvis Lock.
3. Tap **Enable Lock Permission** and approve the Android Device Administrator request.
4. Tap **Allow Microphone** and grant microphone permission.
5. On Android 13+, allow notifications so the required microphone foreground-service notification can be shown.
6. Tap **Start Jarvis**.
7. Say: **Jarvis, lock my phone**.

After setup, the voice command itself does not show a confirmation dialog or permission prompt. `lockNow()` is called directly when the command is detected.

## Android background limitation
Modern Android versions restrict starting microphone foreground services from certain background states, including boot. The boot receiver makes a best-effort start and catches failures. It does not use an exploit or bypass. If Samsung/Android blocks it, open Jarvis Lock and press **Start Jarvis**.

## Samsung battery settings
Samsung may put apps into sleeping/deep-sleeping mode. If continuous listening stops after long inactivity, remove Jarvis Lock from Samsung's sleeping/deep-sleeping app lists where available.

## Build
Open this folder in Android Studio and let Gradle sync. Build the `app` module.
