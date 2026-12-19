# 763 — Personal Offline Music Player

A small Android music player project built with Kotlin, Jetpack Compose and Android Media3.

## Included in this first build
- Scans music indexed by Android MediaStore.
- Search by song title or artist.
- Shuffle-all creates a shuffled queue with each track appearing once in that queue.
- Basic playback, previous/next, and a persistent MediaSession service for background playback.
- Dark interface with red accents.

## Build an APK on Windows
1. Install **Android Studio** (latest stable) and its Android SDK Platform 35.
2. Extract this ZIP.
3. In Android Studio choose **Open**, then select the extracted `763` folder.
4. Allow Gradle sync to finish. If prompted, install the missing Android SDK/build tools.
5. Connect your Android phone with USB debugging enabled, or use Build > Build Bundle(s) / APK(s) > Build APK(s).
6. Find the debug APK at `app/build/outputs/apk/debug/app-debug.apk`.
7. Transfer it to your phone and install it. You may need to allow installation from that file manager.

## Notes
- Source project. See HOW_TO_GET_APK_ON_PHONE.md to build an installable APK in the cloud.
- On Android 13+, grant the app its music/audio permission when prompted.
- The app reads audio files that Android has indexed in shared storage. Files in unusual folders may need to be rescanned or indexed by Android first.
- This is an initial personal-use build, not a finished Play Store release.
