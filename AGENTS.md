# Repository Guidelines

## Project Structure & Module Organization

This repository is a single-module Android application. The `:app` module contains the application code and configuration. Kotlin sources live under `app/src/main/java/com/example/storecart/`; `MainActivity.kt` is the app entry point, and `ui/theme/` holds the Compose color, typography, and theme definitions. Android resources such as layouts-independent assets, strings, and launcher icons are in `app/src/main/res/`. Local JVM tests belong in `app/src/test/`, while device or emulator tests belong in `app/src/androidTest/`. Shared Gradle configuration is in the root `build.gradle.kts`, `settings.gradle.kts`, and `gradle/` directory.

## Build, Test, and Development Commands

Run commands from the repository root using the Gradle wrapper:

- `./gradlew assembleDebug` (Windows: `gradlew.bat assembleDebug`) builds a debug APK.
- `./gradlew test` runs local JVM unit tests.
- `./gradlew connectedAndroidTest` runs instrumentation tests on a connected device or emulator.
- `./gradlew installDebug` builds and installs the debug app on a connected device.

Use Android Studio with an installed Android SDK to run and debug the app. The project targets SDK 35 and supports Android API 24 and later.

## Coding Style & Naming Conventions

Use Kotlin and follow standard Kotlin conventions: four spaces for indentation, `UpperCamelCase` for classes and composables, and `lowerCamelCase` for functions, properties, and local variables. Keep package names lowercase and place files in the directory matching their package. Compose UI should use descriptive composable names and remain consistent with the existing theme components. Keep dependency versions in the version catalog under `gradle/` rather than hardcoding versions in module dependencies.

## Testing Guidelines

Tests use JUnit for local tests and AndroidX JUnit/Espresso for instrumentation tests. Name test classes with a `Test` suffix and test methods for the behavior they verify. Run `./gradlew test` for local changes; run `./gradlew connectedAndroidTest` when a change depends on Android framework or UI behavior. Add tests alongside the relevant existing source test tree.

## Commit & Pull Request Guidelines

Git history is not available in this working directory, so repository-specific commit conventions could not be confirmed. Use concise imperative commit subjects, such as `Add cart item summary`. Pull requests should describe the user-visible change, note relevant testing and results, link related issues, and include screenshots for UI changes. Keep changes focused and call out any setup or configuration changes.

## Configuration

Do not commit machine-specific SDK paths or secrets. Keep local Android SDK configuration in the developer's local environment and review `local.properties` before sharing changes.
