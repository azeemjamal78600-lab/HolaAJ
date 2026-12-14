# HolaByAJ — Fresh Android Project

HolaByAJ is an original Spanish-learning Android app project. This is a **complete Gradle project**.
It does not download, unzip, or build any older HolaStep archive.

## Included in this project

- 80 course lessons: 20 each for A1, A2, B1 and B2.
- Vocabulary with English meanings.
- Grammar explanations, practical dialogues and speaking tasks.
- Spanish-first mini stories with optional English meaning.
- Vocabulary listening and sound-pair practice.
- Spanish (Spain) text-to-speech playback (`es-ES`).
- Microphone-based turn-by-turn speech recognition.
- Transcript-match percentage and words-to-practise hints.
- Guided role-play section.
- Quiz and local progress tracking.

## Scoring transparency

The percentage compares the transcript recognised by Android speech recognition with the expected sentence. It is a **transcript match estimate**, not a professional acoustic pronunciation grade. It does not reliably measure accent, intonation, rhythm or individual phonemes.

## Important feature limitations

- TTS uses the Spanish voice installed on the Android device. Voice quality and offline support depend on the phone.
- Speech recognition depends on an installed Android recognition service and may require internet.
- This project does not include licensed native-speaker video/audio libraries.
- Continuous open-ended AI conversation and phoneme-level speech scoring require a secure backend and a speech/AI provider. No API keys are embedded in this app.

## Create the new GitHub repository from zero

1. On GitHub, create a repository named `HolaByAJ`.
2. Leave **Add a README file** unchecked.
3. Download this ZIP and extract it on your device/computer.
4. Open the extracted `HolaByAJ` folder. You should see `app`, `.github`, `build.gradle.kts`, `settings.gradle.kts`, and `gradle.properties`.
5. Upload the **contents of this folder** to the root of the new GitHub repository. Do not upload this ZIP as a single file.
6. Make sure `.github/workflows/android.yml` remains at exactly that path.
7. Commit the uploaded files to the `main` branch.
8. Open the repository's **Actions** tab.
9. Select **Build HolaByAJ APK** and tap **Run workflow** if it did not start automatically.
10. Wait for the run to finish with a green check.
11. Open the successful run and download the artifact named **HolaByAJ-APK**.
12. Extract the artifact and install `HolaByAJ-debug.apk` on your Android phone.

## Verify the app

- The launcher label should be **HolaByAJ**.
- The package/application ID is `com.holabyaj.app`.
- The APK artifact is named `HolaByAJ-APK`.
- The workflow builds the checked-out project directly using `gradle clean assembleDebug`; it does not reference any old ZIP.

## Build details

- Android Gradle Plugin: 8.7.3
- Kotlin: 2.0.21
- Gradle: 8.9 (provided by GitHub Actions)
- JDK: 17
- Compile SDK: 35
- Minimum Android: API 26

This source project has not been compiled in this authoring environment. The GitHub Actions run is the build verification step.
