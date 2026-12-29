# NiaClone

NiaClone is an Android learning project built with Kotlin and Jetpack Compose. It follows a modular architecture inspired by the Now in Android sample and includes shared Gradle convention plugins, Hilt dependency injection, Navigation 3, and core modules for models, common utilities, and navigation.

## Technology stack

- Kotlin 2.3
- Jetpack Compose with Material 3
- Android Gradle Plugin 9.3.2
- Gradle 9.6
- Android Navigation 3
- Hilt and KSP
- Kotlin Coroutines and kotlinx-datetime
- JUnit, Turbine, and Kotlin test
- JDK 17

## Project structure

```text
app/                         Android application entry point
build-logic/convention/      Shared Gradle convention plugins
core/
  common/                    Dispatchers, coroutine scopes, and Result utilities
  model/                     Shared domain and UI models
  navigation/                Navigation 3 state and back-stack helpers
gradle/libs.versions.toml    Central dependency and plugin versions
docs/                        Project and learning guides
```

The Gradle project is:

```text
:app
:core:common
:core:model
:core:navigation
```

Convention plugins keep module configuration consistent. They are applied through IDs such as `niaclone.android.application`, `niaclone.android.library`, `niaclone.jvm.library`, and `niaclone.hilt`.

## Prerequisites

Install the following before opening the project:

1. **JDK 17 or newer**
   - Gradle, Gradle build logic, and included builds use JDK 17.
   - Set `JAVA_HOME` to the JDK installation and ensure `java -version` reports 17 or newer.
2. **Android Studio**
   - An up-to-date stable release is recommended.
3. **Android SDK**
   - Compile SDK: 37
   - Target SDK: 36
   - Minimum SDK: 24
   - Install the required SDK Platform and Android SDK Build-Tools through **SDK Manager**.

The project does not require Android Studio if you use the Gradle wrapper, but the Android SDK must be available locally.

## Getting started

### 1. Clone the repository

```bash
git clone https://github.com/codewithvikas/niaclone.git
cd niaclone
```

### 2. Configure the Android SDK

Android Studio normally creates `local.properties` for you. If the file is missing, create it in the repository root:

```properties
sdk.dir=/absolute/path/to/your/Android/sdk
```

Common macOS locations include `$HOME/Library/Android/sdk`; Linux commonly uses `$HOME/Android/Sdk`. `local.properties` is local machine configuration and must not be committed.

### 3. Open and sync

Open the repository in Android Studio, select JDK 17 under **Gradle JDK**, and allow Gradle sync to finish. The wrapper will download the configured Gradle 9.6 distribution.

Verify the setup from a terminal:

```bash
./gradlew --no-daemon projects
```

On Windows:

```bat
gradlew.bat --no-daemon projects
```

## Build variants

The app has separate `demo` and `prod` product flavors.

| Variant | Application ID | Use |
|---|---|---|
| `demoDebug` | `com.example.niaclone.demo.debug` | Local development with debug build settings |
| `demoRelease` | `com.example.niaclone.demo` | Demo release build |
| `prodDebug` | `com.example.niaclone.debug` | Production configuration in debug mode |
| `prodRelease` | `com.example.niaclone` | Production release build |

Build one variant from the command line:

```bash
./gradlew :app:assembleDemoDebug
./gradlew :app:assembleProdDebug
```

APK output locations:

```text
app/build/outputs/apk/demo/debug/
app/build/outputs/apk/prod/debug/
```

In Android Studio, select the corresponding variant in **Build > Select Build Variant**.

## Running the app

Create or start an Android emulator with API 24 or newer, or connect a physical device with USB debugging enabled.

Then run the `app` configuration from Android Studio, or use:

```bash
./gradlew :app:installDemoDebug
adb shell am start -n com.example.niaclone.demo.debug/com.example.niaclone.MainActivity
```

For the production flavor:

```bash
./gradlew :app:installProdDebug
adb shell am start -n com.example.niaclone.debug/com.example.niaclone.MainActivity
```

## Common Gradle commands

```bash
# Clean generated build outputs
./gradlew clean

# Compile and assemble both debug flavors
./gradlew :app:assembleDemoDebug :app:assembleProdDebug

# Run JVM unit tests
./gradlew test

# Run unit tests for the demo variant
./gradlew testDemoDebugUnitTest

# Run unit tests for the prod variant
./gradlew testProdDebugUnitTest

# Run Android instrumentation tests on a connected device/emulator
./gradlew connectedDemoDebugAndroidTest

# List all projects
./gradlew projects

# List available Gradle tasks
./gradlew tasks
```

## Development guide

### Add or change dependencies

Add dependency versions and aliases in `gradle/libs.versions.toml`, then reference them from a module with a typesafe alias:

```kotlin
dependencies {
    implementation(libs.androidx.core.ktx)
    testImplementation(libs.junit)
}
```

Do not hard-code dependency versions inside module build files.

### Add a new Android module

1. Create the module directory and source sets.
2. Add `include(":module:path")` to `settings.gradle.kts`.
3. Apply the appropriate convention plugin in the module's `build.gradle.kts`.
4. Use project accessors or explicit project dependencies consistently.
5. Run `./gradlew :module:path:test` or `:module:path:assemble`.

Example:

```kotlin
plugins {
    alias(libs.plugins.niaclone.android.library)
}

android {
    namespace = "com.example.niaclone.example"
}
```

### Module conventions

- Put shared immutable data types in `core:model`.
- Put shared Kotlin/JVM utilities and dispatchers in `core:common`.
- Keep navigation keys and navigation state in `core:navigation`.
- Use Hilt for application and Android dependency injection.
- Keep feature code in focused modules as the architecture grows.
- Prefer small module APIs and avoid feature modules depending directly on implementation details.

### Tests

- JVM tests belong in `src/test`.
- Android instrumentation tests belong in `src/androidTest`.
- Tests in Kotlin/JVM modules may use JUnit, Kotlin test, Turbine, and kotlinx-coroutines-test.
- Android library tests use the AndroidJUnit and Espresso dependencies available in the version catalog.

Before opening a pull request, run the relevant variant unit tests and assemble the app:

```bash
./gradlew testDemoDebugUnitTest testProdDebugUnitTest :app:assembleDemoDebug
```

## Troubleshooting

### Gradle says Java 17 is required

Set Android Studio's Gradle JDK to JDK 17 or a newer compatible JDK, or set `JAVA_HOME` in your terminal before running Gradle.

```bash
java -version
echo "$JAVA_HOME"
```

### Android SDK is not found

Create `local.properties` in the repository root and set `sdk.dir` to the absolute SDK path.

### Gradle dependencies fail to download

Check network access and proxy settings. Gradle uses Google Maven and Maven Central for dependencies.

### A generated build directory or stale cache causes issues

Start with a focused clean:

```bash
./gradlew clean
```

If the problem persists, stop Gradle and clear only the local project configuration cache:

```bash
./gradlew --stop
rm -rf .gradle/configuration-cache
```

Do not commit `build/`, `.gradle/`, `local.properties`, or IDE local cache files.

## Further documentation

- [Now in Android clone guide](docs/now-in-android-clone-guide.md)
- [Nia DSA machine coding guide](docs/nia-dsa-machine-coding.md)