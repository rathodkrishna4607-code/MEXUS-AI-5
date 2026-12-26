# NEXUS AI 5 — Android Image Upscaler

An Android Studio project for offline 2× / 4× image enlargement and a lightweight sharpening pass.

## Important capability note
This is **not NVIDIA DLSS 5** and it does not inject into, intercept, or upscale live frames from other Android games. NVIDIA DLSS is a game/graphics-pipeline technology requiring supported game and GPU integration. This app enhances imported images and screenshots.

## Build an APK
1. Install Android Studio (current stable) with Android SDK Platform 35.
2. Open this folder in Android Studio.
3. Allow Gradle sync to finish.
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

Minimum Android version: Android 8.0 (API 26).

## Build without Android Studio (using GitHub Actions)
1. Create a new GitHub repository and upload the contents of this project ZIP (extract it first).
2. Open the repository's **Actions** tab.
3. Select **Build NEXUS AI 5 APK** and tap **Run workflow** (or wait for the first push build).
4. When the run finishes, open it and download the **NEXUS-AI-5-debug-APK** artifact.
5. Extract the artifact ZIP on your phone and install `app-debug.apk`. Android may ask you to allow installation from your browser or file manager.

The workflow builds the APK on GitHub's hosted runner; Android Studio is not required on your phone.
