# Caker

Caker is a Kotlin Android app for browsing cakes from the [Waracle cake feed](https://raw.githubusercontent.com/Waracle/mobile-coding-test-api/refs/heads/main/cakes). It keeps the first cake with each distinct title and sorts the results alphabetically. Tap a cake to see its photo and description, or pull down to refresh the list.

If the first request fails or returns no cakes, the screen shows a message and a **Retry** button. If a refresh fails, the previous list stays visible. Coil displays a placeholder when a photo cannot be loaded.

## Run locally

1. Open the repository root in Android Studio. Use JDK 21 for Gradle and install Android SDK Platform 37.1 through SDK Manager.
2. Sync Gradle and select the **app** run configuration.
3. Run on an emulator or device with Android 7.0 (API 24) or later. The live feed and photos require internet access. No API key is needed.

To build the debug APK from the repository root, run the Gradle wrapper.

```sh
./gradlew :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## How the app works

[MainActivity](app/src/main/java/com/ayodele/caker/MainActivity.kt) creates the HTTP client, repository, use case and ViewModel. It collects the ViewModel’s state with lifecycle awareness and passes it to the Compose screen.

| Layer | Responsibility |
| --- | --- |
| [Data](app/src/main/java/com/ayodele/caker/data) | Ktor fetches the feed. Kotlin serialization decodes the JSON, and the mapper converts the API’s `desc` field to `Cake.description`. |
| [Domain](app/src/main/java/com/ayodele/caker/domain) | `GetCakesUseCase` removes duplicates by exact title and sorts the remaining cakes. |
| [Presentation](app/src/main/java/com/ayodele/caker/presentation/ui) | `CakeViewModel` handles load, selection and dismissal intents. Jetpack Compose renders the list and details dialog from `CakeState`. |

## Unit tests

```sh
./gradlew :app:testDebugUnitTest
```

The [unit tests](app/src/test/java/com/ayodele/caker) use JUnit, Kotlin coroutine test dispatchers, a fake repository and Ktor’s mock engine. They run locally without an emulator or live API requests. Open `app/build/reports/tests/testDebugUnitTest/index.html` for the results.

**Known issue**

Two repository tests for empty arrays and malformed JSON use `application/json` responses. The [Ktor configuration](app/src/main/java/com/ayodele/caker/data/CakeHttpClient.kt) registers JSON decoding only for `text/plain`, the content type used by the raw GitHub feed. Those tests fail before the expected decoding behavior can be verified.

## AI assistance

I used AI during development in the following areas.

- **UI prototyping** — Creating temporary sample cakes, finding image URLs for Coil testing, adding an image fallback and tuning the staggered list animation.
- **Testing and verification** — Writing and reviewing unit tests for the repository, use case and ViewModel.
- **Documentation** — Drafting this README and summarizing the AI-assisted work.
