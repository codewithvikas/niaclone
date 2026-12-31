# Now in Android — Step-by-Step Clone Guide (Build It From Scratch)

A hands-on, **bottom-up** 30-exercise workbook to help you rewrite the entire **Now in Android (NiA)** app from an empty folder — understanding **every concept,
module, dependency, pattern, and test** without confusion.

> **Companion document:** Read [now-in-android-cleaned.md](./now-in-android-cleaned.md) alongside this guide whenever you want deeper conceptual notes on Kotlin,
> Coroutines, Compose, Hilt, Room, ProtoBuf, or security. This guide turns those concepts into an exact **build order** so you never hit missing-dependency errors 
> while coding your clone.

**Structure:** 7 Levels, 30 Exercises, ordered strictly **bottom-up along the Gradle dependency graph** — 
so after every exercise your project compiles and passes its checkpoint.

---

## How to Use This Guide (Read First!)

### 1. Golden Rule: Build Bottom-Up, Never Top-Down

When *reading* an existing app, you often start at `MainActivity`.
When *building a clone from scratch*, starting at `MainActivity` causes constant errors because every screen depends on modules that don't exist yet.

Follow this exact order instead:

```text
Level 1: Empty project, Version Catalog, Convention Plugins, empty :app shell
   │
   ▼
Level 2: Zero-dependency foundation (model, common, navigation, analytics)
   │
   ▼
Level 3: Data sources (database, FTS, datastore-proto, datastore, network)
   │
   ▼
Level 4: Glue & business rules (notifications, data repos, sync protocol, domain use cases)
   │
   ▼
Level 5: Design system, catalog app, and shared UI cards/feeds
   │
   ▼
Level 6: Feature modules (api + impl), background sync, and final :app wiring
   │
   ▼
Level 7: Test doubles, unit/UI tests, Roborazzi screenshots, custom lint, benchmarks
```

### 2. Naming Your Clone

Create a fresh folder (for example, `~/AndroidStudioProjects/my-nia`). 
Use your own package prefix (for example, `com.example.myniaproject`) while keeping the **same module layout** (`:core:*`, `:feature:*:api`, `:feature:*:impl`, `:sync:*`, `:app`). 
That way you can compare any file side-by-side with the real `nowinandroid` repo without confusion.

### 3. Tech Stack Snapshot (Verified Against `gradle/libs.versions.toml`)

| Category | Version in this Repo | Notes |
|---|---|---|
| JDK | **17+** | Enforced inside `settings.gradle.kts` |
| Kotlin | `2.3.0` | Includes Compose compiler plugin |
| AGP | `9.3.2` | Android Gradle Plugin |
| KSP | `2.3.4` | Used by Room and Hilt |
| Compose BOM | `2025.09.01` | Material 3 + Adaptive |
| Navigation 3 | `1.2.0` | `androidx.navigation3` (type-safe `NavKey` + `NavDisplay`) |
| Adaptive Nav 3 | `1.3.0-alpha04` | `ListDetailSceneStrategy` |
| Hilt | `2.59` | With `hilt-ext` `1.2.0` for WorkManager |
| Room | `2.8.3` | With schema export + AutoMigrations |
| DataStore / Protobuf | `1.2.0` / `4.29.2` | Proto3 typed preferences |
| Retrofit / OkHttp | `2.11.0` / `4.12.0` | + `kotlinx-serialization-json` `1.8.0` |
| Coroutines | `1.10.1` | + `kotlinx-datetime` `0.6.1` |
| WorkManager | `2.10.0` | Background sync (`CoroutineWorker`) |
| Coil | `2.7.0` | Async image loading |
| Testing | JUnit `4.13.2`, Turbine `1.2.0`, Truth `1.4.4`, Robolectric `4.16`, Roborazzi `1.56.0` | Manual fakes, no mocking framework |
| Code quality | Spotless `8.3.0` + ktlint `1.4.0` + custom `:lint` | Compile-time enforcement |

> **Heads-up:** `AGENTS.md` in this repository still mentions Navigation 2 in one line, 
> **but the actual codebase uses Navigation 3** (`core/navigation/NavigationState.kt`, `Navigator.kt`, `NavDisplay` in `NiaApp.kt`). 
> Follow the real codebase (and this guide).

### 4. Exact Module Count (35 `include`d Modules + 1 Included Build)

```text
Included build:
  build-logic/convention            (16 convention plugins)

App & tools:
  :app                              :app-nia-catalog
  :benchmarks                       :lint
  :ui-test-hilt-manifest

Core (17):
  :core:model                       :core:common
  :core:navigation                  :core:analytics
  :core:database                    :core:datastore-proto
  :core:datastore                   :core:network
  :core:notifications               :core:data
  :core:domain                      :core:designsystem
  :core:ui                          :core:testing
  :core:data-test                   :core:datastore-test
  :core:screenshot-testing

Features (11):
  :feature:foryou:api               :feature:foryou:impl
  :feature:interests:api            :feature:interests:impl
  :feature:bookmarks:api            :feature:bookmarks:impl
  :feature:topic:api                :feature:topic:impl
  :feature:search:api               :feature:search:impl
  :feature:settings:impl            (no api — opened as a dialog from :app)

Sync (2):
  :sync:work                        :sync:sync-test
```

### 5. Exercise Template

Every exercise follows the same rhythm so you always know what to do:

1. **Goal & Why Now** — What concept you are learning and why it belongs at this step.
2. **Reference Files** — Exact files to read in `nowinandroid` before writing a line of code.
3. **Concept Blueprint** — Diagrams, tables, or minimal mental models.
4. **Step-by-Step Tasks** — Concrete files, plugins, dependencies, and code patterns to write.
5. **Gotchas** — Mistakes beginners commonly hit.
6. **Checkpoint** — Exact command(s) to run + checkboxes before moving forward.

### 6. Recommended Practice Loop

- Do **not** copy-paste whole files. Read the NiA reference file, close it, write your version, then diff when stuck.
- **Add dependencies Just-In-Time (JIT):** Do **not** dump every library or convention plugin into `libs.versions.toml` and `build-logic/` on Day 1. 
- Every exercise below has a **Setup / Dependencies** task that adds *only* what that exercise needs — so you immediately understand **why** each dependency and convention plugin exists.
- Commit to git after every passing checkpoint (`git commit -m "Complete Exercise X: ..."`).
- Run `./gradlew spotlessApply` whenever formatting gets messy (added in Exercise 30 — or earlier whenever you like).

---

## Master Dependency Diagram (Keep This Handy)

```text
                               :app
             ┌──────────────────┼──────────────────┐
             ▼                  ▼                  ▼
     :feature:*:impl        :sync:work      :core:designsystem
     (foryou, interests,        │               :core:ui
      bookmarks, topic,         │                  │
      search, settings)         │                  │
       │            │           │                  │
       ▼            ▼           │                  │
:feature:*:api  :core:domain    │                  │
  (NavKeys)     (Use Cases)     │                  │
       │            │           │                  │
       ▼            └─────┬─────┘                  │
:core:navigation          ▼                        │
                      :core:data  ◄────────────────┘
                (Offline-First Repos)
                ┌─────────┼─────────┐
                ▼         ▼         ▼
          :core:database  :core:datastore  :core:network
              (Room)        (ProtoBuf)      (Retrofit)
                │               │               │
                │               ▼               │
                │      :core:datastore-proto    │
                └─────────┬─────────────────────┘
                          ▼
                     :core:model
                 (pure Kotlin, 0 deps)

Side-by-side zero/minimal-dep utilities:
  :core:common          :core:analytics       :core:notifications
  :lint                 :benchmarks           :app-nia-catalog
```

---

## Level 1: Project Skeleton & Build System (Exercises 1–4)

Before writing any app logic, set up the build system so every future module takes ~15 lines of Gradle instead of 100 lines of duplicated config.

---

### Exercise 1: Minimal Multi-Module Skeleton & Starter Version Catalog

**Goal:** Create your clone repo with a **minimal** `libs.versions.toml`, `settings.gradle.kts`, and root `build.gradle.kts` — zero unused dependencies upfront.

**Why now:** Starting tiny prevents Gradle confusion. You will add every other library, plugin, and `build-logic` dependency **Just-In-Time** inside the exercise that actually uses it!

**Reference files to read first:**
- `settings.gradle.kts`
- `build.gradle.kts`
- `gradle/libs.versions.toml`

#### Concept Blueprint

- **Type-safe project accessors:** `enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")` 
- lets you write `implementation(projects.core.data)` instead of error-prone string paths `implementation(project(":core:data"))`.
- **Single source of truth (grown incrementally):** All versions, libraries, bundles, and plugins live in `gradle/libs.versions.toml` 
-  zero hard-coded version strings inside module `build.gradle.kts` files.
- **Fail-fast JDK check:** Catch wrong JDK setups immediately during Gradle sync.

#### Step-by-Step Tasks

##### Task 1.1 — Initialize the repository
1. Create a new folder `my-nia` and run `git init`.
2. Copy the Gradle wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/*`) from `nowinandroid` or generate via Android Studio (`File → New → New Project → No Activity`).
3. Verify JDK 17+:
   ```bash
   java -version
   ```

##### Task 1.2 — Write `settings.gradle.kts`
Include:
- `pluginManagement { includeBuild("build-logic") ... }` *(leave `includeBuild` commented until Exercise 2 if running `./gradlew help` now)*
- `dependencyResolutionManagement { repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS ... }`
- `enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")`
- Start with only `include(":app")` — add each module as you reach its exercise so Gradle stays fast and green.
- Add the `check(JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_17))` guard.

##### Task 1.3 — Write a *minimal* `gradle/libs.versions.toml`
Add **only** what you need to compile an empty Android + Compose project right now:

| Section | Add ONLY these entries now | Why |
|---|---|---|
| `[versions]` | `androidGradlePlugin`, `androidTools`, `kotlin`, `androidDesugarJdkLibs`, `androidxCore`, `androidxActivity`, `androidxComposeBom` | Core build toolchain + Compose UI |
| `[libraries]` | `android-desugarJdkLibs`, `androidx-core-ktx`, `androidx-activity-compose`, `androidx-compose-bom`, `androidx-compose-runtime`, `androidx-compose-material3`, `androidx-compose-ui-tooling`, `androidx-compose-ui-tooling-preview` | Basic Activity + Compose + Material 3 rendering |
| `[plugins]` | `android-application`, `android-library`, `compose` | Standard AGP + Kotlin Compose compiler plugins |

*(Do **NOT** add Hilt, Room, KSP, Protobuf, Retrofit, Navigation 3, WorkManager, Roborazzi, Spotless, or Lint yet!)*

##### Task 1.4 — Write root `build.gradle.kts`
Declare only the 3 plugins above with `apply false` (add new root plugins later as each exercise introduces them).

#### Gotchas
- Do **not** add all 35 `include(...)` lines before their folders exist, or Gradle sync will fail immediately.
- Do **not** copy `nowinandroid`'s entire `libs.versions.toml` upfront — you'll lose track of which library belongs to which concept.

#### Checkpoint
- [ ] `gradle/libs.versions.toml` contains **only** the minimal starter entries above.
- [ ] `settings.gradle.kts` enables `TYPESAFE_PROJECT_ACCESSORS` and checks JDK 17+.
- [ ] `./gradlew help` succeeds cleanly.

---

### Exercise 2: Starter `build-logic/convention` — App & Library Plugins Only

**Goal:** Set up the `build-logic/convention` included build with **only** the 4 core Android & Compose convention plugins — no Hilt, Room, Lint, Spotless, or Feature plugins yet.

**Why now:** You'll see how convention plugins eliminate boilerplate *right away* when creating `:app` in Exercise 4, while keeping `build-logic/` small and crystal clear.

**Reference files to read first:**
- `build-logic/settings.gradle.kts`
- `build-logic/convention/build.gradle.kts`
- `build-logic/convention/src/main/kotlin/AndroidApplicationConventionPlugin.kt`
- `build-logic/convention/src/main/kotlin/AndroidApplicationComposeConventionPlugin.kt`
- `build-logic/convention/src/main/kotlin/AndroidLibraryConventionPlugin.kt`
- `build-logic/convention/src/main/kotlin/AndroidLibraryComposeConventionPlugin.kt`
- `build-logic/convention/src/main/kotlin/com/google/samples/apps/nowinandroid/KotlinAndroid.kt`
- `build-logic/convention/src/main/kotlin/com/google/samples/apps/nowinandroid/AndroidCompose.kt`
- `build-logic/convention/src/main/kotlin/com/google/samples/apps/nowinandroid/ProjectExtensions.kt`

#### Concept Blueprint

```text
build-logic/convention/
├── build.gradle.kts              (starts with ONLY 4 compileOnly deps + 4 plugins!)
└── src/main/kotlin/
    ├── AndroidApplicationConventionPlugin.kt
    ├── AndroidApplicationComposeConventionPlugin.kt
    ├── AndroidLibraryConventionPlugin.kt
    ├── AndroidLibraryComposeConventionPlugin.kt
    └── com/.../
        ├── KotlinAndroid.kt      (shared compileSdk, minSdk, Java 17, desugaring)
        ├── AndroidCompose.kt     (enables Compose + adds BOM & tooling preview)
        └── ProjectExtensions.kt  (val Project.libs: VersionCatalog helper)
```

Notice how we grow `build-logic/convention` **alongside** the app:

| Later Exercise | What gets added to `build-logic/convention` | Why |
|---|---|---|
| **Ex 3** | `AndroidApplicationFlavorsConventionPlugin` | `demo` vs `prod` flavors |
| **Ex 5** | `JvmLibraryConventionPlugin` | Pure Kotlin `:core:model` |
| **Ex 6** | `ksp-gradlePlugin` + `HiltConventionPlugin` | First module using DI (`:core:common`) |
| **Ex 9** | `room-gradlePlugin` + `AndroidRoomConventionPlugin` | First module using Room (`:core:database`) |
| **Ex 20** | `AndroidFeatureApiConventionPlugin` + `AndroidFeatureImplConventionPlugin` | First feature module (`:feature:foryou`) |
| **Ex 30** | `spotless-gradlePlugin` + `androidx-lint-gradle` + `AndroidLintConventionPlugin` + `AndroidTestConventionPlugin` | Formatting, custom lint & benchmarks |

#### Step-by-Step Tasks

##### Task 2.1 — Add `build-logic` Gradle plugin artifacts to `gradle/libs.versions.toml`
These are needed **only** because `build-logic/convention` compiles Kotlin code that configures AGP and Compose:

| Section | Add | Why |
|---|---|---|
| `[libraries]` | `android-gradlePlugin`, `android-tools-common`, `kotlin-gradlePlugin`, `compose-gradlePlugin` | Gives convention plugins access to AGP, Kotlin, and Compose compiler DSLs |
| `[plugins]` | `nowinandroid-android-application`, `nowinandroid-android-application-compose`, `nowinandroid-android-library`, `nowinandroid-android-library-compose` (use your own prefix!) | Clean aliases for your starter convention plugins |

##### Task 2.2 — Create `build-logic/settings.gradle.kts` & `build-logic/convention/build.gradle.kts`
1. In `build-logic/settings.gradle.kts`, reuse `../gradle/libs.versions.toml` via `versionCatalogs { create("libs") { from(files("../gradle/libs.versions.toml")) } }`.
2. In `build-logic/convention/build.gradle.kts`, apply `` `kotlin-dsl` `` and add **only** these 4 `compileOnly(...)` dependencies:
   - `compileOnly(libs.android.gradlePlugin)`
   - `compileOnly(libs.android.tools.common)`
   - `compileOnly(libs.kotlin.gradlePlugin)`
   - `compileOnly(libs.compose.gradlePlugin)`
   *(No `ksp`, `room`, `spotless`, `firebase`, or `lint` yet!)*

##### Task 2.3 — Create the 3 shared helpers
1. `ProjectExtensions.kt` — expose `val Project.libs` from `VersionCatalogsExtension`.
2. `KotlinAndroid.kt` — `configureKotlinAndroid(...)` (shared `compileSdk`, `minSdk`, Java 17, core library desugaring).
3. `AndroidCompose.kt` — enables `buildFeatures.compose = true` and adds Compose BOM + tooling preview dependencies (add stability config later in Exercise 30!).

##### Task 2.4 — Write & register the 4 starter plugins
1. `AndroidApplicationConventionPlugin` — applies `com.android.application` + `configureKotlinAndroid()`.
2. `AndroidApplicationComposeConventionPlugin` — applies `org.jetbrains.kotlin.plugin.compose` + `configureAndroidCompose()`.
3. `AndroidLibraryConventionPlugin` — applies `com.android.library` + `configureKotlinAndroid()` + derives unique `resourcePrefix` from module path.
4. `AndroidLibraryComposeConventionPlugin` — applies `org.jetbrains.kotlin.plugin.compose` + `configureAndroidCompose()`.
5. Register all 4 inside `gradlePlugin { plugins { ... } }` in `build-logic/convention/build.gradle.kts`.
6. Uncomment `includeBuild("build-logic")` in root `settings.gradle.kts`.

#### Gotchas
- Do **not** add `compileOnly(libs.ksp.gradlePlugin)` or `room.gradlePlugin` yet — wait until Exercises 6 and 9 so you see *why* each plugin artifact is needed.
- Skip `lintChecks(libs.androidx.lint.gradle)` and `android.lint` plugin in `build-logic` until Exercise 30 (optional quality upgrade).

#### Checkpoint
- [ ] `build-logic/convention/build.gradle.kts` has **only** 4 `compileOnly` deps and 4 registered plugins.
- [ ] `./gradlew help` succeeds with `includeBuild("build-logic")` active.

---

### Exercise 3: Flavors Convention Plugin (`demo` vs `prod`)

**Goal:** Add the `demo` and `prod` product flavors convention plugin so both app and library modules share one flavor definition.

**Why now:** You want `demoDebug` and `prodDebug` build variants wired into `:app` right from your very first launch in Exercise 4.

**Reference files to read first:**
- `build-logic/convention/src/main/kotlin/com/google/samples/apps/nowinandroid/NiaBuildType.kt`
- `build-logic/convention/src/main/kotlin/com/google/samples/apps/nowinandroid/NiaFlavor.kt`
- `build-logic/convention/src/main/kotlin/AndroidApplicationFlavorsConventionPlugin.kt`

#### Step-by-Step Tasks

##### Task 3.1 — Add plugin alias to `gradle/libs.versions.toml`
- **No new library dependencies needed!** (`NiaFlavor` uses AGP's `CommonExtension`, already on `build-logic`'s classpath.)
- Add only the plugin alias under `[plugins]`: `nowinandroid-android-application-flavors` (or your prefix).

##### Task 3.2 — Create flavor helpers & plugin
1. Write `NiaBuildType.kt` (`DEBUG(".debug")`, `RELEASE`).
2. Write `NiaFlavor.kt` (`FlavorDimension.contentType`, `demo(".demo")`, `prod`).
3. Write `AndroidApplicationFlavorsConventionPlugin.kt` calling `configureFlavors(this)`.
4. Also call `configureFlavors(this)` inside `AndroidLibraryConventionPlugin` (or apply flavors explicitly on flavored libraries `:core:analytics`, `:core:network`, `:core:notifications`, `:sync:work` — NiA applies it in `AndroidLibraryConventionPlugin` so every library matches `:app`'s flavor dimension!).
5. Register `androidFlavors` inside `build-logic/convention/build.gradle.kts`.

#### Checkpoint
- [ ] `demo` and `prod` flavors are defined in exactly one place (`NiaFlavor.kt`).
- [ ] `./gradlew help` succeeds cleanly.

---

### Exercise 4: Empty `:app` Shell & First Green Build

**Goal:** Create a minimal runnable `:app` module (no Hilt yet!) with `demoDebug` and `prodDebug` variants and see your clone launch on an emulator.

**Reference files to read first:**
- `app/build.gradle.kts` (notice the plugins & flavor setup — we'll add Hilt in Exercise 6 and feature deps in Exercise 26!)
- `app/src/main/AndroidManifest.xml`

#### Step-by-Step Tasks

1. **Dependencies:** Nothing new to add! Every dependency (`androidx-activity-compose`, `androidx-compose-material3`, `androidx-core-ktx`) is already in `libs.versions.toml` from Exercise 1.
2. Create `app/build.gradle.kts` applying **only**:
   - `android.application`
   - `android.application.compose`
   - `android.application.flavors`
   *(No `hilt` yet — you'll see how Hilt plugs in cleanly in Exercise 6!)*
3. Add `include(":app")` to `settings.gradle.kts`.
4. Create a minimal `MainActivity : ComponentActivity()` that renders `Text("My NiA Clone — Ready!")` inside `setContent { ... }`.
5. Run both build variants to verify the flavor matrix exists right away!

#### Checkpoint
```bash
./gradlew :app:assembleDemoDebug :app:assembleProdDebug
```
- [ ] Both APKs build with zero errors.
- [ ] App launches on emulator showing your placeholder text.
- [ ] Commit: `git commit -m "Level 1 complete: minimal build-logic and empty app shell"`.

---

## Level 2: Zero-Dependency Foundation Layer (Exercises 5–8)

These modules sit at the **bottom** of the dependency graph. They are small, fast to compile, and teach core Kotlin, Coroutines, Navigation 3, and DI patterns.

---

### Exercise 5: `:core:model` — Pure Kotlin Domain Models

**Goal:** Define the app's domain models with **zero Android dependencies**.

**Why now:** Every layer (database, network, data, domain, UI) speaks in `:core:model` types.

**Reference files to read first:**
- `core/model/build.gradle.kts`
- `core/model/src/main/kotlin/com/google/samples/apps/nowinandroid/core/model/data/Topic.kt`
- `core/model/src/main/kotlin/com/google/samples/apps/nowinandroid/core/model/data/NewsResource.kt`
- `core/model/src/main/kotlin/com/google/samples/apps/nowinandroid/core/model/data/UserData.kt`
- `core/model/src/main/kotlin/com/google/samples/apps/nowinandroid/core/model/data/FollowableTopic.kt`
- `core/model/src/main/kotlin/com/google/samples/apps/nowinandroid/core/model/data/UserNewsResource.kt`
- `core/model/src/main/kotlin/com/google/samples/apps/nowinandroid/core/model/data/ThemeBrand.kt`
- `core/model/src/main/kotlin/com/google/samples/apps/nowinandroid/core/model/data/DarkThemeConfig.kt`
- `core/model/src/main/kotlin/com/google/samples/apps/nowinandroid/core/model/data/SearchResult.kt`
- `core/model/src/main/kotlin/com/google/samples/apps/nowinandroid/core/model/data/UserSearchResult.kt`

#### Concept Blueprint

Why **raw models** vs **user-enriched models**?

| Raw model (shared across users) | User-enriched model (UI-ready) | Extra user fields |
|---|---|---|
| `Topic` | `FollowableTopic(topic, isFollowed)` | Whether user follows it |
| `NewsResource` | `UserNewsResource` (data class with `isSaved`, `hasBeenViewed`, `followableTopics`) | Bookmark + read state |
| `SearchResult` | `UserSearchResult` | Enriched topics + news |

Keeping them separate means database caching stays clean and never mixes global content with per-user state.

#### Step-by-Step Tasks

##### Task 5.0 — Add Dependencies & `JvmLibraryConventionPlugin` (Just-In-Time)
1. **In `gradle/libs.versions.toml`:**

   | Section | Add | Why |
   |---|---|---|
   | `[versions]` | `kotlinxDatetime` | Cross-platform timestamp type (`Instant`) used in `NewsResource` |
   | `[libraries]` | `kotlinx-datetime` | Provides `kotlinx.datetime.Instant` without tying models to Android APIs |
   | `[plugins]` | `kotlin-jvm`, `nowinandroid-jvm-library` | Pure-JVM module plugin (no Android SDK needed!) |

2. **In `build-logic/convention/`:**
   - Create `JvmLibraryConventionPlugin.kt` (applies `org.jetbrains.kotlin.jvm` + calls `configureKotlinJvm()`). *(`kotlin-gradlePlugin` is already on `build-logic`'s classpath!)*
   - Register `jvmLibrary` in `build-logic/convention/build.gradle.kts`.
   - *(Note: NiA's real `JvmLibraryConventionPlugin` also applies `android.lint` — add that later in Exercise 30!)*
3. **In root `build.gradle.kts`:** Add `alias(libs.plugins.kotlin.jvm) apply false`.

##### Task 5.1 — Create `:core:model`
1. Create `core/model/build.gradle.kts` applying `jvm.library` (NO Android plugin!). Add `api(libs.kotlinx.datetime)`.
2. Add `include(":core:model")` to `settings.gradle.kts`.
3. Create all 9 model files:
   - `Topic` (id, name, shortDescription, longDescription, url, imageUrl)
   - `NewsResource` (id, title, content, url, headerImageUrl, publishDate: `Instant`, type: `String`, topics: `List<Topic>`)
   - `ThemeBrand` enum (`DEFAULT`, `ANDROID`)
   - `DarkThemeConfig` enum (`FOLLOW_SYSTEM`, `LIGHT`, `DARK`)
   - `UserData` (bookmarkedNewsResources, viewedNewsResources, followedTopics, themeBrand, darkThemeConfig, useDynamicColor, shouldHideOnboarding)
   - `FollowableTopic`
   - `UserNewsResource` + extension `List<NewsResource>.mapToUserNewsResources(userData: UserData)`
   - `SearchResult(topics, newsResources)`
   - `UserSearchResult(topics, newsResources)`

#### Gotchas
- Do **not** put `@Entity`, `@Serializable`, or Compose annotations in `:core:model`. Keep it pure Kotlin so your core contracts stay decoupled from libraries.
- Notice `NewsResource` uses `kotlinx.datetime.Instant` (not `java.time.Instant`) for multiplatform-friendly typing.

#### Checkpoint
```bash
./gradlew :core:model:build
```
- [ ] Module builds in pure JVM mode (no Android SDK needed).
- [ ] Zero `@Entity` or `@Serializable` annotations anywhere in `:core:model`.

---

### Exercise 6: `:core:common` — Dispatchers, Scopes & `Result<T>`

**Goal:** Create injectable coroutine dispatchers, an application-scoped `CoroutineScope`, and the `Flow<T>.asResult()` wrapper.

**Reference files to read first:**
- `core/common/build.gradle.kts`
- `core/common/src/main/kotlin/com/google/samples/apps/nowinandroid/core/common/network/NiaDispatchers.kt`
- `core/common/src/main/kotlin/com/google/samples/apps/nowinandroid/core/common/network/di/DispatchersModule.kt`
- `core/common/src/main/kotlin/com/google/samples/apps/nowinandroid/core/common/network/di/CoroutineScopesModule.kt`
- `core/common/src/main/kotlin/com/google/samples/apps/nowinandroid/core/common/result/Result.kt`
- `core/common/src/test/kotlin/com/google/samples/apps/nowinandroid/core/common/result/ResultKtTest.kt`

#### Concept Blueprint

Never hardcode `Dispatchers.IO` inside repositories or workers — **inject it via a Hilt `@Qualifier`** so tests can swap in a `TestDispatcher` deterministically:

```kotlin
@Qualifier
@Retention(RUNTIME)
annotation class Dispatcher(val niaDispatcher: NiaDispatchers)

enum class NiaDispatchers { Default, IO }
```

And use `SupervisorJob()` for the `@ApplicationScope` coroutine scope so one failing background task never cancels sibling tasks.

#### Step-by-Step Tasks

##### Task 6.0 — Add Hilt, KSP, Coroutines & Test Dependencies (Just-In-Time)
1. **In `gradle/libs.versions.toml`:**

   | Section | Add | Why |
   |---|---|---|
   | `[versions]` | `ksp`, `hilt`, `kotlinxCoroutines`, `junit4`, `turbine` | Annotation processing, DI, async flows, and unit testing |
   | `[libraries]` | `ksp-gradlePlugin` | Needed in `build-logic` so `HiltConventionPlugin` can apply KSP |
   | `[libraries]` | `hilt-core`, `hilt-android`, `hilt-compiler`, `javax-inject` | Hilt DI (`hilt-core` for JVM modules; `hilt-android` for Android modules) |
   | `[libraries]` | `kotlinx-coroutines-core`, `kotlinx-coroutines-test`, `junit`, `turbine` | `Flow`, `CoroutineDispatcher`, and deterministic Flow assertions |
   | `[plugins]` | `ksp`, `hilt`, `nowinandroid-hilt` | KSP + Hilt Gradle plugins + our convention plugin alias |

2. **In `build-logic/convention/`:**
   - Add `compileOnly(libs.ksp.gradlePlugin)` to `build-logic/convention/build.gradle.kts`.
   - Create `HiltConventionPlugin.kt` (read NiA's file!):
     - Applies `com.google.devtools.ksp` + `ksp(hilt-compiler)`.
     - Uses `pluginManager.withPlugin("org.jetbrains.kotlin.jvm")` to add `hilt-core` (for pure-JVM `:core:common`).
     - Uses `pluginManager.withPlugin("com.android.base")` to apply `dagger.hilt.android.plugin` + `hilt-android` (for Android modules!).
   - Register `hilt` in `build-logic/convention/build.gradle.kts`.
3. **In root `build.gradle.kts`:** Add `alias(libs.plugins.ksp) apply false` and `alias(libs.plugins.hilt) apply false`.
4. **Update `:app` (from Exercise 4):** Now apply your new `hilt` plugin in `app/build.gradle.kts` and create `MyNiaApplication : Application()` annotated with `@HiltAndroidApp`!

##### Task 6.1 — Create `:core:common`
1. Create `core/common/build.gradle.kts` with `jvm.library`, `hilt`, `kotlinx-coroutines-core`, and test deps (`kotlinx-coroutines-test`, `junit`, `turbine`).
2. Add `include(":core:common")` to `settings.gradle.kts`.
3. Create `NiaDispatchers.kt` with `@Dispatcher` qualifier and `NiaDispatchers` enum.
4. Create `DispatchersModule.kt` providing `@Dispatcher(IO) Dispatchers.IO` and `@Dispatcher(Default) Dispatchers.Default`.
5. Create `CoroutineScopesModule.kt` defining `@ApplicationScope` qualifier and providing `CoroutineScope(SupervisorJob() + defaultDispatcher)` as `@Singleton`.
6. Create `Result.kt`:
   ```kotlin
   sealed interface Result<out T> {
       data class Success<T>(val data: T) : Result<T>
       data class Error(val exception: Throwable) : Result<T>
       data object Loading : Result<Nothing>
   }

   fun <T> Flow<T>.asResult(): Flow<Result<T>> = map<T, Result<T>> { Result.Success(it) }
       .onStart { emit(Result.Loading) }
       .catch { emit(Result.Error(it)) }
   ```
7. Write `ResultKtTest.kt` using **Turbine** to assert: `Loading` → `Success(value)` → `Error(exception)`.

#### Gotchas
- Never catch `CancellationException` inside custom coroutine wrappers (remember that when you write `suspendRunCatching` in Exercise 14).
- Using `data object Loading` (not `object`) gives clean `toString()` output in test failures.

#### Checkpoint
```bash
./gradlew :core:common:test
```
- [ ] `ResultKtTest` passes.
- [ ] Dispatchers and `@ApplicationScope` are bound via Hilt.

---

### Exercise 7: `:core:navigation` — Type-Safe Navigation 3 Core

**Goal:** Build NiA's dual-stack Navigation 3 state holder (`NavigationState`) and routing controller (`Navigator`).

**Reference files to read first:**
- `core/navigation/build.gradle.kts`
- `core/navigation/src/main/kotlin/com/google/samples/apps/nowinandroid/core/navigation/NavigationState.kt`
- `core/navigation/src/main/kotlin/com/google/samples/apps/nowinandroid/core/navigation/Navigator.kt`

#### Concept Blueprint

Instead of a string-based `NavController`, Navigation 3 puts **your code in charge of the back stack**:

```text
NavigationState
├── startKey: ForYouNavKey()
├── topLevelStack: [ForYouNavKey(), BookmarksNavKey]   <── which tabs were visited
└── subStacks: Map<NavKey, NavBackStack<NavKey>>       <── each tab keeps its OWN stack!
    ├── ForYouNavKey()      -> [ForYouNavKey(), TopicNavKey("kotlin")]
    ├── BookmarksNavKey     -> [BookmarksNavKey]
    └── InterestsNavKey()   -> [InterestsNavKey()]
```

**Three rules of `Navigator.navigate(key)`:**
1. Tapping the **current** top-level tab → `clearSubStack()` (pop back to tab root).
2. Tapping a **different** top-level tab → move it to the end of `topLevelStack` (if it's `startKey`, clear stack so back exits the app cleanly).
3. Navigating to a **detail** destination → deduplicate and push onto `currentSubStack`.

**Two rules of `Navigator.goBack()`:**
1. If `!isAtTopLevel` → pop from `currentSubStack`.
2. Else if `currentTopLevelKey != startKey` → pop from `topLevelStack` (else throw error — system handles exit).

#### Step-by-Step Tasks

##### Task 7.0 — Add Navigation 3 & Serialization Dependencies (Just-In-Time)
1. **In `gradle/libs.versions.toml`:**

   | Section | Add | Why |
   |---|---|---|
   | `[versions]` | `androidxNavigation3`, `androidxLifecycleViewModelNavigation3`, `kotlinxSerializationJson` | Type-safe Nav 3 back stacks, ViewModel scoping, and `@Serializable` `NavKey`s |
   | `[libraries]` | `androidx-navigation3-runtime`, `androidx-lifecycle-viewModel-navigation3`, `kotlinx-serialization-json` | `NavKey`, `NavBackStack`, `rememberNavBackStack`, `rememberViewModelStoreNavEntryDecorator` |
   | `[plugins]` | `kotlin-serialization` | Generates serializers for every feature's `@Serializable` `NavKey` |

2. **In root `build.gradle.kts`:** Add `alias(libs.plugins.kotlin.serialization) apply false`.

##### Task 7.1 — Create `:core:navigation`
1. Create `core/navigation/build.gradle.kts` with `android.library`, `android.library.compose`, `kotlinx.serialization`, and deps for `navigation3-runtime` and `lifecycle-viewmodel-navigation3`.
2. Add `include(":core:navigation")` to `settings.gradle.kts`.
3. Create `NavigationState.kt`:
   - `rememberNavigationState(startKey, topLevelKeys, deepLinkKey = null)` using `rememberNavBackStack(...)` so state survives config changes & process death.
   - `class NavigationState` exposing `currentTopLevelKey`, `topLevelKeys`, `currentSubStack`, `currentKey`, `isAtTopLevel` via `derivedStateOf`.
   - `NavigationState.toEntries(entryProvider)` decorating each sub-stack with `rememberSaveableStateHolderNavEntryDecorator` and `rememberViewModelStoreNavEntryDecorator`.
4. Create `Navigator.kt` implementing `navigate(key)` and `goBack()`.
5. Write a quick unit test verifying all 3 `navigate` rules and both `goBack` rules!

#### Gotchas
- **Do not omit** `rememberViewModelStoreNavEntryDecorator()` inside `toEntries()`, or every `ViewModel` will be scoped to the Activity instead of its navigation entry and won't be cleared when popped!
- Remember to pass `deepLinkKey` only into the `startKey`'s sub-stack on initial creation.

#### Checkpoint
```bash
./gradlew :core:navigation:build
```
- [ ] `:core:navigation` compiles cleanly with zero feature dependencies.
- [ ] You can trace what happens when going `ForYou → Topic("1") → Bookmarks → Back → Back`.

---

### Exercise 8: `:core:analytics` — Analytics Interface & Flavored DI

**Goal:** Build the analytics contract using `demo` vs `prod` Hilt bindings and a `CompositionLocal` for easy UI logging.

**Reference files to read first:**
- `core/analytics/build.gradle.kts`
- `core/analytics/src/main/kotlin/.../AnalyticsEvent.kt`
- `core/analytics/src/main/kotlin/.../AnalyticsHelper.kt`
- `core/analytics/src/main/kotlin/.../NoOpAnalyticsHelper.kt`
- `core/analytics/src/main/kotlin/.../StubAnalyticsHelper.kt`
- `core/analytics/src/main/kotlin/.../UiHelpers.kt`
- `core/analytics/src/demo/kotlin/.../AnalyticsModule.kt`
- `core/analytics/src/prod/kotlin/.../AnalyticsModule.kt`
- `core/analytics/src/prod/kotlin/.../FirebaseAnalyticsHelper.kt`

#### Concept Blueprint

Same interface (`AnalyticsHelper`), **different Hilt binding per product flavor**:
- `src/demo/.../AnalyticsModule.kt` binds `StubAnalyticsHelper` (logs to Logcat — no Firebase keys required!).
- `src/prod/.../AnalyticsModule.kt` binds `FirebaseAnalyticsHelper` (or `NoOpAnalyticsHelper` if you skip Firebase setup in your clone).

#### Step-by-Step Tasks

##### Task 8.0 — Dependencies Check (Just-In-Time)
- **No new dependencies required for `demo`!** (`StubAnalyticsHelper`, `NoOpAnalyticsHelper`, and `LocalAnalyticsHelper` only use Android `Log`, Compose runtime, and Hilt — all already added!)
- *Optional (only if you wire real Firebase Analytics in `prod`):* Add `firebase-bom`, `firebase-analytics`, and `gms` plugin later — skip for now to stay focused.

##### Task 8.1 — Create `:core:analytics`
1. Create `core/analytics/build.gradle.kts` with `android.library`, `android.library.compose`, `hilt`.
2. Add `include(":core:analytics")` to `settings.gradle.kts`.
3. Create `AnalyticsEvent(type, extras: List<Param>)` with standard `Types` and `ParamKeys` constants.
4. Create `AnalyticsHelper` interface (`fun logEvent(event: AnalyticsEvent)`).
5. Create `NoOpAnalyticsHelper` and `StubAnalyticsHelper` (logs with `Log.d`).
6. Create `UiHelpers.kt` defining `val LocalAnalyticsHelper = staticCompositionLocalOf<AnalyticsHelper> { NoOpAnalyticsHelper() }`.
7. Create `src/demo/.../AnalyticsModule.kt` and `src/prod/.../AnalyticsModule.kt` using `@Binds`.

#### Checkpoint
```bash
./gradlew :core:analytics:assembleDemoDebug :core:analytics:assembleProdDebug
```
- [ ] Both flavors compile cleanly.
- [ ] Notice how Compose previews work automatically because `LocalAnalyticsHelper` defaults to `NoOpAnalyticsHelper()`.

---

## Level 3: Data Sources Layer (Exercises 9–12)

Now build the three local/remote data sources that will feed your offline-first repositories in Level 4. They can be built independently of each other!

---

### Exercise 9: `:core:database` — Room Entities, Many-to-Many Relations & DAOs

**Goal:** Build the local SQLite database with Room, junction tables, `PopulatedNewsResource`, type converters, and Hilt wiring.

**Reference files to read first:**
- `core/database/build.gradle.kts`
- `core/database/src/main/kotlin/.../NiaDatabase.kt`
- `core/database/src/main/kotlin/.../DatabaseMigrations.kt`
- `core/database/src/main/kotlin/.../util/InstantConverter.kt`
- `core/database/src/main/kotlin/.../model/TopicEntity.kt`
- `core/database/src/main/kotlin/.../model/NewsResourceEntity.kt`
- `core/database/src/main/kotlin/.../model/NewsResourceTopicCrossRef.kt`
- `core/database/src/main/kotlin/.../model/PopulatedNewsResource.kt`
- `core/database/src/main/kotlin/.../model/RecentSearchQueryEntity.kt`
- `core/database/src/main/kotlin/.../dao/TopicDao.kt`
- `core/database/src/main/kotlin/.../dao/NewsResourceDao.kt`
- `core/database/src/main/kotlin/.../dao/RecentSearchQueryDao.kt`
- `core/database/src/main/kotlin/.../di/DatabaseModule.kt`
- `core/database/src/main/kotlin/.../di/DaosModule.kt`

#### Concept Blueprint

```text
topics (TopicEntity)                 news_resources (NewsResourceEntity)
  id (PK)                              id (PK), title, content, url, publish_date, type
    ▲                                    ▲
    │        ┌───────────────────────────┤
    └────────┤ news_resources_topics     │
             │   (news_resource_id, topic_id)  ◄── composite PK + FK indexes!
             └───────────────────────────┘
```

Room reads a news article **with all its topics** in one atomic `@Transaction` using `@Embedded` + `@Relation(associateBy = Junction(...))` in `PopulatedNewsResource`.

#### Step-by-Step Tasks

##### Task 9.0 — Add Room & `AndroidRoomConventionPlugin` (Just-In-Time)
1. **In `gradle/libs.versions.toml`:**

   | Section | Add | Why |
   |---|---|---|
   | `[versions]` | `room` | Local SQLite ORM with compile-time SQL checks & schema export |
   | `[libraries]` | `room-gradlePlugin` | Needed in `build-logic` so `AndroidRoomConventionPlugin` can configure `schemaDirectory` |
   | `[libraries]` | `room-runtime`, `room-ktx`, `room-compiler` | Runtime DB, `Flow`/coroutine support, and KSP codegen |
   | `[plugins]` | `room`, `nowinandroid-android-room` | Room Gradle plugin + our convention plugin alias |

2. **In `build-logic/convention/`:**
   - Add `compileOnly(libs.room.gradlePlugin)` to `build-logic/convention/build.gradle.kts`.
   - Create `AndroidRoomConventionPlugin.kt` (applies `androidx.room` + `ksp`, sets `schemaDirectory("$projectDir/schemas")`, adds `room-runtime`, `room-ktx`, and `ksp(room-compiler)`).
   - Register `androidRoom` in `build-logic/convention/build.gradle.kts`.
3. **In root `build.gradle.kts`:** Add `alias(libs.plugins.room) apply false`.

##### Task 9.1 — Create `:core:database`
1. Create `core/database/build.gradle.kts` with `android.library`, `android.room`, `hilt`, `api(projects.core.model)`, `kotlinx-datetime`.
2. Add `include(":core:database")` to `settings.gradle.kts`.
3. Create `InstantConverter` (`@TypeConverter` between `Instant?` and `Long?` epoch millis).
4. Create entities:
   - `TopicEntity` (`topics`)
   - `NewsResourceEntity` (`news_resources`)
   - `NewsResourceTopicCrossRef` (`news_resources_topics` with composite PK + `ForeignKey` + `Index` on both columns!)
   - `RecentSearchQueryEntity` (`recentSearchQueries` with `query` PK and `queriedDate: Instant`)
   - `PopulatedNewsResource` combining `@Embedded val entity: NewsResourceEntity` and `@Relation(...) val topics: List<TopicEntity>`.
5. Create DAOs:
   - `TopicDao` — `getTopicEntities(): Flow<List<TopicEntity>>`, `getTopicEntity(id)`, `getOneOffTopicEntities()`, `upsertTopics(...)`, `deleteTopics(ids)`.
   - `NewsResourceDao` — `@Transaction getNewsResources(...)` with optional `useFilterTopicIds`/`filterTopicIds` and `useFilterNewsIds`/`filterNewsIds`, `upsertNewsResources(...)`, `insertOrIgnoreTopicCrossRefEntities(...)`, `deleteNewsResources(ids)`.
   - `RecentSearchQueryDao` — `getRecentSearchQueryEntities(limit): Flow<List<RecentSearchQueryEntity>>`, `upsertRecentSearchQuery(...)`, `clearRecentSearchQueries()`.
6. Create `NiaDatabase` (`version = 1` for your new clone, `exportSchema = true`, `@TypeConverters(InstantConverter::class)`). Keep `internal abstract class` so modules only inject DAOs, never the raw DB.
7. Create `DatabaseModule` (`@Provides @Singleton fun providesNiaDatabase(...)`) and `DaosModule` providing each DAO.

#### Gotchas
- Always add `@Transaction` on DAO queries returning `PopulatedNewsResource` so Room reads the parent row and junction rows consistently.
- Start your clone at `version = 1`. Later, as a bonus practice task, rename a column and add an `AutoMigration(from = 1, to = 2)` to practice schema evolution using the exported JSON schema!

#### Checkpoint
```bash
./gradlew :core:database:build
```
- [ ] `core/database/schemas/.../1.json` is automatically generated by KSP!
- [ ] All DAOs are provided via Hilt without exposing `NiaDatabase` publicly.

---

### Exercise 10: `:core:database` — Full-Text Search (FTS4)

**Goal:** Add SQLite FTS4 virtual t
ables and DAOs so search feels instant even offline.

**Reference files to read first:**
- `core/database/src/main/kotlin/.../model/TopicFtsEntity.kt`
- `core/database/src/main/kotlin/.../model/NewsResourceFtsEntity.kt`
- `core/database/src/main/kotlin/.../dao/TopicFtsDao.kt`
- `core/database/src/main/kotlin/.../dao/NewsResourceFtsDao.kt`

#### Step-by-Step Tasks

1. Create `TopicFtsEntity` annotated with `@Fts4` and `@Entity(tableName = "topicsFts")` containing `topicId`, `name`, `shortDescription`, `longDescription` (use `@ColumnInfo(name = "id")` on `topicId` if matching NiA).
2. Create `NewsResourceFtsEntity` annotated with `@Fts4` and `@Entity(tableName = "newsResourcesFts")` containing `newsResourceId`, `title`, `content`.
3. Create `TopicFtsDao` and `NewsResourceFtsDao`:
   - `insertAll(...)`
   - `searchAllTopics(query: String): Flow<List<String>>` using `SELECT id FROM topicsFts WHERE topicsFts MATCH :query`
   - `searchAllNewsResources(query: String): Flow<List<String>>`
   - `getCount(): Flow<Int>`
4. Register both FTS entities + abstract DAO functions in `NiaDatabase` (bump version or keep at v1 before shipping) and expose both DAOs in `DaosModule`.

#### Gotchas
- FTS `MATCH` queries behave badly with trailing punctuation or empty strings — wrap user queries with `"*$query*"` inside the repository (Exercise 15), not raw inside the screen!
- Remember: **FTS tables are populated explicitly** after sync completes (in `SyncWorker` → `searchContentsRepository.populateFtsData()`).

#### Checkpoint
```bash
./gradlew :core:database:build
```
- [ ] FTS tables appear in your generated Room schema JSON.

---

### Exercise 11: `:core:datastore-proto` & `:core:datastore` — Typed Preferences with ProtoBuf

**Goal:** Store user preferences (followed topics, bookmarks, read items, theme settings, sync change-list versions) safely with Proto DataStore.

**Reference files to read first:**
- `core/datastore-proto/build.gradle.kts`
- `core/datastore-proto/src/main/proto/com/google/samples/apps/nowinandroid/data/user_preferences.proto`
- `core/datastore-proto/src/main/proto/com/google/samples/apps/nowinandroid/data/theme_brand.proto`
- `core/datastore-proto/src/main/proto/com/google/samples/apps/nowinandroid/data/dark_theme_config.proto`
- `core/datastore/build.gradle.kts`
- `core/datastore/src/main/kotlin/.../UserPreferencesSerializer.kt`
- `core/datastore/src/main/kotlin/.../ChangeListVersions.kt`
- `core/datastore/src/main/kotlin/.../NiaPreferencesDataSource.kt`
- `core/datastore/src/main/kotlin/.../di/DataStoreModule.kt`
- `core/datastore/src/main/kotlin/.../IntToStringIdsMigration.kt` (study how DataStore migrations work!)
- `core/datastore/src/main/kotlin/.../ListToMapMigration.kt`
- `core/datastore/src/test/kotlin/.../UserPreferencesSerializerTest.kt`
- `core/datastore/src/test/kotlin/.../NiaPreferencesDataSourceTest.kt`

#### Concept Blueprint

Proto3 does **not** have a `Set<String>` type. NiA solves this idiomatically with `map<string, bool>`:
```protobuf
map<string, bool> followed_topic_ids = 13;
map<string, bool> bookmarked_news_resource_ids = 15;
map<string, bool> viewed_news_resource_ids = 20;
```
That gives **O(1) insert/delete/lookup** and automatic deduplication!

#### Step-by-Step Tasks

##### Task 11.0 — Add Protobuf & DataStore Dependencies (Just-In-Time)
1. **In `gradle/libs.versions.toml`:**

   | Section | Add | Why |
   |---|---|---|
   | `[versions]` | `protobuf`, `protobufPlugin`, `androidxDataStore` | Binary-typed local preferences without `SharedPreferences` pitfalls |
   | `[libraries]` | `protobuf-protoc`, `protobuf-kotlin-lite` | Generates lightweight Java/Kotlin classes from `.proto` files |
   | `[libraries]` | `androidx-dataStore` | Asynchronous, transactional `DataStore<UserPreferences>` |
   | `[plugins]` | `protobuf` | Runs `protoc` code generation during Gradle builds |

2. **No changes to `build-logic/convention` needed!** Only `:core:datastore-proto` uses the `protobuf` plugin, so keep it local to that module.
3. **In root `build.gradle.kts`:** Add `alias(libs.plugins.protobuf) apply false`.

##### Task 11.1 — `:core:datastore-proto`
1. Create `core/datastore-proto/build.gradle.kts` using `jvm.library` + `protobuf` plugin (configured with `java { option("lite") }` and `kotlin { option("lite") }`).
2. Add `include(":core:datastore-proto")` to `settings.gradle.kts`.
3. Create `theme_brand.proto`, `dark_theme_config.proto`, and `user_preferences.proto` (include `topicChangeListVersion`, `newsResourceChangeListVersion`, `followed_topic_ids`, `bookmarked_news_resource_ids`, `viewed_news_resource_ids`, `theme_brand`, `dark_theme_config`, `should_hide_onboarding`, `use_dynamic_color`).

##### Task 11.2 — `:core:datastore`
1. Create `core/datastore/build.gradle.kts` with `android.library`, `hilt`, `api(projects.core.datastoreProto)`, `api(projects.core.model)`, `implementation(projects.core.common)`, `androidx.dataStore`.
2. Add `include(":core:datastore")` to `settings.gradle.kts`.
3. Create `ChangeListVersions(val topicVersion: Int = -1, val newsResourceVersion: Int = -1)`.
4. Create `UserPreferencesSerializer : Serializer<UserPreferences>` throwing `CorruptionException` on `InvalidProtocolBufferException`.
5. Create `NiaPreferencesDataSource @Inject constructor(private val userPreferences: DataStore<UserPreferences>)`:
   - Expose `val userData: Flow<UserData>` mapping proto → domain `UserData`.
   - Write atomic suspend functions using `userPreferences.updateData { it.copy { ... } }`:
     - `setFollowedTopicIds(...)`, `setTopicIdFollowed(topicId, followed)`
     - `setNewsResourceBookmarked(id, bookmarked)`, `setNewsResourceViewed(id, viewed)`
     - `setThemeBrand(...)`, `setDarkThemeConfig(...)`, `setDynamicColorPreference(...)`, `setShouldHideOnboarding(...)`
     - `getChangeListVersions()`, `updateChangeListVersion(...)`
6. Create `DataStoreModule` creating `DataStoreFactory.create(...)` on `ioDispatcher` + `@ApplicationScope`.

#### Gotchas
- Proto field **numbers** are part of the binary wire format. Never reuse a deleted field number — mark it `reserved`.
- Never store passwords or auth tokens in ordinary preferences DataStore (see Exercise 31 in `now-in-android-cleaned.md`).

#### Checkpoint
```bash
./gradlew :core:datastore:testDemoDebugUnitTest
```
- [ ] `UserPreferencesSerializerTest` verifies default value + read/write + corruption exception.
- [ ] `NiaPreferencesDataSource` compiles and cleanly maps `UserPreferences` ↔ `UserData`.

---

### Exercise 12: `:core:network` — Dual-Flavor Network Layer (Demo JSON vs Retrofit)

**Goal:** Build one `NiaNetworkDataSource` interface with **two** implementations switched automatically by build flavor (`demo` reads bundled JSON assets; `prod` calls Retrofit + OkHttp).

**Reference files to read first:**
- `core/network/build.gradle.kts`
- `core/network/src/main/kotlin/.../NiaNetworkDataSource.kt`
- `core/network/src/main/kotlin/.../model/NetworkTopic.kt`
- `core/network/src/main/kotlin/.../model/NetworkNewsResource.kt`
- `core/network/src/main/kotlin/.../model/NetworkChangeList.kt`
- `core/network/src/main/kotlin/.../retrofit/RetrofitNiaNetwork.kt`
- `core/network/src/main/kotlin/.../demo/DemoAssetManager.kt`
- `core/network/src/main/kotlin/.../demo/DemoNiaNetworkDataSource.kt`
- `core/network/src/main/kotlin/.../di/NetworkModule.kt`
- `core/network/src/demo/kotlin/.../di/FlavoredNetworkModule.kt`
- `core/network/src/prod/kotlin/.../di/FlavoredNetworkModule.kt`
- `core/network/src/test/kotlin/.../demo/DemoNiaNetworkDataSourceTest.kt`
- `core/network/src/main/assets/` (sample `topics.json` and `news.json`)

#### Concept Blueprint

```text
                    NiaNetworkDataSource (interface)
                       ▲                        ▲
         demo flavor   │                        │   prod flavor
   ┌───────────────────┴───┐             ┌──────┴──────────────────┐
   │ DemoNiaNetworkDataSrc │             │   RetrofitNiaNetwork    │
   │  reads assets/*.json  │             │ OkHttp + Kotlinx Serial │
   └───────────────────────┘             └─────────────────────────┘
```

**Startup performance trick:** In `RetrofitNiaNetwork`, inject `dagger.Lazy<Call.Factory>` and pass `.callFactory { okhttpCallFactory.get().newCall(it) }` to Retrofit so OkHttp is **never initialized on the main thread during app startup**.

#### Step-by-Step Tasks

##### Task 12.0 — Add Retrofit, OkHttp & Coil Dependencies (Just-In-Time)
1. **In `gradle/libs.versions.toml`:**

   | Section | Add | Why |
   |---|---|---|
   | `[versions]` | `retrofit`, `okhttp`, `coil` | HTTP client, REST interface generation, and SVG/image loading |
   | `[libraries]` | `retrofit-core`, `retrofit-kotlin-serialization` | Type-safe REST calls decoding JSON via `kotlinx.serialization` |
   | `[libraries]` | `okhttp-logging` | HTTP request/response logs in debug builds |
   | `[libraries]` | `coil-kt`, `coil-kt-svg` | Shared `ImageLoader` configured with SVG support for topic icons |

2. **No changes to `build-logic/convention` needed!** Only `:core:network` configures Retrofit/OkHttp.

##### Task 12.1 — Create `:core:network`
1. Create `core/network/build.gradle.kts` with `android.library`, `hilt`, `kotlinx.serialization`, `api(projects.core.common)`, `api(projects.core.model)`, Retrofit, OkHttp logging interceptor, Coil.
2. Add `include(":core:network")` to `settings.gradle.kts`.
3. Create DTOs annotated with `@Serializable`: `NetworkTopic`, `NetworkNewsResource`, `NetworkChangeList`.
4. Create `NiaNetworkDataSource` interface:
   - `getTopics(ids: List<String>? = null): List<NetworkTopic>`
   - `getNewsResources(ids: List<String>? = null): List<NetworkNewsResource>`
   - `getTopicChangeList(after: Int? = null): List<NetworkChangeList>`
   - `getNewsResourceChangeList(after: Int? = null): List<NetworkChangeList>`
5. Create `RetrofitNiaNetwork` with private `RetrofitNiaNetworkApi` and `NetworkResponse<T>(val data: T)`.
6. Create `DemoAssetManager` functional interface + `DemoNiaNetworkDataSource` that decodes `topics.json` and `news.json` on `ioDispatcher` and fakes a `NetworkChangeList`.
7. Add sample `topics.json` and `news.json` into `core/network/src/main/assets/` (you can write a tiny custom dataset of 5–10 topics & articles or copy NiA's sample JSON).
8. Create `NetworkModule` (provides `Json { ignoreUnknownKeys = true }`, `DemoAssetManager`, `OkHttp Call.Factory`, `ImageLoader` with Coil SVG support).
9. Create `src/demo/.../FlavoredNetworkModule.kt` binding `DemoNiaNetworkDataSource` and `src/prod/.../FlavoredNetworkModule.kt` binding `RetrofitNiaNetwork`.
10. Write `DemoNiaNetworkDataSourceTest.kt` verifying JSON decoding without an Android device (using `JvmUnitTestDemoAssetManager`).

#### Gotchas
- **Always** set `ignoreUnknownKeys = true` in `Json { ... }` so adding a new field on the backend never crashes old clients.
- Remember to add `android.permission.INTERNET` only where needed (or in `:core:network`'s manifest) — note `demo` doesn't even hit the network!

#### Checkpoint
```bash
./gradlew :core:network:testDemoDebugUnitTest :core:network:assembleProdDebug
```
- [ ] Demo JSON decoding test passes on the JVM.
- [ ] Both `demo` and `prod` network modules compile cleanly.

---

## Level 4: Notifications, Offline-First Repositories & Domain Layer (Exercises 13–16)

This is the architectural heart of Now in Android.

---

### Exercise 13: `:core:notifications` — Notifier Contract & System Tray

**Goal:** Isolate notification creation and deep-link URI constants behind a clean `Notifier` interface.

**Reference files to read first:**
- `core/notifications/build.gradle.kts`
- `core/notifications/src/main/kotlin/.../Notifier.kt`
- `core/notifications/src/main/kotlin/.../NoOpNotifier.kt`
- `core/notifications/src/main/kotlin/.../SystemTrayNotifier.kt`
- `core/notifications/src/demo/kotlin/.../NotificationsModule.kt`
- `core/notifications/src/prod/kotlin/.../NotificationsModule.kt`

#### Step-by-Step Tasks

1. Create `core/notifications/build.gradle.kts` with `android.library`, `hilt`, `api(projects.core.model)`, `implementation(projects.core.common)`.
2. Add `include(":core:notifications")` to `settings.gradle.kts`.
3. Create `Notifier` interface (`fun postNewsNotifications(newsResources: List<NewsResource>)`).
4. Create `DEEP_LINK_SCHEME_AND_HOST`, `DEEP_LINK_FOR_YOU_PATH`, `DEEP_LINK_NEWS_RESOURCE_ID_KEY`, and `DEEP_LINK_URI_PATTERN` constants.
5. Implement `NoOpNotifier` and `SystemTrayNotifier` (checks `POST_NOTIFICATIONS` permission, creates notification channel on API 26+, builds grouped summary notifications with `PendingIntent` deep links).
6. Bind `NoOpNotifier` in `demo` and `SystemTrayNotifier` in `prod` (or `SystemTrayNotifier` in both if you want to test notifications in demo!).

#### Checkpoint
```bash
./gradlew :core:notifications:assembleDemoDebug :core:notifications:assembleProdDebug
```
- [ ] Deep-link URI constants are defined in one single place shared by `:core:notifications`, `:feature:foryou:impl`, and `:app`.

---

### Exercise 14: `:core:data` (Part 1) — Sync Protocol & Offline-First Repositories

**Goal:** Implement the git-like `changeListSync()` engine, 3-layer model mappers, and the 3 core offline-first repositories.

**Reference files to read first:**
- `core/data/build.gradle.kts`
- `core/data/src/main/kotlin/.../SyncUtilities.kt`
- `core/data/src/main/kotlin/.../model/Topic.kt`
- `core/data/src/main/kotlin/.../model/NewsResource.kt`
- `core/data/src/main/kotlin/.../model/RecentSearchQuery.kt`
- `core/data/src/main/kotlin/.../repository/TopicsRepository.kt`
- `core/data/src/main/kotlin/.../repository/NewsRepository.kt`
- `core/data/src/main/kotlin/.../repository/UserDataRepository.kt`
- `core/data/src/main/kotlin/.../repository/OfflineFirstTopicsRepository.kt`
- `core/data/src/main/kotlin/.../repository/OfflineFirstNewsRepository.kt`
- `core/data/src/main/kotlin/.../repository/OfflineFirstUserDataRepository.kt`
- `core/data/src/main/kotlin/.../di/DataModule.kt`

#### Concept Blueprint

**The Single Source of Truth rule:**
- **UI never reads from Retrofit directly.**
- Repositories always expose `Flow<List<...>>` straight from **Room** or **DataStore**.
- `syncWith(synchronizer)` pulls **change lists** (like `git fetch`), deletes removed IDs, fetches changed items in batches (like `git pull`), writes into Room, and bumps the local version (like moving `HEAD`).

```text
Network (Retrofit / Demo JSON) ──► Mapper (asEntity) ──► Room DB ──► Mapper (asExternalModel) ──► UI Flow
                                                            ▲
                                                 Single Source of Truth
```

#### Step-by-Step Tasks

1. Create `core/data/build.gradle.kts` with `android.library`, `hilt`, `api(projects.core.common)`, `api(projects.core.database)`, `api(projects.core.datastore)`, `api(projects.core.network)`, `implementation(projects.core.analytics)`, `implementation(projects.core.notifications)`.
2. Add `include(":core:data")` to `settings.gradle.kts`.
3. Create `SyncUtilities.kt`:
   - `interface Synchronizer` (`getChangeListVersions`, `updateChangeListVersions`, extension `suspend fun Syncable.sync()`)
   - `interface Syncable` (`suspend fun syncWith(synchronizer: Synchronizer): Boolean`)
   - `private suspend fun <T> suspendRunCatching(block)` — **MUST rethrow `CancellationException`!**
   - `suspend fun Synchronizer.changeListSync(...)`
4. Create model mappers in `model/`:
   - `NetworkTopic.asEntity()` and `TopicEntity.asExternalModel()`
   - `NetworkNewsResource.asEntity()`, `NetworkNewsResource.topicEntityShells()`, `NetworkNewsResource.topicCrossReferences()`, `PopulatedNewsResource.asExternalModel()`
   - `RecentSearchQueryEntity.asExternalModel()`
5. Create repository interfaces + offline-first implementations:
   - `OfflineFirstTopicsRepository` (simple: `changeListSync` → delete/upsert `TopicEntity`).
   - `OfflineFirstNewsRepository` (richer: checks `isFirstSync`, chunks batch requests by `SYNC_BATCH_SIZE = 40`, inserts topic shells + news + cross refs, posts notification via `Notifier` for newly added articles matching followed topics after onboarding).
   - `OfflineFirstUserDataRepository` (delegates to `NiaPreferencesDataSource` and logs analytics events on toggle).
6. Bind all interfaces in `DataModule.kt` using `@Binds`.

#### Gotchas
- Swallowing `CancellationException` inside `suspendRunCatching` breaks structured concurrency and leaves WorkManager/coroutines hanging!
- Insert `topicEntityShells()` (with `INSERT OR IGNORE`) **before** inserting `NewsResourceTopicCrossRef` so foreign-key constraints never fail if news sync finishes slightly ahead of topics sync!

#### Checkpoint
```bash
./gradlew :core:data:assembleDemoDebug
```
- [ ] All 3 repositories compile cleanly and expose Room/DataStore Flows only.

---

### Exercise 15: `:core:data` (Part 2) — Composite Repo, Search & System Monitors

**Goal:** Combine news + user state reactively, wire FTS search repositories, and wrap Android system callbacks as cold `Flow`s.

**Reference files to read first:**
- `core/data/src/main/kotlin/.../repository/UserNewsResourceRepository.kt`
- `core/data/src/main/kotlin/.../repository/CompositeUserNewsResourceRepository.kt`
- `core/data/src/main/kotlin/.../repository/SearchContentsRepository.kt`
- `core/data/src/main/kotlin/.../repository/DefaultSearchContentsRepository.kt`
- `core/data/src/main/kotlin/.../repository/RecentSearchRepository.kt`
- `core/data/src/main/kotlin/.../repository/DefaultRecentSearchRepository.kt`
- `core/data/src/main/kotlin/.../di/UserNewsResourceRepositoryModule.kt`
- `core/data/src/main/kotlin/.../util/NetworkMonitor.kt`
- `core/data/src/main/kotlin/.../util/ConnectivityManagerNetworkMonitor.kt`
- `core/data/src/main/kotlin/.../util/SyncManager.kt`
- `core/data/src/main/kotlin/.../util/TimeZoneMonitor.kt`

#### Step-by-Step Tasks

1. Create `UserNewsResourceRepository` and `CompositeUserNewsResourceRepository`:
   - `observeAll(query)` → `combine(newsRepository.getNewsResources(query), userDataRepository.userData) { ... }`
   - `observeAllForFollowedTopics()` → `userData.map { it.followedTopics }.distinctUntilChanged().flatMapLatest { ... }`
   - `observeAllBookmarked()` → same pattern for `bookmarkedNewsResources`!
2. Create `SearchContentsRepository` + `DefaultSearchContentsRepository`:
   - `populateFtsData()` copies `NewsResourceEntity` and `TopicEntity` into FTS tables on `ioDispatcher`.
   - `searchContents(searchQuery)` runs `newsResourceFtsDao.searchAllNewsResources("*$searchQuery*")` and `topicFtsDao.searchAllTopics("*$searchQuery*")`, then joins back to full entities via `flatMapLatest` + `combine`.
3. Create `RecentSearchRepository` + `DefaultRecentSearchRepository`.
4. Create `NetworkMonitor` + `ConnectivityManagerNetworkMonitor` using **`callbackFlow { ... awaitClose { ... } }`** + `.flowOn(ioDispatcher)` + `.conflate()`.
5. Create `TimeZoneMonitor` + `TimeZoneBroadcastMonitor` using `callbackFlow` listening for `Intent.ACTION_TIMEZONE_CHANGED`.
6. Create `SyncManager` interface (`val isSyncing: Flow<Boolean>`, `fun requestSync()`) — implemented in `:sync:work` (Exercise 26).
7. Bind everything in `DataModule.kt` and `UserNewsResourceRepositoryModule.kt`.

#### Gotchas
- In `CompositeUserNewsResourceRepository`, **always** check `if (followedTopics.isEmpty()) flowOf(emptyList())` before querying Room — SQL `IN ()` with an empty set is either slow or returns unexpected rows depending on query shape.
- In `callbackFlow`, forgetting `awaitClose { unregisterCallback(...) }` leaks a `ConnectivityManager` or `BroadcastReceiver`!

#### Checkpoint
```bash
./gradlew :core:data:assembleDemoDebug :core:data:assembleProdDebug
```
- [ ] Notice you haven't created a single UI screen yet, and **your entire data layer is already complete and testable!**

---

### Exercise 16: `:core:domain` — Clean Architecture Use Cases

**Goal:** Add reusable business logic that combines multiple repositories using Kotlin's `operator fun invoke()`.

**Reference files to read first:**
- `core/domain/build.gradle.kts`
- `core/domain/src/main/kotlin/.../GetFollowableTopicsUseCase.kt`
- `core/domain/src/main/kotlin/.../GetSearchContentsUseCase.kt`
- `core/domain/src/main/kotlin/.../GetRecentSearchQueriesUseCase.kt`
- `core/domain/src/test/kotlin/.../GetFollowableTopicsUseCaseTest.kt`

#### Concept Blueprint

**When should you create a Use Case in NiA?**
- **YES:** When logic combines 2+ repositories (e.g., `TopicsRepository` + `UserDataRepository` → sorted `Flow<List<FollowableTopic>>`) OR is reused across multiple ViewModels (`ForYouViewModel` AND `InterestsViewModel`).
- **NO:** Don't create empty pass-through wrappers like `GetTopicsUseCase` that just call `topicsRepository.getTopics()`. ViewModels can call simple single-repo methods directly!

#### Step-by-Step Tasks

1. Create `core/domain/build.gradle.kts` with `android.library`, `api(projects.core.data)`, `api(projects.core.model)`, `implementation(libs.javax.inject)` (notice: **no full Hilt Android plugin needed** — plain `@Inject constructor` works automatically!).
2. Add `include(":core:domain")` to `settings.gradle.kts`.
3. Create `GetFollowableTopicsUseCase(topicsRepository, userDataRepository)` with `operator fun invoke(sortBy: TopicSortField = NONE): Flow<List<FollowableTopic>>`.
4. Create `GetSearchContentsUseCase(searchContentsRepository, userDataRepository)` returning `Flow<UserSearchResult>`.
5. Create `GetRecentSearchQueriesUseCase(recentSearchRepository)` returning `Flow<List<RecentSearchQuery>>`.

#### Checkpoint
```bash
./gradlew :core:domain:assembleDemoDebug
```
- [ ] All 3 use cases expose `operator fun invoke(...)` and require no `@Module` binding.

---

## Level 5: Design System, Catalog App & Shared UI (Exercises 17–19)

Now build the visual language once so every feature screen stays concise and visually consistent.

---

### Exercise 17: `:core:designsystem` (Part 1) — Theme, Colors, Typography & Icons

**Goal:** Build NiA's Material 3 theming system supporting light/dark mode, Default vs Android brand theme, and Android 12+ dynamic color.

**Reference files to read first:**
- `core/designsystem/build.gradle.kts`
- `core/designsystem/src/main/kotlin/.../theme/Color.kt`
- `core/designsystem/src/main/kotlin/.../theme/Type.kt`
- `core/designsystem/src/main/kotlin/.../theme/Background.kt`
- `core/designsystem/src/main/kotlin/.../theme/Gradient.kt`
- `core/designsystem/src/main/kotlin/.../theme/Tint.kt`
- `core/designsystem/src/main/kotlin/.../theme/Theme.kt`
- `core/designsystem/src/main/kotlin/.../icon/NiaIcons.kt`

#### Concept Blueprint

```kotlin
@Composable
fun NiaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    androidTheme: Boolean = false,
    disableDynamicTheming: Boolean = true,
    content: @Composable () -> Unit,
)
```
Priority order:
1. If `androidTheme == true` → use custom `LightAndroidColorScheme` / `DarkAndroidColorScheme`.
2. Else if `!disableDynamicTheming && SDK >= S` → use `dynamicLightColorScheme` / `dynamicDarkColorScheme`.
3. Else → use `LightDefaultColorScheme` / `DarkDefaultColorScheme`.

Also provide custom `CompositionLocal`s (`LocalBackgroundTheme`, `LocalGradientColors`, `LocalTintTheme`).

#### Step-by-Step Tasks

##### Task 17.0 — Add Compose Foundation & Icons Dependencies (Just-In-Time)
1. **In `gradle/libs.versions.toml`:**

   | Section | Add | Why |
   |---|---|---|
   | `[libraries]` | `androidx-compose-foundation`, `androidx-compose-foundation-layout`, `androidx-compose-material-iconsExtended` | Layouts, padding/insets helpers, and Material icons for `NiaIcons` |

   *(Versions come automatically from `androidx-compose-bom` added in Exercise 1!)*

##### Task 17.1 — Create `:core:designsystem` theme
1. Create `core/designsystem/build.gradle.kts` with `android.library`, `android.library.compose`, Material 3, Foundation, Icons Extended.
2. Add `include(":core:designsystem")` to `settings.gradle.kts`.
3. Create `Color.kt`, `Type.kt`, `Background.kt`, `Gradient.kt`, `Tint.kt`, `Theme.kt`, and `NiaIcons.kt` (centralizing all `ImageVector` icon references).

#### Checkpoint
```bash
./gradlew :core:designsystem:assembleDebug
```
- [ ] `NiaTheme` supports all 6 combinations (Light/Dark × Default/Android/Dynamic).

---

### Exercise 18: `:core:designsystem` (Part 2) — Components & `:app-nia-catalog`

**Goal:** Build NiA's reusable Material 3 wrapper components and a standalone catalog app to preview them in isolation.

**Reference files to read first:**
- `core/designsystem/src/main/kotlin/.../component/Background.kt`
- `core/designsystem/src/main/kotlin/.../component/Button.kt`
- `core/designsystem/src/main/kotlin/.../component/Chip.kt`
- `core/designsystem/src/main/kotlin/.../component/DynamicAsyncImage.kt`
- `core/designsystem/src/main/kotlin/.../component/IconButton.kt`
- `core/designsystem/src/main/kotlin/.../component/LoadingWheel.kt`
- `core/designsystem/src/main/kotlin/.../component/Navigation.kt`
- `core/designsystem/src/main/kotlin/.../component/Tabs.kt`
- `core/designsystem/src/main/kotlin/.../component/Tag.kt`
- `core/designsystem/src/main/kotlin/.../component/TopAppBar.kt`
- `core/designsystem/src/main/kotlin/.../component/ViewToggle.kt`
- `app-nia-catalog/src/main/kotlin/`

#### Concept Blueprint

Why wrap Material 3 `Button` in `NiaButton`?
1. Locks in consistent paddings, shapes, and colors app-wide.
2. Lets your custom Lint rule (`DesignSystemDetector`, Exercise 30) flag raw `Button(...)` calls and suggest `NiaButton(...)`!

#### Step-by-Step Tasks

##### Task 18.0 — Add Coil Compose & Adaptive Navigation Suite Dependencies (Just-In-Time)
1. **In `gradle/libs.versions.toml`:**

   | Section | Add | Why |
   |---|---|---|
   | `[versions]` | `androidxComposeMaterial3Adaptive` | `WindowAdaptiveInfo` for phone vs foldable vs tablet chrome |
   | `[libraries]` | `coil-kt-compose` | Powers `DynamicAsyncImage` composable |
   | `[libraries]` | `androidx-compose-material3-navigationSuite`, `androidx-compose-material3-adaptive` | Powers `NiaNavigationSuiteScaffold` (auto bottom bar ↔ rail ↔ drawer) |

##### Task 18.1 — Build design system components & `:app-nia-catalog`
1. Implement the core components in `core/designsystem/.../component/`:
   - `NiaBackground` & `NiaGradientBackground`
   - `NiaButton`, `NiaOutlinedButton`, `NiaTextButton`
   - `NiaFilterChip`, `NiaIconToggleButton`, `NiaTopicTag`
   - `NiaTopAppBar`, `NiaNavigationSuiteScaffold` (switches automatically between bottom bar / rail / drawer based on `WindowAdaptiveInfo`!)
   - `NiaTabRow` / `NiaTab`
   - `NiaLoadingWheel` / `NiaOverlayLoadingWheel`
   - `DynamicAsyncImage` (uses Coil + `LocalInspectionMode` placeholder for Compose Previews!)
   - *(Optional)* Copy/implement `component/scrollbar/` for custom draggable scrollbars.
2. Add `@Preview` functions for light & dark themes on every component.
3. Create `:app-nia-catalog` — a tiny single-activity Compose app depending only on `:core:designsystem` that displays every component in a scrollable showcase.

#### Checkpoint
```bash
./gradlew :app-nia-catalog:assembleDebug
```
- [ ] Run `:app-nia-catalog` on an emulator and visually verify every button, chip, tag, tab, top bar, and loading wheel in light and dark modes.

---

### Exercise 19: `:core:ui` — Shared Domain UI & Preview Helpers

**Goal:** Build UI components that *do* know about `:core:model` types (unlike `:core:designsystem`, which stays domain-agnostic).

**Reference files to read first:**
- `core/ui/build.gradle.kts`
- `core/ui/src/main/kotlin/.../NewsResourceCard.kt`
- `core/ui/src/main/kotlin/.../NewsFeed.kt`
- `core/ui/src/main/kotlin/.../InterestsItem.kt`
- `core/ui/src/main/kotlin/.../LocalTimeZone.kt`
- `core/ui/src/main/kotlin/.../DevicePreviews.kt`
- `core/ui/src/main/kotlin/.../UserNewsResourcePreviewParameterProvider.kt`
- `core/ui/src/main/kotlin/.../FollowableTopicPreviewParameterProvider.kt`
- `core/ui/src/main/kotlin/.../JankStatsExtensions.kt`
- `core/ui/src/main/kotlin/.../AnalyticsExtensions.kt`

#### Concept Blueprint

Know the clean boundary:
- **`:core:designsystem`** = "Dumb" branded primitives (knows `String`, `Modifier`, `Color` — does **not** know `Topic` or `NewsResource`).
- **`:core:ui`** = Domain-aware reusable UI (knows `UserNewsResource`, `FollowableTopic`, `LocalTimeZone`, `AnalyticsHelper`).

#### Step-by-Step Tasks

##### Task 19.0 — Add Custom Tabs & JankStats Dependencies (Just-In-Time)
1. **In `gradle/libs.versions.toml`:**

   | Section | Add | Why |
   |---|---|---|
   | `[versions]` | `androidxBrowser`, `androidxMetrics` | In-app article viewing & frame-drop tracking |
   | `[libraries]` | `androidx-browser`, `androidx-metrics` | Chrome Custom Tabs for opening article URLs + `JankStatsExtensions` |

##### Task 19.1 — Create `:core:ui`
1. Create `core/ui/build.gradle.kts` with `android.library`, `android.library.compose`, `api(projects.core.analytics)`, `api(projects.core.designsystem)`, `api(projects.core.model)`, Coil, `androidx.browser` (Custom Tabs), `androidx.metrics` (JankStats).
2. Add `include(":core:ui")` to `settings.gradle.kts`.
3. Create `LocalTimeZone` (`compositionLocalOf<TimeZone> { TimeZone.currentSystemDefault() }`).
4. Create `DevicePreviews` multipreview annotation (phone, landscape, foldable, tablet).
5. Create `UserNewsResourcePreviewParameterProvider` and `FollowableTopicPreviewParameterProvider`.
6. Create `NewsResourceCardExpanded` (header image, title, formatted date using `LocalTimeZone`, bookmark toggle button, content snippet, topic tag chips).
7. Create `NewsFeed` (`LazyStaggeredGridScope.newsFeed(...)` + `sealed interface NewsFeedUiState { Loading; Success(feed) }`).
8. Create `InterestsItem` (reused in both onboarding and Interests tab!).
9. Create `JankStatsExtensions.kt` (`TrackScrollJank`, `TrackDisposableJank`) and `AnalyticsExtensions.kt` (`TrackScreenViewEvent`).

#### Gotchas
- **Always** pass stable `key = { it.id }` and `contentType` in `LazyGrid`/`LazyColumn` items so Compose reuses item compositions efficiently and scroll performance stays smooth.
- Open article URLs with Android Custom Tabs (`CustomTabsIntent.Builder()`) rather than an embedded `WebView`.

#### Checkpoint
```bash
./gradlew :core:ui:assembleDemoDebug
```
- [ ] Compose Previews render `NewsResourceCardExpanded` and `InterestsItem` across phone & tablet using `@DevicePreviews`.

---

## Level 6: Feature Modules, Sync & App Wiring (Exercises 20–26)

Every feature follows the exact same **5-file blueprint**:
1. `:feature:X:api` → `XNavKey.kt` (plus optional `Navigator.navigateToX()` extension)
2. `:feature:X:impl` → `XViewModel.kt` (`@HiltViewModel`, `StateFlow` with `WhileSubscribed(5_000)`)
3. `:feature:X:impl` → `XScreen.kt` (stateful wrapper + stateless composable taking `uiState` + event lambdas)
4. `:feature:X:impl` → `navigation/XEntryProvider.kt` (`EntryProviderScope<NavKey>.xEntry(navigator)`)

---

### Exercise 20: `:feature:foryou` — Personalized Feed & Onboarding

**Goal:** Build the start screen with topic-selection onboarding, feed of followed topics, bookmarking, and deep-link handling.

**Reference files to read first:**
- `feature/foryou/api/build.gradle.kts`
- `feature/foryou/api/src/main/kotlin/.../navigation/ForYouNavKey.kt`
- `feature/foryou/impl/build.gradle.kts`
- `feature/foryou/impl/src/main/kotlin/.../OnboardingUiState.kt`
- `feature/foryou/impl/src/main/kotlin/.../ForYouViewModel.kt`
- `feature/foryou/impl/src/main/kotlin/.../ForYouScreen.kt`
- `feature/foryou/impl/src/main/kotlin/.../navigation/ForYouEntryProvider.kt`

#### Step-by-Step Tasks

##### Task 20.0 — Add Feature Libraries & `AndroidFeatureApi` / `AndroidFeatureImpl` Plugins (Just-In-Time)
Now that you are building your **first feature module**, it finally makes sense why NiA extracts two feature convention plugins!

1. **In `gradle/libs.versions.toml`:**

   | Section | Add | Why |
   |---|---|---|
   | `[versions]` | `androidxLifecycle`, `androidxHiltLifecycleViewModelCompose`, `androidxTracing`, `accompanist` | Lifecycle-aware Flow collection, assisted Hilt ViewModels, tracing, and notification permission prompt |
   | `[libraries]` | `androidx-lifecycle-runtimeCompose`, `androidx-lifecycle-viewModelCompose`, `androidx-hilt-lifecycle-viewModelCompose`, `androidx-tracing-ktx` | Shared by every `:feature:*:impl` module (`collectAsStateWithLifecycle`, `hiltViewModel`) |
   | `[libraries]` | `accompanist-permissions` | Used only by `:feature:foryou:impl` for Android 13+ notification permission |
   | `[plugins]` | `nowinandroid-android-feature-api`, `nowinandroid-android-feature-impl` | Convention plugin aliases for all 11 feature modules |

2. **In `build-logic/convention/`:**
   - Create `AndroidFeatureApiConventionPlugin.kt` (applies `android.library` + `kotlinx.serialization`, adds `api(projects.core.navigation)`).
   - Create `AndroidFeatureImplConventionPlugin.kt` (applies `android.library` + `hilt`, adds `:core:ui`, `:core:designsystem`, lifecycle, `hilt-lifecycle-viewmodel-compose`, `navigation3-runtime`, `tracing-ktx`).
   - Register `androidFeatureApi` and `androidFeatureImpl` in `build-logic/convention/build.gradle.kts`.

##### Task 20.1 — Build `:feature:foryou`
1. Create `:feature:foryou:api` with `android.feature.api` plugin and define:
   ```kotlin
   @Serializable
   data class ForYouNavKey(val linkedNewsResourceId: String? = null) : NavKey
   ```
2. Create `:feature:foryou:impl` with `android.feature.impl` + `android.library.compose`, depending on `core:domain`, `core:notifications`, `feature:foryou:api`, `feature:topic:api` (create `:feature:topic:api` stub now or right after Exercise 22 — defining `TopicNavKey` early takes 1 minute!).
3. Create `OnboardingUiState` sealed interface (`Loading`, `LoadFailed`, `NotShown`, `Shown(topics)`).
4. Create `ForYouViewModel` using **Hilt assisted injection** (`@HiltViewModel(assistedFactory = ForYouViewModel.Factory::class)` + `@Assisted private val key: ForYouNavKey`):
   - `feedState: StateFlow<NewsFeedUiState>` via `stateIn(..., WhileSubscribed(5_000), Loading)`
   - `onboardingUiState: StateFlow<OnboardingUiState>` combining `shouldShowOnboarding` + `getFollowableTopics()`
   - `isSyncing: StateFlow<Boolean>`
   - `deepLinkedNewsResource` using `savedStateHandle.getStateFlow(...)` + `flatMapLatest`
   - Events: `updateTopicSelection`, `updateNewsResourceSaved`, `setNewsResourceViewed`, `dismissOnboarding`, `onDeepLinkOpened`
5. Build `ForYouScreen` (stateful overload collects state with `collectAsStateWithLifecycle()`; stateless overload renders loading wheel, optional onboarding topic grid + "Done" button, and `NewsFeed` inside `LazyVerticalStaggeredGrid`).
6. Create `ForYouEntryProvider.kt` registering `entry<ForYouNavKey> { key -> ... }`.

#### Gotchas
- **State hoisting rule:** Never pass a `ViewModel` or `NavController`/`Navigator` down into the stateless `ForYouScreen(...)` overload — pass only immutable `uiState` + lambda callbacks! That makes previews and UI tests effortless.

#### Checkpoint
```bash
./gradlew :feature:foryou:api:assembleDemoDebug :feature:foryou:impl:assembleDemoDebug
```
- [ ] `:feature:foryou:impl` depends on `:feature:topic:api` — **never** `:feature:topic:impl`!

---

### Exercise 21: `:feature:interests` — Topics List & Adaptive List-Detail Scene

**Goal:** Build the Interests screen showing all followable topics and configure it as the **list pane** for Navigation 3's adaptive two-pane layout on tablets/foldables.

**Reference files to read first:**
- `feature/interests/api/src/main/kotlin/.../navigation/InterestsNavKey.kt`
- `feature/interests/impl/src/main/kotlin/.../InterestsViewModel.kt`
- `feature/interests/impl/src/main/kotlin/.../InterestsScreen.kt`
- `feature/interests/impl/src/main/kotlin/.../InterestsDetailPlaceholder.kt`
- `feature/interests/impl/src/main/kotlin/.../navigation/InterestsEntryProvider.kt`

#### Step-by-Step Tasks

##### Task 21.0 — Add Adaptive Navigation 3 Dependency (Just-In-Time)
| Section | Add | Why |
|---|---|---|
| `[versions]` | `androidxComposeMaterial3AdaptiveNavigation3` | Two-pane list-detail scene strategy for Nav 3 |
| `[libraries]` | `androidx-compose-material3-adaptive-navigation3` | Provides `ListDetailSceneStrategy` used in `InterestsEntryProvider` & `TopicEntryProvider` |

##### Task 21.1 — Build `:feature:interests`
1. Create `:feature:interests:api` with `@Serializable data class InterestsNavKey(val initialTopicId: String? = null) : NavKey`.
2. Create `:feature:interests:impl`:
   - `InterestsViewModel` (assisted injection with `InterestsNavKey`, exposes `uiState: StateFlow<InterestsUiState>` sorted by name).
   - `InterestsScreen` (renders `LazyColumn` of `InterestsItem` with follow toggle button).
   - `InterestsDetailPlaceholder` (shown in the empty right pane on wide screens before a topic is selected).
   - `InterestsEntryProvider` adding `metadata = ListDetailSceneStrategy.listPane { InterestsDetailPlaceholder() }`!

#### Checkpoint
```bash
./gradlew :feature:interests:api:assembleDemoDebug :feature:interests:impl:assembleDemoDebug
```
- [ ] `InterestsEntryProvider` declares `ListDetailSceneStrategy.listPane`.

---

### Exercise 22: `:feature:topic` — Parameterized Detail Screen

**Goal:** Build the Topic detail screen with back navigation, follow toggle, and topic-filtered news feed — configured as the **detail pane** matching Interests.

**Reference files to read first:**
- `feature/topic/api/src/main/kotlin/.../navigation/TopicNavKey.kt`
- `feature/topic/impl/src/main/kotlin/.../TopicViewModel.kt`
- `feature/topic/impl/src/main/kotlin/.../TopicScreen.kt`
- `feature/topic/impl/src/main/kotlin/.../navigation/TopicEntryProvider.kt`

#### Step-by-Step Tasks

1. Ensure `:feature:topic:api` defines `@Serializable data class TopicNavKey(val id: String) : NavKey` and `fun Navigator.navigateToTopic(topicId: String) { navigate(TopicNavKey(topicId)) }`.
2. Create `:feature:topic:impl`:
   - `TopicViewModel` combining `topicUiState` and `newsUiState` for `key.id` (assisted injection).
   - `TopicScreen` displaying topic hero image, name, description, follow toggle button, and `NewsFeed` of matching articles.
   - `TopicEntryProvider` adding `metadata = ListDetailSceneStrategy.detailPane()`.

#### Checkpoint
```bash
./gradlew :feature:topic:api:assembleDemoDebug :feature:topic:impl:assembleDemoDebug
```
- [ ] Clicking a topic on a phone pushes Topic full-screen; on a tablet it opens side-by-side next to Interests!

---

### Exercise 23: `:feature:bookmarks` — Saved Articles & Undo Snackbar

**Goal:** Build the Bookmarks screen with an empty state and "Bookmark removed — Undo" snackbar using `CompositionLocal`.

**Reference files to read first:**
- `feature/bookmarks/api/src/main/kotlin/.../navigation/BookmarksNavKey.kt`
- `feature/bookmarks/impl/src/main/kotlin/.../BookmarksViewModel.kt`
- `feature/bookmarks/impl/src/main/kotlin/.../BookmarksScreen.kt`
- `feature/bookmarks/impl/src/main/kotlin/.../navigation/BookmarksEntryProvider.kt`

#### Step-by-Step Tasks

1. Create `:feature:bookmarks:api` with `@Serializable data object BookmarksNavKey : NavKey`.
2. Create `:feature:bookmarks:impl`:
   - `BookmarksViewModel` observing `userNewsResourceRepository.observeAllBookmarked()`, keeping `lastRemovedBookmarkId` for `undoBookmarkRemoval()`.
   - `BookmarksScreen` rendering loading, empty state illustration/text, or `NewsFeed`.
   - `BookmarksEntryProvider` providing `LocalSnackbarHostState` so removing a bookmark shows an Undo snackbar wired cleanly to `:app`'s `Scaffold` `SnackbarHost`.

#### Checkpoint
```bash
./gradlew :feature:bookmarks:api:assembleDemoDebug :feature:bookmarks:impl:assembleDemoDebug
```

---

### Exercise 24: `:feature:search` — FTS Search & Recent Queries

**Goal:** Build full-text search with reactive `flatMapLatest` query switching, recent query history, and inline topic/news results.

**Reference files to read first:**
- `feature/search/api/src/main/kotlin/.../navigation/SearchNavKey.kt`
- `feature/search/impl/src/main/kotlin/.../SearchResultUiState.kt`
- `feature/search/impl/src/main/kotlin/.../RecentSearchQueriesUiState.kt`
- `feature/search/impl/src/main/kotlin/.../SearchViewModel.kt`
- `feature/search/impl/src/main/kotlin/.../SearchScreen.kt`
- `feature/search/impl/src/main/kotlin/.../navigation/SearchEntryProvider.kt`

#### Step-by-Step Tasks

1. Create `:feature:search:api` with `@Serializable data object SearchNavKey : NavKey`.
2. Create `:feature:search:impl`:
   - `SearchViewModel` storing `searchQuery` in `SavedStateHandle`:
     - If `query.length < 2` → emit `SearchResultUiState.SearchNotReady`.
     - Else `flatMapLatest` → `getSearchContentsUseCase(query)` → `.asResult()` → map to `Loading` / `EmptyQuery` / `Success(topics, newsResources)` / `LoadFailed`.
     - Track `onSearchTriggered(query)` saving to `RecentSearchRepository` and logging analytics.
   - `SearchScreen` with custom search toolbar (auto-focus + keyboard Search action), clickable recent query chips, and grouped results.
   - `SearchEntryProvider`.

#### Gotchas
- Handle `SearchNotReady` (fewer than 2 chars) gracefully so you don't spam Room FTS with single-letter wildcard queries on every first keystroke.

#### Checkpoint
```bash
./gradlew :feature:search:api:assembleDemoDebug :feature:search:impl:assembleDemoDebug
```

---

### Exercise 25: `:feature:settings:impl` — Settings Dialog (No `api/` Module)

**Goal:** Build the theme/brand/dynamic-color preferences dialog and understand why it intentionally skips an `api/` module.

**Reference files to read first:**
- `feature/settings/impl/build.gradle.kts`
- `feature/settings/impl/src/main/kotlin/.../SettingsViewModel.kt`
- `feature/settings/impl/src/main/kotlin/.../SettingsDialog.kt`

#### Concept Blueprint

Why does `:feature:settings` have **no `api/` module**? Because no other feature navigates to it — it is rendered as a modal `AlertDialog` directly by `:app`'s `NiaApp` when the top-bar gear icon is clicked.

#### Step-by-Step Tasks

1. Create `:feature:settings:impl` with `android.feature.impl` + `android.library.compose`.
2. Create `SettingsViewModel` exposing `settingsUiState: StateFlow<SettingsUiState>` (`Loading` / `Success(UserEditableSettings)`) and update methods delegating to `UserDataRepository`.
3. Create `SettingsDialog` with radio-button groups for Brand (Default / Android), Dynamic Color toggle (Android 12+ only), and Dark Mode (Follow System / Light / Dark).

#### Checkpoint
```bash
./gradlew :feature:settings:impl:assembleDemoDebug
```

---

### Exercise 26: `:sync:work` & Final `:app` Wiring (First Full Working Clone!)

**Goal:** Wire WorkManager background sync, `MainActivity`, `NiaAppState`, `NiaApp`, `NavDisplay`, adaptive navigation chrome, deep links, splash screen, and edge-to-edge!

**Reference files to read first:**
- `sync/work/build.gradle.kts`
- `sync/work/src/main/kotlin/.../workers/SyncWorker.kt`
- `sync/work/src/main/kotlin/.../workers/DelegatingWorker.kt`
- `sync/work/src/main/kotlin/.../initializers/SyncInitializer.kt`
- `sync/work/src/main/kotlin/.../initializers/SyncWorkHelpers.kt`
- `sync/work/src/main/kotlin/.../status/WorkManagerSyncManager.kt`
- `sync/work/src/main/kotlin/.../status/SyncSubscriber.kt`
- `sync/work/src/main/kotlin/.../status/StubSyncSubscriber.kt`
- `app/src/main/kotlin/.../NiaApplication.kt`
- `app/src/main/kotlin/.../MainActivityViewModel.kt`
- `app/src/main/kotlin/.../MainActivity.kt`
- `app/src/main/kotlin/.../navigation/TopLevelNavItem.kt`
- `app/src/main/kotlin/.../ui/NiaAppState.kt`
- `app/src/main/kotlin/.../ui/NiaApp.kt`

#### Step-by-Step Tasks

##### Task 26.0 — Add WorkManager, SplashScreen & Nav 3 UI Dependencies (Just-In-Time)
| Section | Add | Why |
|---|---|---|
| `[versions]` | `androidxWork`, `hiltExt`, `androidxCoreSplashscreen`, `androidxProfileinstaller` | Background sync, `@HiltWorker`, Android 12+ splash API, and Baseline Profile installer |
| `[libraries]` | `androidx-work-ktx`, `hilt-ext-work`, `hilt-ext-compiler` | Powers `SyncWorker` (`CoroutineWorker`) with Hilt constructor injection |
| `[libraries]` | `androidx-core-splashscreen`, `androidx-navigation3-ui`, `androidx-profileinstaller` | Keeps splash visible until prefs load, renders `NavDisplay`, and installs Baseline Profiles |

##### Task 26.1 — Build `:sync:work`
1. Create `sync/work/build.gradle.kts` with `android.library`, `hilt`, `core:data`, `core:analytics`, `androidx.work.ktx`, `hilt.ext.work`.
2. Create `SyncWorker : CoroutineWorker, Synchronizer` annotated with `@HiltWorker @AssistedInject`:
   - Calls `awaitAll(async { topicRepository.sync() }, async { newsRepository.sync() }).all { it }` on `ioDispatcher`.
   - On success → calls `searchContentsRepository.populateFtsData()` and returns `Result.success()`.
   - On failure → returns `Result.retry()`.
   - Implements `getForegroundInfo()` for expedited work on older Android versions.
3. Create `DelegatingWorker` (allows library modules to schedule `@HiltWorker`s without forcing `:app` to hard-code a custom worker factory!).
4. Create `SyncInitializer` (`Sync.initialize(context)` enqueuing `ExistingWorkPolicy.KEEP` unique startup work).
5. Create `WorkManagerSyncManager` implementing `SyncManager` (`isSyncing` observes `getWorkInfosForUniqueWorkFlow`).
6. Bind `SyncManager` and `SyncSubscriber` in flavored `SyncModule.kt` (`demo` uses `StubSyncSubscriber`, `prod` uses Firebase Messaging subscriber or stub).

##### Task 26.2 — Wire `:app`
1. Update `app/build.gradle.kts` to depend on all 6 `feature:*:impl` modules, `feature:*:api` (needed by `TopLevelNavItem` & deep link), `core:*`, and `sync:work`.
2. Update `NiaApplication`:
   - Implement `ImageLoaderFactory` injecting `dagger.Lazy<ImageLoader>`.
   - Enable `StrictMode` in debuggable builds.
   - Call `Sync.initialize(context = this)` in `onCreate()`.
3. Create `MainActivityViewModel` exposing `uiState: StateFlow<MainActivityUiState>` (from `UserDataRepository.userData`) with `shouldKeepSplashScreen()`, `shouldUseDarkTheme(systemDark)`, `shouldUseAndroidTheme`, `shouldDisableDynamicTheming`.
4. Update `MainActivity`:
   - `installSplashScreen()` + `setKeepOnScreenCondition { viewModel.uiState.value.shouldKeepSplashScreen() }`.
   - `repeatOnLifecycle(STARTED)` combining `isSystemInDarkTheme()` + `viewModel.uiState` to update `enableEdgeToEdge(...)` dynamically.
   - Match incoming notification deep links with `UriDeepLinkMatcher(DeepLinkUri(DEEP_LINK_URI_PATTERN), ForYouNavKey.serializer())`.
   - Provide `LocalAnalyticsHelper` and `LocalTimeZone` inside `CompositionLocalProvider`.
5. Create `TopLevelNavItem.kt` defining `FOR_YOU`, `BOOKMARKS`, `INTERESTS`, and `TOP_LEVEL_NAV_ITEMS: Map<NavKey, TopLevelNavItem>`.
6. Create `NiaAppState.kt` holding `navigationState`, `isOffline`, `currentTimeZone`, and `topLevelNavKeysWithUnreadResources` (for the notification dot!).
7. Create `NiaApp.kt`:
   - Wraps everything in `NiaBackground` + `NiaGradientBackground` (only on `ForYouNavKey`).
   - Shows indefinite "Not connected" `Snackbar` when `isOffline`.
   - Renders `NiaNavigationSuiteScaffold` (automatically switches bottom bar ↔ nav rail ↔ drawer!).
   - Shows `NiaTopAppBar` (Search + Settings icons) **only** when `navigationState.isAtTopLevel`.
   - Renders `NavDisplay(entries = appState.navigationState.toEntries(entryProvider), sceneStrategies = listOf(listDetailStrategy), onBack = { navigator.goBack() })`.

#### Checkpoint
```bash
./gradlew :app:assembleDemoDebug
```
- [ ] **Congratulations — your full Now in Android clone runs end-to-end!**
- [ ] Onboarding shows on first launch; selecting topics populates the For You feed.
- [ ] Interests, Topic detail, Bookmarks + Undo, Search (FTS), and Settings live theme switching ALL work offline in `demoDebug`!
- [ ] Rotating or resizing into tablet width switches to the navigation rail + two-pane Interests/Topic layout automatically!

---

## Level 7: Testing, Custom Lint & Performance (Exercises 27–30)

This is what separates a tutorial clone from a **production-grade Google reference architecture**.

---

### Exercise 27: Test Infrastructure & Manual Test Doubles

**Goal:** Build NiA's shared fake repositories and test rules (no Mockito/MockK!).

**Reference files to read first:**
- `core/testing/src/main/kotlin/.../util/MainDispatcherRule.kt`
- `core/testing/src/main/kotlin/.../NiaTestRunner.kt`
- `core/testing/src/main/kotlin/.../repository/TestTopicsRepository.kt`
- `core/testing/src/main/kotlin/.../repository/TestNewsRepository.kt`
- `core/testing/src/main/kotlin/.../repository/TestUserDataRepository.kt`
- `core/data-test/src/main/kotlin/.../TestDataModule.kt`
- `core/datastore-test/src/main/kotlin/.../InMemoryDataStore.kt`
- `sync/sync-test/src/main/kotlin/.../NeverSyncingSyncManager.kt`

#### Concept Blueprint

Why **manual fakes** instead of mocking frameworks?
- Compile-time safe (renaming a method updates the fake automatically).
- Stateful & deterministic (`MutableSharedFlow` with `replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST`).
- Reusable across JVM unit tests, Robolectric tests, AND instrumented UI tests!

#### Step-by-Step Tasks

##### Task 27.0 — Add Testing Dependencies & Bundle (Just-In-Time)
| Section | Add | Why |
|---|---|---|
| `[versions]` | `truth`, `androidxTestRunner`, `androidxTestExt`, `androidxTestCore`, `androidxTestRules`, `androidxEspresso` | Fluent assertions & instrumented test runner |
| `[bundles]` | `androidx-compose-ui-test = ["androidx-compose-ui-test", "androidx-compose-ui-testManifest"]` | Always paired together for Compose UI tests |
| `[libraries]` | `truth`, `hilt-android-testing`, `androidx-test-runner`, `androidx-test-ext`, `androidx-lifecycle-runtimeTesting`, `androidx-compose-ui-test`, `androidx-compose-ui-testManifest` | Shared across `:core:testing`, feature tests, and `:app` `androidTest` |

##### Task 27.1 — Create test support modules
1. Create `:core:testing` with `MainDispatcherRule`, `NiaTestRunner` (`HiltTestApplication`), sample test data (`TopicsTestData`, `NewsResourcesTestData`), and `Test*Repository` / `TestAnalyticsHelper` / `TestNetworkMonitor` / `TestSyncManager` / `TestTimeZoneMonitor`.
2. Create `:core:datastore-test` with `InMemoryDataStore` + `TestDataStoreModule` (`@TestInstallIn(replaces = [DataStoreModule::class])`).
3. Create `:core:data-test` with `Fake*Repository` + `TestDataModule` (`@TestInstallIn`).
4. Create `:sync:sync-test` with `NeverSyncingSyncManager` + `TestSyncModule` (`@TestInstallIn`).
5. Create `:ui-test-hilt-manifest` containing a debug `ComponentActivity` host for isolated feature UI tests.

#### Checkpoint
- [ ] All 5 test support modules compile cleanly.

---

### Exercise 28: Unit, Data, ViewModel & Compose UI Tests

**Goal:** Write tests across every single architectural layer.

**Reference files to read first:**
- `core/data/src/test/kotlin/.../repository/OfflineFirstNewsRepositoryTest.kt`
- `core/database/src/androidTest/kotlin/.../dao/NewsResourceDaoTest.kt`
- `core/domain/src/test/kotlin/.../GetFollowableTopicsUseCaseTest.kt`
- `feature/foryou/impl/src/test/kotlin/.../ForYouViewModelTest.kt`
- `feature/foryou/impl/src/androidTest/kotlin/.../ForYouScreenTest.kt`
- `app/src/androidTest/kotlin/.../ui/NavigationTest.kt`

#### Step-by-Step Tasks

1. **Repository test** (`core/data/src/test/`): Pair `OfflineFirstNewsRepository` with `TestNewsResourceDao`, `TestNiaNetworkDataSource`, and `InMemoryDataStore`; verify sync inserts, deletes, version bumping, and notifications.
2. **Use case test** (`core/domain/src/test/`): Verify `GetFollowableTopicsUseCase` sorting and `isFollowed` combining using `TestTopicsRepository` + `TestUserDataRepository`.
3. **ViewModel test** (`feature/foryou/impl/src/test/`): Apply `MainDispatcherRule`, collect `viewModel.feedState` inside `backgroundScope.launch(UnconfinedTestDispatcher())`, push test data into fake repos, assert `Loading` → `Success` with **Truth** (or **Turbine**).
4. **Database DAO test** (`core/database/src/androidTest/`): Build `Room.inMemoryDatabaseBuilder`, test `PopulatedNewsResource` filtering & cross-ref deletion.
5. **Isolated Feature UI test** (`feature/*/impl/src/androidTest/`): Use `createAndroidComposeRule<ComponentActivity>()` (never `MainActivity` inside feature modules!) to assert loading wheel, topic selection, and callback invocation.
6. **End-to-End Navigation test** (`app/src/androidTest/`): Start `MainActivity` with Hilt test modules, click bottom tabs, verify back-stack behavior and deep links.

#### Checkpoint
```bash
./gradlew testDemoDebugUnitTest
```
- [ ] All local unit tests across `core/` and `feature/` pass.
- [ ] (With emulator/managed device) `./gradlew :app:connectedDemoDebugAndroidTest` passes `NavigationTest`.

---

### Exercise 29: Screenshot Testing with Roborazzi

**Goal:** Catch unintended UI regressions locally on the JVM using Robolectric + Roborazzi (no emulator needed!).

**Reference files to read first:**
- `core/screenshot-testing/src/main/kotlin/.../util/ScreenshotHelper.kt`
- `core/designsystem/src/test/kotlin/.../ButtonScreenshotTests.kt`
- `feature/foryou/impl/src/test/kotlin/.../ForYouScreenScreenshotTests.kt`
- `app/src/testDemo/kotlin/.../ui/NiaAppScreenSizesScreenshotTests.kt`

#### Step-by-Step Tasks

##### Task 29.0 — Add Robolectric & Roborazzi Dependencies (Just-In-Time)
| Section | Add | Why |
|---|---|---|
| `[versions]` | `robolectric`, `roborazzi` | Runs Compose screens on the JVM & captures/diffs PNG screenshots |
| `[libraries]` | `robolectric`, `roborazzi`, `roborazzi-accessibility-check` | Local screenshot rendering + accessibility checks without an emulator |
| `[plugins]` | `roborazzi` | Adds `recordRoborazzi*` and `verifyRoborazzi*` Gradle tasks |

Add `alias(libs.plugins.roborazzi) apply false` to root `build.gradle.kts`.

##### Task 29.1 — Set up `:core:screenshot-testing` & tests
1. Create `:core:screenshot-testing` with `captureMultiDevice` and `captureForDevice` helpers using Roborazzi + Robolectric qualifiers (phone, foldable, tablet, light/dark, large font scale).
2. Add Roborazzi plugin to a design-system or feature test and write one `*ScreenshotTests.kt` covering:
   - Light mode
   - Dark mode
   - Large font (`fontScale = 2f`)
   - Expanded/tablet screen width
3. Record baseline screenshots locally to inspect them, then run verification:
   ```bash
   ./gradlew :feature:foryou:impl:recordRoborazziDemoDebug
   ./gradlew :feature:foryou:impl:verifyRoborazziDemoDebug
   ```

#### Gotchas
- Per this repo's `AGENTS.md`: **Never commit workstation-generated Roborazzi golden PNGs** into a shared repo where CI generates them (font rendering differs slightly between macOS and Linux). Keep them local when practicing!

#### Checkpoint
- [ ] `verifyRoborazziDemoDebug` runs and passes cleanly on the JVM.

---

### Exercise 30: Custom Lint Rules & Production Performance

**Goal:** Add compile-time guardrails (`:lint`) and measure/optimize startup & scroll performance (`:benchmarks` + Baseline Profiles).

**Reference files to read first:**
- `lint/src/main/kotlin/.../NiaIssueRegistry.kt`
- `lint/src/main/kotlin/.../designsystem/DesignSystemDetector.kt`
- `lint/src/main/kotlin/.../TestMethodNameDetector.kt`
- `lint/src/test/kotlin/.../designsystem/DesignSystemDetectorTest.kt`
- `benchmarks/src/main/kotlin/.../baselineprofile/StartupBaselineProfile.kt`
- `benchmarks/src/main/kotlin/.../startup/StartupBenchmark.kt`
- `benchmarks/src/main/kotlin/.../foryou/ScrollForYouFeedBenchmark.kt`
- `app/src/main/kotlin/.../di/JankStatsModule.kt`
- `app/src/main/kotlin/.../util/ProfileVerifierLogger.kt`
- `compose_compiler_config.conf` (root folder)

#### Step-by-Step Tasks

##### Task 30.0 — Add Lint, Spotless & Benchmark Dependencies + Plugins (Just-In-Time)
Now add the final production-hardening dependencies to `libs.versions.toml` and `build-logic/convention`:

| Section | Add | Why |
|---|---|---|
| `[versions]` | `spotless`, `ktlint`, `androidxMacroBenchmark`, `androidxUiAutomator`, `androidxLintGradle` | Formatting, Baseline Profiles, macrobenchmarks, and Gradle lint checks |
| `[libraries]` | `spotless-gradlePlugin`, `androidx-lint-gradle` | Added to `build-logic/convention` for `Spotless.kt` and convention-plugin lint checks |
| `[libraries]` | `lint-api`, `lint-checks`, `lint-tests` | Writing & testing custom rules in `:lint` |
| `[libraries]` | `androidx-benchmark-macro`, `androidx-test-uiautomator` | Measuring cold startup & frame jank in `:benchmarks` |
| `[plugins]` | `android-lint`, `android-test`, `baselineprofile`, `spotless`, `nowinandroid-android-lint`, `nowinandroid-android-test`, `nowinandroid-root` | Code quality, formatting & benchmark plugins |

In `build-logic/convention/`:
- Add `compileOnly(libs.spotless.gradlePlugin)` and `lintChecks(libs.androidx.lint.gradle)`.
- Create `AndroidLintConventionPlugin`, `AndroidTestConventionPlugin`, `Spotless.kt`, and `RootPlugin.kt` (registers them in `build-logic/convention/build.gradle.kts`).
- Optionally wire `android.lint` into `JvmLibraryConventionPlugin`, `AndroidLibraryConventionPlugin`, and `AndroidApplicationConventionPlugin`.

##### Task 30.1 — Custom Lint Rules (`:lint`)
1. Create pure-JVM `:lint` module depending on `lint-api` and `lint-tests`.
2. Write `DesignSystemDetector` flagging raw Material 3 calls (e.g., `Button` → `NiaButton`, `TopAppBar` → `NiaTopAppBar`, `FilterChip` → `NiaFilterChip`).
3. Write `TestMethodNameDetector` enforcing naming conventions on unit/UI test methods.
4. Register both issues in `NiaIssueRegistry` and declare it in `META-INF/services/com.android.tools.lint.client.api.IssueRegistry` (or JAR manifest `Lint-Registry-v2`).
5. Write `DesignSystemDetectorTest` and hook `lintChecks(projects.lint)` into `AndroidLibraryConventionPlugin` / `AndroidApplicationConventionPlugin`.

##### Task 30.2 — Performance Toolkit (`:benchmarks` & Runtime)
1. Add `compose_compiler_config.conf` at project root to mark stable external classes (`java.time.ZoneId`, etc.) so Compose skips unnecessary recompositions.
2. Add `JankStatsModule` in `:app` and toggle tracking inside `MainActivity.onResume()` / `onPause()`.
3. Add `ProfileVerifierLogger` to log Baseline Profile compilation status on startup.
4. Create `:benchmarks` (`com.android.test` + `androidx.baselineprofile` plugins):
   - `StartupBaselineProfile` generating `app/src/main/baseline-prof.txt` covering startup + scrolling key screens.
   - `StartupBenchmark` comparing `CompilationMode.None()` vs `CompilationMode.Partial()` (Baseline Profile).
   - `ScrollForYouFeedBenchmark` measuring frame timing (`FrameTimingMetric`).
5. Enable R8 minification (`isMinifyEnabled = true`, `isShrinkResources = true`) on `release` builds in `app/build.gradle.kts`.

#### Checkpoint
```bash
./gradlew :lint:test
./gradlew spotlessCheck
./gradlew :app:assembleDemoDebug :app:assembleProdDebug
```
- [ ] Custom lint detects raw Material 3 `Button(...)` calls and passes its own unit tests.
- [ ] `compose_compiler_config.conf`, `StrictMode`, `JankStats`, and R8 are all configured.
- [ ] Your entire 35-module clone builds cleanly!

---

## Appendix A: Final Full-Clone Checklist & Command Cheat Sheet

### Feature Parity Checklist
- [ ] `demoDebug` works 100% offline from bundled JSON assets
- [ ] `prodDebug` targets Retrofit + OkHttp with lazy initialization
- [ ] Onboarding topic picker hides permanently once dismissed (Proto DataStore)
- [ ] For You feed updates reactively when topics are followed/unfollowed
- [ ] Bookmarking works across For You, Topic, Search, and Bookmarks with Undo snackbar
- [ ] Full-text search (`FTS4`) finds both topics and news resources + saves recent queries
- [ ] Settings dialog live-switches Default/Android brand, Light/Dark/System, Dynamic Color
- [ ] Navigation 3 dual-stack preserves each tab's independent back stack
- [ ] Adaptive layout shows bottom nav on phones, nav rail + Interests/Topic split-pane on tablets
- [ ] WorkManager `SyncWorker` syncs topics & news in parallel and populates FTS tables
- [ ] Custom notifications deep-link straight to a news resource on `ForYouNavKey`
- [ ] Manual fakes replace mocks across unit, ViewModel, DAO, and UI tests
- [ ] Roborazzi screenshot tests verify light, dark, font-scale, and tablet layouts
- [ ] Custom `:lint` rules enforce design-system usage and test naming

### Essential Gradle Commands
```bash
# Build variants
./gradlew assembleDemoDebug
./gradlew assembleProdDebug

# Fix formatting (ktlint via Spotless)
./gradlew spotlessApply

# Run all local unit tests
./gradlew testDemoDebugUnitTest

# Run one specific test class
./gradlew :feature:foryou:impl:testDemoDebugUnitTest \
    --tests "*.ForYouViewModelTest"

# Verify screenshot tests (JVM)
./gradlew verifyRoborazziDemoDebug

# Run instrumented tests on Gradle-managed device
./gradlew pixel6api31aospDebugAndroidTest
```

---

## Appendix B: Concept → Exact NiA File Quick Reference

| Concept | Study this file in `nowinandroid` |
|---|---|
| Convention plugins | `build-logic/convention/src/main/kotlin/*.kt` |
| Version catalog | `gradle/libs.versions.toml` |
| Pure domain models | `core/model/.../data/UserNewsResource.kt` |
| Dispatcher injection & `@ApplicationScope` | `core/common/.../network/di/` |
| `Flow.asResult()` | `core/common/.../result/Result.kt` |
| Navigation 3 dual-stack | `core/navigation/.../NavigationState.kt`, `Navigator.kt` |
| Room relations & FTS4 | `core/database/.../NiaDatabase.kt`, `PopulatedNewsResource.kt`, `*FtsEntity.kt` |
| Proto DataStore & migrations | `core/datastore-proto/.../user_preferences.proto`, `core/datastore/.../NiaPreferencesDataSource.kt` |
| Lazy OkHttp & flavor switching | `core/network/.../retrofit/RetrofitNiaNetwork.kt`, `src/demo/` vs `src/prod/` |
| Change-list offline-first sync | `core/data/.../SyncUtilities.kt`, `OfflineFirstNewsRepository.kt` |
| Reactive cross-repo joining | `core/data/.../CompositeUserNewsResourceRepository.kt` |
| System callback as `Flow` | `core/data/.../util/ConnectivityManagerNetworkMonitor.kt` |
| Clean Architecture use case | `core/domain/.../GetFollowableTopicsUseCase.kt` |
| Adaptive nav & NavDisplay | `app/.../ui/NiaApp.kt`, `core/designsystem/.../component/Navigation.kt` |
| Assisted ViewModel injection | `feature/foryou/impl/.../ForYouViewModel.kt` |
| Two-pane List-Detail (Nav 3) | `feature/interests/impl/.../navigation/InterestsEntryProvider.kt` |
| Hilt WorkManager + delegating worker | `sync/work/.../workers/SyncWorker.kt`, `DelegatingWorker.kt` |
| Manual test doubles | `core/testing/.../repository/Test*Repository.kt`, `core/data-test/` |
| Custom lint detector | `lint/.../designsystem/DesignSystemDetector.kt` |
| Baseline Profiles | `benchmarks/.../baselineprofile/StartupBaselineProfile.kt` |

---

## Appendix C: Study & Rewrite Tips

| Tip | Why it works |
|---|---|
| Build one level at a time | Every green checkpoint proves your dependency graph has zero cycles |
| Use Android Studio **Find Usages** (`Alt+F7` / `Option+F7`) | Instantly traces how interfaces link to `@Binds` modules and tests |
| Keep a "patterns notebook" | Write 2 lines explaining *why* each pattern exists (e.g., `WhileSubscribed(5_000)`, `SupervisorJob`, `api` vs `impl`) |
| Test fakes first, then real repos | Writing `TestTopicsRepository` forces you to understand the contract before the implementation |
| Compare `git diff` against `nowinandroid` only when stuck | Struggling for 10 minutes before peeking locks the concept in permanently |
| Bonus Exercise 31: Add Auth | Once your clone works, try the authentication & secure token storage exercise at the end of [now-in-android-cleaned.md](./now-in-android-cleaned.md)! |
